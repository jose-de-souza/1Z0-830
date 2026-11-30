[Index](../README.md) | [Unit 43](unit-43.md)

# Web Primer for Unit 43: HTML, CSS and JavaScript

This page is not Java and not exam material. It explains the browser side of the Ecommerce application of [Unit 43](unit-43.md) to a reader who has never written a web page: enough HTML, CSS and JavaScript to read the files in [`web/`](web) and to change them.

Most snippets are lines of `web/sales.html`, `web/styles.css` and `web/app.js`; some are shortened or simplified to show one thing at a time. Open the file to see a rule or a function whole.

## HTML Crash Course

HTML describes the content and structure of a page. The browser parses the document into the **Document Object Model**, or DOM. JavaScript reads and changes that object tree; CSS selects nodes in that tree and controls their presentation.

### Document Structure

Every Ecommerce page starts with the same document skeleton:

```html
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <title>Ecommerce | Sales</title>
    <link rel="stylesheet" href="styles.css">
    <script src="app.js" defer></script>
</head>
<body data-page="sales">
    <!-- Visible page content -->
</body>
</html>
```

- `<!doctype html>` selects modern HTML parsing rules.
- `lang="en"` gives assistive technology the document language.
- UTF-8 supports the full Unicode character set.
- the viewport declaration makes CSS pixels follow the device width on mobile.
- `<title>` names the browser tab and history entry.
- `<link>` loads the shared stylesheet.
- `defer` downloads JavaScript without blocking HTML parsing and runs it after the DOM exists.
- `data-page` is an application-defined attribute read through `document.body.dataset.page`.

An element usually has an opening tag, content, and closing tag. Attributes add configuration or identity:

```html
<a class="button" href="sales.html">New sale</a>
```

Here, `a` is the element, `class` connects it to CSS, `href` supplies navigation, and `New sale` is its text content. Elements such as `meta`, `link`, and `input` are void elements and have no closing tag.

### Semantic Elements

Use elements for their meaning rather than making every node a `div`:

| Element | Meaning in Ecommerce |
|---|---|
| `header` | application bar or page heading |
| `nav` | links to the five application sections |
| `main` | unique primary content of the page |
| `section` | a named group such as order history |
| `article` | an independent metric or order record |
| `aside` | supporting content such as the checkout receipt |
| `h1`, `h2` | page and section heading hierarchy |
| `table` | products and customers arranged in rows and columns |
| `form` | controls submitted as one operation |

Semantic structure improves keyboard navigation, screen-reader landmarks, search indexing, and maintainability. Choose an element from what the content *is*, then style it to look as needed.

Headings form an outline. Each page has one `h1`; panels beneath it use `h2`. Do not choose a heading level because of font size. CSS controls size.

### Links, Buttons, and Navigation

A link moves to another resource. A button performs an action:

```html
<a href="orders.html">Orders</a>
<button type="submit">Complete sale</button>
<button type="button" class="danger">Deactivate</button>
```

Inside a form, a button defaults to `type="submit"`. Use `type="button"` for an action that must not submit the form. Real links and buttons provide keyboard behavior and focus handling without custom JavaScript.

Relative URLs such as `orders.html` resolve from the current site. Root-relative API URLs such as `/api/orders` always start at the server root.

### Forms and Controls

The browser associates controls with labels and validates common constraints before submission:

```html
<form id="checkout-form">
    <label>
        Customer
        <select name="customerId" id="sale-customer"></select>
    </label>
    <label>
        Quantity
        <input name="quantity" id="sale-quantity" type="number" min="1" value="1" required>
    </label>
    <button>Complete sale</button>
</form>
```

The `name` attribute is the key sent to the server. It must match `@RequestParam("quantity")`. The `id` identifies a DOM node for JavaScript. `type="number"`, `min`, and `required` provide input behavior and initial browser validation. A button inside a form submits it unless it says `type="button"`.

Browser validation improves interaction, but it is not a security boundary. A caller can send HTTP directly, so `CheckoutService` validates quantity and stock again.

`new FormData(form)` reads successful named controls. `URLSearchParams` encodes those pairs into a body such as:

