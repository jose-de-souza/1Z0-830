# JDBC, H2, and Transactions

## Goal

This unit connects Java to a real file-backed H2 database. You will compile one Java program, watch it create two related tables, insert rows, query them with a join, update a row, and delete a row. You can then open the same database in H2's browser-based Console and execute SQL yourself.

JDBC stands for Java Database Connectivity. It is the standard Java API for sending SQL to a relational database and receiving results. H2 is a small relational database written in Java. It runs locally, needs no separate database server installation for this lesson, and stores this unit's data in files beside the source code.

## Run This Unit Independently

Open a terminal in this Unit 43 directory. The classpath is the list of locations where Java searches for classes. It must include the current directory and the H2 JAR at runtime.

**Windows PowerShell or Command Prompt** uses a semicolon between classpath entries:

```powershell
javac -cp h2-2.4.240.jar JdbcExample.java
java -cp ".;h2-2.4.240.jar" JdbcExample
```

**macOS or Ubuntu** uses a colon between classpath entries:

```sh
javac -cp h2-2.4.240.jar JdbcExample.java
java -cp ".:h2-2.4.240.jar" JdbcExample
```

The program creates `jdbc-lab.mv.db` in this directory. That file is the database. Keep it until you have inspected the rows in the H2 Console. Run `JdbcExample` again to recreate both tables and restore the sample data.

## Included Driver

This directory includes the official H2 JDBC driver: `h2-2.4.240.jar`.

- Version: `2.4.240`
- SHA-256: `29B70E427CC1C40CDC376283ADBB0CC62853073797BB5FE5761F81FE73D57CE0`
- Official H2 downloads: <https://h2database.com/html/download.html>

The JAR contains both the JDBC driver used by `JdbcExample` and the H2 Console server. Keep it in this directory so the commands below can find it.

## UML

```mermaid
classDiagram
	class JdbcExample {
		-URL: String
		-USER: String
		-PASSWORD: String
		+main(String[]) void
		-createSchema(Connection) void
		-createCustomerAndOrders(Connection) int
		-insertCustomer(Connection, String, String) int
		-insertOrder(Connection, int, String, BigDecimal, String) void
		-readOrders(Connection, int) void
		-updateOrder(Connection, int) void
		-deleteCancelledOrder(Connection, int) void
	}
	class Connection
	class PreparedStatement
	class ResultSet
	JdbcExample --> Connection
	JdbcExample --> PreparedStatement
	JdbcExample --> ResultSet
```

```mermaid
erDiagram
	CUSTOMER ||--o{ PURCHASE_ORDER : places
	CUSTOMER {
		BIGINT ID PK
		VARCHAR NAME
		VARCHAR EMAIL
	}
	PURCHASE_ORDER {
		BIGINT ID PK
		BIGINT CUSTOMER_ID FK
		VARCHAR ITEM_NAME
		DECIMAL TOTAL
		VARCHAR STATUS
	}
```

## What the Program Does

1. `DriverManager.getConnection` opens the database URL `jdbc:h2:./jdbc-lab;AUTO_SERVER=TRUE` with user `sa` and an empty password.
2. `createSchema` drops the child table before the parent table, then creates `CUSTOMER` and `PURCHASE_ORDER` with a foreign-key relationship.
3. `createCustomerAndOrders` disables auto-commit. It inserts Ada into `CUSTOMER`, reads the generated numeric ID, and passes that ID into two `PURCHASE_ORDER` inserts.
4. `commit` makes all three inserts durable together. If any insert fails, `rollback` removes every change made by that transaction.
5. `readOrders` uses `INNER JOIN` to combine each order with its customer's name. Each `ResultSet.next()` call moves to one database row before Java reads its columns.
6. `updateOrder` changes the `NEW` order to `PAID`.
7. `deleteCancelledOrder` removes the cancelled order while retaining the customer and the paid order.
8. Try-with-resources closes every statement, result set, and connection after its work finishes.

## Java-to-Database Data Flow

The Java string `"Ada Lovelace"` flows into `statement.setString(1, name)`, then into the first `?` placeholder in an `INSERT` statement, then into the `CUSTOMER.NAME` column. H2 generates the customer ID. Java reads that key from `getGeneratedKeys()` and sends it through `setInt(1, customerId)` into `PURCHASE_ORDER.CUSTOMER_ID`.

The flow reverses during a query. H2 evaluates the join and returns rows. `ResultSet` exposes one row at a time. Calls such as `rows.getString("NAME")` and `rows.getBigDecimal("TOTAL")` move column values into Java values, which `printf` turns into console text.

Use `PreparedStatement` whenever data comes from a variable. The `?` placeholders are not string concatenation. The JDBC driver sends SQL structure and parameter values separately, which avoids quoting mistakes and prevents SQL injection.

## Open the H2 Console

First run `JdbcExample` once. Then, from this directory, start the H2 web Console in a separate terminal.

**Windows:**

