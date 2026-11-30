[Index](../README.md) | Previous: [42 Exam Simulation](../42-exam-simulation/unit-42.md)

# Ecommerce: From the Database to the Browser

| | |
| --- | --- |
| What this unit is for | The work that comes after the certificate. A Java developer's first weeks are spent in a web application on a database, held together by Spring Boot and Jakarta Persistence. This unit builds one, and builds small versions of those two frameworks from source, so that their annotations stop being magic. It puts records, annotations, reflection, streams, exceptions, virtual threads and JAR files to work in one program that you can run, test and change. The exam `1Z0-830` asks nothing from here; JDBC was an objective up to Java 17. |
| Prerequisites | [Unit 17](../17-records-sealed-and-patterns/unit-17.md) (records), [Unit 19](../19-try-with-resources/unit-19.md) (try-with-resources), [Unit 39](../39-jpms-services-and-reflection/unit-39.md) (reflection), [Unit 40](../40-jars-and-runtime-images/unit-40.md) (JAR files and the manifest) and [Unit 41](../41-annotations-and-logging/unit-41.md) (annotations). No knowledge of SQL beyond `SELECT`, `INSERT`, `UPDATE` and `DELETE` is needed. |
| Study time | About 14 hours: 2 hours for JDBC, 5 hours to read the application and the two libraries along with this page, 2 hours for the quiz, 5 hours for the two labs. |

## Goal

After this unit you can talk to a relational database from Java with nothing but the JDK and a driver: open a connection, send statements with bound values, read rows, and make several changes succeed or fail together. You can follow a sale in a running web application from the browser's form to three changed tables, and you can show, with a test, that a sale whose payment is declined leaves none of them changed.

You also read two small libraries that this unit builds from source, `jpa-mini` and `springboot-mini`. They do in a few hundred lines what Jakarta Persistence and Spring Boot do in many thousands, and they show that an annotation such as `@Transactional` is not magic: it is data that some code reads by reflection and acts upon.

## First Mental Model

A database connection is a telephone line to another program. You say one sentence in SQL, the database does it and answers: either with a number, "two rows changed", or with a table of rows that you read one by one.

By default every sentence is final as soon as it is done. That is fine for one change. A sale is three changes, the order, its line and the stock, and a program that stops after the second has taken an order for goods it never removed from the shelf. A **transaction** makes the three one: you tell the connection to keep your changes provisional, and at the end you say `commit`, which makes all of them final, or `rollback`, which makes all of them never have happened. There is no third outcome.

The whole application of this unit is built around that one idea. Everything else, the annotations, the proxy, the container, exists so that the method `checkout` can be written as if nothing could go wrong half-way, and so that when something does, the database is as it was before.

## Vocabulary

| Term | Meaning |
| --- | --- |
| JDBC | The part of the JDK, in the package `java.sql`, through which a Java program talks to any relational database. |
| driver | The library of one database that implements the JDBC interfaces. Here it is the file `h2-2.4.240.jar`. |
| H2 | A relational database written in Java. It can run inside the program that uses it and keep its tables in memory or in one file. |
| JDBC URL | The text that names the database to connect to, such as `jdbc:h2:mem:` or `jdbc:h2:./ecommerce`. |
| statement | One SQL sentence sent over a connection. |
| prepared statement | A statement with `?` in the places of values; the values are sent separately. |
| result set | The rows that a query returns, read one at a time. |
| auto-commit | The mode of a new connection: every statement is committed as soon as it has run. |
| transaction | A group of statements on one connection that become permanent together, with `commit`, or are undone together, with `rollback`. |
| primary key | The column whose value identifies a row, here always `ID`. |
| foreign key | A column that must hold the primary key of an existing row of another table. |
| SKU | Stock keeping unit: the shop's own code for a product, such as `JAVA-21`. |
| identity column | A primary key for which the database generates the next number. |
| optimistic locking | Refusing an update if the row was changed since the program read it. The row carries a version number for this. |
| entity | A record whose instances are stored as the rows of one table. |
| lazy loading | Reading related rows only when the program first uses them. |
| N+1 problem | One query for a list of N rows, and then one more query for each of them. |
| bean | An object that the container of the application creates and hands to the objects that need it. |
| dependency injection | Giving an object what it needs through its constructor, instead of letting it create or look up those things itself. |
| proxy | An object that stands in front of another one, with the same interface, and does something before and after each call. |
| route | A pair of HTTP method and path, such as `POST /api/orders`, and the Java method that answers it. |

## Run This Unit

Requirement: JDK 21, nothing else. The database is the JAR file in this folder. All commands are run in the folder `43-ecommerce` and are the same on Linux, macOS and Windows, because the build is itself a Java program, [`Build.java`](Build.java), that calls `javac` and `jar` through the JDK's `ToolProvider`.

Build everything and run the tests:

```sh
java Build.java test
```

Expected output:

```text
ok  annotations become the columns, keys and constraints of CREATE TABLE
ok  a record is inserted and read back, with generated id, enum and embedded record
ok  @Version lets the first update through and refuses the stale one
ok  the database refuses a missing parent and a second one-to-one partner
ok  a lazy list is read when it is first used, an eager one with its owner
ok  a transaction commits everything or, after an exception, nothing
JpaMiniTest passed
ok  the container creates each bean once and passes it to every constructor that asks for its type
ok  a missing bean, two candidates, a circle and a proxy without interface are refused at the start
ok  the proxy runs @Transactional methods in a transaction, and only calls that come through it
ok  requests reach controller methods with converted parameters, and exceptions become statuses
SpringMiniTest passed
ok  the five pages are served, and the first start filled the catalog
ok  a customer is registered, with the embedded address stored and read back
ok  checkout commits the order, its line and the new stock together
ok  a sale that breaks a rule is refused with 400 before anything is written
ok  a declined payment rolls back the order, its line and the stock that were already written
ok  wrong requests get 404, 400 or 409, never a stack trace
ok  stock is adjusted, a product is deactivated, and the dashboard counts follow
ok  an update from a stale version is rejected
ApplicationTest passed
```

Three test classes run, one for each library and one for the application. `JpaMiniTest` and `SpringMiniTest` use each library alone, with entities and beans of their own. `ApplicationTest` starts the real server on a free port, with a database that exists in memory only, and uses it over HTTP as a browser would. All of them can be run any number of times and leave no file behind.

Start the application:

```sh
java -jar build/libs/ecommerce.jar
```

It prints the address and keeps running until you stop it with Ctrl+C:

```text
Ecommerce: http://localhost:8080
```

Open that address in a browser. The first start creates the file `ecommerce.mv.db` in the current folder and fills it with two categories, three products and two customers. To begin again with those, stop the server and delete the file. If port 8080 is in use, give another one: `java -jar build/libs/ecommerce.jar 8090`.

`-jar` needs no class path because the manifest of `ecommerce.jar` names the main class and, in its `Class-Path` line, the two libraries and the H2 driver. `Build.java` writes that manifest.

| Page | What you can do there |
| --- | --- |
| Dashboard | See the numbers of products, customers and orders, the revenue, and the latest orders. |
| Catalog | Search products, add one, change a stock, deactivate a product. |
| Customers | Search customers and register one with an address. |
| Sales | Choose a customer, a product and a quantity, and complete the sale. |
| Orders | See every order with its line, filtered by status. |

Sell twelve of the Java 21 Field Guide on the Sales page. The card simulator of the application accepts no more than 500.00, twelve guides cost 538.80, and the page shows "Payment declined". Then look at Orders and Catalog: no order, and still eighteen guides. The rest of this unit explains why.

The folder:

```text
43-ecommerce/
|-- Build.java                  builds and tests; read it, it is short
|-- h2-2.4.240.jar              the database and its JDBC driver
|-- rules/                      the small JDBC programs of the next sections
|-- traps/  quiz/               one file for each trap and each question
|-- src/jpa-mini/               library 1: records to tables, transactions
|-- src/springboot-mini/        library 2: container, HTTP routes, transactional proxy
|-- src/app/ecommerce/          the application
|-- test/                       one test class for each library, ApplicationTest for the application
|-- web/                        five pages, one stylesheet, one script
|-- web/primer/                 small pages for the traps and questions of the web primer
|-- solution/                   the model solutions of the labs
|-- h2-console-practice.sql     SQL to try against the running application
`-- web-primer.md               the lesson on the browser side: HTML, CSS, JavaScript, the developer tools
```

## A Connection Is Opened with a URL

**Rule: `DriverManager.getConnection(url, user, password)` finds the driver on the class path by the URL and returns a `Connection`; connection, statement and result set are resources and are closed with try-with-resources.**

From [`rules/Connect.java`](rules/Connect.java):

```java
String url = "jdbc:h2:mem:";
try (Connection connection = DriverManager.getConnection(url, "sa", "");
        Statement statement = connection.createStatement()) {
    System.out.println("connected to " + connection.getMetaData().getDatabaseProductName());

    statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, NAME VARCHAR(60), STOCK INTEGER)");
    int inserted = statement.executeUpdate(
            "INSERT INTO PRODUCT VALUES (1, 'Field Guide', 18), (2, 'Notebook', 9)");
    System.out.println("rows inserted: " + inserted);

    try (ResultSet rows = statement.executeQuery("SELECT ID, NAME, STOCK FROM PRODUCT ORDER BY ID")) {
        while (rows.next()) {
            System.out.println(rows.getLong("ID") + " " + rows.getString("NAME") + " " + rows.getInt("STOCK"));
        }
    }
}
```

```sh
java -cp h2-2.4.240.jar rules/Connect.java
```

Expected output:

```text
connected to H2
rows inserted: 2
1 Field Guide 18
2 Notebook 9
```

The program names no class of H2. The part `jdbc:h2:` of the URL is all that connects it to the driver: the driver's JAR declares itself as a provider of the service `java.sql.Driver`, and `DriverManager` finds it with the `ServiceLoader` of [Unit 39](../39-jpms-services-and-reflection/unit-39.md#services-as-a-discovery-boundary). Without `-cp h2-2.4.240.jar` the same program ends with `SQLException: No suitable driver found`.

The rest of the URL is for the driver. `jdbc:h2:mem:` is a private database in memory that disappears with the connection. `jdbc:h2:mem:shop;DB_CLOSE_DELAY=-1` is a named one that several connections of the same program share and that lives as long as the program. `jdbc:h2:./ecommerce` is the file `ecommerce.mv.db` in the current folder. The user `sa` with an empty password is H2's default.

Resources are closed in reverse order: result set, statement, connection. Closing a statement closes its result set, and closing a connection closes its statements.

## Values Are Bound, Never Glued

**Rule: a value that comes from outside the program is given to a `PreparedStatement` for a `?` in the SQL text; it is never joined into the text.**

From [`rules/Prepared.java`](rules/Prepared.java). The table holds two customers, and `typed` is what a visitor entered into a search field:

```java
String typed = "nobody' OR 'a' = 'a";

