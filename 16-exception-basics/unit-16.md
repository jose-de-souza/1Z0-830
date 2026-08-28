[Index](../README.md)

# Exception Basics

## Goal

Exceptions represent abrupt completion when ordinary control flow cannot continue. This unit develops Java's exception hierarchy, checked and unchecked failures, `throw`, `throws`, catch-or-declare, propagation, catch ordering, multi-catch, `finally`, custom exceptions, and cause-preserving translation through order submission.

## First Mental Model

A method either completes normally by reaching its end or returning, or completes abruptly by throwing. When an exception is thrown, Java stops the remaining statements in that path and searches outward through active calls for the first compatible `catch`.

Checked exceptions make callers acknowledge recoverable failure contracts at compile time. Unchecked exceptions can propagate without declaration and commonly report violated programming preconditions or invalid state.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| exception | An object describing abrupt completion and carrying diagnostic context. |
| checked exception | An `Exception` subtype outside `RuntimeException` that participates in catch-or-declare. |
| unchecked exception | A `RuntimeException` or `Error` subtype not subject to catch-or-declare. |
| `throw` | A statement that abruptly throws one expression's exception object. |
| `throws` | A method or constructor clause declaring possible checked exceptions. |
| propagation | Movement of an uncaught exception outward through method calls. |
| stack trace | Recorded call frames showing where an exception was created and propagated. |
| catch-or-declare | Requirement to handle or declare reachable checked exceptions. |
| multi-catch | One catch handling unrelated alternatives separated by `|`. |
| cause | The original failure retained inside a translating exception. |
| `finally` | A block normally run as control leaves its associated try statement. |
| abrupt completion | Control flow caused by throw, return, break, or continue instead of normal completion. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac --release 21 -Xlint:all *.java
java OrderExceptionApplication
```

Expected output:

```text
Submitted: ORD-160
Attempt complete: ORD-160
Handled InventoryUnavailableException: keyboard is unavailable
Attempt complete: ORD-161
Handled PaymentDeclinedException: card was declined
Attempt complete: ORD-162
Translated OrderSubmissionException: submission integration failed
Cause: IOException: payment gateway unavailable
Rejected argument: order id must not be blank
```

`OrderSubmissionService` declares distinct failure contracts, three custom checked exception classes communicate domain and translation failures, and the application demonstrates handling policy.

## Reading the Example

Trace each path independently:

1. `submit("ORD-160", "success")` returns normally. `println` writes the result, no catch runs, and `finally` prints the completion line.
2. The inventory scenario throws `InventoryUnavailableException`. The switch expression and method complete abruptly, so `println` never receives a value. The legal multi-catch handles the runtime exception type before `finally` runs.
3. Payment failure follows the same catch because its checked class is an unrelated alternative in the multi-catch.
4. `submitWithTranslation` calls the direct method for the gateway scenario. It catches `IOException` and throws a new `OrderSubmissionException` with the I/O failure as its cause.
5. The application catches the translated type, prints its boundary-level message, then reads `getCause()` to retain low-level diagnostics.
6. A blank order ID throws unchecked `IllegalArgumentException`. No `throws` declaration is required, but the application deliberately catches it to show precondition rejection.
7. The final checked multi-catch on that call is still required because the method declaration allows those checked failures, even though this particular argument path appears intended to fail earlier.

## Exception Hierarchy and Mechanics

`Throwable` is the root of values that can be thrown and caught. Its main branches are `Error` and `Exception`. `Error` usually represents serious JVM or environment conditions that application code should not broadly recover from.

Checked exceptions extend `Exception` without passing through `RuntimeException`. `IOException` and the three custom exceptions are checked. Unchecked exceptions extend `RuntimeException`; `IllegalArgumentException`, `NullPointerException`, and `ClassCastException` are examples.

The operand of `throw` must be a `Throwable` reference. `throw new PaymentDeclinedException(...)` constructs and throws one object. Throwing null compiles but causes the JVM to throw `NullPointerException` instead.

A `throws` clause declares types; it neither creates nor throws an object. Unchecked types may appear in a `throws` clause but need not. Checked declarations form part of the caller's compile-time contract.

The JVM records a stack trace when an exception object is created under normal constructors. `getMessage()` returns descriptive text, `getCause()` returns a wrapped origin when retained, and `printStackTrace()` emits diagnostic frames. Avoid relying on message text as a stable machine-readable failure code.

## Catching and Propagation

A `try` block must be followed by at least one `catch` or `finally`. Java evaluates ordinary statements until one completes abruptly. On a throw, it compares the runtime exception class with catches in source order and selects the first assignment-compatible parameter type.

Narrow catches must precede broad catches. `catch (Exception exception)` before `catch (IOException exception)` makes the second unreachable and fails compilation. Catching sibling exception types in either order is legal.

If no catch matches, the exception propagates to the caller after any applicable `finally` executes. This repeats until a handler is found or the thread terminates and its uncaught-exception handling runs.

A legal multi-catch uses alternatives such as `InventoryUnavailableException | PaymentDeclinedException`. Alternatives cannot have a subtype relationship because the broader alternative already covers the narrower. The shared parameter is implicitly final and cannot be reassigned.

An ordinary single-catch parameter may be reassigned, although retaining the original diagnostic reference is clearer. The parameter's compile-time type controls directly available methods; all alternatives in a multi-catch share their least upper bound for accessible members.

## `finally` and Completion

A `finally` block normally runs after the try or selected catch whether control returns, throws, breaks, continues, or reaches the end. It may not run after abrupt JVM termination or catastrophic process failure.

If try returns a value, Java evaluates and saves that value before running `finally`, then returns it unless `finally` completes abruptly. Mutating an already saved referenced object in `finally` can still affect what the caller observes.

A return or throw from `finally` replaces an earlier return or exception. That can erase the primary failure and should be avoided. Use `finally` for small non-throwing actions that must occur regardless of outcome, but use try-with-resources for owned closeable resources in Unit 17.

In the direct submission helper, `finally` records that each attempt ended. It does not claim success and does not change control flow.

## Custom Exceptions and Translation

A custom checked exception extends `Exception`; a custom unchecked exception extends `RuntimeException`. Give serializable exception classes a `serialVersionUID` to satisfy strict serialization lint and provide constructors matching the diagnostic contract.

Use specific exception types when callers need different recovery decisions. Inventory shortage and payment decline may trigger different customer workflows even though this example shares display handling.

Translation replaces an infrastructure vocabulary with an application vocabulary at a boundary. Preserve the original failure as the cause: `new OrderSubmissionException(message, exception)`. Copying only the message loses type and stack context.

A cause differs from a suppressed exception. Causes represent a failure chain created by translation; suppressed exceptions commonly retain secondary cleanup failures. Unit 17 develops resources and suppression.

Do not catch merely to log and rethrow at every layer. Repeated logging creates duplicate noise. Handle, translate with cause, or let the exception propagate to a boundary that can make a real decision.

## Compare Failure Contracts

| Failure | Category | Declaration required? | Example policy |
| --- | --- | --- | --- |
| `InventoryUnavailableException` | Checked business failure | Yes | Offer backorder or alternative |
| `PaymentDeclinedException` | Checked business failure | Yes | Request another payment method |
| `IOException` | Checked integration failure | Yes | Translate at submission boundary |
| `IllegalArgumentException` | Unchecked precondition failure | No | Fix caller input |
| `Error` subtype | Unchecked serious failure | No | Usually do not broadly catch |

| Construct | Purpose | Important constraint |
| --- | --- | --- |
| `throw expression;` | Produce abrupt failure now | Expression must yield `Throwable` |
| `throws A, B` | Declare checked possibilities | Does not throw by itself |
| Ordered catches | Apply first compatible policy | Narrow before broad |
| Multi-catch | Share policy for unrelated failures | Alternatives cannot overlap by inheritance |
| `finally` | Run work on normal or abrupt exit | Abrupt completion can mask earlier result |

## Boundary and Failure Cases

The compiler analyzes reachable checked exceptions. Catching a checked type that cannot be thrown by the try body can be a compile-time error, while catching unchecked exceptions is allowed even when no statement explicitly throws them.

A method calling another checked-throwing method must catch or declare each reachable checked type. Declaring broad `Exception` satisfies the compiler but weakens the API by forcing callers to handle unrelated possibilities.

Overriding methods may declare fewer or narrower checked exceptions than the inherited method, but not broader checked exceptions. Unchecked exceptions are not restricted by this rule. Constructors in subclasses may declare broader checked exceptions because constructors are not overrides, subject to superclass-constructor calls.

Catch selection uses runtime type. A variable declared `Exception` that refers to `PaymentDeclinedException` reaches a preceding payment-specific catch if thrown.

A catch block can throw another exception. Remaining sibling catches do not handle failures thrown from an earlier catch; they guard the associated try block, not one another. An outer try can handle them.

`finally` scope is separate from try and catch locals. A variable needed there must be declared in an enclosing scope and definitely assigned before use.

Checked versus unchecked is a compile-time handling distinction, not a statement about severity or guaranteed recoverability. Choose contracts based on whether callers should be forced to acknowledge a meaningful recovery decision.

The switch in `submit` assumes non-null `scenario`; null would cause a `NullPointerException`. Input normalization is outside this focused example, but production boundaries should state null contracts explicitly.

## Exam-Level Combinations

Analyze exception code in six passes:

1. List checked exceptions each try statement can actually throw.
2. Read catches top to bottom for compatibility, overlap, and reachability.
3. Follow the runtime exception to the first matching catch or caller.
4. Execute `finally` as control exits unless the environment terminates abnormally.
5. If `finally` completes abruptly, replace the earlier completion reason.
6. For translation, follow `getCause()` separately from the outer exception.

Given `try { throw new IOException(); } catch (Exception e) {} catch (IOException e) {}`, compilation fails because the broad first catch dominates the second. Reversing them is legal.

Given `catch (IOException | Exception e)`, compilation fails because one alternative subclasses the other. Multi-catch is for alternatives without an inheritance overlap.

Given `try { return 1; } finally { return 2; }`, the method returns `2`, but this is poor design because `finally` discards the original completion. If `finally` instead only prints, the saved `1` is returned afterward.

Given a base method declaring `throws Exception`, an override may declare `throws IOException` or nothing. Given a base method declaring `throws IOException`, its override cannot add `SQLException` or broaden to `Exception`.

## Practical Design Tradeoffs

Specific checked exceptions make recoverable submission outcomes explicit, but too many low-level checked types can burden every caller. Translate infrastructure details at architectural boundaries while preserving causes.

Unchecked precondition exceptions fit programmer mistakes such as blank required IDs. Expected customer outcomes may be clearer as domain result values rather than exceptions when they are common branches; the choice depends on API semantics and call frequency.

Exception handling should occur where enough context exists to choose recovery, user messaging, retry, compensation, or termination. Low-level utilities rarely have that business context.

Keep exception messages diagnostic and avoid sensitive card, credential, or customer data. Stable error codes or typed fields are safer for programmatic decisions than parsing messages.

Broad `catch (Exception)` at an application boundary can prevent thread termination, but broad catches deep in business code hide programming defects. Never catch `Throwable` merely to keep processing because that also captures serious errors.

## Exam Traps

- Checked exceptions must be caught or declared; unchecked exceptions need not be.
- `throw` throws one object; `throws` declares possible types.
- Catch selection uses runtime type and first compatible source order.
- A broad catch before a narrow catch makes the narrow catch unreachable.
- Multi-catch alternatives cannot have a subtype relationship.
- A multi-catch parameter is implicitly final; a single-catch parameter is not.
- `finally` normally runs for returns and throws, but abrupt completion there can mask both.
- Sibling catches do not catch exceptions thrown from one another.
- Overrides may narrow or remove checked exceptions, not broaden them.
- Causes record translation chains; suppressed exceptions record secondary failures.

## Quiz

1. Which exception is checked?

   - [ ] A. `IllegalArgumentException`
   - [ ] B. `NullPointerException`
   - [ ] C. `InventoryUnavailableException extends Exception`
   - [ ] D. `ClassCastException`

<details>
<summary>Show answer</summary>

C. An `Exception` subtype outside the `RuntimeException` branch participates in catch-or-declare.

[Read more](#exception-hierarchy-and-mechanics)

</details>

<br>

2. What does a `throws IOException` clause do?

   - [ ] A. Creates an exception when the method begins
   - [ ] B. Declares a checked possibility to callers
   - [ ] C. Catches every I/O failure
   - [ ] D. Converts the exception to unchecked

<details>
<summary>Show answer</summary>

B. A throws clause is a declaration, not an action that creates or handles a failure.

[Read more](#exception-hierarchy-and-mechanics)

</details>

<br>

3. Which catch order is legal?

   - [ ] A. `catch (Exception e)` before `catch (IOException e)`
   - [ ] B. `catch (IOException e)` before `catch (Exception e)`
   - [ ] C. Either order is always legal
   - [ ] D. Related exception types cannot have separate catches

<details>
<summary>Show answer</summary>

B. The narrow catch must precede the broad catch so both remain reachable.

[Read more](#catching-and-propagation)

</details>

<br>

4. Which multi-catch is legal when `A` and `B` are unrelated checked exceptions?

   - [ ] A. `catch (A, B e)`
   - [ ] B. `catch (A | B e)`
   - [ ] C. `catch (A e | B)`
   - [ ] D. `catch (Exception | A e)`

<details>
<summary>Show answer</summary>

B. Alternatives use `|`, share one parameter, and cannot overlap by inheritance.

[Read more](#catching-and-propagation)

</details>

<br>

5. What is special about a multi-catch parameter?

   - [ ] A. It is implicitly static.
   - [ ] B. It is implicitly final.
   - [ ] C. It always has type `Throwable`.
   - [ ] D. It may be declared twice.

<details>
<summary>Show answer</summary>

B. The shared parameter cannot be reassigned.

[Read more](#catching-and-propagation)

</details>

<br>

6. A try returns `1`, and its `finally` only prints a line. What is returned afterward?

   - [ ] A. `0`
   - [ ] B. `1`
   - [ ] C. Nothing
   - [ ] D. The printed text

<details>
<summary>Show answer</summary>

B. Java saves the return value, runs the normally completing finally block, and returns the saved value.

[Read more](#finally-and-completion)

</details>

<br>

7. What happens if that `finally` instead returns `2`?

   - [ ] A. The method returns `1`.
   - [ ] B. The method returns `2` and replaces the earlier completion.
   - [ ] C. Both values are returned.
   - [ ] D. Compilation always fails.

<details>
<summary>Show answer</summary>

B. Abrupt completion from finally replaces the pending return, which is why such control flow is discouraged.

[Read more](#finally-and-completion)

</details>

<br>

8. How should an `IOException` normally be retained when translated to `OrderSubmissionException`?

   - [ ] A. As its cause
   - [ ] B. As a second catch parameter
   - [ ] C. By copying only its message
   - [ ] D. As a static field

<details>
<summary>Show answer</summary>

A. Passing the original exception as cause preserves its type and stack trace.

[Read more](#custom-exceptions-and-translation)

</details>

<br>

9. A base method declares `throws IOException`. Which override declaration is legal?

   - [ ] A. `throws Exception`
   - [ ] B. `throws SQLException`
   - [ ] C. No checked exception
   - [ ] D. Any checked exception

<details>
<summary>Show answer</summary>

C. An override may remove checked exceptions but cannot broaden or add unrelated checked types.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. An exception is thrown inside one catch block. Can a later sibling catch on the same try handle it?

   - [ ] A. Yes, catches are retried in order.
   - [ ] B. No, sibling catches handle failures from the try block.
   - [ ] C. Yes, but only for unchecked exceptions.
   - [ ] D. Yes, when finally is absent.

<details>
<summary>Show answer</summary>

B. A failure thrown by a catch propagates outward unless an enclosing handler catches it.

[Read more](#boundary-and-failure-cases)

</details>

## Debugging

For an unhandled checked exception, start at the throwing call and walk outward. At every method boundary, verify a compatible catch or throws clause. Avoid replacing a precise contract with broad `Exception` merely to silence the compiler.

For an unexpected catch, write the exception's runtime class and test catches top to bottom. For unreachable catches or illegal multi-catch, draw inheritance arrows among alternatives and place narrow handlers before broad ones.

For missing diagnostics after translation, inspect `getCause()` and custom constructors. For a lost return or exception, inspect `finally` for return, throw, or another abrupt statement. When several failures are involved, distinguish the causal chain from any secondary failures retained by the runtime.

## Practice Lab

**Challenge:** Add fulfillment failure handling to order submission without mixing resource management into this unit.

1. Add checked `AddressRejectedException` and `CarrierUnavailableException` classes with useful constructors and `serialVersionUID`.
2. Add fulfillment scenarios to `OrderSubmissionService` and declare their checked contracts precisely.
3. Handle both unrelated fulfillment failures in one legal multi-catch and print runtime type plus message.
4. Add a method translating `CarrierUnavailableException` into `OrderSubmissionException` while preserving the cause.
5. Demonstrate narrow-before-broad catch ordering; temporarily reverse it and record the compiler error.
6. Attempt a multi-catch containing `Exception` and one subtype, record the compiler error, then restore unrelated alternatives.
7. Add a `finally` line that records attempt completion without returning or throwing.
8. Compare one checked customer-recoverable failure with one unchecked caller precondition failure.

**Deliverable:** The order submission feature plus fulfillment exceptions, with direct handling, multi-catch, translation, cause inspection, ordered catches, and non-masking `finally` behavior.

**Requirements:** Use ordinary exception propagation, catching, translation, and `finally`; do not add `AutoCloseable`, try-with-resources, or suppressed-exception logic. Write exact output first, compile all Unit 16 files after each signature change, and label every path as normal, caught, translated, or propagated.