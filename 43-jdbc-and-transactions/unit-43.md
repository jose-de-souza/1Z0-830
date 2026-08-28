[Index](../README.md)

# Ecommerce

## Goal

Build and trace a complete Ecommerce application. The browser provides a dashboard, catalog, customer registry, checkout, and order history. Java serves the pages and JSON API, applies business rules, and stores relational data in H2 through JDBC.

This unit also builds `springboot-mini.jar` and `jpa-mini.jar` from source. Read those sources alongside the application. You will see how annotations become runtime behavior through reflection, dynamic proxies, SQL generation, request dispatch, dependency injection, and transaction boundaries.

By the end, you should be able to follow a sale from an HTML form to committed rows in `PURCHASE_ORDER`, `ORDER_LINE`, and `PRODUCT`, then explain why a failed sale changes none of them.

## What Ecommerce Contains

The system carries the domain developed throughout the course:

- categories and products form the catalog;
- stock and active state control availability;
- customers have tiers and embedded addresses;
- checkout calculates subtotal, shipping, and total;
- orders record payment and fulfillment status;
- order lines preserve product snapshots;
- optimistic versions prevent lost product updates;
- one transaction commits the order, line, and stock change.

Open these pages from the top navigation:

| Page | Work performed |
|---|---|
| Dashboard | Read product, customer, order, unit, low-stock, and revenue totals |
| Catalog | Search, create, deactivate, and adjust products |
| Customers | Search and register customer accounts and addresses |
| Sales | Select a customer and product, calculate shipping, and complete checkout |
| Orders | Inspect captured revenue and loaded order lines |

## Project Map

```text
43-jdbc-and-transactions/
|-- build.ps1
|-- build.sh
|-- verify.ps1
|-- h2-2.4.240.jar
|-- h2-console-practice.sql
|-- src/
|   |-- jpa-mini/dev/education/jpamini/
|   |   |-- annotations and relationship enums
|   |   |-- Database.java
|   |   |-- EntityMetadata.java
|   |   |-- Repository.java
|   |   `-- Session.java
|   |-- springboot-mini/dev/education/springmini/
|   |   |-- web, bean, and transaction annotations
|   |   |-- MiniApplication.java
|   |   |-- Request.java
|   |   `-- HttpResponse.java
|   `-- app/ecommerce/
|       |-- entities and value types
|       |-- repositories and services
|       |-- controllers and exception advice
|       |-- EcommerceConfiguration.java
|       `-- EcommerceApplication.java
|-- test/ecommerce/ApplicationTest.java
`-- web/
    |-- index.html
    |-- catalog.html
    |-- customers.html
    |-- sales.html
    |-- orders.html
    |-- styles.css
    `-- app.js
```

The build produces `build/libs/jpa-mini.jar` and `build/libs/springboot-mini.jar`, then compiles Ecommerce against those JARs instead of their source directories. That separation proves the application consumes two libraries through their public APIs.

## Run This Unit Independently

Requirements: JDK 21 and PowerShell on Windows, or a POSIX shell on macOS/Linux.

### Windows PowerShell

```powershell
cd 43-jdbc-and-transactions
./verify.ps1
./build.ps1
java --add-modules jdk.httpserver -cp "build/classes/app;build/libs/*;h2-2.4.240.jar" ecommerce.EcommerceApplication
```

### macOS or Linux

```bash
cd 43-jdbc-and-transactions
chmod +x build.sh
./build.sh
java --add-modules jdk.httpserver -cp 'build/classes/app:build/libs/*:h2-2.4.240.jar' ecommerce.EcommerceApplication
```

Open `http://localhost:8080`. The first run creates `ecommerce.mv.db` and inserts categories, products, and customers. Stop the server and delete `ecommerce.mv.db` to reset the data.

`verify.ps1` starts from an empty database and runs the HTTP integration test with `-Xlint:all -Werror` compilation.

## Architecture

```mermaid
flowchart LR
    B[Five browser pages] -->|HTTP and form data| R[Route dispatcher]
    R --> C[Controllers]
    C --> S[Services]
    S --> P[Repositories]
    P --> J[jpa-mini Session]
    J -->|JDBC| H[(H2)]
    T[Transactional proxy] --> S
    T --> D[Database transaction]
```