String glued = "SELECT COUNT(*) FROM CUSTOMER WHERE EMAIL = '" + typed + "'";
try (Statement statement = connection.createStatement(); ResultSet rows = statement.executeQuery(glued)) {
    rows.next();
    System.out.println("glued into the SQL text: " + rows.getInt(1) + " rows");
}

String sql = "SELECT COUNT(*) FROM CUSTOMER WHERE EMAIL = ?";
try (PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setString(1, typed);
    try (ResultSet rows = statement.executeQuery()) {
        rows.next();
        System.out.println("bound to a placeholder:  " + rows.getInt(1) + " rows");
    }
```

```sh
java -cp h2-2.4.240.jar rules/Prepared.java
```

Expected output:

```text
glued into the SQL text: 2 rows
bound to a placeholder:  0 rows
bound to a placeholder:  1 row for ada
```

The glued text reads `WHERE EMAIL = 'nobody' OR 'a' = 'a'`, which is true for every row: the visitor has rewritten the query. This is SQL injection, and with a `DELETE` in place of the `SELECT` it empties the table. With a placeholder the database receives the SQL text and the value separately. The value can only ever be a value: no customer has that odd e-mail address, so no row matches.

Placeholders are numbered from 1, in the order of the question marks. There is a setter for each type, `setString`, `setInt`, `setLong`, `setBigDecimal`, and `setObject` for anything the driver can convert. A prepared statement can be run again with other values, as the third line of the output shows; a placeholder keeps its value until it is set again.

A placeholder stands for a value only. The name of a table or a column cannot be bound. `jpa-mini` joins those into its SQL, which is safe there because they come from the record classes of the application and never from a request.

## Rows Are Read Through a Cursor

**Rule: a `ResultSet` starts before the first row; `next()` moves to the next row and returns `false` when there is none; a column is read by its name or by its position, counted from 1.**

From [`rules/Rows.java`](rules/Rows.java). The table has an identity column, and the second product is stored without a stock:

```java
String insert = "INSERT INTO PRODUCT (NAME, PRICE, STOCK) VALUES (?, ?, ?)";
try (PreparedStatement statement = connection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
    statement.setString(1, "Field Guide");
    statement.setBigDecimal(2, new BigDecimal("44.90"));
    statement.setInt(3, 18);
    statement.executeUpdate();
    try (ResultSet keys = statement.getGeneratedKeys()) {
        keys.next();
        System.out.println("the database chose id " + keys.getLong(1));
    }
```

```java
while (rows.next()) {
    int stock = rows.getInt("STOCK");
    String shown = rows.wasNull() ? "not counted" : String.valueOf(stock);
    System.out.println(rows.getLong(1) + " | " + rows.getString("NAME") + " | "
            + rows.getBigDecimal("PRICE") + " | " + shown + " | "
            + rows.getObject("STOCK", Integer.class));
}
System.out.println("after the last row, next() is " + rows.next());
```

```sh
java -cp h2-2.4.240.jar rules/Rows.java
```

Expected output:

```text
the database chose id 1
1 | Field Guide | 44.90 | 18 | 18
2 | Gift Card | 25.00 | not counted | null
after the last row, next() is false
rows changed for id 99: 0
```

Three things to take from it:

- **Generated keys.** The insert does not mention `ID`. Asked with `Statement.RETURN_GENERATED_KEYS`, the statement gives the number the database chose, as a small result set of its own. `Session.insert` of `jpa-mini` does exactly this to return a record with its new id.
- **SQL `NULL` and primitives.** `getInt` returns an `int` and has no way to say "no value": for `NULL` it returns 0. `wasNull()` tells, for the column read last, whether it was `NULL`. `getObject("STOCK", Integer.class)` returns `null` instead. `jpa-mini` reads every column with `getObject` and a class, which is why the records of the application use `Integer`, `Long` and `Boolean` and not the primitives.
- **Money is `DECIMAL` and `BigDecimal`.** 44.90 stored in a `double` is not exactly 44.90.

A query that finds nothing is not an error. Its result set has no rows, and the first `next()` is `false`.

## Statements That Change Rows Return a Count

**Rule: `executeUpdate` returns how many rows the statement inserted, changed or deleted; a statement that matches no row returns 0 and throws nothing.**

The last lines of [`rules/Rows.java`](rules/Rows.java), and the last line of its output above:

```java
try (PreparedStatement statement = connection.prepareStatement("UPDATE PRODUCT SET STOCK = 0 WHERE ID = ?")) {
    statement.setLong(1, 99);
    System.out.println("rows changed for id 99: " + statement.executeUpdate());
}
```

No product has the id 99. The database does what it was asked, changes every row with that id, of which there are none, and reports 0. Whether that is an error is for the program to decide. The application decides it twice: `Session.update` throws when the count is not 1, and `Session.delete` likewise.

`executeQuery` is for statements that return rows, `executeUpdate` for all others, including `CREATE TABLE`, for which the count is 0.

## Every Call Can Throw SQLException

**Rule: nearly every method of JDBC declares the checked `SQLException`; it carries the driver's message and, in `getSQLState()`, a five-character code that says what kind of failure it was.**

From [`rules/Transaction.java`](rules/Transaction.java), which is run in the next section:

```java
} catch (SQLException exception) {
    if (!autoCommit) {
        connection.rollback();
    }
    return "the stock update failed, SQLState " + exception.getSQLState();
}
```

A method that uses JDBC must catch `SQLException` or declare it, and so must every method that closes a JDBC resource, because `close()` declares it too. The codes of `getSQLState()` are standardized by their first two characters: `23` is a broken constraint, such as a duplicate key or a missing foreign-key row; `42` is wrong SQL; `08` is a lost connection. The messages differ from database to database and are for people.

An application does not want `throws SQLException` on every method up to the web page. `jpa-mini` catches it in one class, `Session`, and throws its own unchecked `PersistenceException` with the `SQLException` as the cause. The checked exception is translated once, at the boundary of the library.

## A Transaction Is One Connection with Auto-Commit Off

**Rule: after `connection.setAutoCommit(false)`, the statements on that connection are provisional until `commit()` makes all of them permanent or `rollback()` undoes all of them; a failed statement undoes only itself.**

[`rules/Transaction.java`](rules/Transaction.java) tries twice to sell eight of a product that has five in stock. The table refuses a negative stock with `CHECK (STOCK >= 0)`, so the second statement of the sale fails:

```java
try (Connection connection = DriverManager.getConnection(URL, "sa", "")) {
    connection.setAutoCommit(autoCommit);
    try (Statement statement = connection.createStatement()) {
        statement.executeUpdate("INSERT INTO ORDER_LINE VALUES (1, 8)");
        statement.executeUpdate("UPDATE PRODUCT SET STOCK = STOCK - 8 WHERE ID = 1");
        if (!autoCommit) {
            connection.commit();
        }
        return "sold";
    } catch (SQLException exception) {
        if (!autoCommit) {
            connection.rollback();
        }
        return "the stock update failed, SQLState " + exception.getSQLState();
    }
}
```

```sh
java -cp h2-2.4.240.jar rules/Transaction.java
```

Expected output:

```text
auto-commit is on: the stock update failed, SQLState 23513
  order lines: 1, stock: 5
one transaction:   the stock update failed, SQLState 23513
  order lines: 0, stock: 5
```

With auto-commit on, the order line was committed the moment it was inserted. The failure of the next statement cannot take it back: the shop has an order line for eight items and has given out none. With auto-commit off, the insert was provisional, and `rollback()` removed it.

Four facts about transactions that the rest of the unit relies on:

- **The connection is the transaction.** There is no transaction object. Two connections are two transactions, and a rollback on one does nothing to the other. All statements of one business operation must go over the same connection.
- **A failed statement does not roll back.** After the exception the insert is still there, provisional, waiting for a decision. A program that catches the exception and then commits stores half of the work.
- **Others do not see provisional rows.** The method `state()` of the program looks through a connection of its own and sees what is committed.
- **Closing without a decision is not a commit.** What a driver does with an open transaction on `close()` is not defined by JDBC; H2 rolls it back. Always decide.

## A Version Column Catches the Lost Update

**Rule: to refuse an update that is based on outdated data, give the row a version number, put the version that was read into the `WHERE` clause of the update, add one in the `SET` clause, and treat a count of 0 as a conflict.**

A transaction protects against half-done work. It does not protect against two people who each read a stock of 18, each subtract what they sold, and each write their result: the second write erases the first. From [`rules/Versioned.java`](rules/Versioned.java):

```java
String sql = "UPDATE PRODUCT SET STOCK = ?, VERSION = VERSION + 1 WHERE ID = ? AND VERSION = ?";
try (PreparedStatement statement = connection.prepareStatement(sql)) {
    statement.setInt(1, newStock);
    statement.setLong(2, read.id());
    statement.setInt(3, read.version());
    return statement.executeUpdate();
}
```

```sh
java -cp h2-2.4.240.jar rules/Versioned.java
```

Expected output:

```text
Ana takes 3: rows changed 1
Ben takes 5: rows changed 0
stored: Product[id=1, stock=15, version=1]
Ben reads again and takes 5: rows changed 1
stored: Product[id=1, stock=10, version=2]
```

Ana and Ben both read version 0. Ana's update finds version 0 and makes it 1. Ben's update still asks for version 0, matches no row, and reports 0: he must read again and decide again. Without the version column the stock would be 13, and Ana's three items would be sold and still counted.

This is called optimistic locking: nobody is made to wait, and the rare conflict is detected when it happens. In the application the component `version` of `Product` and `PurchaseOrder` carries the annotation `@Version`, and `jpa-mini` writes this `WHERE` clause for it.

## The Application in One Picture

```mermaid
flowchart LR
    B[Browser: five pages, app.js] -->|HTTP, form data, JSON| R[Router]
    R --> C[Controllers]
    C --> X[Transactional proxy]
    X --> S[Services]
    S --> P[Repositories]
    S --> G[PaymentGateway]
    P --> J[jpa-mini Session]
    J -->|JDBC| H[(H2)]
```

| Layer | Classes | Its one job |
| --- | --- | --- |
| Web | `CatalogController`, `CustomerController`, `OrderController`, `CategoryController`, `DashboardController`, `ApiExceptionAdvice`, `Json` | Turn an HTTP request into a method call, and the result or the exception into a JSON answer with a status. |
| Rules | `CatalogService`, `CustomerService`, `CheckoutService` behind the interface `CheckoutOperations` | Decide what is allowed, and in which order things are written. |
| Storage | `CatalogRepository`, `CustomerRepository`, `OrderRepository` | Name the reads and writes the rules need. No SQL. |
| Payment | `PaymentGateway`, `CardSimulator` | Take the money, or refuse. |
| Data | The records `Category`, `Product`, `Customer` with `Address`, `PurchaseOrder`, `OrderLine`, and three enums | One record class for each table. |

The two libraries sit below: `springboot-mini` creates these objects, hands each its dependencies and routes the requests; `jpa-mini` turns records into SQL. `Build.java` compiles each library into a JAR of its own and the application against those JARs, so the application can use nothing of them that is not `public`.

The five tables:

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
    Customer *-- Address : columns ADDRESS_...
```

An order line copies the SKU, the name and the price of the product at the moment of the sale. A later change of the product does not change old orders.

## From Annotations to SQL

**Rule: the annotations of an entity record do nothing by themselves; `EntityMetadata` of `jpa-mini` reads them by reflection and writes the SQL from them.**

[`Product.java`](src/app/ecommerce/Product.java):

```java
@Entity
@Table(name = "PRODUCT")
public record Product(
        @Id @GeneratedValue @Column Long id,
        @Column(length = 24, unique = true) String sku,
        @Column(length = 120) String name,
        @Column(length = 600) String description,
        @ManyToOne(targetEntity = Category.class) @JoinColumn(name = "CATEGORY_ID") Long categoryId,
        @Column(columnDefinition = "DECIMAL(12, 2)") BigDecimal price,
        @Column Integer stock,
        @Column Boolean active,
        @Version @Column Integer version) {
```

[`rules/ShowMapping.java`](rules/ShowMapping.java) asks the library which statements it makes of this record, and which table of `Customer`:

```sh
java Build.java
java -cp build/libs/ecommerce.jar rules/ShowMapping.java
```

Expected output:

```text
Built jpa-mini.jar, springboot-mini.jar and ecommerce.jar in build/libs
CREATE TABLE IF NOT EXISTS PRODUCT (ID BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY NOT NULL, SKU VARCHAR(24) NOT NULL UNIQUE, NAME VARCHAR(120) NOT NULL, DESCRIPTION VARCHAR(600) NOT NULL, CATEGORY_ID BIGINT NOT NULL REFERENCES CATEGORY(ID), PRICE DECIMAL(12, 2) NOT NULL, STOCK INTEGER NOT NULL, ACTIVE BOOLEAN NOT NULL, VERSION INTEGER NOT NULL)
INSERT INTO PRODUCT (SKU, NAME, DESCRIPTION, CATEGORY_ID, PRICE, STOCK, ACTIVE, VERSION) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
UPDATE PRODUCT SET SKU = ?, NAME = ?, DESCRIPTION = ?, CATEGORY_ID = ?, PRICE = ?, STOCK = ?, ACTIVE = ?, VERSION = VERSION + 1 WHERE ID = ? AND VERSION = ?
SELECT ID, SKU, NAME, DESCRIPTION, CATEGORY_ID, PRICE, STOCK, ACTIVE, VERSION FROM PRODUCT WHERE ID = ?

CREATE TABLE IF NOT EXISTS CUSTOMER (ID BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY NOT NULL, NAME VARCHAR(120) NOT NULL, EMAIL VARCHAR(180) NOT NULL UNIQUE, TIER VARCHAR(16) NOT NULL, ADDRESS_STREET VARCHAR(120) NOT NULL, ADDRESS_CITY VARCHAR(80) NOT NULL, ADDRESS_POSTAL_CODE VARCHAR(16) NOT NULL, ADDRESS_COUNTRY VARCHAR(2) NOT NULL, REGISTERED_AT TIMESTAMP NOT NULL)
```

Read the output against the record:

| In the record | In the SQL |
| --- | --- |
| component `categoryId`, no name given in `@Column` | Column names are the component names in upper case with underscores; `@JoinColumn(name = ...)` gives another name. |
| `@Id @GeneratedValue` | `GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY`; the column is left out of the `INSERT`, and the key is read back. |
| `@Column(length = 24, unique = true)` | `VARCHAR(24) ... UNIQUE` |
| `@ManyToOne(targetEntity = Category.class)` | `REFERENCES CATEGORY(ID)`: the database refuses a product whose category does not exist. |
| `@Version` | `VERSION = VERSION + 1 ... AND VERSION = ?`, the rule of the section before. |
| `@Embedded(prefix = "ADDRESS_") Address address` in `Customer` | The four components of the record `Address` become four columns of `CUSTOMER`. There is no address table. |
| `@Enumerated CustomerTier tier` | `VARCHAR`: the name of the constant is stored. |
| `@OneToMany(mappedBy = "orderId", fetch = FetchType.EAGER) List<OrderLine> lines` in `PurchaseOrder` | No column. When an order is read, a second query fetches the order lines whose `orderId` is the id of the order. |

Every annotation of the library has `@Retention(RetentionPolicy.RUNTIME)`; without it, reflection would not see it ([Unit 41](../41-annotations-and-logging/unit-41.md#annotations-on-annotations)). `EntityMetadata` gets the components with `Class.getRecordComponents()`, reads a value with the component's accessor method, and creates a record from a row with the canonical constructor. That is why the entities are records: the list of components is the list of columns, in order.

`jpa-mini` has two more annotations that the application does not use: `@OneToOne`, a foreign key that is also `UNIQUE`, and `@Transient`, a component without a column. `JpaMiniTest` uses both. The library has no many-to-many relationship and does not save related records for you: an order line is saved by its own `save` call.

## Lazy and Eager Loading

**Rule: a `@OneToMany` list with `FetchType.EAGER` is read together with its owner; with `FetchType.LAZY`, the default, it is read when the program first looks into it.**

`Database.onSql` hands every SQL text to a listener before it is sent. [`rules/LazyLoading.java`](rules/LazyLoading.java) stores three carts with one item each and then prints what goes to the database:

```java
database.onSql(sql -> System.out.println("  SQL: " + sql));
System.out.println("read the carts");
List<Cart> all = carts.findAll();
System.out.println("print the owners");
all.forEach(cart -> System.out.println("  " + cart.owner()));
System.out.println("count the items");
int count = 0;
for (Cart cart : all) {
    count += cart.items().size();
}
```

```sh
java Build.java
java -cp build/libs/ecommerce.jar rules/LazyLoading.java
```

Expected output:

```text
Built jpa-mini.jar, springboot-mini.jar and ecommerce.jar in build/libs
read the carts
  SQL: SELECT ID, OWNER FROM CART ORDER BY ID
print the owners
  Ada
  Grace
  Linus
count the items
  SQL: SELECT ID, CART_ID, NAME FROM ITEM WHERE CART_ID = ? ORDER BY ID
  SQL: SELECT ID, CART_ID, NAME FROM ITEM WHERE CART_ID = ? ORDER BY ID
  SQL: SELECT ID, CART_ID, NAME FROM ITEM WHERE CART_ID = ? ORDER BY ID
  3 items
```

Reading the carts is one statement, and printing the owners needs no more: the `items` of each cart is a `LazyList`, a list that holds a query in place of rows and runs it at the first `size()` or `get()`. A page that shows only the owners never pays for the items.

The loop is the other side. It runs one statement for the carts and one more for each cart: 1 + N statements for N carts. This is the **N+1 problem**, the best-known performance fault of applications on an object mapper. The code looks like a walk through a list in memory; a hundred carts are a hundred and one trips to the database. With `FetchType.EAGER` the statements are the same and run at once, also on pages that never look at the items. The real cure is one query for all the items, a join, which `jpa-mini` does not have and Jakarta Persistence does, as `JOIN FETCH`.

The application reads `PurchaseOrder.lines` eagerly, because every page that shows orders shows their lines.

## One Transaction for Many Repositories

**Rule: `Database.transaction` opens one connection, switches auto-commit off and remembers the connection for the current thread; every repository call made on that thread while it runs uses that connection.**

[`Database.java`](src/jpa-mini/dev/education/jpamini/Database.java):

```java
public <R> R transaction(TransactionWork<R> work) {
    Session existing = currentSession.get();
    if (existing != null) {
        return work.execute(existing);
    }
    try (Connection connection = open()) {
        connection.setAutoCommit(false);
        Session session = new Session(connection, this);
        currentSession.set(session);
        try {
            R result = work.execute(session);
            connection.commit();
            return result;
        } catch (RuntimeException exception) {
            rollback(connection, exception);
            throw exception;
        } finally {
            currentSession.remove();
        }
    } catch (SQLException exception) {
        throw new PersistenceException("Database transaction failed", exception);
    }
}
```

This is the program of the transaction section with three additions.

`currentSession` is a `ThreadLocal<Session>`: a variable with a separate value for each thread. The server runs every request on a virtual thread of its own ([Unit 36](../36-threads-and-virtual-threads/unit-36.md)), so two customers who check out at the same moment have two sessions, two connections and two transactions.

The first three lines make transactions join. `Repository.insert`, `update` and `delete` each call `database.transaction(...)`. Called alone, each is a small transaction of one statement. Called while a transaction of this thread is running, they find its session and work in it, and they do not commit: only the outermost call does. `Repository.findAll`, `findById` and `findBy` go through `Database.read`, which uses the running session too, or a connection of its own for the one query if there is none.

The `catch` block rolls back for every `RuntimeException`, whatever its reason, and throws it on. The caller learns what went wrong; the database is as before.

## The Container and the Transactional Proxy

**Rule: `springboot-mini` creates one object of each listed class, passes each constructor the objects it asks for, and puts a proxy in front of every object that has a `@Transactional` method.**

[`EcommerceApplication`](src/app/ecommerce/EcommerceApplication.java) lists the classes; there is no scanning of the class path:

```java
public static final List<Class<?>> BEANS = List.of(
        EcommerceConfiguration.class, CatalogRepository.class, CustomerRepository.class,
        OrderRepository.class, CardSimulator.class, CatalogService.class, CustomerService.class,
        CheckoutService.class, DataInitializer.class, CatalogController.class, CategoryController.class,
        CustomerController.class, OrderController.class, DashboardController.class,
        ApiExceptionAdvice.class);
```

The class [`BeanFactory`](src/springboot-mini/dev/education/springmini/BeanFactory.java) takes each class that carries `@Component`, `@Service`, `@Repository`, `@RestController`, `@Configuration` or `@ControllerAdvice`, finds its one public constructor, or the one marked `@Autowired`, and for each parameter type looks for the one bean that is assignable to it, creating that first if necessary. `CheckoutService` asks for a `PaymentGateway`; the only listed class that implements the interface is `CardSimulator`. A test can start the application with another list and another gateway, and `CheckoutService` does not change. That is the use of dependency injection.

Objects that are not created with a plain constructor come from `@Bean` methods of a `@Configuration` class. [`EcommerceConfiguration`](src/app/ecommerce/EcommerceConfiguration.java) makes the `Database`, with the tables created in the order their foreign keys need, and the `TransactionManager`:

```java
@Bean
public TransactionManager transactionManager(Database database) {
    return new TransactionManager() {
        @Override
        public <T> T execute(Supplier<T> work) {
            return database.transaction(session -> work.get());
        }
    };
}
```

`TransactionManager` belongs to `springboot-mini`, `Database` to `jpa-mini`. Neither library knows the other; these lines of the application connect them.

Now the proxy. `CheckoutService.checkout` is annotated `@Transactional`, and nothing in its body opens a transaction. When the factory has created the `CheckoutService`, it notices the annotation and does not hand out the object itself. From [`TransactionalProxy`](src/springboot-mini/dev/education/springmini/TransactionalProxy.java):

```java
return Proxy.newProxyInstance(type.getClassLoader(), interfaces, (proxy, method, arguments) -> {
    // The annotation is on the method of the class, not on the method of the interface.
    Method implementation = type.getMethod(method.getName(), method.getParameterTypes());
    boolean transactional = type.isAnnotationPresent(Transactional.class)
            || implementation.isAnnotationPresent(Transactional.class);
    if (!transactional) {
        return invoke(target, implementation, arguments);
    }
    return manager.execute(() -> invoke(target, implementation, arguments));
});
```

`java.lang.reflect.Proxy` creates, while the program runs, an object of a new class that implements the given interfaces, here `CheckoutOperations`, and passes every call to the lambda. For `checkout` the lambda runs the real method inside `manager.execute`, and so inside `Database.transaction`. For `orders`, which is not annotated, it calls the real method directly.

[`rules/Container.java`](rules/Container.java) shows container and proxy at work on three small classes: a `SignupService` that needs a `Mailer`, with a transactional method `register` and a plain method `registerAll` that calls it for several names. The transaction manager of the example only prints `begin` and `commit`.

```java
ApplicationContext context = MiniApplication.context(SignupService.class, ConsoleMailer.class, Settings.class);
Signup signup = context.getBean(Signup.class);
System.out.println("the bean is a SignupService: " + (signup instanceof SignupService));
System.out.println("register through the proxy");
signup.register("Ada");
System.out.println("registerAll, which calls register from inside");
signup.registerAll("Grace", "Linus");
```

```sh
java Build.java
java -cp build/libs/ecommerce.jar rules/Container.java
```

Expected output:

```text
Built jpa-mini.jar, springboot-mini.jar and ecommerce.jar in build/libs
created ConsoleMailer
created SignupService with a ConsoleMailer
the bean is a SignupService: false
register through the proxy
  begin
  mail: welcome, Ada
  commit
registerAll, which calls register from inside
  mail: welcome, Grace
  mail: welcome, Linus
```

Three things to read from it, all of them true of Spring as well:

- **The order of the list does not matter.** `SignupService` is listed first and needs a `Mailer`, so the mailer is created first.
- **What you get is the proxy.** The bean is not a `SignupService`. This is why `OrderController` asks for the interface `CheckoutOperations`: a JDK proxy implements interfaces and nothing else. A `@Transactional` class without an interface is refused at the start with a message that says so.
- **A call from inside does not pass the proxy.** `registerAll` calls `register` on `this`, which is the real object. No `begin`, no `commit`: Grace and Linus were registered without a transaction, although `register` carries the annotation. In a real application this fault is silent until the day something fails half-way.

## Routes, Parameters and Errors

**Rule: a controller method is found by HTTP method and path; its parameters are filled from the path and from the query or the form; an exception that leaves it becomes an answer with an error status.**

[`OrderController`](src/app/ecommerce/OrderController.java):

```java
@RestController
@RequestMapping("/api/orders")
public final class OrderController {
    private final CheckoutOperations checkout;

    public OrderController(CheckoutOperations checkout) {
        this.checkout = checkout;
    }

    @GetMapping("")
    public HttpResponse orders() {
        return HttpResponse.json(200, Json.orders(checkout.orders()));
    }

    @PostMapping("")
    @ResponseStatus(201)
    public HttpResponse checkout(@RequestParam("customerId") long customerId,
            @RequestParam("productId") long productId, @RequestParam("quantity") int quantity,
            @RequestParam("shippingMethod") String shippingMethod) {
        return HttpResponse.json(200, Json.order(checkout.checkout(customerId, productId, quantity, shippingMethod)));
    }
}
```

The class [`Router`](src/springboot-mini/dev/education/springmini/Router.java) joins the prefix of `@RequestMapping` and the path of each method annotation into a route. [`Route`](src/springboot-mini/dev/education/springmini/Route.java) turns each into a regular expression: a part in braces, as in `@GetMapping("/{id}")` of `CatalogController`, matches any text without a slash and is given to the parameter annotated `@PathVariable("id")`. `@RequestParam` reads the query string for a `GET` and the form in the body for the other methods. Text is converted to `String`, `long`, `int`, `boolean`, `BigDecimal` or an enum. `@ResponseStatus(201)` replaces the status of the answer. A request body is read up to 65,536 bytes.

Paths that do not begin with `/api` are files of the folder `web`, served by [`StaticFiles`](src/springboot-mini/dev/education/springmini/StaticFiles.java). The path is resolved and normalized, and a result outside that folder is answered with 404, so `/../Build.java` shows nothing.

What an exception becomes is decided in one place, [`ApiExceptionAdvice`](src/app/ecommerce/ApiExceptionAdvice.java), by methods annotated with `@ExceptionHandler`:

| What happened | Exception | Status |
| --- | --- | --- |
| A rule refuses the request, or a value is missing or no number | `IllegalArgumentException` | 400, with the message |
| The payment is declined | `PaymentDeclinedException` | 402, with the message |
| The database refuses: a stale version, a duplicate SKU or e-mail address | `PersistenceException` | 409, with a fixed text |
| No route for the method and path | none | 404 |
| Anything else | any other | 500 with the text "Internal server error"; the stack trace goes to the console of the server, not to the browser |

## Checkout

[`CheckoutService.checkout`](src/app/ecommerce/CheckoutService.java) does these things in this order:

1. Refuses a quantity below 1 or above 25.
2. Reads the customer and the product; refuses if either does not exist or the product is deactivated.
3. Refuses if the stock is less than the quantity.
4. Works out the subtotal, price times quantity, and the shipping: free for a `GOLD` customer or a subtotal of 75.00 or more, otherwise 14.90 for `EXPRESS` and 6.90 for any other method.
5. Inserts the order.
6. Inserts the order line, with the id of the order and a copy of SKU, name and price.
7. Updates the product with the lower stock; the update carries the version check.
8. Asks the `PaymentGateway` to capture the total.
9. Returns the order with its line.

Steps 1 to 3 refuse before anything is written. The payment is last, so that no money is taken for an order that could not be stored: a failure in steps 5 to 7 never reaches step 8. And if step 8 fails, steps 5 to 7 have already been written, and only the transaction around the method can take them back.

```java
OrderLine line = orders.save(new OrderLine(null, order.id(), product.id(), product.sku(), product.name(),
        product.price(), quantity, subtotal));
catalog.save(product.withStock(product.stock() - quantity));
// Last, so that no money is taken for an order that could not be stored. If the payment
// is declined, the exception leaves this method and the three writes above are rolled back.
payments.capture(order.total());
```

The amounts are worked out here, on the server, from the stored price. The Sales page shows a preview that its script calculates, but the request carries only the ids, the quantity and the shipping method. A browser can be made to send anything; a price sent by it would be a price chosen by the customer.

[`CardSimulator`](src/app/ecommerce/CardSimulator.java) stands in for a payment provider. It has one rule, there so that a decline can be produced on purpose: it throws `PaymentDeclinedException` for an amount above 500.00.

## The Mini Version Next to the Real One

The two libraries were written to be read. This section puts them next to what you will find in a project at work: Spring Boot 3 and Jakarta Persistence, which Spring Boot uses through Hibernate. The code of the real frameworks below is not built by this course, since that needs their JAR files; everything else on this page is.

### The Same Checkout in Spring Boot

```java
@Service
public class CheckoutService {
    private final ProductRepository products;
    private final OrderRepository orders;
    private final PaymentGateway payments;

    public CheckoutService(ProductRepository products, OrderRepository orders, PaymentGateway payments) {
        this.products = products;
        this.orders = orders;
        this.payments = payments;
    }

    @Transactional
    public PurchaseOrder checkout(long customerId, long productId, int quantity, String shippingMethod) {
        Product product = products.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        // the same rules and amounts as in this unit
        PurchaseOrder order = orders.save(new PurchaseOrder(customerId, product, quantity, shippingMethod));
        product.setStock(product.getStock() - quantity);
        payments.capture(order.getTotal());
        return order;
    }
}
```

```java
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final CheckoutService checkout;

    public OrderController(CheckoutService checkout) {
        this.checkout = checkout;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrder checkout(@RequestParam long customerId, @RequestParam long productId,
            @RequestParam int quantity, @RequestParam String shippingMethod) {
        return checkout.checkout(customerId, productId, quantity, shippingMethod);
    }
}
```

You can read this now. The constructor is how the service gets its three collaborators, `@Transactional` means a proxy that commits or rolls back around the method, and the mapping annotations are a route. What differs:

| | `springboot-mini` | Spring Boot |
| --- | --- | --- |
| Finding the beans | The classes are listed in `EcommerceApplication.BEANS`. | Component scanning: every class with `@Component`, `@Service`, `@Repository` or `@RestController` in the package of the `@SpringBootApplication` class and below it is found. |
| Ready-made beans | The application declares `Database` and `TransactionManager` in a `@Configuration` class. | Auto-configuration: with a database driver on the class path, Spring Boot creates the connection pool, the transaction manager and the JSON converter itself, from the entries in `application.properties`. |
| The proxy | A JDK proxy; the bean must have an interface. | By default a subclass generated at run time, so `OrderController` can ask for `CheckoutService` itself. A call from inside the class still does not pass the proxy, as in trap 7. |
| What rolls back | A `RuntimeException`. | A `RuntimeException` or an `Error`. A checked exception commits, unless the annotation says `rollbackFor`. Developers are caught by this. |
| Answers | The controller returns an `HttpResponse`, and the class `Json` writes the text by hand. | The controller returns an object, and the Jackson library writes the JSON. `@RequestBody` turns a JSON request into an object the same way. |
| Parameter names | `@RequestParam("quantity")` | `@RequestParam int quantity` is enough: the name is taken from the parameter, which needs the compiler option `-parameters`. Spring Boot's build files set it. |
| Errors | `@ControllerAdvice` with `@ExceptionHandler` methods that return an `HttpResponse`. | The same two annotations, usually as `@RestControllerAdvice`, returning an object or a `ProblemDetail`. |
| Server | The `HttpServer` of the JDK. | An embedded Tomcat. One virtual thread for each request since Spring Boot 3.2, with `spring.threads.virtual.enabled=true`. |
| Start | `MiniApplication.run(EcommerceApplication.class, port, ...)` | `SpringApplication.run(EcommerceApplication.class, args)` |

### The Same Product in Jakarta Persistence

```java
@Entity
@Table(name = "PRODUCT")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 24, unique = true, nullable = false)
    private String sku;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "CATEGORY_ID")
    private Category category;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal price;

    private int stock;

    @Version
    private int version;

    protected Product() {
    }

    // constructor, getters, setStock
}
```

```java
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);
}
```

The annotations have the names you know, from the package `jakarta.persistence`. What differs:

| | `jpa-mini` | Jakarta Persistence with Hibernate |
| --- | --- | --- |
| Entities | Records. To change one, you make a copy and call `update`. | Classes with a constructor without parameters and fields that can be set. A record cannot be an entity: the framework creates the object first and fills it afterwards, and it replaces lazy relationships by generated subclasses. |
| Saving a change | `catalog.save(product.withStock(...))` sends the `UPDATE`. | No call at all. Inside a transaction the framework remembers every entity it has read and compares it with its first state at commit: `product.setStock(...)` in the checkout above is the whole update. This is called dirty checking, and the memory is the persistence context. |
| Relationships | The record holds the key, `Long categoryId`. | The entity holds the other object, `Category category`. |
| Lazy loading | A `LazyList` that runs its query at first use, with a connection of its own if need be. | A proxy that needs the persistence context it came from. Touched after the transaction has ended, it throws `LazyInitializationException`. The N+1 problem is the same; the cure is `JOIN FETCH` or an entity graph. |
| Columns that may be empty | A column is `NOT NULL` unless `@Column(nullable = true)` says otherwise. | The other way round: nullable unless `nullable = false`. |
| Queries | `findAll`, `findById`, `findBy` one component. | The query language JPQL, and in Spring Data a repository interface without an implementation: `findBySku` is turned into a query from its name. |
| Version conflict | `PersistenceException` with the text "Optimistic update failed". | `OptimisticLockException`, which Spring wraps into `ObjectOptimisticLockingFailureException`. The `WHERE ... AND VERSION = ?` is the same. |
| Tables | `createTables` sends `CREATE TABLE IF NOT EXISTS` at every start. | The framework can create tables too, with `spring.jpa.hibernate.ddl-auto`, which is for trying things out. A real project keeps numbered SQL scripts and lets Flyway or Liquibase apply them. |
| Connections | A new connection for each transaction. | A pool of open connections, HikariCP in Spring Boot, because opening one costs more than most statements. |
| Seeing the SQL | `Database.onSql(listener)` | `spring.jpa.show-sql=true`, or the log of Hibernate. |

What the real frameworks add is breadth: every database, every corner case, thirty years of them. The ideas are the ones you have now run and tested in eighteen hundred lines.

## Traps

Each trap is a file in [`traps/`](traps) that states at its top what must happen; the corrected version is next to it. Run one with `java -cp h2-2.4.240.jar traps/Trap01.java`. Traps 7 to 9 are about the mechanisms under the two libraries and need only the JDK: `java traps/Trap07.java`.

**Trap 1: column 0.**

```java
rows.next();
System.out.println(rows.getString(0));
```

```text
org.h2.jdbc.JdbcSQLDataException: Invalid value "0" for parameter "columnIndex"
```

Columns of a result set and placeholders of a prepared statement are counted from 1, unlike everything else in Java. Fix: `getString(1)`, or the name of the column.

**Trap 2: reading before `next()`.**

```java
try (Statement statement = connection.createStatement();
        ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT WHERE ID = 1")) {
    System.out.println(rows.getInt("STOCK"));
}
```

```text
org.h2.jdbc.JdbcSQLNonTransientException: No data is available
```

A result set starts before its first row, also when the query can return one row only. Fix: `if (rows.next())` around the reading; the `else` is the case that no row was found.

**Trap 3: a name with an apostrophe.**

```java
String name = "Maeve O'Brien";
int rows = statement.executeUpdate("INSERT INTO CUSTOMER VALUES (1, '" + name + "')");
```

```text
org.h2.jdbc.JdbcSQLSyntaxErrorException: Syntax error in SQL statement "INSERT INTO CUSTOMER VALUES (1, 'Maeve O'Brien[*]')"
```

A harmless customer is enough to break glued SQL; a hostile one rewrites it. Fix: `VALUES (1, ?)` and `setString(1, name)`.

**Trap 4: auto-commit off, and no commit.**

```java
connection.setAutoCommit(false);
try (Statement statement = connection.createStatement()) {
    System.out.println("rows inserted: " + statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)"));
}
```

```text
rows inserted: 1
rows found later: 0
```

The insert reports one row, and it is true: the row was there, provisionally. The connection was closed without a commit, and H2 rolled the transaction back. Fix: `connection.commit()` after the last statement.

**Trap 5: one connection for each table.**

```java
first.executeUpdate("INSERT INTO ORDER_LINE VALUES (1, 8)");
orders.commit();
second.executeUpdate("UPDATE PRODUCT SET STOCK = STOCK - 8 WHERE ID = 1");
stock.commit();
```

```text
sale failed, everything rolled back
order lines stored: 1
```

Both connections have auto-commit off, and the `catch` block rolls both back, yet the order line stays. `orders` and `stock` are two connections and so two transactions; the first was committed before the second failed. Fix: both statements on one connection, one commit at the end. This is why `Database` keeps one session for the thread instead of letting each repository open a connection.

**Trap 6: a result set returned from its try block.**

```java
static ResultSet products(Connection connection) throws SQLException {
    try (Statement statement = connection.createStatement()) {
        return statement.executeQuery("SELECT NAME FROM PRODUCT ORDER BY ID");
    }
}
```

```text
org.h2.jdbc.JdbcSQLNonTransientException: The object is already closed
```

The statement is closed when the method returns, and its result set with it. A result set is a cursor into the database and no collection. Fix: read the rows into a `List` inside the block and return the list, as `Session.findAll` does.

**Trap 7: a transactional method called from its own class.**

```java
@Override
public void placeAll(String... items) {
    for (String item : items) {
        this.place(item);
    }
}
```

```text
  stored pen
  stored ink
```

The proxy of this file prints `begin` and `commit` around `place`. Called through `placeAll`, nothing is printed around it: `this` is the object behind the proxy. Fix: let another bean call `place`, or give the object a reference to its own proxy, as the corrected file does. Spring has the same behaviour and the same two cures.

**Trap 8: asking for the class of a bean that has a proxy.**

```java
OrderService orders = (OrderService) bean;
```

```text
java.lang.ClassCastException: class $Proxy0 cannot be cast to class Trap08$OrderService
```

Fix: the interface, `Orders orders = (Orders) bean`. In the container the same mistake is a constructor parameter of the type `CheckoutService`; with a real `CheckoutService` behind a proxy, only `CheckoutOperations` can be asked for.

**Trap 9: work handed to another thread inside a transaction.**

```java
CONNECTION.set("connection 1");
try {
    System.out.println(save("pen"));
    Thread helper = Thread.ofVirtual().start(() -> System.out.println(save("ink")));
    helper.join();
```

```text
pen on connection 1
ink on null
```

`CONNECTION` is a `ThreadLocal`, as the session in `Database` is. The other thread has no value: in the application its writes would run on a connection of their own, outside the transaction, and stay when the transaction rolls back. A parallel stream inside a `@Transactional` method does the same. Fix: keep the writes of one transaction on the thread that began it.

## Worked Trace

The two sales of [`ApplicationTest`](test/ecommerce/ApplicationTest.java), statement by statement. The customer is the one the test registered, with the tier `STANDARD`; product 1 is the Java 21 Field Guide at 44.90, with 18 in stock at version 0.

### A Sale That Commits

The browser, or the test, sends `POST /api/orders` with the form `customerId=3&productId=1&quantity=1&shippingMethod=EXPRESS`.

| Step | Where | What happens | `PURCHASE_ORDER` | `ORDER_LINE` | `PRODUCT` 1 |
| --- | --- | --- | --- | --- | --- |
| 1 | `Router` | Finds the route, converts the four values, calls `OrderController.checkout`. | empty | empty | stock 18, version 0 |
| 2 | proxy | `checkout` is `@Transactional`: `Database.transaction` opens a connection and switches auto-commit off. | | | |
| 3 | `CheckoutService` | Rules pass. Subtotal 44.90, shipping 14.90, total 59.80. | | | |
| 4 | `orders.save(order)` | `INSERT INTO PURCHASE_ORDER`; the database generates id 1. | row 1, provisional | | |
| 5 | `orders.save(line)` | `INSERT INTO ORDER_LINE` with `ORDER_ID` 1. | | row 1, provisional | |
| 6 | `catalog.save(product)` | `UPDATE PRODUCT ... WHERE ID = 1 AND VERSION = 0`; one row changed. | | | stock 17, version 1, provisional |
| 7 | `payments.capture` | 59.80 is not above 500.00: nothing is thrown. | | | |
| 8 | `Database.transaction` | The method returned: `commit()`. | row 1 | row 1 | stock 17, version 1 |
| 9 | `OrderController` | Answers 201 with the order as JSON. | | | |

### The Declined Sale

The same request with `quantity=12` and `shippingMethod=STANDARD`. Twelve guides cost 538.80; the subtotal is above 75.00, so the shipping is free and the total is 538.80.

| Step | Where | What happens | `PURCHASE_ORDER` | `ORDER_LINE` | `PRODUCT` 1 |
| --- | --- | --- | --- | --- | --- |
| 1 to 3 | as before | Rules pass: 17 in stock, 12 wanted. | row 1 | row 1 | stock 17, version 1 |
| 4 | `orders.save(order)` | The database generates id 2. | rows 1 and 2 | | |
| 5 | `orders.save(line)` | Line 2 for order 2. | | rows 1 and 2 | |
| 6 | `catalog.save(product)` | Version 1 matches; one row changed. | | | stock 5, version 2 |
| 7 | `payments.capture` | 538.80 is above 500.00: `PaymentDeclinedException`. | | | |
| 8 | `Database.transaction` | The exception arrives in the `catch` block: `rollback()`, then it is thrown on. | row 1 | row 1 | stock 17, version 1 |
| 9 | `Router` | `ApiExceptionAdvice.declined` answers 402 with the message. | | | |

After step 6 the database holds, for this connection only, a second order, a second line and a stock of 5. A request of another customer at that moment sees one order and 17 guides. After step 8 it is as if steps 4 to 6 had never run, with one exception that the test turns into its proof. A generated id is not given back by a rollback. The test makes one more sale and requires its order to have the id 3: the id 2 was used, so the order row had really been inserted before it vanished.

Take the transaction away and run the test again: remove `@Transactional` from `checkout` in `CheckoutService` and its import, then `java Build.java test`. The test stops at the declined sale with `Failed: stock and version are as before the declined sale`. Each repository call was then a transaction of its own, committed at once, and the shop has an unpaid order and twelve guides fewer. Put the annotation back.

## The Browser Side

The folder [`web/`](web) holds five HTML pages, one stylesheet and one script, [`app.js`](web/app.js). No framework and no build step: the server sends the files as they are.

Each page names itself in `<body data-page="sales">`, and the last lines of the script start the function of that name. Every function does the same three things: it fetches JSON from the API with the helper `request`, builds table rows or list entries from it, and connects the forms of the page to the API. `request` turns an answer with an error status into an exception that carries the `error` text of the JSON, and the page shows that text. That is how "Payment declined: 538.80 is above the card limit of 500.00" reaches the screen.

Text from the server is put into the page with `textContent`, never as HTML, so a product named `<script>...` is shown as that text and not run.

The names of the form controls are the contract with the server: `<input name="quantity">` in `sales.html` is `@RequestParam("quantity")` in `OrderController`.

The [web primer](web-primer.md) is the lesson for this folder. It explains HTML, CSS and JavaScript from the lines of these files, to a Java developer who has written none of them, with the browser's developer tools open: six traps, ten questions, and a lab that puts a Cancel button for Lab 1 on the Orders page.

## Looking at the Tables

H2 brings a console that runs in the browser. While the application is running, open a second terminal in the folder `43-ecommerce`:

```sh
java -jar h2-2.4.240.jar
```

A browser page opens. Enter these values and connect:

| Setting | Value |
| --- | --- |
| JDBC URL | `jdbc:h2:./ecommerce;AUTO_SERVER=TRUE` |
| User name | `sa` |
| Password | leave it empty |

The URL is the one in `EcommerceConfiguration`. `AUTO_SERVER=TRUE` lets a second program open a database file that the first one has open. The path is relative, which is why the console must be started in the same folder as the application.

[`h2-console-practice.sql`](h2-console-practice.sql) is a set of statements to paste into the console, one group at a time: the five tables as they are, joins of products with categories and of orders with customers and lines, totals for each customer, and at the end a sale done by hand in a transaction and rolled back.

## Quiz

Fifteen questions: ten on JDBC and transactions, five on the mechanisms the two libraries are made of. They are written like the questions of the exam, and they are about what you will meet at work. Every question has a file in [`quiz/`](quiz) that states the result at its top; run questions 1 to 10 with `java -cp h2-2.4.240.jar quiz/Q01.java` and the others with `java quiz/Q11.java`. Decide on your answer first.

1. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q01 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
            try (ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT WHERE ID = 2")) {
                System.out.println(rows.next() ? rows.getInt(1) : -1);
            }
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM PRODUCT WHERE ID = 2")) {
                System.out.println(rows.next() ? rows.getInt(1) : -1);
            }
        }
    }
}
```

- [ ] A. `-1` and `-1`
- [ ] B. `-1` and `0`
- [ ] C. `0` and `0`
- [ ] D. `18` and `1`
- [ ] E. The first query throws an `SQLException`, because no row has the id 2.

<details><summary>Show answer</summary>

**B.**<br>
A. `COUNT(*)` always gives one row, so the second `next()` is `true`.<br>
B. A query that finds nothing gives a result without rows: the first `next()` is `false`. `COUNT(*)` gives exactly one row, which holds the number 0.<br>
C. The first result has no row at all. The 0 would need a row to be read from.<br>
D. Row 1 does not have the id 2.<br>
E. Finding no row is no error. The result is empty, and `next()` says so.

[Read more](#rows-are-read-through-a-cursor)
</details>

2. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Q02 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            int inserted = statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18), (2, 9), (3, 6)");
            int updated = statement.executeUpdate("UPDATE PRODUCT SET STOCK = 0 WHERE STOCK > 100");
            int deleted = statement.executeUpdate("DELETE FROM PRODUCT WHERE STOCK < 10");
            System.out.println(inserted + " " + updated + " " + deleted);
        }
    }
}
```

