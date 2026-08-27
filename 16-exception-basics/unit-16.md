# Exceptions and Resources

## Goal

Exceptions separate ordinary results from exceptional control flow. Checked exceptions, custom exception types, and multi-catch make failure contracts explicit.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac --release 21 -Xlint:all ExceptionsExample.java
java ExceptionsExample
```

## Checked and Unchecked Exceptions

`Throwable` has the main branches `Error` and `Exception`. Runtime exceptions are unchecked; callers need not declare or catch them. Checked exceptions, such as `IOException`, must be caught or declared when a reachable operation can throw them. `Error` normally represents failures an application should not recover from. An ordinary single-catch parameter may be reassigned, although doing so usually obscures the original failure. A multi-catch parameter is implicitly final and uses `catch (IOException | SQLException ex)` only for unrelated types.

Java searches matching `catch` clauses in order. A broad catch before a narrower reachable one makes the latter unreachable and does not compile. `finally` executes after try or catch when control leaves the construct, except in unusual JVM termination cases. A return or thrown exception from `finally` can replace an earlier result, so it is usually a poor place for flow-changing code.

## Declaring and Throwing Custom Exceptions

A custom checked exception extends `Exception`; a custom unchecked exception extends `RuntimeException`. Give it constructors that preserve a useful message and, when wrapping another failure, its cause. `throw new InvalidOrderException("quantity must be positive")` creates and throws one exception object. A method declaration such as `void submit() throws InvalidOrderException` tells callers about a checked possibility but does not itself throw anything.

Use a checked exception when callers can reasonably recover and the API should force a decision. Use an unchecked exception for violated programming contracts or invalid state that ordinary callers are not expected to recover from locally. Do not catch an exception merely to discard it. Either handle it, translate it while retaining the cause, or let it propagate.

```java
class InvalidOrderException extends Exception {
   InvalidOrderException(String message) {
      super(message);
   }
}
```

## Try-With-Resources

A multi-catch handles unrelated alternatives with one parameter, as in `catch (IOException | InvalidInputException exception)`. Alternatives cannot be related by subclassing because the broader type would already catch the narrower one. The shared parameter is implicitly final. When translating an exception, pass the original exception as the cause so diagnostics retain the failure chain.

Suppressed exceptions are different from causes: try-with-resources attaches cleanup failures to a primary exception. Unit 17 owns that resource lifecycle and demonstrates `getSuppressed()`.

## Reading the Example

With no command-line argument, `parse("valid")` returns `parsed: valid`. Passing `io` throws `IOException`; passing `invalid` throws the custom checked `InvalidInputException`. The legal multi-catch handles either and prints the runtime class plus message.

## First Mental Model

An exception is Java's way of interrupting ordinary flow when a problem occurs. Read try, catch, and finally as alternative paths through one operation.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| checked exception | An exception that must be caught or declared. |
| unchecked exception | A RuntimeException or Error not subject to catch-or-declare. |
| cause | The earlier failure retained when one exception wraps another. |
| stack trace | The recorded chain of active calls at a failure. |

## Exam Traps

- A catch for `Exception` before `IOException` is unreachable.
- Multi-catch alternatives cannot have a subtype relationship, such as `IOException | Exception`.
- A multi-catch parameter is implicitly final and cannot be reassigned.
- A single-catch parameter is not implicitly final, even though preserving the original reference is normally clearer.
- `throw` creates or propagates an exception; `throws` declares a possibility.
- Overriding may omit checked exceptions or narrow them, not broaden them.
- A cause records exception translation; suppressed exceptions record secondary failures such as resource-close failures.

## Quiz

1. Which multi-catch declaration is legal when `FirstException` and `SecondException` are unrelated checked exceptions?

   - [ ] A. `catch (FirstException | SecondException exception)`
   - [ ] B. `catch (FirstException, SecondException exception)`
   - [ ] C. `catch (Exception | FirstException exception)`
   - [ ] D. `catch (FirstException exception | SecondException)`

<details>
<summary>Show answer</summary>

A. Alternatives use `|`, share one parameter, and cannot have a subtype relationship.

</details>

<br>

2. Choose two. Which statements about custom checked exceptions are true?

   - [ ] A. They normally extend `Exception` without extending `RuntimeException`.
   - [ ] B. A reachable throw must be caught or declared.
   - [ ] C. They can always be added when overriding a method.
   - [ ] D. Declaring `throws` creates and throws the exception.

<details>
<summary>Show answer</summary>


A and B. Checked exceptions participate in catch-or-declare rules. An overriding method cannot broaden the inherited checked-exception contract, and `throws` only declares a possibility.

</details>

<br>

3. When wrapping an `IOException` in a custom exception, how should the original failure normally be retained?

   - [ ] A. As the custom exception's cause
   - [ ] B. As a second multi-catch parameter
   - [ ] C. By discarding it after copying its message
   - [ ] D. As a `finally` return value

<details>
<summary>Show answer</summary>

A. Pass the original exception to a superclass constructor that accepts a cause. Suppressed exceptions serve a different role and are demonstrated in Unit 17.

</details>

## Debugging

Start with the thrown runtime type and follow catch clauses from top to bottom. For an unreachable catch, move narrower types before broader ones. For an illegal multi-catch, check whether one alternative subclasses another. When translation hides the origin, inspect `getCause()` and ensure the custom exception constructor preserved it. For primary and suppressed cleanup failures, continue with Unit 17.

## Practice Lab

**Challenge:** Add `DataFormatException extends Exception` and a `format` input path that throws it. Handle `IOException`, `InvalidInputException`, and `DataFormatException` through one legal multi-catch, printing the runtime class and message. Then add a translation method that wraps an `IOException` in `InvalidInputException` while preserving the cause.

**Verify:** run the success path and all three direct failure paths, inspect the translated exception with `getCause()`, and explain why adding `Exception` to the multi-catch alternatives would not compile. Resource closure and suppressed failures belong to Unit 17 and should not be added here.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
