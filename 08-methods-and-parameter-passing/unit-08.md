[Index](../README.md)

# Methods and Parameter Passing

## Goal

Methods define reusable behavior, receive copied argument values through parameters, and return results to callers. This unit develops declarations, invocation, overloading, varargs, recursion, and Java's pass-by-value rule through order assembly.

## First Mental Model

A method call copies argument values into newly created parameter variables. Primitive values are copied directly; object reference values are also copied. Both caller and callee can temporarily refer to the same mutable object, but assigning the parameter to another object does not replace the caller's variable.

Overload selection happens at compile time from method names and argument types. Runtime values do not restart the selection process.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| method | Named behavior declared by a class or other type. |
| signature | A method's name and parameter types, used to distinguish overloads. |
| parameter | A local variable declared by a method to receive a copied value. |
| argument | An expression supplied at a method call. |
| return type | The type of value a method promises to return, or `void`. |
| overload | A method sharing a name with another method but having different parameters. |
| invocation | A method call. |
| varargs | A final array parameter accepting zero or more trailing arguments. |
| pass-by-value | Java's rule that every parameter receives a copied value. |
| recursion | A method directly or indirectly invoking itself. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac OrderDraft.java OrderMethodService.java OrderAssemblyApplication.java
java OrderAssemblyApplication
```

Expected output:

```text
Draft: ORD-108[KB-21,MS-10,PROMO-CABLE]
Routes: int,int,long,Integer,varargs(0)
Line total: 25998 cents
```

`OrderDraft` owns mutable order state, `OrderMethodService` provides overloaded and varargs operations, and `OrderAssemblyApplication` acts as the caller.

## Reading the Example

Trace calls in source order:

1. `addItems(draft, "KB-21", "MS-10")` packages the two trailing strings into a `String[]`. The `draft` parameter receives a copy of the reference to the caller's `OrderDraft`.
2. Each `draft.addSku(sku)` mutates the shared object, so both SKUs remain visible to the caller.
3. `applyPromotionAndReassign` first mutates that same object by adding `PROMO-CABLE`. It then assigns its parameter to a new draft and adds `HIDDEN-ITEM` there. The caller's variable still refers to the original draft, so the hidden item is absent from output.
4. `quantityRoute(1)` selects exact `int`. The `short` argument widens to `int` because primitive widening is considered before boxing or varargs. `4L` selects exact `long`, and the declared `Integer` argument selects exact `Integer`.
5. `quantityRoute()` cannot match fixed-arity numeric overloads, so the varargs overload receives an empty `int[]`.
6. `lineTotal(12_999L, 2)` copies a `long` and an `int` into parameters, multiplies them, and returns `25_998L` to the caller.

## Declarations and Invocation

A method declaration contains optional modifiers, a return type, a name, parameters, optional `throws` clauses, and a body. `void` means no value is returned. A non-void method must not complete normally without returning a compatible value. Parameters are local variables initialized with argument values. Java is always pass-by-value: passing an object copies its reference value, so a method can mutate the referred object but cannot replace the caller's variable.

Overloading chooses among methods with the same name at compile time. Selection proceeds in phases: exact matches and primitive widening, then boxing/unboxing with permitted reference widening, and finally varargs. Java chooses the most specific applicable method within a phase and does not combine primitive widening followed by boxing. Return type alone cannot distinguish overloads. Passing `null` can be ambiguous when unrelated reference overloads are equally specific.

Static methods belong to the class and have no `this` reference. Instance methods run with a receiver object. `main` can call the static service methods through the class name and instance behavior through `draft`.

Method signatures do not include return type, parameter names, `throws` clauses, or modifiers. Two methods cannot differ only by return type. A varargs declaration is compiled as an array parameter and must be last; only one varargs parameter is permitted.

A non-void method must return a compatible value or complete abruptly on every reachable path. A `void` method can use `return;` but cannot return a value. Code after an unconditional `return` is unreachable.

## Compare Method Behaviors

| Call shape | Parameter receives | Caller observes mutation? | Caller variable replaced? |
| --- | --- | --- | --- |
| Primitive argument | Copy of primitive value | Not applicable | No |
| Immutable reference | Copy of reference | Object cannot be mutated through immutable API | No |
| Mutable reference | Copy of reference | Yes, when method mutates shared object | No |
| Varargs arguments | New or supplied array reference | Array elements may be mutable | No |

Overload resolution proceeds in applicability phases:

| Phase | Conversions considered | Example |
| --- | --- | --- |
| 1 | Exact match and primitive/reference widening | `short` to `int` |
| 2 | Boxing or unboxing, then permitted reference widening | `int` to `Integer` when no widening overload applies |
| 3 | Varargs | No-argument call to `int...` |

Within the first phase containing applicable methods, Java chooses the most specific method. It does not compare a later-phase exact-looking wrapper conversion against an earlier primitive widening conversion.

## Boundary and Failure Cases

An overloaded call can be ambiguous. If `process(String)` and `process(StringBuilder)` exist, `process(null)` cannot choose between unrelated reference types. A cast such as `process((String) null)` supplies a compile-time type and resolves the call.

Primitive widening followed by boxing is not a permitted method-invocation chain: an `int` argument cannot reach a `Long` parameter by first widening to `long` and then boxing. Boxing followed by reference widening is permitted, so `int` can reach `Object` through `Integer`.

Varargs calls can pass zero elements, separate trailing values, an existing compatible array, or null cast to the array type. Passing bare null can create ambiguity or a null array; a varargs body that reads `values.length` then throws `NullPointerException`.

Pass-by-value does not make object mutation isolated. `applyPromotionAndReassign` mutates the shared draft before reassignment. Reversing those statements would mutate only the new internal draft. Statement order determines which object a copied reference reaches.

Recursion requires a base case and progress toward it. Java does not guarantee tail-call optimization, so deep recursion can throw `StackOverflowError`. Iteration is often safer for large order batches.

The current `OrderDraft` accepts null or blank SKUs because validation is not this unit's focus. Its mutable `StringBuilder` also makes an `OrderDraft` unsuitable for unsynchronized sharing across threads.

## Exam-Level Combinations

Analyze a call in four passes:

1. Record each argument's compile-time type; do not use runtime subtype first.
2. Find applicable fixed-arity methods using phase 1, then phase 2 only if needed.
3. Consider varargs only when no earlier phase supplies an applicable choice.
4. After selection, copy argument values into parameters and trace mutation or reassignment.

Given `route(long)`, `route(Integer)`, and `route(int...)`, `route(3)` selects `long`: primitive widening wins in phase 1 before boxing or varargs. If `route(int)` is added, exact `int` is more specific in that same phase.

Given `Object value = Integer.valueOf(3);`, `route(value)` cannot select `route(Integer)` because overload resolution uses declared type `Object`. A cast to `Integer` changes the compile-time argument type.

For `change(StringBuilder builder) { builder.append("A"); builder = new StringBuilder("B"); }`, the caller sees the append to its object but not parameter reassignment. Draw two reference variables and update each statement separately.

A recursive `count(int value)` that returns zero at `value == 0` and otherwise returns `1 + count(value - 1)` terminates only for inputs that progress to zero. Negative input moves away from the base case.

## Practical Design Tradeoffs

Small named methods make order rules reusable and testable. `lineTotal` returns a value without changing state, while `addItems` intentionally mutates a draft. Method names and documentation should make that difference clear.

Overloads work best when variants represent the same conceptual operation. Too many numeric overloads can make boxing, null, and varargs calls surprising. Distinct domain method names are often clearer than overload families used only to save typing.

Varargs are ergonomic for a small caller-supplied list, but every call conceptually supplies an array and a null array remains possible. Collections become preferable when data already exists as a collection or needs richer operations.

Mutating a passed draft is useful during assembly, but returning an immutable order would create a clearer completed boundary. Later class, record, and collection units can evolve this draft into richer domain behavior.

## Exam Traps

- A local variable must be definitely assigned before reading it.
- A `static` method cannot directly access an instance field or `this`.
- The compiler binds overloads from declared argument types, not an object's runtime subtype.
- Fixed-arity applicability precedes varargs, and primitive widening precedes boxing.
- `method(null)` can be ambiguous between unrelated reference overloads.
- A recursive call needs a reachable base case; Java does not optimize tail calls.
- Return type, parameter names, modifiers, and `throws` clauses are not part of a method signature.
- Primitive widening followed by boxing is not a method-invocation conversion.
- A varargs parameter is an array and can receive a null array reference.

## Quiz

1. Which overload is chosen by `show(3)` when `show(long)` and `show(Integer)` exist? 

   - [ ] A. `long` 
   - [ ] B. `Integer` 
   - [ ] C. ambiguity 
   - [ ] D. neither

<details>
<summary>Show answer</summary>

A. Primitive widening precedes boxing.

[Read more](#compare-method-behaviors)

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

[Read more](#boundary-and-failure-cases)

</details>

<br>

3. A method receives a `StringBuilder` and assigns its parameter to a new builder. Does the caller's variable change? 

   - [ ] A. yes 
   - [ ] B. no

<details>
<summary>Show answer</summary>

B. The reference was passed by value.

[Read more](#first-mental-model)

</details>

<br>

4. Which declaration is a legal varargs method?

   - [ ] A. `void add(String... skus, int count)`
   - [ ] B. `void add(String... first, String... second)`
   - [ ] C. `void add(String prefix, String... skus)`
   - [ ] D. `void add(...String skus)`

<details>
<summary>Show answer</summary>

C. A method may have one varargs parameter, and it must be last.

[Read more](#declarations-and-invocation)

</details>

<br>

5. Given only `route(Long value)`, what happens when calling `route(3)`?

   - [ ] A. `int` widens to `long` and boxes to `Long`.
   - [ ] B. `int` boxes to `Integer`, then narrows to `Long`.
   - [ ] C. Compilation fails because widening followed by boxing is not allowed.
   - [ ] D. The call is treated as varargs.

<details>
<summary>Show answer</summary>

C. Method invocation cannot combine primitive widening and then boxing.

[Read more](#boundary-and-failure-cases)

</details>

<br>

6. Which pair can make `select(null)` ambiguous?

   - [ ] A. `select(Object)` and `select(String)`
   - [ ] B. `select(String)` and `select(StringBuilder)`
   - [ ] C. `select(int)` and `select(long)`
   - [ ] D. `select(String)` and `select(String...)`

<details>
<summary>Show answer</summary>

B. Neither unrelated reference type is more specific than the other for null. With `Object` and `String`, `String` is more specific.

[Read more](#boundary-and-failure-cases)

</details>

<br>

7. What is printed?

```java
static void change(StringBuilder value) {
    value.append("A");
    value = new StringBuilder("B");
}
var text = new StringBuilder("X");
change(text);
System.out.println(text);
```

   - [ ] A. `X`
   - [ ] B. `XA`
   - [ ] C. `B`
   - [ ] D. `BA`

<details>
<summary>Show answer</summary>

B. Mutation reaches the shared object; reassigning the copied parameter does not replace `text`.

[Read more](#exam-level-combinations)

</details>

<br>

8. A method declares `int calculate(int value)` and can reach its closing brace without `return` or `throw`. What happens?

   - [ ] A. It returns zero.
   - [ ] B. It returns the parameter.
   - [ ] C. Compilation fails.
   - [ ] D. It throws only when invoked.

<details>
<summary>Show answer</summary>

C. Every reachable normal-completion path of a non-void method must return a compatible value.

[Read more](#declarations-and-invocation)

</details>

<br>

9. Which property distinguishes two legal overloads?

   - [ ] A. Different return types only
   - [ ] B. Different parameter names only
   - [ ] C. Different parameter type lists
   - [ ] D. Different `throws` clauses only

<details>
<summary>Show answer</summary>

C. A method signature consists of the name and parameter types, including their order.

[Read more](#declarations-and-invocation)

</details>

<br>

10. Given `route(Integer)` and `route(int...)`, which method receives `route(3)`?

   - [ ] A. `route(Integer)`
   - [ ] B. `route(int...)`
   - [ ] C. Both, causing ambiguity
   - [ ] D. Neither

<details>
<summary>Show answer</summary>

A. Boxing is considered before varargs, so the fixed-arity wrapper overload wins.

[Read more](#compare-method-behaviors)

</details>

## Debugging

When overload selection is unexpected, write the compile-time type of every argument and list applicable signatures by phase. Stop at the first phase containing candidates, then choose the most specific method. Ignore return types and runtime subtypes during selection.

For mutation questions, draw caller and parameter variables separately. Copy each argument value into its parameter, then update references and objects one statement at a time. Distinguish changing an object from reassigning a parameter.

For varargs failures, rewrite the final parameter as its array type and inspect whether the call supplies zero elements, separate elements, an existing array, or null. For recursion, record the argument at every call and prove that it approaches a reachable base case.

## Practice Lab

**Challenge:** Add an `OrderPricingService.java` with method contracts that price order drafts and demonstrate overload resolution deliberately.

1. Add fixed-arity overloads reached by exact match, primitive widening, and boxing.
2. Add a varargs method that totals zero or more line prices and accepts an existing array.
3. Add unrelated reference overloads, record the ambiguity for a null call, and disambiguate with casts.
4. Add one pure method returning a total and one method intentionally mutating an `OrderDraft`.
5. Reassign the draft parameter after mutation and prove the caller variable is unchanged.
6. Add a small recursive item counter with a base case, then explain why large recursion is unsafe.

**Deliverable:** The existing order assembly feature plus `OrderPricingService.java`, with labeled calls showing every overload phase and parameter effect.

**Requirements:** Keep pricing and draft behavior out of `OrderAssemblyApplication`. Write expected output first, compile all Unit 08 files after each change, and explain each selected signature before running.