- [ ] A. `1 0 1`
- [ ] B. `1 1 1`
- [ ] C. `3 0 2`
- [ ] D. `3 -1 2`
- [ ] E. The `UPDATE` throws an `SQLException`, because it changes no row.

<details><summary>Show answer</summary>

**C.**<br>
A. `executeUpdate` returns the number of rows, not the number of statements.<br>
B. It is not a success flag either.<br>
C. Three rows inserted; no row has more than 100; two rows have less than 10.<br>
D. A statement that changes nothing returns 0.<br>
E. Changing no row is not an error. Only the number tells you; that is what the version check of this unit relies on.

[Read more](#statements-that-change-rows-return-a-count)
</details>

3. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q03 {
    private static final String URL = "jdbc:h2:mem:q03;DB_CLOSE_DELAY=-1";

    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
            System.out.println(connection.getAutoCommit());
        }
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
                Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM PRODUCT")) {
            rows.next();
            System.out.println(rows.getInt(1));
        }
    }
}
```

- [ ] A. `true` and `1`
- [ ] B. `true` and `0`
- [ ] C. `false` and `1`
- [ ] D. `false` and `0`
- [ ] E. The second connection throws an `SQLException`, because the table was never committed.

<details><summary>Show answer</summary>

**A.**<br>
A. A new connection is in auto-commit mode: every statement is committed as soon as it has run. The row is there for every later connection.<br>
B. Nothing is lost: with auto-commit on, there is nothing left to commit when the connection closes.<br>
C. Auto-commit is on until the program switches it off.<br>
D. Auto-commit is on, and the row is stored.<br>
E. Both statements were committed at once.

[Read more](#a-transaction-is-one-connection-with-auto-commit-off)
</details>

4. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q04 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            connection.setAutoCommit(false);
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (2, 9)");
            connection.rollback();
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (3, 6)");
            connection.commit();
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (4, 1)");
            connection.rollback();
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*), MAX(ID) FROM PRODUCT")) {
                rows.next();
                System.out.println(rows.getInt(1) + " " + rows.getLong(2));
            }
        }
    }
}
```

