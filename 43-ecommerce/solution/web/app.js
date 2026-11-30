// One script for the five pages. Each page names itself in <body data-page="...">,
// and the last lines of this file start the function of that name.

const money = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });
const date = new Intl.DateTimeFormat("en-US", { dateStyle: "medium" });
const notice = document.querySelector(".notice");

// ---------------------------------------------------------------- shared helpers

// Sends one request to the Java API and returns the parsed JSON answer.
// An answer with an error status becomes an exception that carries the server's message.
async function request(path, options = {}) {
    const response = await fetch(path, options);
    const body = response.status === 204 ? null : await response.json();
    if (!response.ok) {
        throw new Error(body?.error ?? `Request failed (${response.status})`);
    }
    return body;
}

// Turns a form into the options of a fetch call. The names of the form's controls
// become the names that @RequestParam reads on the server.
function formOptions(form, method = "POST") {
    return {
        method,
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams(new FormData(form))
    };
}

// Shows a message below the page, in red when it reports an error.
function show(message = "", error = false) {
    if (notice) {
        notice.textContent = message;
        notice.classList.toggle("error", error);
    }
}

function option(value, text) {
    const element = document.createElement("option");
    element.value = value;
    element.textContent = text;
    return element;
}

function customerName(customers, id) {
    return customers.find(customer => customer.id === id)?.name ?? `Customer ${id}`;
}

// Builds a table row or an order record from fixed markup. Text that comes from the
// server is always assigned with textContent afterwards, never placed into the markup.
function fromMarkup(tag, markup) {
    const element = document.createElement(tag);
    element.innerHTML = markup;
    return element;
}

// Sends a form, then loads the page again so that it shows what the server stored.
async function submitAndReload(event, path, method = "POST") {
    event.preventDefault();
    try {
        await request(path, formOptions(event.currentTarget, method));
        location.reload();
    } catch (error) {
        show(error.message, true);
    }
}

// ---------------------------------------------------------------- index.html

async function dashboard() {
    const [summary, orders, customers] = await Promise.all([
        request("/api/dashboard"),
        request("/api/orders"),
        request("/api/customers")
    ]);

    const metrics = {
        products: summary.products,
        customers: summary.customers,
        orders: summary.orders,
        revenue: money.format(summary.revenue),
        units: summary.units,
        low: summary.lowStock
    };
    for (const [key, value] of Object.entries(metrics)) {
        document.querySelector(`#metric-${key}`).textContent = value;
    }

    const recent = orders.slice(-5).reverse();
    document.querySelector("#recent-orders").replaceChildren(...recent.map(order => {
        const row = fromMarkup("tr",
            '<td class="mono"></td><td></td><td><span class="badge"></span></td><td></td>');
        row.children[0].textContent = `#${order.id}`;
        row.children[1].textContent = customerName(customers, order.customerId);
        row.querySelector(".badge").textContent = order.status;
        row.children[3].textContent = money.format(order.total);
        return row;
    }));
    document.querySelector("#recent-empty").hidden = recent.length !== 0;
}

// ---------------------------------------------------------------- catalog.html

