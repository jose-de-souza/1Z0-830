# Scope and `var`

## Goal

Scope determines where a name can be used; `var` provides local type inference without relaxing Java's static type system.

## Run This Unit Independently

Open a terminal in this unit's directory:

```text
javac ScopeVarExample.java
java ScopeVarExample
```

## Scope and Definite Assignment

Local variables are visible from their declaration to the end of the enclosing block. A variable declared inside a loop body is not visible after that body. Java also requires definite assignment before a local variable is read; merely declaring a local does not supply a default value. Fields do have default values, which is a separate rule.

## Local Inference

`var` is legal only for local variables, loop variables, and resource variables with an initializer. The initializer determines a single compile-time type. It cannot infer a useful type from `null`, an untyped array initializer, a lambda, or a method reference. `var count = 1` declares an `int`, not a variable capable of holding arbitrary values later.

## Reading the Example

`message` is visible throughout `main`; `index` is visible inside the loop; `visibleOnlyHere` exists only inside each iteration. This is a useful model for predicting name-resolution errors.

`var` infers `message` as a `String` and `index` as an `int`; `visibleOnlyHere` is created separately inside each loop iteration. The two iterations print `local inference0` and `local inference1`, after which the block-local variable no longer exists.

## First Mental Model

A variable name is usable only inside its scope. var saves typing, but Java still fixes one real type at compilation time.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| scope | The region in which a name can be used. |
| definite assignment | The compiler rule requiring a local value before it is read. |
| shadowing | Declaring a name that hides another accessible declaration. |
| var | Syntax for inferred local-variable types. |

## Exam Traps

- `var value;` does not compile because inference needs an initializer.
- `var` cannot declare a field, parameter, or return type.
- A local can shadow a field, but overlapping local declarations are restricted.
- The compiler, not the JVM, infers `var` types.

## Quiz

1. `var value;` 

   - [ ] A. compiles 
   - [ ] B. fails

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. `var` may declare 

   - [ ] A. a local 
   - [ ] B. a field 
   - [ ] C. a resource 
   - [ ] D. a parameter

<details>
<summary>Show answer</summary>


A and C.

</details>

<br>

3. `var n = 1` infers 

   - [ ] A. long 
   - [ ] B. int 
   - [ ] C. Object

<details>
<summary>Show answer</summary>

B.

</details>

## Debugging

For an unresolved or uninitialized local, mark the declaration scope and every assignment path. With `var`, debug the initializer because the inferred type is fixed when the declaration compiles.

## Practice Lab

**Challenge:** Create a var loop index and a block local message. Intentionally read it after the loop, then repair scope. **Verify:** explain each scope.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
