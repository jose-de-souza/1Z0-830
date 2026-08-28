[Index](../README.md)

# Scope and `var`

## Goal

Scope determines where a name can be used; `var` provides local type inference without relaxing Java's static type system.

## First Mental Model

Every declaration introduces a name inside a particular region. A use of that name must occur after the declaration, inside its scope, and on a path where a local variable is definitely assigned.

`var` changes how a local type is written, not how scope or static typing works. The compiler infers one type from the initializer and then checks every later use against that type.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| scope | The source region in which a declared name can be used. |
| block | Statements enclosed by braces, with their own local scope. |
| local variable | A variable declared inside a method, constructor, or initializer block. |
| parameter | A method or constructor input whose scope is its declaration body. |
| field | State declared as part of a class or object. |
| definite assignment | Compile-time proof that a local has a value before it is read. |
| shadowing | A declaration hiding another declaration with the same name. |
| inferred type | The compile-time type selected from a `var` initializer. |
| lexical scope | Scope determined by source structure rather than runtime call order. |

## Run This Unit Independently

Open a terminal in this unit's directory:

```sh
javac ReservationRequest.java ReservationResult.java InventoryReservationService.java ReservationApplication.java
java ReservationApplication
```

Expected output:

```text
Status: PARTIALLY_RESERVED
Reserved units: 3
Audit: WEB->WH-EAST | requested=5 -> reserved=3
```

`ReservationRequest` carries input, `ReservationResult` carries output, `InventoryReservationService` owns reservation locals and scopes, and `ReservationApplication` orchestrates one request.

## Reading the Example

Trace declarations and their scopes in `reserve`:

1. The field `warehouseCode` belongs to each service object. The constructor parameter with the same name shadows it, so `this.warehouseCode = warehouseCode` assigns the parameter value to the field.
2. Method parameters `request` and `warehouseCode` are visible throughout `reserve`. The latter shadows the field; `this.warehouseCode` explicitly selects the field.
3. `var requestedUnits` and `var availableUnits` are inferred as `int` from record accessor results. Their scope begins after each declaration and ends with the method body.
4. `reservedUnits` and `status` are declared without initial values. Every branch assigns both, so they are definitely assigned when the branches join.
5. `partialUnits` exists only inside the final `else` block. It cannot be read after that block.
6. The loop variable `step` exists only in the `for` statement and body. `separator` and `detail` are created anew for each iteration and cease to exist at the closing brace.
7. `var route` is inferred as `String`. The parameter supplies `WEB`; `this.warehouseCode` supplies `WH-EAST`, proving which same-named declaration each expression resolves.

The record syntax generates accessors and is developed in Unit 15. Concentrate here on where each name is visible and how its type is established.

## Scope and Definite Assignment

Local variables are visible from their declaration to the end of the enclosing block. A variable declared inside a loop body is not visible after that body. Java also requires definite assignment before a local variable is read; merely declaring a local does not supply a default value. Fields do have default values, which is a separate rule.

A local variable cannot be redeclared while an earlier local of the same name remains in an overlapping scope. A nested block may shadow a field, but it cannot redeclare a method local whose scope encloses that block. Separate sibling blocks can reuse a local name because their scopes do not overlap.

Parameters are local-like declarations whose scope covers the method or constructor body. A parameter or local may shadow a field; qualify the field with `this.fieldName` for instance state or `ClassName.fieldName` for static state.

Definite assignment follows control flow. A local assigned in every possible `if`/`else` branch can be read afterward. If one path leaves it unassigned, compilation fails. The compiler analyzes paths, not the programmer's expectation about likely runtime values.

## Local Inference

`var` is legal only for local variables, loop variables, and resource variables with an initializer. The initializer determines a single compile-time type. It cannot infer a useful type from `null`, an untyped array initializer, a lambda, or a method reference. `var count = 1` declares an `int`, not a variable capable of holding arbitrary values later.

`var` is a reserved type name, not a general keyword: existing identifiers such as `variety` remain legal. It cannot be combined with multiple declarators, brackets after the variable name, or an absent initializer. The initializer cannot refer to the variable being declared.

Inference uses the initializer's compile-time type. `var amount = 1` is `int`; `var amount = 1L` is `long`; `var service = new InventoryReservationService("WH-EAST")` is that concrete class. Assigning a later value does not cause reinference.

## Compare Declaration Kinds

| Declaration | Scope begins | Default value? | Can use `var`? |
| --- | --- | --- | --- |
| Instance field | Class body; access depends on context | Yes | No |
| Static field | Class body; access depends on context | Yes | No |
| Parameter | Method or constructor body | Supplied by caller | No |
| Method local | After its declarator | No | Yes, with initializer |
| Basic `for` initializer | Its declarator | No | Yes |
| Enhanced `for` variable | Loop body for each iteration | Supplied by iteration | Yes |
| Resource variable | Resource specification and managed body | Supplied by initializer | Yes |