```text
customerId=2&productId=1&quantity=3&shippingMethod=EXPRESS
```

### Tables

Use a table when both rows and columns carry meaning:

```html
<table>
    <thead>
        <tr><th>Product</th><th>Price</th><th>Stock</th></tr>
    </thead>
    <tbody id="catalog-products"></tbody>
</table>
```

`thead` contains column labels, `tbody` contains data, `tr` is a row, `th` is a header cell, and `td` is a data cell. JavaScript fills the body after fetching products. A surrounding element with horizontal overflow keeps a wide table usable on narrow screens.

### Accessible Dynamic Content

Status text that changes after an operation should be announced:

```html
<p class="notice" role="status"></p>
```

Native controls, visible labels, meaningful link text, heading order, and sufficient contrast provide a strong baseline. Keyboard-test every workflow: tab through navigation and forms, submit with Enter, and verify that focus remains visible.

### HTML Rules to Keep

- Give every page a unique, descriptive `title` and one `h1`.
- Give every form control a label and a stable `name`.
- Use links for navigation and buttons for commands.
- Use tables only for genuinely tabular data.
- Keep IDs unique within one document.
- Escape untrusted text; in Ecommerce, JavaScript assigns API strings with `textContent`.
- Treat client-side constraints as convenience and repeat all business validation in Java.

## CSS Crash Course

CSS applies presentation rules to the DOM. A rule contains a selector and declarations:

```css
.button {
    color: #fff;
    background: var(--green);
    border-radius: 4px;
}
```

The selector `.button` matches elements whose class list contains `button`. Each declaration has a property and value.

### Cascade, Specificity, and Inheritance

More than one rule may match an element. The browser resolves conflicts using importance, origin, cascade layer, selector specificity, and source order. In this lesson's unlayered author CSS, a practical reading order is:

1. a more specific selector usually wins;
2. equal-specificity rules declared later win;
3. inherited values apply only when the element has no winning declaration of its own.

```css
a { color: inherit; }
nav a { color: #c8cfca; }
nav a.active { color: #fff; }
```

The last selector is more specific, so the current navigation item is white. Text properties such as `color` and `font-family` commonly inherit. Layout properties such as `margin`, `padding`, and `border` do not.

Prefer classes for reusable styling. Element selectors work for broad defaults. IDs are useful JavaScript hooks here, but highly specific ID selectors make CSS harder to override.

### Custom Properties

Ecommerce defines its visual tokens once:

```css
:root {
    --ink: #17201c;
    --paper: #f3f1ea;
    --green: #176b58;
    --yellow: #e9b93f;
}

body {
    color: var(--ink);
    background: var(--paper);
}
```

Custom properties participate in the cascade and reduce repeated literals. Changing `--green` updates buttons, kickers, notices, focus borders, and badges that consume it.

### The Box Model

Every rendered element has content, padding, border, and margin. By default, declared width applies only to content. Ecommerce changes that calculation globally:

```css
* { box-sizing: border-box; }
```

With `border-box`, width includes padding and border. A `width: 100%` input therefore stays inside its parent.

- `padding` creates space inside the border;
- `border` draws the edge;
- `margin` creates space outside the edge;
- `min-width: 0` lets a grid or flex child shrink instead of forcing page overflow;
- `overflow-x: auto` gives wide content its own horizontal scroll area.

### Normal Flow, Flexbox, and Grid

Block elements normally stack vertically. Ecommerce uses Flexbox for one-dimensional alignment and Grid for rows and columns.

The page heading distributes two items across one row:

```css
.page-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;
}
```

The catalog reserves a flexible content track and a fixed form track:

```css
.split-layout {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 350px;
    gap: 28px;
    align-items: start;
}
```

`1fr` receives remaining space. `minmax(0, 1fr)` explicitly permits shrinking below the content's intrinsic width. Use Grid when both track sizing and alignment matter; use Flexbox when distributing items mainly along one axis.

### Sizing and Responsive Design

The main container is fluid but capped:

```css
main {
    width: min(1480px, 100%);
    margin: auto;
    padding: 34px clamp(18px, 4vw, 64px) 64px;
}
```