async function catalog() {
    const [products, categories] = await Promise.all([
        request("/api/products"),
        request("/api/categories")
    ]);
    const categoryNames = new Map(categories.map(category => [category.id, category.name]));
    const table = document.querySelector("#catalog-products");
    const search = document.querySelector("#catalog-search");

    function productRow(product) {
        const row = fromMarkup("tr",
            '<td class="primary"><strong></strong><span></span></td><td></td><td></td><td></td>'
            + '<td><span class="badge"></span></td>'
            + '<td><button class="danger" type="button">Deactivate</button></td>');
        row.querySelector("strong").textContent = product.name;
        row.querySelector(".primary span").textContent = product.sku;
        row.children[1].textContent = categoryNames.get(product.categoryId);
        row.children[2].textContent = money.format(product.price);
        row.children[3].textContent = product.stock;
        row.children[3].classList.toggle("stock-low", product.stock < 5);
        row.querySelector(".badge").textContent = product.active ? "Active" : "Inactive";

        const button = row.querySelector("button");
        button.disabled = !product.active;
        button.onclick = async () => {
            try {
                await request(`/api/products/${product.id}`, { method: "DELETE" });
                location.reload();
            } catch (error) {
                show(error.message, true);
            }
        };
        return row;
    }

    function render() {
        const term = search.value.trim().toLowerCase();
        const visible = products.filter(product =>
            `${product.name} ${product.sku}`.toLowerCase().includes(term));
        table.replaceChildren(...visible.map(productRow));
        document.querySelector("#catalog-empty").hidden = visible.length !== 0;
        document.querySelector("#catalog-count").textContent = `${visible.length} items`;
    }

    search.oninput = render;
    render();

    document.querySelector("#product-category").replaceChildren(
        ...categories.map(category => option(category.id, category.name)));
    document.querySelector("#stock-product").replaceChildren(
        ...products.filter(product => product.active)
            .map(product => option(product.id, `${product.sku} - ${product.name}`)));

    document.querySelector("#product-form").onsubmit = event =>
        submitAndReload(event, "/api/products");
    document.querySelector("#stock-form").onsubmit = event => {
        const id = new FormData(event.currentTarget).get("productId");
        return submitAndReload(event, `/api/products/${id}/stock`, "PUT");
    };
}

// ---------------------------------------------------------------- customers.html

async function customers() {
    const customers = await request("/api/customers");
    const table = document.querySelector("#customer-list");
    const search = document.querySelector("#customer-search");

    function customerRow(customer) {
        const row = fromMarkup("tr",
            '<td class="primary"><strong></strong><span></span></td>'
            + '<td><span class="badge"></span></td><td></td><td></td>');
        row.querySelector("strong").textContent = customer.name;
        row.querySelector(".primary span").textContent = customer.email;
        const badge = row.querySelector(".badge");
        badge.textContent = customer.tier;
        badge.classList.add(customer.tier.toLowerCase());
        row.children[2].textContent = `${customer.city}, ${customer.country}`;
        row.children[3].textContent = date.format(new Date(customer.registeredAt));
        return row;
    }

    function render() {
        const term = search.value.trim().toLowerCase();
        const visible = customers.filter(customer =>
            `${customer.name} ${customer.email} ${customer.city}`.toLowerCase().includes(term));
        table.replaceChildren(...visible.map(customerRow));
        document.querySelector("#customer-empty").hidden = visible.length !== 0;
        document.querySelector("#customer-count").textContent = `${visible.length} accounts`;
    }

    search.oninput = render;
    render();

    document.querySelector("#customer-form").onsubmit = event =>
        submitAndReload(event, "/api/customers");
}

// ---------------------------------------------------------------- sales.html

