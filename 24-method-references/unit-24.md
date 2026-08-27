# Method References

## Goal

Method references are compact target-typed lambdas.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac MethodReferencesExample.java
java MethodReferencesExample
```

## Mechanics and Example

The four forms are `Type::staticMethod`, `object::instanceMethod`, `Type::instanceMethod`, and `Type::new`. `Integer::parseInt` is static. `"OCP "::concat` is bound because it captures one receiver. `String::toUpperCase` is unbound because the functional argument supplies the receiver. `ArrayList::new` is a constructor reference. All require a compatible target type; overload resolution uses that target's parameter and return types.

## Reading the Example

The first stream uses unbound and bound method references in one pipeline. The labeled output demonstrates static parsing, a captured `concat` receiver, unbound uppercase conversion, and construction of a typed mutable list.

## First Mental Model

A method reference is shorthand for a lambda that calls an existing method. Its meaning comes from the functional-interface shape expected at that location.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| method reference | Compact syntax referring to an existing method or constructor. |
| target type | The functional interface that gives a reference its signature. |
| bound reference | A reference tied to a particular receiver object. |
| constructor reference | A `Type::new` reference that creates values. |

## Exam Traps

Method references can select overloads only after their target signature is known. A reference does not invoke the method when created. For an unbound instance reference, the receiver occupies the functional method's first parameter; a bound reference already owns its receiver.

## Quiz

1. What does a method reference require before Java can determine its meaning?

	- [ ] A. A target functional-interface type
	- [ ] B. Only an import statement
	- [ ] C. A public field
	- [ ] D. A checked exception

<details>
<summary>Show answer</summary>

A. The target functional method supplies the parameter and return-type shape.

</details>

<br>

2. Choose two. What can a method reference name?

	- [ ] A. A static method
	- [ ] B. An instance method
	- [ ] C. A field read by itself
	- [ ] D. A package declaration

<details>
<summary>Show answer</summary>


A and B. Constructor references are also valid, but a field is not invoked as a method reference.

</details>

<br>

3. What does `Type::new` denote?

	- [ ] A. A constructor reference
	- [ ] B. A field reference
	- [ ] C. A package import
	- [ ] D. A cast

<details>
<summary>Show answer</summary>

A. The functional interface determines which constructor signature is selected.

</details>

## Debugging

When a method reference is ambiguous, expand it into an equivalent lambda and compare that lambda with the target signature. Check whether the receiver is bound, unbound, static, or constructed.

## Practice Lab

**Challenge:** Write equivalent lambdas for static, bound, unbound, and constructor references, then convert them back. Include one overloaded method whose target type selects the overload. **Verify:** name every functional signature and receiver position.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