```mermaid
classDiagram
    class Category
    class Product
    class Customer
    class Address
    class PurchaseOrder
    class OrderLine
    Category "1" <-- "many" Product : CATEGORY_ID
    Customer "1" <-- "many" PurchaseOrder : CUSTOMER_ID
    PurchaseOrder "1" *-- "many" OrderLine : ORDER_ID
    Product "1" <-- "many" OrderLine : PRODUCT_ID
    Customer *-- Address : embedded columns
```

The browser never opens a database connection. Controllers translate HTTP input, services enforce rules, repositories express persistence operations, and `jpa-mini` owns SQL/JDBC mechanics.

## The Domain Model

`Product` is a record entity with a generated key, category relationship, money, stock, active state, and optimistic version:

```java
@Entity
@Table(name = "PRODUCT")
public record Product(
        @Id @GeneratedValue @Column Long id,
        @Column(length = 24, unique = true) String sku,
        @Column(length = 120) String name,
        @ManyToOne(targetEntity = Category.class)
        @JoinColumn(name = "CATEGORY_ID") Long categoryId,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal price,
        @Column Integer stock,
        @Column Boolean active,
        @Version @Column Integer version) { }
```

The Java component stores the category key as `Long`. The relationship annotations tell `EntityMetadata` to generate `CATEGORY_ID BIGINT ... REFERENCES CATEGORY(ID)`.

`Address` is a value object rather than a separate entity:

```java
@Embeddable
public record Address(String street, String city, String postalCode, String country) { }
```

`Customer` uses `@Embedded(prefix = "ADDRESS_")`. Its four address values become `ADDRESS_STREET`, `ADDRESS_CITY`, `ADDRESS_POSTAL_CODE`, and `ADDRESS_COUNTRY` columns in `CUSTOMER`. Reading a row calls the canonical `Address` constructor.

`PurchaseOrder` owns the collection side of the order relationship:

```java
@OneToMany(
        targetEntity = OrderLine.class,
        mappedBy = "orderId",
        cascade = CascadeType.ALL,
        fetch = FetchType.EAGER)
List<OrderLine> lines
```

When a purchase order is read, `Session.findBy(OrderLine.class, "orderId", orderId)` executes a second query. That is why `/api/orders` includes line objects instead of an empty collection.

`OrderLine` stores `orderId` and `productId` with `@ManyToOne` and `@JoinColumn`. It also snapshots SKU, name, and unit price. A later product rename does not rewrite history.

## `jpa-mini.jar` Annotations

Every annotation is runtime-retained so `EntityMetadata` can inspect it.

| Annotation | Runtime effect |
|---|---|
| `@Entity` | Marks a record as persistable and required by metadata construction |
| `@Table` | Selects the SQL table name |
| `@Id` | Selects the single primary-key component |
| `@GeneratedValue` | Adds an identity definition and reads the generated key |
| `@Column` | Controls name, SQL definition, length, nullability, and uniqueness |
| `@Enumerated` | Stores enums as `STRING` or `ORDINAL` |
| `@Embeddable` | Marks a record that can be flattened into an entity |
| `@Embedded` | Flattens value components with a configurable prefix |
| `@ManyToOne` | Adds a foreign key to the target entity table |
| `@OneToOne` | Adds a foreign key for a single related target |
| `@OneToMany` | Loads matching child rows through `mappedBy` when eager |
| `@ManyToMany` | Declares collection relationship metadata; this application does not create a join table |
| `@JoinColumn` | Sets the foreign-key column name and nullability |
| `@Version` | Adds the current version to the update predicate and increments it |
| `@Transient` | Excludes a record component from table, insert, update, and select SQL |

`FetchType`, `CascadeType`, `EnumType`, and `GenerationType` provide the familiar relationship and mapping choices. Ecommerce exercises identity generation, string enums, embedding, many-to-one, eager one-to-many, cascading metadata, join columns, and versions.

Read `EntityMetadata.createTableSql()`, `insertSql()`, `updateSql()`, and `read(...)` together. They are four views of one mapping. If an annotation changes table creation but not binding or reading, the mapping is incomplete.

## Persistence Execution

`Database.repository(Product.class)` constructs metadata once and returns a typed `Repository<Product>`. Repository methods delegate to a `Session`:

```text
findAll  -> SELECT columns FROM PRODUCT ORDER BY ID
findById -> SELECT columns FROM PRODUCT WHERE ID = ?
insert   -> INSERT columns, bind values, read generated ID
update   -> UPDATE columns WHERE ID = ? AND VERSION = ?
delete   -> DELETE FROM PRODUCT WHERE ID = ?
findBy   -> SELECT columns WHERE mapped-column = ?
```

