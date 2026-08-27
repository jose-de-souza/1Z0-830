# Methods and Encapsulation

## Goal

Methods define reusable behavior and establish an API boundary.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac MethodsExample.java
java MethodsExample
```

## Declarations and Invocation

A method declaration contains optional modifiers, a return type, a name, parameters, optional `throws` clauses, and a body. `void` means no value is returned. A non-void method must not complete normally without returning a compatible value. Parameters are local variables initialized with argument values. Java is always pass-by-value: passing an object copies its reference value, so a method can mutate the referred object but cannot replace the caller's variable.

Overloading chooses among methods with the same name at compile time. Selection proceeds in phases: exact matches and primitive widening, then boxing/unboxing with permitted reference widening, and finally varargs. Java chooses the most specific applicable method within a phase and does not combine primitive widening followed by boxing. Return type alone cannot distinguish overloads. Passing `null` can be ambiguous when unrelated reference overloads are equally specific.

The example has a static field and static method because `main` has no instance. Each call to `describe` increments shared `calls`. Local `name` and `level` vanish after the method returns; `calls` remains as long as the class is loaded.

## Scope, Access, and Encapsulation

Local variables exist from their declaration to the end of their block. An instance field belongs to each object; a static field belongs to the class. `private` permits access only inside the declaring top-level class, `protected` adds same-package and qualified subclass access, package-private has no modifier, and `public` is broadly accessible. Keep mutable state private and expose behavior or validated accessors. This lets a class preserve invariants when its implementation changes.

## Reading the Example

`main` calls exact `int`, widening from `short` to `int`, exact `Integer`, and zero-argument varargs overloads. The builder helper mutates the caller's object to `AB`, but reassigning its copied parameter does not replace the caller's reference.

## First Mental Model

A method is a named mini-program. Arguments carry values into its parameters; a return statement carries one result back to the caller.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| parameter | A variable declared by a method to receive an argument. |
| argument | A value supplied at a method call. |
| overload | A method sharing a name with another method but using different parameters. |
| varargs | A final array parameter that accepts a variable number of arguments. |

## Exam Traps

- A local variable must be definitely assigned before reading it.
- A `static` method cannot directly access an instance field or `this`.
- The compiler binds overloads from declared argument types, not an object's runtime subtype.
- Fixed-arity applicability precedes varargs, and primitive widening precedes boxing.
- `method(null)` can be ambiguous between unrelated reference overloads.
- A recursive call needs a reachable base case; Java does not optimize tail calls.

## Quiz

1. Which overload is chosen by `show(3)` when `show(long)` and `show(Integer)` exist? 

   - [ ] A. `long` 
   - [ ] B. `Integer` 
   - [ ] C. ambiguity 
   - [ ] D. neither

<details>
<summary>Show answer</summary>

A. Primitive widening precedes boxing.

</details>

<br>

2. Choose two. A varargs method may be invoked with 

   - [ ] A. no trailing values, 
   - [ ] B. an array of its element type, 
   - [ ] C. a value after the varargs position, 
   - [ ] D. two varargs parameters

<details>
<summary>Show answer</summary>


A and B. Varargs is last and only one is permitted.

</details>

<br>

3. A method receives a `StringBuilder` and assigns its parameter to a new builder. Does the caller's variable change? 

   - [ ] A. yes 
   - [ ] B. no

<details>
<summary>Show answer</summary>

B. The reference was passed by value.

</details>

## Debugging

When overload selection is unexpected, list the compile-time types of the arguments and compare applicable signatures before considering runtime values. For mutation questions, distinguish changing an object from reassigning a parameter.

## Practice Lab

**Challenge:** Add overloads demonstrating exact match, primitive widening, boxing, and varargs. Add unrelated reference overloads and record the compiler error for a `null` call, then disambiguate it with a cast. Mutate and reassign a passed builder. **Verify:** explain selection phase, object mutation, and parameter reassignment.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