async function sales() {
    const [customers, products] = await Promise.all([
        request("/api/customers"),
        request("/api/products")
    ]);
    const available = products.filter(product => product.active && product.stock > 0);
    const customerSelect = document.querySelector("#sale-customer");
    const productSelect = document.querySelector("#sale-product");
    const form = document.querySelector("#checkout-form");

    customerSelect.replaceChildren(...customers.map(customer =>
        option(customer.id, `${customer.name} - ${customer.tier}`)));
    productSelect.replaceChildren(...available.map(product =>
        option(product.id, `${product.name} (${product.stock} available)`)));

    // A preview for the person at the screen. The server works the amounts out again
    // in CheckoutService and never takes them from the browser.
    function updateSummary() {
        const customer = customers.find(item => item.id === Number(customerSelect.value));
        const product = products.find(item => item.id === Number(productSelect.value));
        const quantity = Math.max(1, Number(document.querySelector("#sale-quantity").value) || 1);
        const method = document.querySelector("#sale-shipping").value;
        if (!product) {
            return;
        }

        const subtotal = product.price * quantity;
        let shipping = method === "EXPRESS" ? 14.9 : 6.9;
        if (customer?.tier === "GOLD" || subtotal >= 75) {
            shipping = 0;
        }

        document.querySelector("#summary-product").textContent = product.name;
        document.querySelector("#summary-price").textContent = money.format(product.price);
        document.querySelector("#summary-quantity").textContent = quantity;
        document.querySelector("#summary-shipping").textContent =
            shipping === 0 ? "Free" : money.format(shipping);
        document.querySelector("#summary-total").textContent = money.format(subtotal + shipping);
    }

    form.oninput = updateSummary;
    updateSummary();

    form.onsubmit = async event => {
        event.preventDefault();
        try {
            const order = await request("/api/orders", formOptions(form));
            document.querySelector("#success-order").textContent = `#${order.id}`;
            document.querySelector("#sale-success").hidden = false;
            form.querySelector("button").disabled = true;
            show("Sale completed successfully.");
        } catch (error) {
            show(error.message, true);
        }
    };
}

// ---------------------------------------------------------------- orders.html

async function orders() {
    const [orders, customers] = await Promise.all([
        request("/api/orders"),
        request("/api/customers")
    ]);
    const list = document.querySelector("#order-list");
    const filter = document.querySelector("#order-filter");

    // A cancelled order stays in the list, but its items and its money are no longer counted.
    const kept = orders.filter(order => order.status !== "CANCELLED");
    document.querySelector("#order-count").textContent = orders.length;
    document.querySelector("#items-sold").textContent = kept
        .flatMap(order => order.lines)
        .reduce((sum, line) => sum + line.quantity, 0);
    document.querySelector("#order-revenue").textContent =
        money.format(kept.reduce((sum, order) => sum + order.total, 0));

    // Only an order that is still PAID gets this button. The server checks the same rule again.
    function cancelButton(order) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = "danger";
        button.textContent = "Cancel";
        button.onclick = async () => {
            button.disabled = true;
            try {
                await request(`/api/orders/${order.id}/cancel`, { method: "POST" });
                location.reload();
            } catch (error) {
                button.disabled = false;
                show(error.message, true);
            }
        };
        return button;
    }

    function orderRecord(order) {
        const record = fromMarkup("article",
            '<div><span>Order</span><strong class="mono"></strong></div>'
            + '<div class="order-customer"><span>Customer / item</span><strong></strong>'
            + '<span class="detail"></span></div>'
            + '<div class="order-status"><span>Status</span><b class="badge"></b></div>'
            + '<div class="order-shipping"><span>Shipping</span><strong></strong></div>'
            + '<div class="amount"></div>');
        const line = order.lines[0];
        record.className = "order-record";
        record.querySelector(".mono").textContent = `#${order.id}`;
        record.querySelector(".order-customer strong").textContent =
            customerName(customers, order.customerId);
        record.querySelector(".detail").textContent =
            line ? `${line.quantity} x ${line.productName}` : "No lines";
        const badge = record.querySelector(".badge");
        badge.textContent = order.status;
        badge.classList.toggle("cancelled", order.status === "CANCELLED");
        if (order.status === "PAID") {
            record.querySelector(".order-status").append(cancelButton(order));
        }
        record.querySelector(".order-shipping strong").textContent = order.shippingMethod;
        record.querySelector(".amount").textContent = money.format(order.total);
        return record;
    }

    function render() {
        const visible = orders
            .filter(order => filter.value === "ALL" || order.status === filter.value)
            .reverse();
        list.replaceChildren(...visible.map(orderRecord));
        document.querySelector("#orders-empty").hidden = visible.length !== 0;
    }

    filter.onchange = render;
    render();
}

// ---------------------------------------------------------------- start

const pages = { dashboard, catalog, customers, sales, orders };
pages[document.body.dataset.page]?.().catch(error => show(error.message, true));