| Declaration | Compiles? | Reason |
| --- | --- | --- |
| `var count = 1;` | Yes | Initializer infers `int`. |
| `var count;` | No | No initializer supplies a type. |
| `var value = null;` | No | Null has no standalone inferred type. |
| `var values = new int[] {1, 2};` | Yes | Array creation has type `int[]`. |
| `var values = {1, 2};` | No | Bare array initializer needs a declared target type. |
| `var first = 1, second = 2;` | No | `var` cannot declare multiple variables. |

## Boundary and Failure Cases

A local's scope begins at its declarator, but reading it in its own initializer is illegal: `int count = count + 1;` does not use a default local value. Fields receive defaults; locals do not.

Definite assignment is stricter than scope. A name can be visible yet not definitely assigned. After `if (available) reserved = 1;`, reading `reserved` fails when no `else` or earlier assignment covers the false path.

Braces create nested scopes. A variable declared inside a branch, loop body, or standalone block is unavailable afterward. Moving a declaration outward extends visibility, but it can also expose mutable state more broadly than needed.

A local may shadow a field, but an overlapping local cannot shadow another local or parameter. In `reserve`, declaring another local named `warehouseCode` would fail because the parameter already owns that name throughout the method.

`var` cannot infer from a lambda or method reference without a target type. It also cannot declare fields, parameters, return types, or a variable initialized only with `null`. An anonymous-class initializer gives `var` the anonymous type, whose additional members remain accessible through that inferred local but not after widening it to a named supertype.

## Exam-Level Combinations

Analyze name and inference questions in four passes:

1. Draw each block and mark every declaration's scope.
2. Resolve each use to the nearest legal declaration with that name.
3. Follow every control-flow path to prove definite assignment before reads.
4. For `var`, determine the initializer's compile-time type and test later assignments against it.

For `int result; if (ready) result = 1; else result = 2; System.out.println(result);`, both paths assign result, so the read compiles. Removing the `else` leaves a reachable unassigned path.

For `String code = "FIELD"; { int code = 1; }`, the nested declaration fails when `code` is a local because local scopes overlap. If the outer `code` were a field, the nested local would be legal and would shadow it.

For `var number = true ? 1 : 2L;`, the conditional expression has type `long`, so `number` is `long`. `var` reflects the expression type after numeric promotion; it does not select a type from only the executed branch.

For `for (var index = 0; index < 2; index++) { var label = "S" + index; }`, `index` is unavailable after the loop, and `label` is unavailable even in the loop condition or update because it belongs only to the body block.

## Practical Design Tradeoffs

Use `var` when the initializer makes the type obvious, as with constructor calls and clearly named accessor results. Prefer an explicit type when it communicates domain meaning, prevents an implementation type from leaking into reasoning, or makes numeric width important.

Keep local scopes narrow so invalid intermediate state cannot be used elsewhere. `partialUnits` exists only on the partial/out-of-stock path. In contrast, `reservedUnits` and `status` must survive the branch join because they form the result.

The parameter named `warehouseCode` demonstrates legal field shadowing, but distinct names such as `sourceCode` and `configuredWarehouseCode` would be clearer in production code. Use `this` when conventional constructor or setter parameters intentionally match fields; avoid needless same-name variables in calculation methods.

The audit text is built locally because it is specific to one reservation call. Later StringBuilder and collection features can replace repeated String concatenation as the audit grows. Scope should follow ownership: request data enters through parameters, service configuration lives in a field, and temporary calculation state remains local.

## Exam Traps

- `var value;` does not compile because inference needs an initializer.
- `var` cannot declare a field, parameter, or return type.
- A local can shadow a field, but overlapping local declarations are restricted.
- The compiler, not the JVM, infers `var` types.
- Locals have no default values and must be definitely assigned before reading.
- `var` cannot infer a standalone lambda, method reference, null, or bare array initializer.
- A `var` declaration cannot contain multiple declarators.
- A loop-body local is not visible in the loop condition, update, or after the body.

## Quiz

1. What happens when Java compiles `var value;`?

   - [ ] A. It infers `Object`.
   - [ ] B. It infers `null`.
   - [ ] C. Compilation fails because there is no initializer.
   - [ ] D. The JVM chooses a type at runtime.

<details>
<summary>Show answer</summary>

C. Local inference requires an initializer with a complete compile-time type.