- [ ] A. `0 0`
- [ ] B. `1 3`
- [ ] C. `2 4`
- [ ] D. `3 3`
- [ ] E. `4 4`

<details><summary>Show answer</summary>

**B.**<br>
A. The commit made row 3 permanent; the last rollback cannot take it back.<br>
B. The first rollback takes back rows 1 and 2. Row 3 is committed. The second rollback takes back row 4 only: a rollback reaches as far as the last commit or rollback.<br>
C. Row 4 was rolled back, and so were rows 1 and 2.<br>
D. Rows 1 and 2 were never committed.<br>
E. With auto-commit off, nothing stays unless `commit()` is called.

[Read more](#a-transaction-is-one-connection-with-auto-commit-off)
</details>

5. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q05 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, NAME VARCHAR(60), STOCK INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 'Field Guide', 18), (2, 'Notebook', 9)");
            }
            String sql = "SELECT NAME FROM PRODUCT WHERE STOCK > ? AND ID <> ? ORDER BY ID";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(2, 1);
                statement.setInt(1, 5);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        System.out.print(rows.getString(1) + ";");
                    }
                }
                statement.setLong(2, 7);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        System.out.print(rows.getString(1) + ";");
                    }
                }
            }
            System.out.println();
        }
    }
}
```

- [ ] A. `Notebook;`
- [ ] B. `Field Guide;Notebook;`
- [ ] C. `Notebook;Field Guide;Notebook;`
- [ ] D. `Field Guide;Field Guide;Notebook;`
- [ ] E. The second `executeQuery` throws an `SQLException`, because the first placeholder was not set again.

<details><summary>Show answer</summary>

**C.**<br>
A. The statement runs a second time and prints two more names.<br>
B. That is the second run alone.<br>
C. Placeholders are numbered from 1 in the order of the question marks, and may be set in any order: stock above 5 and id other than 1 gives the notebook. A placeholder keeps its value until it is set again, so the second run asks for stock above 5 and id other than 7: both products.<br>
D. In the first run the id 1 is excluded, not required.<br>
E. A value stays bound for later runs.

[Read more](#values-are-bound-never-glued)
</details>

6. What is the result?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Q06 {
    static int stock(Connection connection, long id) {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT WHERE ID = " + id)) {
            return rows.next() ? rows.getInt(1) : 0;
        } catch (RuntimeException exception) {
            return -1;
        }
    }

    public static void main(String[] args) throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            System.out.println(stock(connection, 1));
        }
    }
}
```