- `min()` chooses the smaller value;
- `clamp(minimum, preferred, maximum)` gives fluid spacing with bounds;
- `%` follows the containing block;
- `vw` follows viewport width;
- `rem` follows the root font size.

Media queries change layout when space becomes constrained:

```css
@media (max-width: 980px) {
    .split-layout,
    .checkout {
        grid-template-columns: 1fr;
    }
}
```

At that width, the form moves below the table and the receipt moves below checkout. At the narrower breakpoint, metrics and field pairs also become single-column. Content determines useful breakpoints; do not target specific phone models.

### States and Interaction

Pseudo-classes style element states:

```css
button:hover { background: var(--green-dark); }
button:disabled { opacity: .45; cursor: not-allowed; }
input:focus,
select:focus {
    outline: 3px solid rgba(23, 107, 88, .16);
    border-color: var(--green);
}
```

Never remove a focus outline without replacing it with an equally visible indicator. Hover alone is unavailable to keyboard and touch users, so it must not be the only way to reveal essential information.

JavaScript can add or remove state classes:

```javascript
notice.classList.toggle("error", error);
```

CSS then decides how `.notice.error` looks. JavaScript owns state; CSS owns presentation.

### CSS Rules to Keep

- Start with `box-sizing: border-box`.
- Use a small set of custom properties for repeated design decisions.
- Prefer classes and low-specificity selectors.
- Use `gap` for spacing between Grid and Flexbox children.
- Add `min-width: 0` where flexible children contain wide content.
- Build stable desktop layouts, then collapse them at content-driven breakpoints.
- Test focus, hover, disabled, error, empty, loading, and narrow-screen states.
- Check `document.documentElement.scrollWidth` against `clientWidth` to detect unwanted page overflow.

## JavaScript Crash Course

JavaScript supplies behavior in the browser. It loads API data, renders rows and options, reacts to form input, submits commands, and reports outcomes without reloading the whole application for every read.

### Values, Variables, and Functions

Use `const` when a binding is not reassigned and `let` when it is:

```javascript
const money = new Intl.NumberFormat("en-US", {
    style: "currency",
    currency: "USD"
});

let quantity = 1;
```

JavaScript values include strings, numbers, booleans, `null`, `undefined`, objects, arrays, and functions. Objects group named properties; arrays hold ordered values:

```javascript
const product = { id: 1, name: "Java 21 Field Guide", price: 44.90 };
const products = [product];

product.name;       // property access
products[0];        // indexed access
products.length;    // array size
```

Functions package behavior. Ecommerce uses declarations, arrow functions, default parameters, and template literals:

```javascript
function customerName(customers, id) {
    return customers.find(customer => customer.id === id)?.name ?? `Customer ${id}`;
}
```

The arrow receives one customer. `find` returns the first match or `undefined`. Optional chaining `?.` stops safely when no match exists. Nullish coalescing `??` supplies a fallback only for `null` or `undefined`.

### Arrays and Transformations

Frontend code commonly transforms API arrays:

```javascript
const available = products
    .filter(product => product.active && product.stock > 0);

const options = available
    .map(product => option(product.id, product.name));

const revenue = orders
    .reduce((sum, order) => sum + order.total, 0);
```

- `filter` keeps matching values;
- `map` produces one new value per input;
- `find` returns one matching value;
- `reduce` combines values into one result;
- `flatMap` maps and flattens nested arrays by one level;
- `slice` returns a selected copy;
- `reverse` reverses an array in place, so apply it to a copy when original order matters.

These methods do not wait for asynchronous work. Use `Promise.all` for independent requests rather than an async callback inside `forEach`.

### Selecting and Changing the DOM

`document.querySelector` returns the first element matching a CSS selector:

```javascript
const table = document.querySelector("#catalog-products");
const search = document.querySelector("#catalog-search");
```

Create nodes, fill them, and attach them to the document:

```javascript
function option(value, text) {
    const element = document.createElement("option");
    element.value = value;
    element.textContent = text;
    return element;
}

productSelect.replaceChildren(
    ...products.map(product => option(product.id, product.name))
);
```