```powershell
java -cp h2-2.4.240.jar org.h2.tools.Server -web -webPort 8082
```

**macOS or Ubuntu:**

```sh
java -cp h2-2.4.240.jar org.h2.tools.Server -web -webPort 8082
```

Keep that terminal open. In a browser, open <http://localhost:8082>. On the H2 login page, enter:

| Field | Value |
| --- | --- |
| JDBC URL | `jdbc:h2:./jdbc-lab;AUTO_SERVER=TRUE` |
| User Name | `sa` |
| Password | leave blank |

Choose **Connect**. The Console's SQL editor is now connected to the same `jdbc-lab` files used by Java. Stop the Console with `Ctrl+C` in its terminal when finished. `AUTO_SERVER=TRUE` allows the Java program and Console to coordinate access to the local database.

## H2 SQL Crash Course

SQL is a language for describing work on tables. Keywords are conventionally written in uppercase, but H2 accepts lowercase too. End each statement with `;` in the Console.

### Read Rows with `SELECT`

```sql
SELECT *
FROM CUSTOMER;

SELECT C.NAME, O.ITEM_NAME, O.TOTAL, O.STATUS
FROM CUSTOMER C
INNER JOIN PURCHASE_ORDER O ON O.CUSTOMER_ID = C.ID
WHERE O.STATUS = 'PAID'
ORDER BY O.TOTAL DESC;
```

`C` and `O` are short aliases for table names. `INNER JOIN` keeps only rows where the foreign key `O.CUSTOMER_ID` matches `C.ID`. `WHERE` removes nonmatching rows, and `ORDER BY` arranges the final output.

### Create Rows with `INSERT`

```sql
INSERT INTO CUSTOMER (NAME, EMAIL)
VALUES ('Grace Hopper', 'grace@example.test');

INSERT INTO PURCHASE_ORDER (CUSTOMER_ID, ITEM_NAME, TOTAL, STATUS)
SELECT ID, 'SQL Practice Card', 9.99, 'NEW'
FROM CUSTOMER
WHERE EMAIL = 'grace@example.test';
```

The first statement creates a parent row. The second finds Grace's generated ID and uses it as the child row's `CUSTOMER_ID`. This preserves the foreign-key relationship without guessing an ID.

### Change Rows with `UPDATE`

```sql
UPDATE PURCHASE_ORDER
SET STATUS = 'PAID'
WHERE ITEM_NAME = 'SQL Practice Card';
```

`UPDATE` changes every row selected by its `WHERE` clause. Always run an equivalent `SELECT` first when working with important data. Omitting `WHERE` updates every row in the table.

### Remove Rows with `DELETE`

```sql
DELETE FROM PURCHASE_ORDER
WHERE ITEM_NAME = 'SQL Practice Card';

DELETE FROM CUSTOMER
WHERE EMAIL = 'grace@example.test';
```

Delete child rows before their parent when a foreign key points from the child to the parent. Otherwise H2 protects the relationship and rejects the parent deletion.

### Transactions in the Console

```sql
SET AUTOCOMMIT FALSE;

INSERT INTO CUSTOMER (NAME, EMAIL)
VALUES ('Temporary Student', 'temporary@example.test');

ROLLBACK;
SET AUTOCOMMIT TRUE;
```

With auto-commit disabled, the insert is pending rather than durable. `ROLLBACK` removes the pending insert. Replace `ROLLBACK` with `COMMIT` to make it durable. This is the same all-or-nothing idea demonstrated in Java's `createCustomerAndOrders` method.

## Practice Script

The file [h2-console-practice.sql](h2-console-practice.sql) contains the same multi-table CRUD sequence in ready-to-paste form. Run the Java program first, connect the Console, then paste one statement or one logical group at a time. Run the `SELECT` queries after each change to observe the table state.

## Connection Lifecycle

`DriverManager.getConnection` or a `DataSource` obtains a `Connection`. Use try-with-resources so connections, statements, and result sets close in reverse order. A `Connection` normally begins with auto-commit enabled, meaning each completed statement is its own transaction. Setting `setAutoCommit(false)` begins explicit transaction management: call `commit()` to make all intended changes durable or `rollback()` on failure. Restore expected connection state before returning a pooled connection.

`Statement` executes fixed SQL. `PreparedStatement` binds parameter values with setters and should be preferred for variable input: placeholders keep values separate from SQL syntax and avoid injection created by string concatenation. `executeQuery` returns a `ResultSet` for queries; `executeUpdate` returns an affected-row count for data changes; `execute` supports either kind and requires checking the result. Read each `ResultSet` row by advancing `next()` before getting columns.

`SQLException` is checked and includes SQL state, vendor code, and chained exceptions. Do not silently swallow it; preserve context, roll back an explicit transaction when appropriate, and let a higher layer decide on retry behavior. Transactions provide atomicity but isolation level controls which concurrent effects can be observed. Higher isolation can prevent anomalies at a cost in locking or concurrency.

## Project: H2 Inventory Monitor

