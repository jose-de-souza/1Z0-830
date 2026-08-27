# Try-With-Resources

## Goal

Try-with-resources gives deterministic cleanup for files, sockets, database objects, and other `AutoCloseable` values.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac --release 21 -Xlint:all ResourcesExample.java
java ResourcesExample
```

## Mechanics and Example

Resources declared in the header are closed automatically when the body finishes, whether normally or abruptly. Java initializes them left to right and closes successfully initialized resources in reverse declaration order. In the example, the body throws an `IOException`, and both `close()` calls also throw. The body failure remains primary; close failures are attached to it in close order and are available through `getSuppressed()`. A resource declared before the header may be used when it is final or effectively final.

Try-with-resources owns closure. Do not also close the same resource in `finally`, and avoid declaring both a wrapper and its wrapped stream as separately owned resources unless both truly require independent ownership. Closing wrappers usually closes what they wrap; redundant closure can obscure diagnostics and ownership.

## Reading the Example

The header creates `first` and then `second`. The body prints `body throws` and throws `body failure`. Before the catch runs, Java calls `close()` on `second`, then `first`; each prints its name and throws. The catch receives the body exception as primary. Its suppressed array contains `close failure: second` followed by `close failure: first`, matching reverse close order.

## First Mental Model

A resource implements `AutoCloseable` and is closed automatically after the body, in reverse declaration order. A body exception remains primary when close also fails; close failures become suppressed.

A resource is something that must be closed after use. Try-with-resources gives Java ownership of that cleanup, even when a failure occurs.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| resource | An object that must be closed after use. |
| AutoCloseable | The contract required by try-with-resources. |
| primary exception | The failure propagated from a try statement. |
| suppressed exception | A close failure retained behind the primary failure. |

## Exam Traps

- Resource variables declared in the header are implicitly final and cannot be reassigned in the body.
- Resources initialize left to right but close in reverse order.
- A body failure remains primary; close failures are suppressed in the order they occur.
- If only `close()` fails, the first close failure becomes primary and later close failures are suppressed on it.
- A `finally` throw or return can mask the primary exception.
- Closing a wrapper generally closes the wrapped resource, so avoid redundant ownership and duplicate cleanup.

## Quiz

1. Which resource closes first in this declaration?

	```java
	try (A a = new A(); B b = new B()) { }
	```

	- [ ] A. `a`
	- [ ] B. `b`
	- [ ] C. Both close at the same time
	- [ ] D. Neither closes automatically

<details>
<summary>Show answer</summary>

B. Resources close in reverse declaration order.

</details>

<br>

2. The body throws X. Then `b.close()` throws Y and `a.close()` throws Z. What reaches the catch?

	- [ ] A. Z, with X and Y suppressed
	- [ ] B. X, with Y then Z suppressed
	- [ ] C. Y, with Z suppressed and X discarded
	- [ ] D. Three exceptions are caught separately

<details>
<summary>Show answer</summary>


B. The body exception is primary. Close failures are attached in the order produced by reverse closure: Y from `b`, then Z from `a`.

</details>

<br>

3. The body succeeds, then `b.close()` throws Y and `a.close()` throws Z. What is propagated?

	- [ ] A. Y, with Z suppressed
	- [ ] B. Z, with Y suppressed
	- [ ] C. Both as suppressed exceptions with no primary
	- [ ] D. Nothing, because the body succeeded

<details>
<summary>Show answer</summary>

A. With no body failure, the first close failure becomes primary. The later close failure is suppressed on it.

</details>

## Debugging

When cleanup order matters, write initialization order left to right and reverse it for closure. Start with the exception caught or logged as primary, then enumerate `getSuppressed()` in array order. If an expected close failure is missing, check whether construction completed for that resource and whether cleanup was redundantly performed elsewhere. Use `getCause()` for wrapped failures; it is not a substitute for `getSuppressed()`.

## Practice Lab

**Challenge:** Add a third failing resource and preserve one body failure. Catch the primary exception, print its class and message, then print every suppressed exception with its array index.

**Verify:** write the expected body, reverse close, catch, and suppressed-output order before running. Then create a second path where the body succeeds but all three closes fail; identify which close failure becomes primary and which are suppressed. Explain why manually closing any of these resources in `finally` would create redundant ownership.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