All values use `PreparedStatement` parameters. User input never becomes SQL syntax.

For a versioned product, an update resembles:

```sql
UPDATE PRODUCT
SET SKU = ?, NAME = ?, STOCK = ?, VERSION = VERSION + 1
WHERE ID = ? AND VERSION = ?
```

An update count of zero means the row no longer has the version that Java read. `Session.update` reports that conflict instead of silently overwriting another transaction.

## `springboot-mini.jar` Annotations

| Annotation | Runtime effect |
|---|---|
| `@SpringBootApplication` | Marks the class accepted as the application root |
| `@Configuration` | Marks a managed class containing factory methods |
| `@Bean` | Registers the method return type as a dependency |
| `@Component` | Registers a general managed class |
| `@Service` | Registers business logic |
| `@Repository` | Registers persistence adapters |
| `@Controller` | Registers HTTP controller methods |
| `@RestController` | Registers HTTP methods returning `HttpResponse` bodies |
| `@Autowired` | Selects a constructor when a class has multiple public choices |
| `@RequestMapping` | Supplies a controller prefix or method/verb mapping |
| `@GetMapping` | Registers a GET route |
| `@PostMapping` | Registers a POST route |
| `@PutMapping` | Registers a PUT route |
| `@DeleteMapping` | Registers a DELETE route |
| `@RequestParam` | Reads and converts a query or form value |
| `@PathVariable` | Reads and converts a `{name}` route segment |
| `@RequestBody` | Supplies the bounded raw request body to a `String` parameter |
| `@ModelAttribute` | Supplies the parsed `Request` model to a parameter |
| `@ResponseStatus` | Replaces the status returned by the controller method |
| `@ControllerAdvice` | Registers cross-controller exception handling |
| `@ExceptionHandler` | Selects exception types handled by an advice method |
| `@Transactional` | Runs an interface-backed service method through `TransactionManager` |

The container performs constructor injection. It first discovers managed classes and `@Bean` methods. To construct `OrderController`, it requests `CheckoutOperations`. The only assignable managed type is `CheckoutService`, so the service is constructed and exposed through its transactional interface proxy.

`EcommerceConfiguration` creates infrastructure that is not itself a stereotype:

```java
@Configuration
public final class EcommerceConfiguration {
    @Bean
    public Database database() { ... }

    @Bean
    public TransactionManager transactionManager(Database database) { ... }
}
```

The second factory method receives the first bean through the same dependency resolver used for constructors.

## Routing and Binding

`CatalogController` combines a class prefix with method routes:

```java
@RestController
@RequestMapping("/api/products")
public final class CatalogController {
    @GetMapping("/{id}")
    public HttpResponse product(@PathVariable("id") long id) { ... }

    @PutMapping("/{id}/stock")
    public HttpResponse stock(@PathVariable("id") long id,
            @RequestParam("adjustment") int adjustment) { ... }
}
```

The router compiles `/{id}` into a path pattern, captures the text, and converts it to `long`. `@RequestParam` reads the query string for GET and form data for modifying methods. Conversion supports strings, integers, longs, booleans, decimals, and enums.

Request bodies are capped at 65,536 bytes. Static paths are normalized and must remain inside `web`, preventing `../` traversal.

`@ResponseStatus(201)` turns the product, customer, and checkout creation responses into `201 Created`. DELETE returns `204 No Content`.

## Checkout Transaction

`CheckoutService.checkout` is the central business operation:

```java
@Transactional
public PurchaseOrder checkout(long customerId, long productId,
        int quantity, String shippingMethod) { ... }
```

Follow it in this order:

1. Reject quantities below one.
2. Load the customer and active product.
3. Reject stock below the requested quantity.
4. Calculate subtotal from `price * quantity`.
5. Apply free shipping for GOLD customers or subtotals of at least `$75`.
6. Insert the paid order.
7. Insert the order line with product snapshots.
8. Update stock with the version predicate.
9. Return the order with its line.

The dynamic proxy calls `TransactionManager.execute`. `Database.transaction` opens one connection, disables auto-commit, and binds a `Session` to the current thread. Every repository call joins that session. Success commits; a runtime failure rolls back and restores auto-commit before closing the connection.

This shared session matters. Three repositories using three independent auto-committed connections would not form one transaction.

## Failure Handling

`ApiExceptionAdvice` maps expected failures for every controller:

```java
@ControllerAdvice
public final class ApiExceptionAdvice {
    @ExceptionHandler(IllegalArgumentException.class)
    public HttpResponse invalid(IllegalArgumentException failure) { ... }

    @ExceptionHandler(PersistenceException.class)
    public HttpResponse conflict(PersistenceException failure) { ... }
}
```

Invalid quantities, missing products, and insufficient stock become `400`. Persistence conflicts become `409`. Unknown routes become `404`. Unexpected exceptions become `500` without exposing stack traces in the response.

The oversale integration test proves rollback by reading stock after a rejected quantity of 999. The value and version remain unchanged.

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
        <select name="customerId" id="sale-customer" required></select>
    </label>
    <label>
        Quantity
        <input name="quantity" type="number" min="1" step="1" value="1" required>
    </label>
    <button type="submit">Complete sale</button>
</form>
```

The `name` attribute is the key sent to the server. It must match `@RequestParam("quantity")`. The `id` identifies a DOM node for JavaScript and label association. `type="number"`, `min`, `step`, and `required` provide input behavior and initial browser validation.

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
<p class="notice" role="status" aria-live="polite"></p>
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
    return customers.find(customer => customer.id === id)?.name
            ?? `Customer ${id}`;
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

Use `textContent` for API strings. It creates text, not HTML, so a product name containing `<script>` cannot become an executable element. Ecommerce uses fixed `innerHTML` only to create developer-controlled row structure, then assigns server values through `textContent`.

### Events

An event reports something that happened. Register a handler on the relevant element:

```javascript
search.addEventListener("input", render);

form.addEventListener("submit", async event => {
    event.preventDefault();
    const submittedForm = event.currentTarget;
    // Send the form with fetch.
});
```

`input` fires as the search value changes. `submit` covers button clicks and keyboard submission. `preventDefault()` stops the browser's normal page navigation. `currentTarget` is the element whose handler is running; `target` may be a nested child where the event began.

Read control values as strings. Convert intentionally:

```javascript
const quantity = Math.max(1, Number(quantityInput.value) || 1);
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

If either request rejects, `Promise.all` rejects and the page-level `.catch(...)` displays the error.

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
    emptyMessage.hidden = visible.length !== 0;
}
```

After a modifying operation, the current implementation reloads the page to fetch authoritative state again. Another valid design would update local state and re-render, but it must account for server-generated IDs, versions, totals, and validation.

### Errors and Trust Boundaries

Use `try`/`catch` around awaited commands:

```javascript
try {
    await request(`/api/products/${id}/stock`, formOptions(form, "PUT"));
    location.reload();
} catch (error) {
    show(error.message, true);
}
```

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

## Browser Application

The five HTML documents share `styles.css` and `app.js`. Each body declares `data-page`; the JavaScript chooses the matching loader:

```javascript
const loaders = { dashboard, catalog, customers, sales, orders };
loaders[document.body.dataset.page]?.()
  .catch(error => show(error.message, true));