Extend this H2 lab with `PRODUCT` and `STOCK_MOVEMENT` tables.

- Add products with a unique SKU and starting quantity.
- Record stock-in and stock-out movements in one transaction.
- Reject a stock-out transaction that would make quantity negative.
- Join products and movements in a report.
- Inspect the same tables in the H2 Console.

Test the monitor with one successful stock-in, one rejected stock-out with rollback, and one joined report.

## Test Your Understanding

1. Identify source, intermediate operations, and terminal operation in a stream pipeline.
2. Explain why `Optional.get()` is risky without a presence check.
3. Distinguish `Period` from `Duration`.
4. Explain what `Future.get()` guarantees about a submitted task.
5. Trace a JDBC value from `setString` to a `?` placeholder and then back through a `ResultSet` getter.

<details>
<summary>Show answers</summary>


1. Source collection, transformations such as filter/map, terminal such as findFirst. [Read more](../25-stream-pipelines/unit-25.md#vocabulary-and-purpose) 2. An empty Optional throws. [Read more](../26-collectors-and-optional/unit-26.md#optional-consumption-and-transformation) 3. Period is date-based; Duration is time-based. [Read more](../27-date-time/unit-27.md#period-and-duration) 4. It waits and returns or reports task failure. [Read more](../33-executors-and-synchronization/unit-33.md#future-states-and-failures) 5. Java value to bound SQL parameter, stored column, query column, Java value. [Read more](#java-to-database-data-flow)

</details>

## Reading the Example

Read `main` in execution order and follow the connection into each helper method. For every `PreparedStatement`, identify the SQL text, the value assigned to each placeholder, and whether the operation creates, reads, updates, or deletes data. For every `ResultSet`, remember that `next()` moves to a row before you read a column.

For data flow, trace Java values through `setString`, `setInt`, and `setBigDecimal` into `?` placeholders. Then trace queried columns from `ResultSet` getters back into Java output. For transaction flow, draw one box around the operations between `setAutoCommit(false)` and `commit`; `rollback` is the alternate path that removes all changes inside that box.

## First Mental Model

JDBC sends Java data to a database and receives database data back. A transaction groups changes so they can succeed together with commit or be undone with rollback. In this unit, the customer is the parent row and each purchase order is a child row connected to that parent by `CUSTOMER_ID`.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| JDBC | Java API for connecting to and querying databases. |
| JAR | A packaged Java library; this unit includes the H2 driver JAR. |
| transaction | Database changes that commit together or roll back together. |
| prepared statement | SQL with `?` placeholders whose values are bound separately. |
| result set | Cursor-like JDBC object that exposes query rows one at a time. |
| foreign key | A child-table column that refers to a parent-table key. |

## Exam Traps

- `PreparedStatement` values are not quoted manually; binding handles them.
- A result set cursor begins before the first row.
- A commit is unnecessary for successful auto-commit statements but required for explicit transactions.
- Closing a connection can roll back uncommitted work depending on the driver, so do not rely on it as an intentional rollback strategy.
- `UPDATE` and `DELETE` without `WHERE` affect every row in their table.

## Quiz

1. Which object is preferred for user-provided SQL values? 

   - [ ] A. `Statement` string concatenation 
   - [ ] B. `PreparedStatement` 
   - [ ] C. `ResultSet` 
   - [ ] D. `Driver`

<details>
<summary>Show answer</summary>

B.

[Read more](#java-to-database-data-flow)

</details>

<br>

2. Choose two. With auto-commit disabled, code normally 

   - [ ] A. calls `commit` after success, 
   - [ ] B. calls `rollback` after failure, 
   - [ ] C. gets a result set before calling `next`, 
   - [ ] D. assumes closing is a deliberate commit

<details>
<summary>Show answer</summary>


A and B.

[Read more](#connection-lifecycle)

</details>

<br>

3. What does `executeUpdate` return? 

   - [ ] A. a `ResultSet` 
   - [ ] B. affected-row count 
   - [ ] C. a Connection 
   - [ ] D. a stream

<details>
<summary>Show answer</summary>

B.

[Read more](#connection-lifecycle)

</details>

## Debugging

- `ClassNotFoundException: org.h2.Driver`: include `h2-2.4.240.jar` on the classpath; Windows uses `;`, macOS/Ubuntu use `:`.
- H2 Console has no tables: run `JdbcExample` first, then connect with the same `jdbc:h2:./jdbc-lab;AUTO_SERVER=TRUE` URL.
- Port 8082 is busy: stop the other process or start H2 with `-webPort 8083`.
- Database lock or access issue: use the same URL with `AUTO_SERVER=TRUE` and close stale Console processes.
- An SQL update changes too many rows: run an equivalent `SELECT` first and check `WHERE` before executing the update.

## Practice Lab

**Challenge:** Add a third order inside the transaction and inspect it in H2 Console. Try a duplicate email. **Verify:** explain rollback and foreign-key data flow.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