The spread operator `...` passes array elements as individual arguments. `replaceChildren` removes old children and inserts the new set.

Use `textContent` for API strings. It creates text, not HTML, so a product name containing `<script>` cannot become an executable element. Ecommerce uses fixed `innerHTML` only in the helper `fromMarkup`, to create row structure that is written in the script itself, then assigns server values through `textContent`.

### Events

An event reports something that happened. Register a handler on the relevant element:

```javascript
search.oninput = render;

form.onsubmit = async event => {
    event.preventDefault();
    // Send the form with fetch.
};
```

Assigning to `oninput` or `onsubmit` registers one handler for that event; `addEventListener("input", render)` does the same and allows several handlers. `input` fires as the search value changes. `submit` covers button clicks and keyboard submission. `preventDefault()` stops the browser's normal page navigation. `currentTarget` is the element whose handler is running; `target` may be a nested child where the event began.

Read control values as strings. Convert intentionally:

```javascript
const quantity = Math.max(1, Number(document.querySelector("#sale-quantity").value) || 1);
```

### Promises, `async`, and `await`

Network operations finish later. `fetch` returns a `Promise`, an object representing a future result. An `async` function also returns a promise; `await` pauses that function until the promise settles without blocking the browser thread.

```javascript
async function request(path, options = {}) {
    const response = await fetch(path, options);
    const body = response.status === 204 ? null : await response.json();
    if (!response.ok) {
        throw new Error(body?.error ?? `Request failed (${response.status})`);
    }
    return body;
}
```

`fetch` resolves even for HTTP `400` or `500`, so check `response.ok`. A `204` has no JSON body and must not be parsed. Throwing moves control to the nearest `catch`.

Independent requests can run concurrently:

```javascript
const [customers, products] = await Promise.all([
    request("/api/customers"),
    request("/api/products")
]);
```

If either request rejects, `Promise.all` rejects and the `.catch(...)` in the last line of `app.js` displays the error.

### Sending Form Data

Ecommerce posts URL-encoded forms:

```javascript
function formOptions(form, method = "POST") {
    return {
        method,
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams(new FormData(form))
    };
}

const order = await request("/api/orders", formOptions(form));
```

The header tells Java how to decode the body. HTTP methods communicate intent: GET reads, POST creates or performs checkout, PUT updates stock, and DELETE deactivates a product.

### Page State and Rendering

Ecommerce fetches server state when a page opens and renders from that data. Search filtering derives a visible array without changing the server:

```javascript
function render() {
    const term = search.value.trim().toLowerCase();
    const visible = products.filter(product =>
        `${product.name} ${product.sku}`.toLowerCase().includes(term));
    table.replaceChildren(...visible.map(productRow));
    document.querySelector("#catalog-empty").hidden = visible.length !== 0;
    document.querySelector("#catalog-count").textContent = `${visible.length} items`;
}
```

After a modifying operation, the current implementation reloads the page to fetch authoritative state again. Another valid design would update local state and re-render, but it must account for server-generated IDs, versions, totals, and validation.

### Errors and Trust Boundaries

Use `try`/`catch` around awaited commands:

```javascript
async function submitAndReload(event, path, method = "POST") {
    event.preventDefault();
    try {
        await request(path, formOptions(event.currentTarget, method));
        location.reload();
    } catch (error) {
        show(error.message, true);
    }
}
```

An error answer of the server, such as `402` for a declined payment, arrives here as an exception with the server's message, and `show` puts it on the page.

The browser is not authoritative. Users can change JavaScript, edit HTML controls, replay requests, or call the API directly. Java must validate every business rule and database constraint. JavaScript validation and price previews exist for responsiveness, not correctness.

### JavaScript Rules to Keep

- Use `const` by default and `let` only for reassignment.
- Keep API access in one request helper.
- Check HTTP status before treating a response as success.
- Render untrusted strings with `textContent`.
- Handle empty, loading, success, and error states explicitly.
- Use form `submit`, not only button `click`.
- Run independent requests with `Promise.all`.
- Keep business rules authoritative on the server.
- Inspect the browser console and Network panel when a page fails.
