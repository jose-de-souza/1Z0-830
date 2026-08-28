[Index](../README.md)

# Try-With-Resources

## Goal

Try-with-resources gives deterministic cleanup to code that owns files, streams, database objects, sockets, and other closeable values. This unit develops `AutoCloseable`, resource declaration and reuse, initialization and reverse closure, partial initialization, primary and suppressed failures, and ownership tradeoffs through order export.

## First Mental Model

The try header transfers cleanup responsibility to Java. Resources initialize from left to right before the body and close from right to left after it, whether the body completes normally or abruptly.

Only one failure can propagate as primary. If the body already failed, close failures are attached as suppressed. If the body succeeded, the first close failure becomes primary and later close failures are suppressed on it.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| resource | An object whose lifecycle requires deterministic release. |
| `AutoCloseable` | The contract required for a try-with-resources value. |
| `Closeable` | An `AutoCloseable` subtype whose `close()` declares `IOException` and is expected to be idempotent. |
| resource specification | The parenthesized declarations or variable references after `try`. |
| ownership | Responsibility for closing a resource exactly once at the correct boundary. |
| reverse closure | Closing resources in reverse order of successful initialization. |
| primary exception | The failure propagated from a try-with-resources statement. |
| suppressed exception | A secondary close failure retained on the primary exception. |
| effectively final | A local variable assigned once even without the `final` modifier. |
| partial initialization | A header state where earlier resources succeeded before a later initializer failed. |
| idempotent close | A close operation safe to invoke more than once, though ownership should still be clear. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac --release 21 -Xlint:all *.java
java OrderResourceApplication
```

Expected output:

```text
open writer: daily.csv
write order: ORD-170
close writer: daily.csv
open session: warehouse
open writer: failed.csv
write order: ORD-171
close writer: failed.csv
close session: warehouse
body path primary: export body failed: ORD-171
body path suppressed: writer close failed: failed.csv
body path suppressed: session close failed: warehouse
open session: archive
open writer: archive.csv
write order: ORD-172
close writer: archive.csv
close session: archive
close path primary: writer close failed: archive.csv
close path suppressed: session close failed: archive
```

`ExportSession` and `OrderExportWriter` are closeable resources, `OrderExportService` owns their lifecycles, and the application distinguishes propagated primary failures from their suppressed close failures.

## Reading the Example

Trace each lifecycle independently:

1. `exportSuccessfully` creates `writer` before the try. Because the variable is effectively final, `try (writer)` may reuse it. The body writes, then Java closes the writer normally.
2. The body-failure path creates the session and writer left to right. Both initializers succeed before the body starts.
3. The writer verifies the session is open, writes the order, and the body throws `IOException`.
4. Java closes the writer first and session second. Both close methods print and throw.
5. The body exception remains primary. The writer close failure is suppressed first, followed by the session close failure, matching actual reverse close order.
6. The close-failure path body succeeds. The writer closes first and throws, becoming primary.
7. Java still attempts to close the session. Its failure is suppressed on the writer failure rather than replacing it.
8. The application reads `getSuppressed()` in stored order and prints every retained cleanup failure.

## Resource Mechanics

A resource type implements `java.lang.AutoCloseable`, whose `close()` may declare `Exception`. `java.io.Closeable` narrows that declaration to `IOException`. Try-with-resources accepts either contract and invokes `close()` automatically.

The resource specification can declare new local variables:

```java
try (var session = new ExportSession("warehouse", false);
        var writer = new OrderExportWriter("daily.csv", false)) {
    writer.write("ORD-170", session);
}
```

Resource variables declared in the header are implicitly final. Their scope includes later initializers in the same header, the body, and resource closing, but not following catches or finally blocks.

Since Java 9, an existing local variable or parameter may appear in the header when it is final or effectively final. The variable remains in scope afterward, but its resource is closed. Reassigning it before the try makes it ineligible for this concise form.

Resources initialize left to right. A later initializer can refer to an earlier resource. Closure happens in exact reverse order so wrappers and dependents release before resources they use.

If a later resource initializer throws, the body never begins. Java closes every earlier resource that initialized successfully. A resource whose constructor did not complete is not passed to `close()` by the try statement.

## Primary and Suppressed Failures

On normal body completion, Java closes resources in reverse order. If all closes succeed, the statement completes normally. If the first close attempted throws, that failure becomes primary; later close failures are attached to it.

On abrupt body completion by exception, Java retains the body exception as primary while closing every initialized resource. Every close failure is added with `addSuppressed()` in the order encountered.

`Throwable.getSuppressed()` returns an array, never null. Its order reflects calls to `addSuppressed`, which for automatic cleanup follows reverse closure. Suppressed failures are diagnostic and do not alter the primary exception's runtime type.

A cause and a suppressed exception represent different relationships. A cause records translation or one failure producing another. Suppressed exceptions record secondary failures intentionally retained while a different failure remains primary. Unit 16 developed causes.

Self-suppression is illegal: `exception.addSuppressed(exception)` throws `IllegalArgumentException`. Suppression can be disabled only through specialized `Throwable` construction, not by ordinary exception classes.

## Desugaring and `finally`

Try-with-resources behaves like carefully generated nested try/finally code that tracks a primary exception, closes resources in reverse order, and suppresses secondary failures. The precise translation is more complex than one simple finally block.

Manual code often loses the body failure when `close()` throws in `finally`. It may also skip closing an earlier resource after a later close fails. Try-with-resources preserves both failure priority and all close attempts.

A try-with-resources statement can also have catch and finally clauses. Automatic closing finishes before either runs. A catch therefore receives the final primary exception with suppressed failures already attached; an outer finally runs afterward.

Do not close the same owned resource again in a finally block. Redundant closure can duplicate effects, create extra failures, and obscure which layer owns cleanup.

## Compare Lifecycle Paths

| Body outcome | Close outcomes | Primary | Suppressed order |
| --- | --- | --- | --- |
| Success | All succeed | None | None |
| Throws X | All succeed | X | None |
| Throws X | Writer Y, then session Z | X | Y, Z |
| Success | Writer Y, then session Z | Y | Z |
| Later initializer throws X | Earlier close throws Y | X | Y |

| Resource form | Valid? | Key rule |
| --- | --- | --- |
| `try (var writer = new OrderExportWriter(...))` | Yes | Header variable is implicitly final |
| `var writer = ...; try (writer)` | Yes | Existing variable is effectively final |
| `var writer = ...; writer = ...; try (writer)` | No | Reassignment removes effective finality |
| `try (String text = "x")` | No | Resource type must implement `AutoCloseable` |

## Boundary and Failure Cases

A null resource expression is legal. If a resource variable contains null, Java does not call `close()` for it. Depending on null resources usually hides a construction defect; validate ownership assumptions explicitly.

If a resource constructor acquires an external handle and then throws before returning, try-with-resources cannot call `close()` on the nonexistent completed object. The constructor itself must release partially acquired internal state.

An `AutoCloseable.close()` implementation should release resources promptly and document whether repeat calls are safe. It should not generally throw `InterruptedException`; broad `Exception` declarations increase caller burden.

The resource variable cannot be reassigned, but the object can mutate. Closing changes resource state. Using an external resource variable after the try compiles but usually fails according to that resource's contract.

Wrapper resources commonly own the wrapped resource. Declaring both wrapper and wrapped stream in one header can be correct, but closing the wrapper often closes the underlying stream before Java closes it again. Prefer one clear owner unless independent closure is required.

Fields are not accepted directly as Java 9 reused resources because fields can change; copy a stable field reference into a final or effectively final local when appropriate. Ownership across fields often belongs at a larger lifecycle boundary.

Catch and finally execution occur after automatic closure. If a close failure changes which exception propagates, inspect suppressed exceptions before assuming the body was the source.

## Exam-Level Combinations

Analyze try-with-resources in six passes:

1. Evaluate resource initializers left to right and stop at the first failure.
2. Record exactly which resources completed construction.
3. Execute the body only if all initializers succeeded and record normal or abrupt completion.
4. Close completed resources right to left regardless of earlier close failures.
5. Choose the earliest body-or-close failure as primary and attach later close failures in occurrence order.
6. Run matching catch and finally clauses after automatic closure.

Given `try (A a = openA(); B b = openB())`, if `openB()` throws X and `a.close()` throws Y, X is primary and Y is suppressed. The body and `b.close()` never run.

Given three resources A, B, C and a successful body, closure order is C, B, A. If C and A throw while B succeeds, C is primary and A is its only suppressed exception.

Given an effectively final writer reused in `try (writer)`, assigning `writer = anotherWriter` anywhere after initialization and before the try makes the resource specification fail compilation. Merely invoking methods does not affect effective finality.

Given body exception X and a catch that throws Y, automatic closing and suppression onto X happen before the catch starts. Y then propagates from the catch unless an outer handler catches it; X is not automatically made Y's cause.

## Practical Design Tradeoffs

Acquire resources as late as practical and close them in the smallest complete ownership scope. `OrderExportService` owns sessions and writers because it knows when one export operation ends.

Resource order should reflect dependency order: create foundations before wrappers or dependents so reverse closure releases dependents first. This is why the writer follows the session in the header.

Do not hide suppressed failures when diagnosing production incidents. The primary failure explains the operation's main outcome, while suppressed close failures may reveal data flush, transaction, or connection problems.

Avoid resource classes that combine unrelated ownership. A service can coordinate several small resources while each class closes only what it directly acquired.

Try-with-resources solves deterministic closure, not retry, transaction compensation, or asynchronous cancellation. Those policies belong at surrounding application boundaries.

## Exam Traps

- Resources initialize left to right and close right to left.
- Only successfully initialized resources are closed by the statement.
- Header-declared resource variables are implicitly final.
- Existing resources must be final or effectively final.
- A body exception remains primary over close exceptions.
- With a successful body, the first close failure becomes primary.
- Later close failures are suppressed in the order they occur.
- Automatic closure completes before catch or finally executes.
- Causes and suppressed exceptions represent different failure relationships.
- A null resource is not closed and does not itself cause closure failure.

## Quiz

1. Which resource closes first in `try (A a = openA(); B b = openB())`?

   - [ ] A. `a`
   - [ ] B. `b`
   - [ ] C. Both simultaneously
   - [ ] D. Neither

<details>
<summary>Show answer</summary>

B. Successfully initialized resources close in reverse declaration order.

[Read more](#resource-mechanics)

</details>

<br>

2. The body throws X, then B close throws Y and A close throws Z. What propagates?

   - [ ] A. Z with X suppressed
   - [ ] B. X with Y then Z suppressed
   - [ ] C. Y with X and Z suppressed
   - [ ] D. Three independent exceptions

<details>
<summary>Show answer</summary>

B. The body failure remains primary, and reverse-order close failures are attached in occurrence order.

[Read more](#primary-and-suppressed-failures)

</details>

<br>

3. The body succeeds, then B close throws Y and A close throws Z. What propagates?

   - [ ] A. Y with Z suppressed
   - [ ] B. Z with Y suppressed
   - [ ] C. Nothing
   - [ ] D. A new `RuntimeException`

<details>
<summary>Show answer</summary>

A. The first close failure becomes primary when no body failure exists.

[Read more](#primary-and-suppressed-failures)

</details>

<br>

4. `openA()` succeeds, `openB()` throws, and A close succeeds. Does the body run?

   - [ ] A. Yes, with only A
   - [ ] B. Yes, with B as null
   - [ ] C. No; A closes and the initializer failure propagates
   - [ ] D. No; A remains open

<details>
<summary>Show answer</summary>

C. All initializers must succeed before the body starts, and completed earlier resources are closed.

[Read more](#resource-mechanics)

</details>

<br>

5. Which existing variable can appear in `try (writer)`?

   - [ ] A. Any field
   - [ ] B. A final or effectively final local resource variable
   - [ ] C. A local reassigned twice
   - [ ] D. Any `String`

<details>
<summary>Show answer</summary>

B. Java 9 resource reuse requires a final or effectively final local variable or parameter of a closeable type.

[Read more](#resource-mechanics)

</details>

<br>

6. When do catches associated with try-with-resources execute?

   - [ ] A. Before resources close
   - [ ] B. After automatic closure completes
   - [ ] C. Between each close
   - [ ] D. Only on body failures

<details>
<summary>Show answer</summary>

B. The catch sees the final primary exception with suppression already attached.

[Read more](#desugaring-and-finally)

</details>

<br>

7. What does `getSuppressed()` return when no failures were suppressed?

   - [ ] A. Null
   - [ ] B. An empty array
   - [ ] C. The cause
   - [ ] D. The primary exception

<details>
<summary>Show answer</summary>

B. The method returns a non-null array containing zero or more suppressed exceptions.

[Read more](#primary-and-suppressed-failures)

</details>

<br>

8. What happens when a resource expression evaluates to null?

   - [ ] A. `close()` is invoked on null.
   - [ ] B. The statement always throws immediately.
   - [ ] C. Java skips closing that null resource.
   - [ ] D. The resource is replaced with a default object.

<details>
<summary>Show answer</summary>

C. Null resources are not passed to `close()`.

[Read more](#boundary-and-failure-cases)

</details>

<br>

9. Which statement correctly distinguishes cause from suppression?

   - [ ] A. They are identical arrays.
   - [ ] B. A cause models a failure chain; suppression retains secondary failures behind a primary.
   - [ ] C. Causes occur only in `finally`.
   - [ ] D. Suppressed exceptions replace the primary.

<details>
<summary>Show answer</summary>

B. Translation commonly records causes, while cleanup commonly creates suppressed failures.

[Read more](#primary-and-suppressed-failures)

</details>

<br>

10. Why should a wrapper and its wrapped stream not automatically have separate owners?

   - [ ] A. Wrappers cannot implement `AutoCloseable`.
   - [ ] B. Closing the wrapper often closes the wrapped stream, making ownership redundant.
   - [ ] C. Only one resource is permitted per try.
   - [ ] D. Wrapped streams never need closure.

<details>
<summary>Show answer</summary>

B. One clear owner avoids duplicate closure and confusing secondary failures.

[Read more](#boundary-and-failure-cases)

</details>

## Debugging

For lifecycle bugs, write resource initialization left to right and closure right to left. Mark only constructors that completed. If the body unexpectedly did not run, inspect each resource initializer before body statements.

For exception-order bugs, write the body outcome first, then every close outcome in actual closure order. The earliest failure is primary; attach later close failures in occurrence order and verify them with `getSuppressed()`.

For leaks or double close, name the owner of every resource. Check wrappers, fields, factories, and finally blocks for competing ownership. If an external variable cannot appear in a resource header, find its reassignment and restore effective finality or declare a new stable local.

## Practice Lab

**Challenge:** Add `ExportAuditLog.java` as a third resource and exercise partial initialization as well as three-resource suppression.

1. Implement `AutoCloseable`, print open and close events, and support an optional close failure.
2. Declare session, writer, and audit log in dependency order and predict reverse closure.
3. Create a body-failure path where all three closes fail; print primary and every suppressed failure by index.
4. Create a successful-body path where all three closes fail; identify the first close failure as primary.
5. Add a factory path where writer construction throws after session succeeds; prove the body does not run and session still closes.
6. Reuse one effectively final audit resource in `try (auditLog)` and prove it is closed afterward.
7. Reassign that variable temporarily, record the compiler error in the resource specification, then restore effective finality.
8. Explain ownership if an audit wrapper also closes an underlying destination.

**Deliverable:** The order export feature plus an audit resource, with normal cleanup, partial initialization, body-primary suppression, close-primary suppression, and external resource reuse.

**Requirements:** Write the complete event order before compiling, use try-with-resources rather than manual finally cleanup, compile all Unit 17 files after each lifecycle change, and distinguish causes from suppressed exceptions.