[Read more](#local-inference)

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

[Read more](#compare-declaration-kinds)

</details>

<br>

3. What does `var number = 1;` infer?

   - [ ] A. `long`
   - [ ] B. `int`
   - [ ] C. `Integer`
   - [ ] D. `Object`

<details>
<summary>Show answer</summary>

B. The unsuffixed integer literal has primitive type `int`.

[Read more](#local-inference)

</details>

<br>

4. Does this compile?

```java
int reserved;
if (available) {
    reserved = 1;
}
System.out.println(reserved);
```

   - [ ] A. Yes, because `reserved` defaults to zero.
   - [ ] B. Yes, because the condition eventually becomes true.
   - [ ] C. No, because the false path leaves `reserved` unassigned.
   - [ ] D. No, because locals cannot be declared without initializers.

<details>
<summary>Show answer</summary>

C. The local is in scope, but it is not definitely assigned on every path reaching the read.

[Read more](#scope-and-definite-assignment)

</details>

<br>

5. A class has field `String code`. Inside a method, parameter `String code` is declared. Which expression selects the field?

   - [ ] A. `code`
   - [ ] B. `this.code`
   - [ ] C. `super(code)`
   - [ ] D. `field.code`

<details>
<summary>Show answer</summary>

B. The unqualified name resolves to the shadowing parameter; `this.code` selects the instance field.

[Read more](#scope-and-definite-assignment)

</details>

<br>

6. Which declaration compiles?

   - [ ] A. `var values = {1, 2};`
   - [ ] B. `var values = new int[] {1, 2};`
   - [ ] C. `var value = null;`
   - [ ] D. `var first = 1, second = 2;`

<details>
<summary>Show answer</summary>

B. Explicit array creation has type `int[]`; the other initializers or declaration forms cannot be used with `var`.

[Read more](#compare-declaration-kinds)

</details>

<br>

7. What type is inferred here?

```java
var number = true ? 1 : 2L;
```

   - [ ] A. `int`
   - [ ] B. `long`
   - [ ] C. `Object`
   - [ ] D. It depends on the selected branch at runtime.

<details>
<summary>Show answer</summary>

B. Numeric promotion gives the conditional expression type `long` before local inference occurs.

[Read more](#exam-level-combinations)

</details>

<br>

8. Which name is visible after this loop?

```java
for (var index = 0; index < 2; index++) {
    var detail = "step" + index;
}
```

   - [ ] A. Only `index`
   - [ ] B. Only `detail`
   - [ ] C. Both names
   - [ ] D. Neither name

<details>
<summary>Show answer</summary>

D. Both declarations belong to scopes that end with the loop statement.

[Read more](#exam-level-combinations)

</details>

<br>

9. A method declares local `int quantity`. Can an inner block declare another local named `quantity` while the outer local remains in scope?

   - [ ] A. Yes, inner blocks may always shadow locals.
   - [ ] B. Yes, but only with `var`.
   - [ ] C. No, overlapping local scopes cannot redeclare the name.
   - [ ] D. No, because `quantity` is reserved.

<details>
<summary>Show answer</summary>

C. Java permits a local to shadow a field, not another local whose scope overlaps.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. Which statement about `var` is true?

   - [ ] A. It makes Java dynamically typed.
   - [ ] B. The JVM infers its type on each assignment.
   - [ ] C. The compiler fixes one type from the initializer.
   - [ ] D. It can replace a method return type.

<details>
<summary>Show answer</summary>

C. Later assignments must remain compatible with the inferred compile-time type.

[Read more](#local-inference)

</details>

## Debugging

For an unresolved name, draw the braces and mark where each declaration begins and ends. For an uninitialized local, follow every branch reaching the read and identify the path without assignment. Do not confuse visibility with definite assignment.

For shadowing, list all declarations with the same name and resolve the nearest legal one. Use `this.field` to distinguish instance state from a parameter or local. If redeclaration fails, check for an overlapping local scope rather than changing the type.

With `var`, inspect the initializer's compile-time type, including numeric promotion and conditional-expression rules. Replace `var` temporarily with that explicit type to make an incompatible later assignment easier to see.

## Practice Lab

**Challenge:** Add a `ReservationAuditService.java` that formats branch decisions without widening temporary state unnecessarily.

1. Accept a `ReservationRequest` and `ReservationResult` as parameters.
2. Use obvious `var` locals for accessor results and an explicit `long` or `int` where numeric width communicates intent.
3. Declare branch-specific explanations inside their own blocks.
4. Assign one summary local on every branch and return it after the branch join.
5. Add a loop with an inferred index and a body-local label, then prove neither name is visible afterward.
6. Add a field whose name is intentionally matched by a constructor parameter and use `this` to distinguish them.
7. Temporarily create one unassigned path, one overlapping local redeclaration, and one invalid `var` initializer; record each compiler message before repair.

**Deliverable:** The existing reservation feature plus `ReservationAuditService.java`, with output for reserved, partial, out-of-stock, and invalid-quantity results.

**Requirements:** Keep audit logic out of `ReservationApplication`. Write expected output first, compile all Unit 07 files after each change, and explain every declaration's scope and inferred or explicit type.
