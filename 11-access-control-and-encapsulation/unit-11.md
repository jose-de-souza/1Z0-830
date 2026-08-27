# Access Control and Encapsulation

## Goal

Access control defines which code may use a type or member; encapsulation makes that access deliberate.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac EncapsulationExample.java
java EncapsulationExample
```

## Mechanics and Example

`private` limits access to the declaring top-level class, package-private has no modifier, `protected` adds carefully constrained subclass access, and `public` is externally accessible. The example keeps the temperature field private and exposes a validating method. That lets the class reject an impossible value before it becomes state. Private nested types within the same top-level class can access each other's private state, which explains why the outer `main` can use the nested `Temperature`.

## Reading the Example

The nested temperature validates before changing state.

The `Temperature` object begins with Celsius value `0`, and `setCelsius(21)` accepts the value because it is above absolute zero before changing the private field. The accessor then returns `21`, which is printed.

## First Mental Model

`private` restricts access to its declaring class, package-private has no modifier, `protected` adds subclass access, and `public` is broadly accessible. Encapsulation keeps fields private and exposes invariant-preserving operations.

Encapsulation means an object guards its own data. Other code asks the object to perform an operation instead of changing important fields directly.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| access modifier | A keyword controlling where a declaration can be used. |
| encapsulation | Protecting state behind deliberate operations. |
| invariant | A condition an object keeps true for valid state. |
| package-private | Access granted by omitting an access modifier. |

## Exam Traps

Access depends on package and inheritance as well as a modifier. `final` prevents reassignment of a reference, not mutation of the referenced object. A public class does not make its private fields public.

Final references can point at mutable objects; private members are accessible between nested types of the same top-level class.

## Quiz

1. Which access modifier is the most restrictive?

	- [ ] A. `public`
	- [ ] B. `private`
	- [ ] C. `protected`
	- [ ] D. package-private

<details>
<summary>Show answer</summary>

B. A private member is accessible only inside its declaring top-level class.

</details>

<br>

2. Choose two. What can encapsulation provide?

	- [ ] A. Validation before state changes
	- [ ] B. Free public access to mutable fields
	- [ ] C. Hidden representation details
	- [ ] D. A way to bypass Java's type rules

<details>
<summary>Show answer</summary>


A and C. Encapsulation lets a type protect invariants while exposing intentional operations.

</details>

<br>

3. How is package-private access declared?

	- [ ] A. With the `package` keyword
	- [ ] B. With no access modifier
	- [ ] C. With `private`
	- [ ] D. With `protected`

<details>
<summary>Show answer</summary>

B. A member with no access modifier is visible to code in the same package.

</details>

## Debugging

For an access error, record the declaring class, current package, subclass relationship, and receiver expression. If invalid state appears, find the operation that bypassed the validating boundary.

## Practice Lab

**Challenge:** Add fahrenheit without exposing the Celsius field. **Verify:** set 20 Celsius and predict the integer result.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