- [ ] A. `0`
- [ ] B. `-1`
- [ ] C. An `SQLException` is thrown, because the table `PRODUCT` does not exist.
- [ ] D. It does not compile, because a `long` cannot be joined to an SQL text.
- [ ] E. It does not compile, because `stock` neither catches nor declares `SQLException`.

<details><summary>Show answer</summary>

**E.**<br>
A. The code does not compile, so nothing is printed.<br>
B. The code does not compile.<br>
C. That is what would happen if `stock` declared `throws SQLException`: the table is missing. But the compiler stops first.<br>
D. Joining a number is legal Java, and harmless for a `long`. The danger is in joining text.<br>
E. `SQLException` is a checked exception and no `RuntimeException`. `createStatement`, `executeQuery`, `next`, `getInt` and the closing of both resources can throw it, and the `catch` here does not catch it.

[Read more](#every-call-can-throw-sqlexception)
</details>

7. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q07 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "")) {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER, VERSION INTEGER)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18, 0)");
            }
            String sql = "UPDATE PRODUCT SET STOCK = ?, VERSION = VERSION + 1 WHERE ID = 1 AND VERSION = ?";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, 15);
                statement.setInt(2, 0);
                int first = statement.executeUpdate();
                statement.setInt(1, 13);
                int second = statement.executeUpdate();
                statement.setInt(2, 1);
                int third = statement.executeUpdate();
                System.out.print(first + " " + second + " " + third + " ");
            }
            try (Statement statement = connection.createStatement();
                    ResultSet rows = statement.executeQuery("SELECT STOCK, VERSION FROM PRODUCT")) {
                rows.next();
                System.out.println(rows.getInt(1) + " " + rows.getInt(2));
            }
        }
    }
}
```

- [ ] A. `1 1 1 13 3`
- [ ] B. `1 0 1 13 2`
- [ ] C. `1 0 0 15 1`
- [ ] D. `1 1 0 13 2`
- [ ] E. The second `executeUpdate` throws an `SQLException`, because the version is stale.

<details><summary>Show answer</summary>

**B.**<br>
A. The second update still asks for version 0, which the first update has replaced by 1.<br>
B. The first update finds version 0 and makes it 1. The second still asks for version 0 and changes no row. The third asks for version 1, stores 13 and makes the version 2.<br>
C. The third update asks for version 1, which is the stored one.<br>
D. The second update changes nothing; the third does.<br>
E. The database reports no error for an update that matches no row. The program has to look at the number, as `Session.update` does.

[Read more](#a-version-column-catches-the-lost-update)
</details>

8. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q08 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            connection.setAutoCommit(false);
            try {
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 18)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, 9)");
                statement.executeUpdate("INSERT INTO PRODUCT VALUES (2, 6)");
            } catch (SQLException exception) {
                System.out.print("failed ");
            } finally {
                connection.commit();
            }
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM PRODUCT")) {
                rows.next();
                System.out.println(rows.getInt(1));
            }
        }
    }
}
```

