# Casting and `instanceof`

## Goal

This unit distinguishes a reference's compile-time type from an object's runtime type, then uses casts and `instanceof` patterns safely.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac CastingExample.java
java CastingExample
```

## Mechanics and Example

Widening a reference is automatic because every subclass object is also an instance of its superclass. Narrowing with a cast can compile but fail at runtime with `ClassCastException`. Pattern `instanceof` first proves a runtime type and then binds a variable usable on the true path. The example binds `text` only after proving that `value` is a String, avoiding a separate unsafe cast.

## Reading the Example

`value` has declared type `Object` but contains the `String` `"Java"`. Pattern matching with `instanceof String text` safely creates the `text` variable, and `text.toUpperCase()` prints `JAVA`.

## First Mental Model

Widening reference conversion is implicit. Narrowing casts may compile but fail with `ClassCastException`; `instanceof` tests safely. Pattern `instanceof` both checks and binds a variable in the true branch.

A variable may have a broad declared type while the object has a more specific runtime type. instanceof asks Java to check before using specific behavior.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| widening reference conversion | Treating a subtype value as a supertype without a cast. |
| narrowing reference conversion | Casting a reference toward a more specific type. |
| instanceof | An operator that tests runtime type compatibility. |
| pattern variable | A variable introduced by a successful type pattern. |

## Exam Traps

`null instanceof String` is false. Casting null is legal but dereferencing the result is not. A pattern variable is not available where the compiler cannot prove the match.

The pattern variable is not available on a false path. Casting null is allowed, but dereferencing it is not.

## Quiz

1. What exception can an invalid narrowing reference cast throw?

	- [ ] A. `ClassCastException`
	- [ ] B. `NullPointerException`
	- [ ] C. `IOException`
	- [ ] D. `ArithmeticException`

<details>
<summary>Show answer</summary>

A. The runtime object is not compatible with the target cast type.

</details>

<br>

2. Choose two. What does `instanceof` do?

	- [ ] A. Produces a boolean result
	- [ ] B. Can bind a pattern variable on a successful match
	- [ ] C. Changes the runtime object
	- [ ] D. Throws when the reference is null

<details>
<summary>Show answer</summary>


A and B. Null simply produces false, and a pattern variable is available only after a successful match.

</details>

<br>

3. What is the result of `null instanceof String`?

	- [ ] A. `true`
	- [ ] B. `false`
	- [ ] C. A compilation error
	- [ ] D. `NullPointerException`

<details>
<summary>Show answer</summary>

B. The expression safely returns false for a null reference.

</details>

## Debugging

Before a narrowing cast, verify the object runtime type with `instanceof`. If a pattern variable is unavailable, trace the Boolean expression to find the region where a successful match is guaranteed.

## Practice Lab

**Challenge:** Change value between String and Integer and add an else message. **Verify:** identify pattern variable scope.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
