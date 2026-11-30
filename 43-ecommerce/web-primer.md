[Index](../README.md) | [Unit 43](unit-43.md)

# Web Primer: The Browser Side of the Ecommerce Application

| | |
| --- | --- |
| What this page is for | The first time a Java developer is asked to "just add a button". Most Java work ends in a browser, and the person who wrote the endpoint is often the one who must make the page call it. This page does not make you a front-end developer. It makes you somebody who can open the files in [`web/`](web), say what each line is for, find out with the browser's own tools why a page does not do what it should, and add a feature from the form to the database. The exam `1Z0-830` asks nothing from here. |
| Prerequisites | [Unit 43](unit-43.md) up to "Run This Unit": the application builds and starts on your machine. Java as far as lambdas and streams ([Unit 26](../26-functional-interfaces-and-lambdas/unit-26.md), [Unit 28](../28-stream-pipelines/unit-28.md)), because JavaScript is explained by comparison with it. A current Chrome, Edge or Firefox. No HTML, CSS or JavaScript is assumed. |
| Study time | About 8 hours: 3 hours to read this page with the application and the developer tools open, 1 hour for the traps, 1 hour for the quiz, 3 hours for the lab. |

## Goal

After this page you can read the five pages, the stylesheet and the script of the Ecommerce application and explain what happens between a click on "Complete sale" and the red line "Payment declined". You can use the Elements, Console and Network panels of the browser to see the page as the browser sees it, to call the script's functions by hand and to read every request and answer. You know six mistakes that Java developers make in their first week of JavaScript, and you have added a Cancel button to the Orders page that calls the Java operation of Lab 1.

## First Mental Model

A browser is a program that asks a server for text and builds things from it. Three kinds of text, three jobs:

| File | Language | Job | The nearest thing in Java |
| --- | --- | --- | --- |
| `sales.html` | HTML | What is on the page: a heading, a form, a button. | A tree of objects, written down as text. |
| `styles.css` | CSS | How it looks: colours, sizes, what stands next to what. | Nothing. It is a list of rules, each saying "elements like this get these properties". |
| `app.js` | JavaScript | What it does: fetch data, fill the page, react to clicks. | The program. |

The browser reads the HTML once and turns it into a tree of objects in memory, one object for each element. From then on the text of the file does not matter any more; the tree does. CSS rules are matched against the tree, and JavaScript changes the tree. When the script adds a row object to a table object, a row appears on the screen. Nothing is "printed" anywhere.

The server knows nothing of this. It sees HTTP requests: `GET /sales.html`, `GET /api/products`, `POST /api/orders`. Whether a request was sent by `app.js`, by a test, or by somebody with a command line, it cannot tell, and that is why every rule of the shop is checked in Java, however carefully the page checks it too.

One difference from Java decides how you work: there is no compiler in front of you. A misspelt name in `app.js` is found when the line runs, in the browser, and is reported in a panel that is closed until you open it. Working on a web page with the developer tools closed is like writing Java without ever reading the compiler's messages.

## Vocabulary

| Term | Meaning |
| --- | --- |
| element | One part of a page, written as a start tag, content and an end tag: `<h1>New sale</h1>`. |
| tag | The name in angle brackets that starts or ends an element: `<h1>`, `</h1>`. |
| attribute | A name with a value inside a start tag: `href="orders.html"`, `name="quantity"`. |
| DOM | Document Object Model: the tree of objects that the browser builds from the HTML, and the API with which JavaScript reads and changes it. |
| selector | A pattern that names elements of the tree: `button`, `.notice`, `#sale-quantity`. CSS rules and `querySelector` both use it. |
| class | A label on elements, `class="badge"`, that many elements may share; selected with a dot: `.badge`. Nothing to do with a Java class. |
| id | A name that one element of a page has alone, `id="sale-quantity"`; selected with `#`. |
| control | An element of a form in which the user enters or chooses something: `input`, `select`, `textarea`. |
| event | Something that happened on the page, such as a click, a typed character or the sending of a form. The browser calls the function that the script registered for it. |
| promise | An object that stands for a result that is not there yet. `CompletableFuture` in Java is the same idea. |
| `fetch` | The browser's function for sending an HTTP request from a script. It returns a promise. |
| JSON | Text in the form of JavaScript object literals, `{"id":1,"total":89.80}`. The Java API answers with it. |
| developer tools | Panels built into every browser that show the tree, the console of the script and the network traffic of the page. Opened with F12. |
| console | The panel where errors of the script are reported and where you can type JavaScript that runs in the page. |

## Run This Page

Build and start the application as in [Unit 43](unit-43.md), in the folder `43-ecommerce`:

```sh
java Build.java build
java -jar build/libs/ecommerce.jar
```

Open `http://localhost:8080/sales.html` and press F12. (On a Mac: Option+Command+I.) The steps below say what must be seen. They are written for a database as the first start fills it; to get that state back, stop the server and delete `ecommerce.mv.db`.

**The tree.** Open the panel Elements (Firefox calls it Inspector). It shows the tree, not the file: open `<form id="checkout-form">` and then the `<select id="sale-product">`. It has three `<option>` elements. The file `sales.html` has none in that place; the script put them there.

**The console.** Open the panel Console and type each line, followed by Enter:

```javascript
document.body.dataset.page
document.querySelectorAll("#sale-product option").length
document.querySelector("#sale-quantity").value
show("Hello from the console", true)
```

You must see the text `sales`, the number `3`, the text `1` in quotes, and then a red line "Hello from the console" at the bottom of the page. The last line called a function of `app.js`: whatever a script declares at its top level can be called from the console. That is the fastest way to try one function alone.

**The network.** Open the panel Network and reload the page. The list fills with requests: `sales.html`, `styles.css`, `app.js`, and then `customers` and `products`, which the script sent. (Some browsers also ask for `favicon.ico`, the small picture on the tab, which this application does not have.) Click `products` and look at its answer: the JSON that `CatalogController` wrote. Now set the quantity to 12 and click "Complete sale". A request `orders` appears with the status 402, usually in red. Its tab Payload (Firefox: Request) shows what the form sent, and its answer is:

```text
{"error":"Payment declined: 538.80 is above the card limit of 500.00"}
```