- [ ] A. `failed 0`
- [ ] B. `failed 1`
- [ ] C. `failed 2`
- [ ] D. `2`
- [ ] E. `3`

<details><summary>Show answer</summary>

**B.**<br>
A. A failed statement undoes itself only. The first insert is still part of the transaction, and the `finally` block commits it.<br>
B. The second insert breaks the primary key and throws; the third never runs. Nothing has rolled back the first insert, so the commit in `finally` makes it permanent: half of the work is stored.<br>
C. The third insert is skipped: the exception left the `try` block before it.<br>
D. The duplicate key throws, so `failed` is printed.<br>
E. Two rows cannot have the id 1.

[Read more](#a-transaction-is-one-connection-with-auto-commit-off)
</details>

9. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q09 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PURCHASE_ORDER"
                    + " (ID BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, TOTAL DECIMAL(12, 2))");
            connection.setAutoCommit(false);
            statement.executeUpdate("INSERT INTO PURCHASE_ORDER (TOTAL) VALUES (59.80)");
            connection.commit();
            statement.executeUpdate("INSERT INTO PURCHASE_ORDER (TOTAL) VALUES (538.80)");
            connection.rollback();
            statement.executeUpdate("INSERT INTO PURCHASE_ORDER (TOTAL) VALUES (19.40)", Statement.RETURN_GENERATED_KEYS);
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                System.out.print(keys.getLong(1) + " ");
            }
            connection.commit();
            try (ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM PURCHASE_ORDER")) {
                rows.next();
                System.out.println(rows.getInt(1));
            }
        }
    }
}
```

- [ ] A. `2 2`
- [ ] B. `2 3`
- [ ] C. `3 2`
- [ ] D. `3 3`
- [ ] E. `1 1`

<details><summary>Show answer</summary>

**C.**<br>
A. The number 2 was given to the order that was rolled back, and a number that was given out is not given again.<br>
B. Two rows are stored, and the last one has the id 3.<br>
C. A rollback takes back the row, not the number the database generated for it. The third insert gets the id 3, and the table holds two rows, with the ids 1 and 3. `ApplicationTest` uses exactly this gap as its proof that the declined order had been written.<br>
D. The second row was rolled back.<br>
E. The first row was committed before the rollback.

[Read more](#the-declined-sale)
</details>

10. What does this code print?

```java
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Q10 {
    public static void main(String[] args) throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:", "sa", "");
                Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE PRODUCT (ID BIGINT PRIMARY KEY, STOCK INTEGER)");
            statement.executeUpdate("INSERT INTO PRODUCT VALUES (1, NULL)");
            try (ResultSet rows = statement.executeQuery("SELECT STOCK FROM PRODUCT")) {
                rows.next();
                int stock = rows.getInt("STOCK");
                boolean missing = rows.wasNull();
                Integer boxed = rows.getObject("STOCK", Integer.class);
                System.out.println(stock + " " + missing + " " + boxed);
            }
        }
    }
}
```

- [ ] A. `0 true null`
- [ ] B. `0 false 0`
- [ ] C. `null true null`
- [ ] D. `-1 true null`
- [ ] E. `getInt` throws a `NullPointerException`.

<details><summary>Show answer</summary>

**A.**<br>
A. `getInt` returns a primitive and has no way to say "no value": it returns 0. `wasNull()` tells afterwards whether the column just read was SQL `NULL`. `getObject` with the wrapper class returns `null`.<br>
B. `wasNull()` is `true`, and `getObject` does not turn `NULL` into 0.<br>
C. An `int` cannot be `null`.<br>
D. The value for SQL `NULL` is 0, not -1.<br>
E. There is no unboxing here: `getInt` returns 0 for `NULL` without an exception.

[Read more](#rows-are-read-through-a-cursor)
</details>

11. What does this code print?

```java
import java.lang.reflect.Proxy;