```

`request(...)` centralizes fetch, JSON parsing, status checks, and API error messages. `formOptions(...)` converts browser `FormData` to `application/x-www-form-urlencoded`, matching `Request.formValue` on the server.

The Sales page calculates a preview in the browser for immediate feedback. The server calculates the authoritative amount again. Never trust a browser total for payment or inventory decisions.

The UI remains usable on narrow screens: navigation scrolls horizontally, grids collapse, forms use stable controls, and tables own their overflow.

## Reading the Example

Read the application in passes rather than opening files at random.

### 1. Start with a Complete Sale

Open `sales.html` and the `sales()` function in `app.js`. Record the exact request fields: `customerId`, `productId`, `quantity`, and `shippingMethod`.

### 2. Cross the HTTP Boundary

Open `OrderController`. Match its class prefix, POST mapping, four bound parameters, response status, and JSON result to the browser request.

### 3. Follow the Proxy

The controller depends on `CheckoutOperations`, not the concrete class. In `MiniApplication.transactionalProxy`, find the JDK proxy and the call to `TransactionManager.execute`.

### 4. Read Business Rules

Open `CheckoutService`. Separate validation, pricing, shipping, persistence, and returned representation. Check that every mutable database action occurs after transaction entry.

### 5. Follow Each Repository Call

Open `OrderRepository` and `CatalogRepository`, then follow their generic repository calls into `Database`, `Session`, and `EntityMetadata`.

### 6. Reconstruct the Rows

Use `h2-console-practice.sql` to join the order, customer, line, and product. Compare those columns with the record components and annotations.

### 7. Read the Order Back

Start at `GET /api/orders`. Watch `@OneToMany` invoke `findBy` for each order ID, construct each `OrderLine`, and pass the complete aggregate to `Json.order`.

### 8. Finish with Failure

Read the oversale test. Trace the exception from service to proxy rollback to controller advice. The final product query is the evidence that rollback worked.

## H2 SQL Crash Course

Use the H2 console with:

| Setting | Value |
|---|---|
| Driver | `org.h2.Driver` |
| JDBC URL | `jdbc:h2:./ecommerce;AUTO_SERVER=TRUE` |
| User | `sa` |
| Password | empty |

Run `h2-console-practice.sql`. It demonstrates:

- inner joins for product/category and order/customer/line relationships;
- left joins and grouped customer sales totals;
- flattened embedded address columns;
- conditional inventory aggregates;
- foreign-key rejection;
- a manual checkout transaction;
- version-aware stock update;
- rollback restoring all changes.

SQL joins rows; Java relationships reconstruct objects. Reading both views is essential when diagnosing mapping errors.

## First Mental Model

Annotations are data. Reflection reads that data. Framework code turns it into constructors, routes, SQL, proxies, and error policies.

A transaction is one connection and one commit decision shared by all writes in a business operation.

An aggregate relationship is not a Java collection alone. It requires a foreign key, a query, object construction, and a clear loading policy.

The browser is an untrusted client. It may preview totals, but the service validates identity, stock, prices, shipping, and persistence.

## Glossary

- **bean**: an object constructed and managed by the application container.
- **canonical constructor**: the record constructor whose parameters match all record components.
- **controller advice**: centralized exception-to-response mapping.
- **eager loading**: loading related data while constructing the owning object.
- **embedded value**: a Java value object stored as columns in its owner's table.
- **foreign key**: a database constraint requiring a referenced row to exist.
- **identity column**: a database-generated numeric key.
- **optimistic locking**: rejecting an update when its expected version is stale.
- **path variable**: a value captured from a route segment.
- **prepared statement**: SQL with separately bound values.
- **transaction**: writes committed or rolled back as one unit.
- **transactional proxy**: an object that opens transaction behavior around a method call.

## Exam and API Connections

This system combines Java 21 language and API knowledge:

- records, enums, annotations, and reflection;
- generic repositories and functional interfaces;
- streams, optionals, lists, and maps;
- checked and unchecked exception boundaries;
- JDBC connections, prepared statements, generated keys, commit, and rollback;
- dynamic proxies and method invocation;
- `HttpClient` integration testing;
- virtual-thread request execution;
- modules through `--add-modules jdk.httpserver`;
- decimal money calculations and temporal values.

## Debugging

- **Application does not compile:** run `java -version`; this unit requires JDK 21.
- **Port 8080 is busy:** pass another port, for example `ecommerce.EcommerceApplication 8090`.
- **Old columns remain:** stop every process using H2, delete `ecommerce.mv.db`, and restart.
- **Bean resolution fails:** confirm the class has a stereotype and exactly one injectable public constructor.
- **Transactional service fails at startup:** it must implement an interface so JDK `Proxy` can expose it.
- **Route returns 404:** combine the controller `@RequestMapping` prefix with the method mapping and HTTP verb.
- **Form value is missing:** compare the HTML `name` with `@RequestParam` exactly.
- **Relationship is empty:** check `mappedBy`, the child component name, foreign-key value, and fetch mode.
- **Update affects zero rows:** inspect the entity ID and `@Version`; another update may have advanced it.
- **Foreign-key insert fails:** create parent tables and rows before children.
- **SQL test leaves changes:** verify `ROLLBACK` ran before restoring auto-commit.
- **Frontend shows an API error:** inspect the response status and JSON `error`, then trace the matching advice method.

## Practice Lab

Add fulfillment tracking to Ecommerce.

Create a `Shipment` entity with generated ID, `@OneToOne` order relationship, carrier, tracking number, shipped timestamp, and delivery status enum. Add a `@Repository` adapter and `@Service` that rejects shipment for unpaid or cancelled orders. Add a transactional operation that creates the shipment and changes the order from `PAID` to `SHIPPED` with optimistic version checking.

Expose POST `/api/orders/{id}/ship` with `@PathVariable`, `@RequestParam`, and `@ResponseStatus(201)`. Add shipment details to the Orders page. Extend controller advice for duplicate tracking numbers, update the SQL join exercises, and prove with an integration test that a failed shipment changes neither order nor shipment tables.