The same text stands in red on the page. The section [Worked Trace](#worked-trace) follows it there step by step.

**A change.** Edit a file in `web/` and reload the page: the server reads the file from the folder on every request, so there is nothing to build and nothing to restart. If the browser seems to show the old version, reload with Ctrl+Shift+R.

Next to the application there is a folder of small pages for this primer, one for each trap and each question. Open `http://localhost:8080/primer/` for the list.

## A Page Is a Tree of Elements

**Rule: HTML is a tree written as text. An element starts with a tag, may carry attributes, and contains text and other elements.**

The first lines of every page of the application. From [`web/sales.html`](web/sales.html):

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
```

| Line | What it says |
| --- | --- |
| `<!doctype html>` | This is HTML as it is written today. Without it browsers imitate the bugs of the 1990s. |
| `<html lang="en">` | The root of the tree, and the language of the text, which screen readers and translators use. |
| `<head>` | What the page needs but does not show. |
| `<meta charset="utf-8">` | The encoding of the file. |
| `<meta name="viewport" ...>` | On a phone, the page is as wide as the screen and not a shrunken desktop page. |
| `<title>` | The text on the browser tab. |
| `<link rel="stylesheet" href="styles.css">` | Fetch this stylesheet and apply it. |
| `<script src="app.js" defer>` | Fetch this script; `defer` runs it after the whole tree has been built, so that it finds the elements it looks for. |
| `<body data-page="sales">` | What the page shows. An attribute that starts with `data-` is one the application invented; the script reads it as `document.body.dataset.page`. |

Most elements have an end tag, and what stands between the two tags is their content: `<h1>New sale</h1>`. A few cannot have content and have no end tag: `meta`, `link`, `input`. Indentation and line breaks between elements are for the reader; the browser does not need them.

**Rule: choose an element for what the thing is, not for how it looks. Looks are the stylesheet's business.**

| Element | What it is, in the application |
| --- | --- |
| `header`, `nav`, `main` | The bar at the top, the links to the five pages, the content of this page. |
| `section`, `article`, `aside` | A part with a heading of its own, a thing that stands for itself, something beside the main content such as the receipt. |
| `h1`, `h2` | The heading of the page and the headings of its parts. One `h1` for each page. |
| `p` | A paragraph. |
| `a` | A link: it goes to another address. |
| `button` | A button: it does something here. |
| `table`, `thead`, `tbody`, `tr`, `th`, `td` | A table, its heading and body, a row, a heading cell, a data cell. |
| `form`, `label`, `input`, `select`, `option`, `textarea` | A form, the caption of a control, and the controls. |
| `div`, `span` | No meaning at all: a box and a piece of text, there only so that CSS or the script can reach them. |

A page built from `div` alone can be made to look the same. It cannot be used with the keyboard, a screen reader cannot find its navigation, and the next developer cannot see what is what. A real `button` can be reached with Tab and pressed with Enter or Space without a line of script.

**Try it.** In the Elements panel, click the arrow symbol at its top left and then click anything on the page: the panel jumps to the element. Double-click the text of the `<h1>` in the panel and change it. The page changes at once, and the file does not: reload, and your change is gone.

## A Form Sends Names and Values

**Rule: a form sends one pair of name and value for each control that has a `name`. The name is the contract with the server.**

From [`web/sales.html`](web/sales.html):

```html
<form id="checkout-form">
    <label>
        Customer
        <select name="customerId" id="sale-customer"></select>
    </label>
    <label>
        Product
        <select name="productId" id="sale-product"></select>
    </label>
    <div class="field-pair">
        <label>
            Quantity
            <input name="quantity" id="sale-quantity" type="number" min="1" value="1" required>
        </label>
        <label>
            Shipping
            <select name="shippingMethod" id="sale-shipping">
                <option value="STANDARD">Standard</option>
                <option value="EXPRESS">Express</option>
            </select>
        </label>
    </div>
    <button>Complete sale</button>
</form>
```

Three attributes that look alike and do different things:

| Attribute | Who reads it | Here |
| --- | --- | --- |
| `name` | The server. It is the name of the value in the request. | `name="quantity"` is `@RequestParam("quantity")` in `OrderController`. |
| `id` | The script and the stylesheet, to find this one element. | `document.querySelector("#sale-quantity")` |
| `class` | The stylesheet, mostly, to give many elements the same look. | `class="field-pair"` puts two controls next to each other. |

The body of the request that this form sends is one line of text:

```text
customerId=1&productId=1&quantity=12&shippingMethod=STANDARD
```

For a `select`, the value sent is the `value` of the chosen `option`, not the text the user sees. A `label` around a control makes its text clickable and tells a screen reader what the control is for.

**Rule: a `button` inside a form sends the form, unless it says `type="button"`.**

"Complete sale" has no `type`, so it is a submit button, which is what it should be. The "Deactivate" buttons of the catalog do something else than sending a form, and say so. From [`web/app.js`](web/app.js):

```javascript
+ '<td><button class="danger" type="button">Deactivate</button></td>');
```

**Rule: what the browser checks is a help for the user and not a protection.**

`type="number"`, `min="1"` and `required` make the browser refuse to send an empty or negative quantity, and show its own message next to the control. Anybody can take these attributes away in the Elements panel, or send the request without a browser. The rule itself is in `CheckoutService`.

**Try it.** In the Elements panel, select the quantity `input`, double-click `min="1"` and delete the attribute. Enter the quantity 0 and click "Complete sale". The browser sends the form now, and the page shows "Quantity must be between 1 and 25": the answer of the server, with status 400 in the Network panel.

## A CSS Rule Selects Elements and Gives Them Properties

**Rule: a rule is a selector and, in braces, properties with values. Every element that the selector matches gets them.**

From [`web/styles.css`](web/styles.css):

```css
.notice {
    min-height: 22px;
    margin: 18px 0 0;
    color: var(--green);
    font-size: 13px
}

.notice.error {
    color: var(--red)
}
```

The selectors this stylesheet uses:

| Selector | Matches |
| --- | --- |
| `button` | every `button` element |
| `.notice` | every element with the class `notice` |
| `.notice.error` | every element that has both classes |
| `#sale-quantity` | the element with that id |
| `nav a` | every `a` somewhere inside a `nav` |
| `.order-record div>span:first-child` | a `span` that is the first child of a `div` directly inside... and so on: selectors are read from right to left |
| `button:hover`, `button:disabled` | a button while the mouse is over it, a button that is disabled |
| `*` | every element |