public class Q11 {
    interface Stock {
        void take(int units);

        void takeTwice(int units);
    }

    static class Shelf implements Stock {
        @Override
        public void take(int units) {
            System.out.print("take" + units + " ");
        }

        @Override
        public void takeTwice(int units) {
            take(units);
            take(units);
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        Stock stock = (Stock) Proxy.newProxyInstance(Stock.class.getClassLoader(), new Class<?>[] {Stock.class},
                (proxy, method, arguments) -> {
                    System.out.print("[ ");
                    Object result = method.invoke(shelf, arguments);
                    System.out.print("] ");
                    return result;
                });
        stock.take(1);
        stock.takeTwice(2);
        System.out.println();
    }
}
```

- [ ] A. `take1 take2 take2`
- [ ] B. `[ take1 ] [ take2 take2 ]`
- [ ] C. `[ take1 ] [ [ take2 ] [ take2 ] ]`
- [ ] D. `[ take1 ] [ take2 ] [ take2 ]`
- [ ] E. A `ClassCastException` is thrown, because the proxy is not a `Shelf`.

<details><summary>Show answer</summary>

**B.**<br>
A. Both calls in `main` go to the proxy, so both are wrapped in brackets.<br>
B. Each call on `stock` passes the handler once. Inside `takeTwice`, `take(units)` means `this.take(units)`, and `this` is the `Shelf`: those two calls never see the handler.<br>
C. That would need the inner calls to go through the proxy. The `Shelf` does not know that a proxy exists.<br>
D. `takeTwice` is one call on the proxy, so there is one pair of brackets around both.<br>
E. The proxy is cast to `Stock`, the interface it implements. That is legal.

[Read more](#the-container-and-the-transactional-proxy)
</details>

12. What does this code print?

```java
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class Q12 {
    @interface Audited {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Stored {
        String table() default "ITEM";
    }

    @Audited
    @Stored
    record Item(String code) {
    }

    @Audited
    @Stored(table = "PARCEL")
    record Parcel(String code) {
    }

    public static void main(String[] args) {
        System.out.println(Item.class.isAnnotationPresent(Audited.class) + " "
                + Item.class.getAnnotation(Stored.class).table() + " "
                + Parcel.class.getAnnotation(Stored.class).table() + " "
                + Parcel.class.getAnnotations().length);
    }
}
```

- [ ] A. `true ITEM PARCEL 2`
- [ ] B. `false ITEM PARCEL 1`
- [ ] C. `false ITEM PARCEL 2`
- [ ] D. `true ITEM ITEM 2`
- [ ] E. A `NullPointerException` is thrown, because `Item` gives no value for `table`.

<details><summary>Show answer</summary>

**B.**<br>
A. `@Audited` has no `@Retention`, so it has the default, `CLASS`: it is in the class file and invisible to reflection.<br>
B. `@Audited` cannot be seen while the program runs. `@Stored` has `RUNTIME` retention: `Item` gets the default `ITEM`, `Parcel` its own value, and reflection finds one annotation on `Parcel`.<br>
C. `getAnnotations()` returns only what reflection can see: one annotation.<br>
D. `Parcel` names its table.<br>
E. An element with a default needs no value.

[Read more](#from-annotations-to-sql)
</details>

13. What does this code print?

```java
public class Q13 {
    static final ThreadLocal<String> SESSION = ThreadLocal.withInitial(() -> "none");

    public static void main(String[] args) throws InterruptedException {
        SESSION.set("main");
        Thread first = Thread.ofVirtual().start(() -> {
            System.out.print(SESSION.get() + " ");
            SESSION.set("first");
            System.out.print(SESSION.get() + " ");
        });
        first.join();
        Thread second = Thread.ofPlatform().start(() -> System.out.print(SESSION.get() + " "));
        second.join();
        SESSION.remove();
        System.out.println(SESSION.get());
    }
}
```

- [ ] A. `main first first main`
- [ ] B. `main first main main`
- [ ] C. `none first none main`
- [ ] D. `none first none none`
- [ ] E. `null first null null`

<details><summary>Show answer</summary>

**D.**<br>
A. Another thread never sees the value that `main` set.<br>
B. Each thread has a value of its own.<br>
C. `remove()` deletes the value of the main thread; the next `get()` creates the initial value again.<br>
D. A thread that has set nothing gets the initial value, `none`. What the first thread sets is seen by that thread only. After `remove()`, the main thread starts from the initial value too. This is why a transaction that is kept in a `ThreadLocal` belongs to one request and cannot follow work into another thread.<br>
E. `withInitial` gives a thread `none`, not `null`.

[Read more](#one-transaction-for-many-repositories)
</details>

14. What does this code print?

```java
import java.lang.reflect.Constructor;
import java.lang.reflect.RecordComponent;

public class Q14 {
    record Line(String sku, int quantity) {
        Line {
            if (quantity < 1) {
                throw new IllegalArgumentException("quantity");
            }
        }

        Line(String sku) {
            this(sku, 1);
        }
    }

    public static void main(String[] args) throws Exception {
        RecordComponent[] components = Line.class.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        for (int index = 0; index < components.length; index++) {
            types[index] = components[index].getType();
        }
        Constructor<Line> constructor = Line.class.getDeclaredConstructor(types);
        Line line = constructor.newInstance("KB-21", 3);
        System.out.println(components[1].getName() + " " + components[1].getAccessor().invoke(line) + " " + line);
    }
}
```

- [ ] A. `sku KB-21 Line[sku=KB-21, quantity=3]`
- [ ] B. `quantity 3 Line[sku=KB-21, quantity=3]`
- [ ] C. `quantity 1 Line[sku=KB-21, quantity=1]`
- [ ] D. A `NoSuchMethodException` is thrown, because the record has two constructors.
- [ ] E. It does not compile, because `newInstance` needs an `Object[]`.

<details><summary>Show answer</summary>

**B.**<br>
A. Arrays are counted from 0: `components[1]` is the second component.<br>
B. `getRecordComponents()` gives the components in the order of the declaration. Their types, in that order, are the parameter types of the canonical constructor, so the constructor is found and called with both values. This is how `EntityMetadata` turns a row into a record.<br>
C. The constructor found is the canonical one with two parameters, not the one that sets the quantity to 1.<br>
D. `getDeclaredConstructor` is asked for exactly the parameter types `String, int`; one constructor has them.<br>
E. `newInstance` takes varargs.

[Read more](#from-annotations-to-sql)
</details>

15. What does this code print?

```java
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class Q15 {
    public static void checkout(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity " + quantity);
        }
        System.out.print("sold ");
    }

    public static void main(String[] args) throws Exception {
        Method method = Q15.class.getMethod("checkout", int.class);
        try {
            method.invoke(null, 2);
            method.invoke(null, 0);
            System.out.print("done ");
        } catch (IllegalArgumentException exception) {
            System.out.println("refused: " + exception.getMessage());
        } catch (InvocationTargetException exception) {
            System.out.println("wrapped: " + exception.getCause().getMessage());
        }
    }
}
```

- [ ] A. `sold refused: quantity 0`
- [ ] B. `sold wrapped: quantity 0`
- [ ] C. `sold sold done`
- [ ] D. `wrapped: quantity 0`
- [ ] E. `sold wrapped: null`

<details><summary>Show answer</summary>

**B.**<br>
A. The exception of the called method does not arrive as itself.<br>
B. A method called by reflection that throws makes `invoke` throw an `InvocationTargetException` with the original exception as its cause. The first `catch` is for an `IllegalArgumentException` of `invoke` itself, such as a wrong number of arguments. Both libraries of this unit unwrap the cause and throw it on, so that the advice sees the real exception.<br>
C. The second call throws.<br>
D. The first call prints `sold` before the second fails.<br>
E. The cause is the `IllegalArgumentException` with its message.

[Read more](#the-container-and-the-transactional-proxy)
</details>

## Practice Lab

Two labs. The first is the daily work of an application developer: a new operation, with its rules, its transaction and its test. The second changes a library, which is how you learn that a framework is code that somebody wrote.

### Lab 1: Cancel an Order

Add the cancelling of an order. A cancelled order is marked as cancelled, its payment is given back, and the items return to the stock: three kinds of changes that must happen together or not at all.

1. In `PurchaseOrder`, write a method `cancelled()` that returns a copy with the status `CANCELLED` and the payment status `REFUNDED`. Leave the version as it is: the update raises it.
2. In `OrderRepository`, add `findById(long id)` and `update(PurchaseOrder order)`. Both are one line; `Repository` of `jpa-mini` has what they need.
3. Add `void refund(BigDecimal amount)` to `PaymentGateway`. In `CardSimulator` it accepts every amount.
4. Add `PurchaseOrder cancel(long orderId)` to `CheckoutOperations`. Before you go on: why must it be in the interface, and not only in `CheckoutService`?
5. Implement `cancel` in `CheckoutService` as a `@Transactional` method. An order that does not exist, and an order that is `SHIPPED` or already `CANCELLED`, is refused with an `IllegalArgumentException`.
6. Write the three changes in an order that keeps the refund from happening when a write fails: update the order, give the quantity of each line back to its product, refund last. A product that was deactivated after the sale gets its stock back too; `CatalogService.product` would refuse it, so read through `CatalogRepository`.
7. In `OrderController`, answer `POST /api/orders/{id}/cancel` with status 200 and the cancelled order as JSON.
8. Write a test class `CancelTest` in `test/ecommerce` that starts the application with a database in memory, as `ApplicationTest` does. Sell two notebooks, cancel the order, and require: status and payment status of the order, the stock back at 9, and the product at version 2. Then require that a second cancel of the same order is refused with 400 and changes no stock.
9. Prove the rollback. Write a class `RefusingGateway` in the test folder that implements `PaymentGateway`, takes every payment and throws `PaymentDeclinedException` for every refund. Start the application with a copy of `EcommerceApplication.BEANS` in which it replaces `CardSimulator`. Sell two notebooks, cancel, and require the status 402, an order that is still `PAID`, and a stock that is still 7.
10. Before you run the test of step 9: which version does the product have after the refused cancel, and which did it have just before the refund was asked for?

### Lab 2: A New Annotation for the Library

`springboot-mini` has no `PATCH`, the HTTP method for changing a part of something. Add it, and use it to change the price of a product.

1. In `springboot-mini`, write the annotation `@PatchMapping`, like `@PutMapping`. Which retention and which target must it have, and what happens with the default retention?
2. Add `PATCH` to the enum `RequestMethod`.
3. Make `Router.register` create a route for a method that carries the new annotation.
4. In `Product`, write `withPrice(BigDecimal)`.
5. In `CatalogService`, write `changePrice(long id, BigDecimal price)`. It refuses a price that is not positive or has more than two decimals, and stores the price with exactly two.
6. In `CatalogController`, answer `PATCH /api/products/{id}/price` with the changed product.
7. Add a method `patch` to the test helper `Shop`, if you want to write your test as the solution does.
8. Write `PriceTest`: sell one notebook, change its price to 13.5, and require the answer 200 with the price `13.50`.
9. In the same test, require that the order line of the earlier sale still shows 12.50, that a price of 0 and a price of 1.999 are refused with 400, and that `PUT` on the same path is answered with 404.
10. Before you run it: which version does the product have after the price change, and why does the stock in the answer say 8?

### The Model Solutions

Both are in [`solution/`](solution), which holds only the files they change or add, in the same folders as the application and the library. Try the labs before you open them. This command lays the solutions over a copy of the sources in `build/solution`, builds the copy and runs all five test classes:

```sh
java Build.java solution
```

Expected output:

```text
ok  annotations become the columns, keys and constraints of CREATE TABLE
ok  a record is inserted and read back, with generated id, enum and embedded record
ok  @Version lets the first update through and refuses the stale one
ok  the database refuses a missing parent and a second one-to-one partner
ok  a lazy list is read when it is first used, an eager one with its owner
ok  a transaction commits everything or, after an exception, nothing
JpaMiniTest passed
ok  the container creates each bean once and passes it to every constructor that asks for its type
ok  a missing bean, two candidates, a circle and a proxy without interface are refused at the start
ok  the proxy runs @Transactional methods in a transaction, and only calls that come through it
ok  requests reach controller methods with converted parameters, and exceptions become statuses
SpringMiniTest passed
ok  the five pages are served, and the first start filled the catalog
ok  a customer is registered, with the embedded address stored and read back
ok  checkout commits the order, its line and the new stock together
ok  a sale that breaks a rule is refused with 400 before anything is written
ok  a declined payment rolls back the order, its line and the stock that were already written
ok  wrong requests get 404, 400 or 409, never a stack trace
ok  stock is adjusted, a product is deactivated, and the dashboard counts follow
ok  an update from a stale version is rejected
ApplicationTest passed
ok  a cancelled order is marked, refunded and back in stock
ok  an order is cancelled once only
ok  a refused refund rolls back the cancelled order and the returned stock
CancelTest passed
ok  PATCH /api/products/{id}/price changes the price and nothing else
ok  a wrong price is refused with 400, and the route answers PATCH only
PriceTest passed
```

The folder `solution/web` belongs to the lab of the [web primer](web-primer.md), the Cancel button on the Orders page; the command above lays it over a copy of `web/` in `build/solution/web`, and the primer says how to start the application with it.

To run your own test classes with `java Build.java test`, add their names to the call of `test` in the `case "test"` of `Build.java`, as the `case "solution"` does.

## What Next

This is the last unit. The browser side of the application has a lesson of its own, the [web primer](web-primer.md), with a lab that continues Lab 1. If the exam is still ahead, the mock exams of [Unit 42](../42-exam-simulation/unit-42.md) are where to spend the last days before it. After it, create a project at start.spring.io with Spring Web, Spring Data JPA and H2, and write this application again with the real frameworks: you know now what each of their annotations has to do.