**Rule: when two rules set the same property of one element, the more specific selector wins; between equally specific ones, the later rule wins.**

Specificity is counted, not felt: ids count more than classes, classes more than element names. `.notice.error` has two classes and beats `.notice` with one, wherever the two rules stand in the file. That is why the notice turns red when the script adds the class `error`, and green again when it takes the class away.

Some properties are inherited by the elements inside, mainly those about text: `color`, `font-family`, `font-size`. Those about the box are not: `margin`, `padding`, `border`, `width`.

**Rule: a value that is used in many rules gets a name.**

From [`web/styles.css`](web/styles.css):

```css
:root {
    --ink: #17201c;
    --paper: #f3f1ea;
    --surface: #fffefa;
    --line: #ccd0c8;
    --green: #176b58;
    --green-dark: #0c4d3e;
    --yellow: #e9b93f;
    --red: #ba4337;
    --blue: #315d87;
    --muted: #66706a
}
```

`:root` is the `html` element. A name that starts with two hyphens is a custom property, the constant of CSS, and `var(--green)` reads it. A colour such as `#176b58` is three numbers in hexadecimal: red 17, green 6b, blue 58.

**Try it.** In the Elements panel, select the "Complete sale" button. The pane Styles (Firefox: Rules) lists every rule that matches it, the winning ones on top and the properties that lost crossed out. Find `--green` under `:root`, click its value and type `crimson`. Every green thing on the page turns red at once: the button, the small headings, the border of a control that has the focus. Reload to get the file's values back.

## Boxes, Flex and Grid

**Rule: every element is a box: content, then padding, then border, then margin.**

`padding` is space inside the border, `margin` is space outside it. The Elements panel draws the four layers of the selected element in colour, with their sizes in pixels; look there before you guess.

From [`web/styles.css`](web/styles.css):

```css
* {
    box-sizing: border-box
}
```

Without this rule, `width` means the content alone, and a control of `width: 100%` with padding is wider than what contains it. With it, `width` includes padding and border. Nearly every stylesheet starts so.

**Rule: boxes stand under each other, unless their parent says `display: flex` or `display: grid`.**

Flex puts the children of an element in one row, or one column, and shares the space among them. From [`web/styles.css`](web/styles.css):

```css
nav {
    min-width: 0;
    display: flex;
    align-items: stretch;
    overflow-x: auto
}
```

Grid makes rows and columns. The sales page has the form in a column that takes what is left, and the receipt in one of 410 pixels. From [`web/styles.css`](web/styles.css):

```css
.checkout {
    display: grid;
    grid-template-columns: minmax(0, 1fr) 410px;
    gap: 28px
}
```

`1fr` is one share of the free space. `gap` is the distance between the children, in flex and in grid.

**Rule: a media query holds rules that count only while the window has a certain size.**

Inside `@media(max-width:980px)`, which means "while the window is at most 980 pixels wide", the two columns become one. From [`web/styles.css`](web/styles.css):

```css
.dashboard-grid,
.split-layout,
.checkout {
    grid-template-columns: 1fr
}
```

**Try it.** With the sales page open, make the browser window narrow. Below 980 pixels the receipt moves under the form; below 700 the navigation gets a row of its own. The developer tools have a button with a phone symbol that shows the page at the size of a given device.

## JavaScript for a Java Developer

The syntax looks familiar on purpose: braces, semicolons, `if`, `for`, `return`, `try` and `catch`, `new`, and `=>` where Java writes `->`. The differences are the lesson.

| | Java | JavaScript |
| --- | --- | --- |
| Types | Declared and checked by the compiler. | Values have types, variables do not. Nothing is checked before the line runs. |
| Variable | `final var total = 0;` and `var count = 0;` | `const total = 0;` and `let count = 0;` |
| Numbers | `int`, `long`, `double`, `BigDecimal` | One type `number`, which is a `double`. `0.1 + 0.2` is `0.30000000000000004`: money is computed on the server. |
| Text | `"text"`, text blocks | `"text"`, `'text'`, and with backticks a template that fills in values: `` `Order #${order.id}` `` |
| Nothing | `null` | `null`, and `undefined` for what was never set: a missing property, a missing argument, a function without `return`. |
| Equal | `equals`, and `==` for primitives | `===`. The older `==` converts before it compares, so `1 == "1"` is true; do not use it. |
| Object | An instance of a class | Usually written down directly: `{ id: 1, name: "Ada" }`. Properties are read with a dot and can be added at any time. |
| List | `List.of(1, 2, 3)` | An array `[1, 2, 3]`, which grows. `length`, `map`, `filter`, `find` and `reduce` work on it directly, without `stream()`. |
| Lambda | `customer -> customer.id()` | `customer => customer.id` |
| Method | Belongs to a class. | A function stands for itself, is a value, and can be declared inside another function. |
| A missing member | Does not compile. | Reading it gives `undefined`. Calling it, or reading a property of `undefined`, throws a `TypeError` when that line runs. |
| Null-safe call | `Optional`, or `if` | `customer?.name` gives `undefined` instead of throwing; `value ?? fallback` gives the fallback for `null` and `undefined`. |

Everything in the table is used in six lines. From [`web/app.js`](web/app.js):

```javascript
function customerName(customers, id) {
    return customers.find(customer => customer.id === id)?.name ?? `Customer ${id}`;
}
```

`find` returns the first customer for which the arrow function gives true, or `undefined`. `?.name` reads the name if there is a customer. `??` supplies the text `Customer 7` if there was none.

**Rule: `const` protects the variable, not the object.**

As with `final` in Java, a `const` cannot be assigned again, and the object it refers to can still be changed. The difference is when you learn of a mistake: Java at compile time, JavaScript with a `TypeError` when the assignment runs.

**Rule: an object from the server is whatever the JSON contained.**

`request("/api/products")` returns an array of objects with the properties that `Json.product` wrote in Java: `id`, `sku`, `name`, `price`, `stock`, `active`. There is no class for them on this side. If the Java side renames `stock`, no compiler complains; `product.stock` is `undefined` from then on and the page shows an empty cell. The test of that contract is `ApplicationTest`.

**Try it.** In the console, type `const products = await request("/api/products")` and then `products`. The console shows the array, and each object can be opened. Then `products.filter(product => product.stock < 10).map(product => product.name)` gives the names of two products, and `products[0].colour` gives `undefined`, without any error.

## The Script Finds Elements and Changes Them

**Rule: `document.querySelector` takes a CSS selector and returns the first matching element of the tree, or `null`.**

The three lines at the top of the script. From [`web/app.js`](web/app.js):

```javascript
const money = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });
const date = new Intl.DateTimeFormat("en-US", { dateStyle: "medium" });
const notice = document.querySelector(".notice");
```

An element object has properties for what the HTML wrote as attributes and content: `value` of a control, `hidden`, `disabled`, `className`, and `textContent` for its text.

**Rule: new elements are created as objects and then put into the tree.**

From [`web/app.js`](web/app.js):

```javascript
function option(value, text) {
    const element = document.createElement("option");
    element.value = value;
    element.textContent = text;
    return element;
}
```

and its use on the sales page. From [`web/app.js`](web/app.js):

```javascript
customerSelect.replaceChildren(...customers.map(customer =>
    option(customer.id, `${customer.name} - ${customer.tier}`)));
```

`map` makes an array of `option` elements, one for each customer. `replaceChildren` takes its new children as separate arguments, and the three dots spread the array into them, as an array passed to a varargs parameter in Java.

**Rule: text from outside is assigned with `textContent`. It is never made part of HTML.**

Whatever is assigned to `innerHTML` is parsed as HTML, with everything HTML can do. Text that a user typed, or that comes out of the database, is assigned to `textContent`, which creates text and nothing else. The script uses `innerHTML` in one helper, for markup that is written in the script itself. From [`web/app.js`](web/app.js):

```javascript
// Builds a table row or an order record from fixed markup. Text that comes from the
// server is always assigned with textContent afterwards, never placed into the markup.
function fromMarkup(tag, markup) {
    const element = document.createElement(tag);
    element.innerHTML = markup;
    return element;
}
```

and a row of the catalog is filled like this. From [`web/app.js`](web/app.js):

```javascript
row.querySelector("strong").textContent = product.name;
row.querySelector(".primary span").textContent = product.sku;
row.children[1].textContent = categoryNames.get(product.categoryId);
row.children[2].textContent = money.format(product.price);
```

This is the same rule as "values are bound, never glued" for SQL in Unit 43, and it has the same reason. [Trap 1](#traps) shows what happens otherwise.

**Rule: the script changes classes, and the stylesheet decides what a class looks like.**

From [`web/app.js`](web/app.js):

```javascript
// Shows a message below the page, in red when it reports an error.
function show(message = "", error = false) {
    if (notice) {
        notice.textContent = message;
        notice.classList.toggle("error", error);
    }
}
```

`message = ""` is a default value for an argument that is left out. `classList.toggle("error", error)` adds the class when `error` is true and removes it otherwise. No colour is named in the script.

**Try it.** On the catalog page, type in the console: `document.querySelector("#catalog-products").children.length`, then `document.querySelector("#catalog-products strong").textContent = "Changed by hand"`. The first product has a new name on the screen. Reload: the server never heard of it.

## Events Call Your Functions

**Rule: the script gives the browser a function for an event, and the browser calls it when the event happens.**

It is a listener, as in any Java user interface. All handlers of the application run on one thread, one after the other, so there is nothing to synchronize, and a handler that takes long freezes the page.

The search field of the catalog. From [`web/app.js`](web/app.js):

```javascript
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
```

`search.oninput = render` assigns the function itself, without parentheses; `render()` in the next line calls it once for the first display. `render` is declared inside the function `catalog` and uses its variables `products`, `table` and `search`, as a lambda in Java uses the effectively final variables around it. Each typed character filters the array that is already in memory; no request is sent.

**Rule: a form reports `submit`. The handler calls `preventDefault()`, or the browser sends the form itself and loads a new page.**

From [`web/app.js`](web/app.js):

```javascript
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
```

The handler is on the form and not on the button: `submit` also happens when the user presses Enter in a control, and it happens only after the browser's own checks of `required` and `min` have passed.

## Requests Finish Later

**Rule: `fetch` returns at once, with a promise. `await` waits for the result without holding the thread.**

A request takes time, and the page has one thread, which must not stand still. `fetch` therefore returns a promise immediately. `await` in front of a promise ends the running of the function for now, lets the browser go on with other events, and continues in the next line when the result is there. A function that contains `await` is declared `async`, and every `async` function returns a promise itself. In Java terms: `fetch` is `HttpClient.sendAsync`, a promise is a `CompletableFuture`, and `await` is `thenApply` written as if it were a blocking call.

**Rule: an answer with an error status is an answer. `fetch` fails only when no answer arrives.**

The helper through which every request of the application goes. From [`web/app.js`](web/app.js):

```javascript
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
```

Line by line: wait for the answer. Read its body as JSON, which is a second wait, unless the status is 204, "no content". `response.ok` is true for the statuses 200 to 299; for any other the helper throws, with the text that `ApiExceptionAdvice` put into the JSON as `error`. The callers therefore handle a refused sale with `catch`, as they would in Java.

**Rule: requests that do not depend on each other are sent together.**

From [`web/app.js`](web/app.js):

```javascript
const [customers, products] = await Promise.all([
    request("/api/customers"),
    request("/api/products")
]);
```

Both requests are on their way before either is answered. `Promise.all` makes one promise of the two, and the left side takes the array of results apart into two variables. With two `await` lines one after the other, the second request would start only when the first had been answered.

**Rule: the body of a form is built from the form.**

From [`web/app.js`](web/app.js):

```javascript
function formOptions(form, method = "POST") {
    return {
        method,
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams(new FormData(form))
    };
}
```

`new FormData(form)` collects the pairs of name and value of the form's controls. `URLSearchParams` writes them as `customerId=1&productId=1`, and escapes what must be escaped. `method,` alone is short for `method: method`.

**Rule: one function for each page, started by the page's name.**

The last lines of the script. From [`web/app.js`](web/app.js):

```javascript
const pages = { dashboard, catalog, customers, sales, orders };
pages[document.body.dataset.page]?.().catch(error => show(error.message, true));
```

`pages` is an object whose properties are the five functions. `pages["sales"]` is the function `sales`; `?.()` calls it if it exists. The call returns a promise, because the function is `async`, and `.catch` registers what to do if it fails: show the message. Without that `.catch`, an error while the page loads would be reported in the console only, and the user would look at an empty page.

**Try it.** Stop the server with Ctrl+C and reload the catalog page. The browser cannot load it at all. Start the server, load the page, stop the server, and now click "Deactivate": the red line reads "Failed to fetch" (Firefox: "NetworkError when attempting to fetch resource"). That is the one case in which `fetch` itself fails.

## The Browser Is Not Trusted

**Rule: every rule that matters is checked on the server. The page repeats some of them so that the user learns early.**

The sales page shows a total before the sale is sent. A comment in the script says what that number is worth. From [`web/app.js`](web/app.js):

```javascript
// A preview for the person at the screen. The server works the amounts out again
// in CheckoutService and never takes them from the browser.
```

The request carries a customer, a product, a quantity and a shipping method, and no price. If it carried one, anybody could open the console and buy the field guide for a cent:

```javascript
await request("/api/orders", { method: "POST", body: new URLSearchParams({ customerId: 1, productId: 1, quantity: 1, shippingMethod: "STANDARD" }) })
```

Type that line on any page of the application. It is a real sale, made without the form, its `min`, or its button, and it shows what the server must be ready for. Everything in the browser, the HTML, the script and the checks of the form, is in the hands of the person in front of it.

## Traps

Each trap is a small page in [`web/primer/`](web/primer), with the corrected page next to it. With the application running, open `http://localhost:8080/primer/` and choose from the list; look at each page with the developer tools open.

**Trap 1: a name put in with `innerHTML`.**

From [`web/primer/trap01.html`](web/primer/trap01.html):

```javascript
const product = {
    name: `Notebook<img src="missing.png" onerror="document.body.append('The product name ran this code.')">`
};

const row = document.createElement("tr");
row.innerHTML = `<td>${product.name}</td>`;
```

The page shows the product "Notebook", and under the table the line "The product name ran this code." The name was parsed as HTML. It contained an image that cannot be loaded, and an image may say what to run when loading fails. On a real page that code runs with the rights of whoever looks at the product list, which may be an administrator. The attack is called cross-site scripting. Fix: the name is text. From [`web/primer/trap01-fixed.html`](web/primer/trap01-fixed.html):

```javascript
const cell = document.createElement("td");
cell.textContent = product.name;
row.append(cell);
```

The corrected page shows the name as it was typed, angle brackets and all.

**Trap 2: an error status taken for success.**

From [`web/primer/trap02.html`](web/primer/trap02.html):

```javascript
const order = await response.json();
document.querySelector("#result").textContent = `Order #${order.id} is confirmed`;
```

The page asks for a sale of 0 items and shows "Order #undefined is confirmed". The server answered 400 with `{"error":"Quantity must be between 1 and 25"}`. `fetch` did not throw, the body was valid JSON, and an object without `id` gives `undefined`. The Network panel shows the 400 in red; the page tells the user the opposite. Fix: ask `response.ok` before you believe the body. From [`web/primer/trap02-fixed.html`](web/primer/trap02-fixed.html):

```javascript
if (!response.ok) {
    document.querySelector("#result").textContent = `Refused with ${response.status}: ${order.error}`;
    return;
}
```

**Trap 3: a button that sends the form.**

From [`web/primer/trap03.html`](web/primer/trap03.html):

```html
<button id="clear">Clear</button>
<button>Send</button>
```

Click "Clear". The field is emptied, and the page reports: The form was sent with quantity "". Every `button` inside a form is a submit button until it says otherwise, so the click did two things. In an application this is the form that saves when the user wanted to cancel. Fix. From [`web/primer/trap03-fixed.html`](web/primer/trap03-fixed.html):

```html
<button id="clear" type="button">Clear</button>
```

**Trap 4: a control without a name.**

From [`web/primer/trap04.html`](web/primer/trap04.html):

```html
<input id="quantity" type="number" value="3">
```

The page shows the body that the browser would send: `customerId=2`. The quantity is on the screen and not in the request, because a control without `name` is not sent. An `id` does not help; it is for the script. The Java side answers such a request with 400 and "Missing form field: quantity", and the developer looks for the error in Java. Fix. From [`web/primer/trap04-fixed.html`](web/primer/trap04-fixed.html):

```html
<input name="quantity" id="quantity" type="number" value="3">
```

The body is now `customerId=2&quantity=3`.

**Trap 5: the value of a control is text.**

From [`web/primer/trap05.html`](web/primer/trap05.html):

```javascript
const next = input.value + 1;
```

The page shows "One more than 2 is 21." The `value` of a control is a string, also when the control has `type="number"`, and `+` with a string on one side joins text, as in Java. Java would have refused to assign the result to an `int`; here nothing objects. Fix. From [`web/primer/trap05-fixed.html`](web/primer/trap05-fixed.html):

```javascript
const next = Number(input.value) + 1;
```

`app.js` does the same wherever it reads a number from a control: `Number(customerSelect.value)`.

**Trap 6: a forgotten `await`.**

From [`web/primer/trap06.html`](web/primer/trap06.html):

```javascript
const list = products();
document.querySelector("#result").textContent = `The catalog has ${list.length} products.`;
```

The page shows "The catalog has undefined products." `products` is an `async` function, so it returns a promise, and a promise has no `length`. No error is reported anywhere. In Java, the compiler would have said that a `CompletableFuture<List<Product>>` is not a `List<Product>`. Fix. From [`web/primer/trap06-fixed.html`](web/primer/trap06-fixed.html):

```javascript
const list = await products();
```

## Worked Trace

The declined sale of "Run This Page", from the click to the red line. Customer Ada Lovelace, twelve of the Java 21 Field Guide, standard shipping.

| Step | Where | What happens |
| --- | --- | --- |
| 1 | browser | The click on "Complete sale" is a click on a submit button. The browser checks the controls: 12 is a number, at least 1, and present. It reports `submit` on the form. |
| 2 | `app.js`, `form.onsubmit` | `event.preventDefault()` keeps the browser from sending the form itself. |
| 3 | `formOptions` | `FormData` reads the four named controls; the body is `customerId=1&productId=1&quantity=12&shippingMethod=STANDARD`. |
| 4 | `request` | `fetch` sends `POST /api/orders`. `await` gives the thread back; the page stays usable. |
| 5 | Java | `Router` finds the route, `OrderController.checkout` gets four converted parameters, and `CheckoutService.checkout` writes the order, the line and the stock in a transaction. `CardSimulator` refuses 538.80, the transaction is rolled back, and `ApiExceptionAdvice.declined` answers 402 with the message as JSON. Unit 43 traces this part. |
| 6 | `request` | The answer arrives and the function continues after its first `await`. The status is not 204, so the body is read: an object with the one property `error`. |
| 7 | `request` | `response.ok` is false for 402. The function throws an `Error` with the server's text. |
| 8 | `form.onsubmit` | The `await` there throws that error. The four lines for a confirmed sale are skipped, and `catch` calls `show(error.message, true)`. |
| 9 | `show` | The text goes into `<p class="notice">` as `textContent`, and the class `error` is added. |
| 10 | `styles.css` | The element now matches `.notice.error`, which is more specific than `.notice`: the text is red. |

For a sale of one guide, steps 1 to 4 are the same. The server commits and answers 201 with the order. `response.ok` is true, `request` returns the object, and the handler writes `#1` into the page, takes the attribute `hidden` from the section "Order #1 is confirmed", and disables the button, so that a second click cannot sell the same thing again.

## Quiz

Ten questions. Questions 1 to 9 each have a page in [`web/primer/`](web/primer) that shows the result: `http://localhost:8080/primer/q01.html` and so on. Decide on your answer first.

1. A `select` holds the customer id, and the script looks the customer up. What does the page show?

```javascript
const customers = [{ id: 1, name: "Ada" }, { id: 2, name: "Grace" }];
const selected = "2";

print(customers.find(customer => customer.id === selected)?.name);
print(customers.find(customer => customer.id == selected)?.name);
print(customers.find(customer => customer.id === Number(selected))?.name);
```

- [ ] A. `Grace`, `Grace`, `Grace`
- [ ] B. `undefined`, `Grace`, `Grace`
- [ ] C. `undefined`, `undefined`, `Grace`
- [ ] D. `null`, `Grace`, `Grace`
- [ ] E. The first line throws a `TypeError`, because no customer was found.

<details><summary>Show answer</summary>

**B.**<br>
A. `===` compares without converting: the number 2 is not the text `"2"`.<br>
B. The first search finds nobody, and `?.name` of `undefined` is `undefined`. `==` converts the text to a number first. The third line converts on purpose.<br>
C. `==` does convert, which is exactly why it is avoided: it hides which type a value has.<br>
D. `find` gives `undefined`, not `null`, when nothing matches.<br>
E. `?.` is there so that nothing is thrown. Without it, `undefined.name` would throw.

[Read more](#javascript-for-a-java-developer)
</details>

2. The server has no route `/api/nothing` and answers such a request with status 404 and the body `{"error":"Route not found"}`. What does the page show?

```javascript
async function ask() {
    try {
        const response = await fetch("/api/nothing");
        print(`${response.status} ${response.ok}`);
        const body = await response.json();
        print(body.error);
    } catch (error) {
        print(`caught ${error.name}`);
    }
}

ask();
```

- [ ] A. `caught TypeError`
- [ ] B. `404 true` and `Route not found`
- [ ] C. `404 false` and `Route not found`
- [ ] D. `404 false` and `caught SyntaxError`
- [ ] E. `404 false` and `undefined`

<details><summary>Show answer</summary>

**C.**<br>
A. `fetch` throws a `TypeError` when no answer arrives at all, for example when the server is not running. A 404 is an answer.<br>
B. `ok` is true for 200 to 299 only.<br>
C. The answer has a status, a flag and a body like any other. Whether it counts as a failure is for the script to decide, and `request` in `app.js` decides it in one place.<br>
D. That would be the result if the body were not JSON, such as an HTML error page of another server.<br>
E. The body is an object with the property `error`.

[Read more](#requests-finish-later)
</details>

3. What does the page show?

```javascript
async function load() {
    print("load starts");
    await fetch("/api/products");
    print("answer is here");
}

print("before");
load();
print("after");
```

- [ ] A. `before`, `load starts`, `answer is here`, `after`
- [ ] B. `before`, `after`, `load starts`, `answer is here`
- [ ] C. `before`, `load starts`, `after`, `answer is here`
- [ ] D. `before`, `load starts`, `after`; the last line never appears, because nobody awaited `load`.
- [ ] E. The order differs from run to run, as with two threads.

<details><summary>Show answer</summary>

**C.**<br>
A. That would be a blocking call. `await` gives control back to the caller of `load`.<br>
B. An `async` function starts at once and runs like any function up to its first `await`.<br>
C. `load` runs up to the `await` and returns a promise. The caller goes on and prints `after`. When the answer has arrived and the script has nothing else running, `load` continues.<br>
D. The function finishes whether or not somebody waits for it. What gets lost without `await` is its result, and its error.<br>
E. There is one thread. The rest of `load` cannot run before the current code has ended.

[Read more](#requests-finish-later)
</details>

4. What does the page show?

```javascript
const first = document.createElement("p");
first.textContent = "<b>Sale</b>";

const second = document.createElement("p");
second.innerHTML = "<b>Sale</b>";

print(`${first.children.length} ${first.textContent}`);
print(`${second.children.length} ${second.textContent}`);
```

- [ ] A. `0 <b>Sale</b>` and `1 Sale`
- [ ] B. `1 Sale` and `1 Sale`
- [ ] C. `0 <b>Sale</b>` and `0 <b>Sale</b>`
- [ ] D. `0 Sale` and `1 Sale`
- [ ] E. `1 <b>Sale</b>` and `1 Sale`

<details><summary>Show answer</summary>

**A.**<br>
A. `textContent` makes text: the paragraph has no child element, and its text contains the angle brackets. `innerHTML` parses: the paragraph has a child `b`, and the text is what is left without the tags.<br>
B. Text assigned with `textContent` is never parsed.<br>
C. `innerHTML` always parses.<br>
D. `textContent` removes nothing. On the screen the first paragraph would read `<b>Sale</b>`, letter for letter.<br>
E. No element is created from text content.

[Read more](#the-script-finds-elements-and-changes-them)
</details>

5. Which body does this form send?

```html
<form id="form">
    <input name="sku" value="A-1">
    <input id="name" value="Pen">
    <input name="price" value="2.50" disabled>
    <input name="gift" type="checkbox">
    <input name="stock" value="">
</form>
```

- [ ] A. `sku=A-1&name=Pen&price=2.50&gift=off&stock=`
- [ ] B. `sku=A-1&price=2.50&stock=`
- [ ] C. `sku=A-1&stock=`
- [ ] D. `sku=A-1`
- [ ] E. `sku=A-1&gift=false&stock=`

<details><summary>Show answer</summary>

**C.**<br>
A. Four mistakes at once; see the others.<br>
B. A disabled control is not sent. A server that needs the value gets "Missing form field".<br>
C. A control is sent if it has a name, is not disabled and, for a checkbox, is ticked. An empty text field is sent, with an empty value.<br>
D. Empty is a value. The server gets `stock` as an empty text and must say what it thinks of that.<br>
E. A checkbox that is not ticked sends nothing at all, not `false`. One that is ticked sends `gift=on`.

[Read more](#a-form-sends-names-and-values)
</details>

6. Which colour does the paragraph have?

```html
<style>
    .notice.error { color: red; }
    p { color: blue; }
    .notice { color: green; }
</style>
<p class="notice error" id="message">Payment declined</p>
```

- [ ] A. Green, because the last rule wins.
- [ ] B. Blue, because the element name is the most exact description.
- [ ] C. Red, because two classes are more specific than one class or one element name.
- [ ] D. Black: rules that contradict each other are all dropped.
- [ ] E. Red, because the first rule wins.

<details><summary>Show answer</summary>

**C.** The page prints `rgb(255, 0, 0)`.<br>
A. The order decides only between rules of the same specificity.<br>
B. An element name is the weakest of the three kinds of selector.<br>
C. Specificity is compared first: two classes beat one class, and any class beats an element name.<br>
D. All three rules match and stay valid; for each property the strongest one is used.<br>
E. Right colour, wrong reason. Move the first rule to the end, or the last to the start, and the paragraph stays red.

[Read more](#a-css-rule-selects-elements-and-gives-them-properties)
</details>

7. The script clicks each of the four buttons once. What does the page show?

```html
<form id="form">
    <button id="add">Add</button>
    <button id="preview" type="button">Preview</button>
    <button id="save" type="submit">Save</button>
</form>
<button id="help">Help</button>
```

```javascript
document.querySelector("#form").onsubmit = event => {
    event.preventDefault();
    print(`sent by ${event.submitter.id}`);
};

for (const id of ["add", "preview", "save", "help"]) {
    document.querySelector(`#${id}`).click();
}
```

- [ ] A. `sent by save`
- [ ] B. `sent by add` and `sent by save`
- [ ] C. `sent by add`, `sent by preview` and `sent by save`
- [ ] D. `sent by add`, `sent by save` and `sent by help`
- [ ] E. Nothing, because `preventDefault()` cancels the event.

<details><summary>Show answer</summary>

**B.**<br>
A. A button in a form is a submit button by default. `type="submit"` only says what is true anyway.<br>
B. "Add" has no type and is inside the form; "Save" says `submit`.<br>
C. `type="button"` is the way to have a button in a form that does not send it.<br>
D. "Help" is outside the form and has nothing to send.<br>
E. `preventDefault()` stops what the browser would do after the handler, loading a new page. The handler itself runs.

[Read more](#a-form-sends-names-and-values)
</details>

8. What does the page show?

```javascript
const product = { name: "Notebook", stock: 9 };

product.stock = 7;
print(product.stock);

try {
    product = { name: "Pen", stock: 1 };
} catch (error) {
    print(error.name);
}
print(product.name);
```

- [ ] A. `9`, `TypeError`, `Notebook`
- [ ] B. `7`, `TypeError`, `Notebook`
- [ ] C. `7`, `Pen`
- [ ] D. `TypeError`, `Notebook`
- [ ] E. Nothing: a script that assigns to a `const` is not run at all.

<details><summary>Show answer</summary>

**B.**<br>
A. `const` does not freeze the object. The stock is changed.<br>
B. The property changes; the assignment to the variable throws when it runs; the variable still refers to the first object.<br>
C. That is `let`.<br>
D. The first assignment is to a property, not to the variable.<br>
E. That is Java, where `final` is checked by the compiler. Here the script runs up to the line and throws there. Only a syntax error keeps a script from starting.

[Read more](#javascript-for-a-java-developer)
</details>

9. A page says `<body data-page="reports">`, and the script has no function of that name. This is what the last line of `app.js` does, in small. What does the page show?

```javascript
const pages = { sales: () => "sales started" };

print(pages["sales"]?.());
print(pages["reports"]?.());
try {
    print(pages["reports"]());
} catch (error) {
    print(error.name);
}
```

- [ ] A. `sales started`, `undefined`, `TypeError`
- [ ] B. `sales started`, `null`, `TypeError`
- [ ] C. `sales started`, `undefined`, `undefined`
- [ ] D. `sales started`, `TypeError`, `TypeError`
- [ ] E. `sales started`, `undefined`, `ReferenceError`

<details><summary>Show answer</summary>

**A.**<br>
A. A property that does not exist is `undefined`. `?.()` calls only what exists and gives `undefined` otherwise. A plain call of `undefined` throws a `TypeError`: "pages.reports is not a function".<br>
B. Missing things are `undefined`. `null` appears only where somebody assigned it.<br>
C. Reading a missing property is allowed; calling it is not.<br>
D. `?.()` exists to prevent exactly that.<br>
E. A `ReferenceError` is for a variable that does not exist, such as a misspelt `pagez`. A missing property of an existing object is no error.

[Read more](#requests-finish-later)
</details>

10. On the sales page, somebody removes `min="1"` from the quantity control in the Elements panel, enters 0 and clicks "Complete sale". What happens?

- [ ] A. The browser still refuses to send the form, because the file `sales.html` says `min="1"`.
- [ ] B. The server stores an order of 0 items with the total 0.00.
- [ ] C. The server answers 400, and the page shows "Quantity must be between 1 and 25" in red.
- [ ] D. `fetch` throws a `TypeError` because of the status 400, and the page shows "Failed to fetch".
- [ ] E. The page shows "Sale completed successfully.", and no order is stored.

<details><summary>Show answer</summary>

**C.**<br>
A. The browser works with the tree, and the attribute is gone from the tree. What the file says no longer matters.<br>
B. `CheckoutService.checkout` checks the quantity before it writes anything. `ApplicationTest` has a test for it: "a sale that breaks a rule is refused with 400 before anything is written".<br>
C. The request reaches the server, the service throws an `IllegalArgumentException`, `ApiExceptionAdvice` makes a 400 with the message of it, `request` throws, and `catch` shows the text.<br>
D. `fetch` does not throw for a status. `request` throws, with the server's message.<br>
E. That is what a page shows whose script does not look at `response.ok`: Trap 2.

[Read more](#the-browser-is-not-trusted)
</details>

## Practice Lab

**A Cancel button on the Orders page.** Lab 1 of [Unit 43](unit-43.md) gave the server the operation `POST /api/orders/{id}/cancel`. Nobody can reach it without a command line. Give it a button.

The server must have the operation: use your own Lab 1, or build the model solution with `java Build.java solution` and start the application as usual.

1. Make two sales on the Sales page. On the Orders page, open the console and cancel the first by hand: `await request("/api/orders/1/cancel", { method: "POST" })`. What does the console show, and what does the page show after a reload? Which of the three numbers at the top is now wrong?
2. In `orderRecord` in `app.js`, give the cell that holds the status the class `order-status`, so that the script and the stylesheet can find it.
3. Write a function `cancelButton(order)` inside `orders`, next to `orderRecord`. It creates a `button` with `document.createElement`, with the type `button`, the class `danger` and the text "Cancel", and returns it.
4. Give the button an `onclick` handler that sends the request of step 1 for this order and then reloads the page. An error is shown with `show`, as the "Deactivate" button of the catalog does it.
5. In `orderRecord`, append the button to the status cell, for orders with the status `PAID` only. Why create it only then, and not create it for every order and set `hidden` on the others? Try it: `styles.css` has a rule that sets `display` for every `button`.
6. Disable the button as soon as it is clicked, and enable it again if the request fails. What would a fast double click do otherwise?
7. Give the badge of a cancelled order the class `cancelled`, and write a rule `.badge.cancelled` in `styles.css` that makes it red. Use the custom property `--red` for the text; the rule `.badge.gold` shows the pattern.
8. The button stands too close to the badge. Write a rule for a `button` inside `.order-status` that gives it a left margin of 8 pixels.
9. Correct the numbers at the top: "Items sold" and "Captured revenue" count only orders that are not cancelled. "Orders" still counts all.
10. Test by hand with the Network panel open: cancel an order, and see the `POST` with status 200, the red badge, no button on that order, the new revenue, and on the Catalog page the stock that came back. Then send the cancel request of step 1 for the same order again from the console. What is the answer? Last: the Dashboard still adds the cancelled order to its revenue. In which file would you correct that, and why not in `app.js`?

### The Model Solution

It is in [`solution/web/`](solution/web): the two files that change, `app.js` and `styles.css`, whole. Try the lab before you open them. `java Build.java solution` builds the server with the Java solutions and lays these two files over a copy of `web/` in `build/solution/web`. Start the application with that folder:

```sh
java Build.java solution
java -Decommerce.web=build/solution/web -jar build/libs/ecommerce.jar
```

The button. From [`solution/web/app.js`](solution/web/app.js):

```javascript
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
```

Its place in the record. From [`solution/web/app.js`](solution/web/app.js):

```javascript
const badge = record.querySelector(".badge");
badge.textContent = order.status;
badge.classList.toggle("cancelled", order.status === "CANCELLED");
if (order.status === "PAID") {
    record.querySelector(".order-status").append(cancelButton(order));
}
```

The numbers. From [`solution/web/app.js`](solution/web/app.js):

```javascript
// A cancelled order stays in the list, but its items and its money are no longer counted.
const kept = orders.filter(order => order.status !== "CANCELLED");
```

The two rules. From [`solution/web/styles.css`](solution/web/styles.css):

```css
.badge.cancelled {
    color: var(--red);
    background: #f3dcd9
}
```

From [`solution/web/styles.css`](solution/web/styles.css):

```css
.order-status button {
    margin-left: 8px
}
```

Answers to the questions of the steps:

- **Step 1.** The console shows the cancelled order as an object, with `status: "CANCELLED"`. After the reload the order carries that status, and "Captured revenue" still contains its total.
- **Step 5.** The attribute `hidden` works through a rule of the browser, `display: none`. The stylesheet's rule for `button` sets `display: inline-flex`, and a rule of the page beats a rule of the browser: the hidden button stays visible. A button that does not exist cannot be shown by mistake.
- **Step 6.** Two requests. The first cancels; the second is refused with 400, "Order 1 is CANCELLED and cannot be cancelled", and the user reads an error message about an action that worked.
- **Step 10.** The same 400, as an `Error` in the console: the server checks the status of the order whatever the page offers. The revenue of the Dashboard is added up in Java, in `Json.dashboard`, and the page only shows it. A number that the server computes is corrected on the server; if the page corrected it, every other user of the API would still get the wrong one.

## What Next

Go back to [Unit 43](unit-43.md), or to the mock exams of [Unit 42](../42-exam-simulation/unit-42.md) if the exam is still ahead.

For the browser side, the reference to keep open is MDN, developer.mozilla.org: every element, property and function used here has a page there with examples. What this application does by hand, building rows from data and reloading after a change, is what libraries such as React, Angular and Vue automate. They are easier to learn for somebody who has done it by hand once, as Spring Boot is after `springboot-mini`.
