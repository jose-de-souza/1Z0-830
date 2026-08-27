# Lambdas and Functional Interfaces

## Goal

Lambdas express a behavior through a functional-interface target type.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac LambdasExample.java
java LambdasExample
```

## Functional Interfaces

A functional interface has exactly one abstract method after accounting for inherited methods and `Object` methods. It may also have default, static, and private methods. `@FunctionalInterface` asks the compiler to enforce that intention. `Predicate<T>` supplies `boolean test(T)`, `Function<T,R>` supplies `R apply(T)`, `Consumer<T>` supplies `void accept(T)`, and `Supplier<T>` supplies `T get()`.

The `Bi` interfaces accept two inputs: `BiPredicate<T,U>`, `BiConsumer<T,U>`, and `BiFunction<T,U,R>`. Operators preserve a type: `UnaryOperator<T>` is a `Function<T,T>`, while `BinaryOperator<T>` is a `BiFunction<T,T,T>`. Primitive specializations avoid boxing and encode their primitive position in the name. For example, `IntPredicate.test(int)` returns `boolean`, `IntFunction<R>.apply(int)` returns `R`, and `ToIntFunction<T>.applyAsInt(T)` returns `int`.

The lambda `text -> text.length() >= 4` has no independent type; the target `Predicate<String>` determines that `text` is a String and that the result must be Boolean-compatible. Lambda parameters may be implicitly typed or explicitly typed, but a single parameter list cannot mix both forms. A lambda body is either one expression or a block; a block follows normal return rules.

## Capture and Method References

A lambda can read a local variable only when it is final or effectively final. It can mutate instance fields or objects captured through references. This rule prevents a lambda from observing a changing stack local after its enclosing method returns. Method references are compact lambdas such as `System.out::println`, `String::length`, or `ArrayList::new`; each also needs a target functional-interface type.

Default combinators compose predicates: `first.and(second)`, `first.or(second)`, and `first.negate()`. `Function.compose` runs its argument before the current function; `andThen` runs the current function first. Consumer `andThen` performs both side effects in order. These methods return a new function rather than changing either original function.

## Reading the Example

Trace each target type before reading its lambda. The predicates combine into one Boolean test, the unary operator trims without changing the value type, and `ToIntFunction` returns a primitive length. The binary function repeats text, the binary operator adds values of one type, and the primitive predicate tests the resulting `int` without boxing.

## First Mental Model

A lambda is behavior stored in a value-like form. The functional interface tells Java what input the lambda receives and what output it must produce.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| functional interface | An interface with one abstract method. |
| lambda | An expression that supplies functional-interface behavior. |
| target type | The context that determines a lambda interface and parameter types. |
| effectively final | A local variable assigned once and therefore capturable. |

## Exam Traps

- A lambda cannot target a non-functional interface.
- Parameter names are local to the lambda body.
- `var` lambda parameters are all declared `var` when that style is used.
- A lambda can throw only exceptions permitted by the target method signature.
- `BiFunction<T,U,R>` may use three different types; `BinaryOperator<T>` uses one type for both inputs and its result.
- `IntFunction<R>` accepts an `int`; `ToIntFunction<T>` returns an `int`.

## Quiz

1. Which interface supports `text -> text.isEmpty()`? 

   - [ ] A. `Consumer<String>` 
   - [ ] B. `Predicate<String>` 
   - [ ] C. `Supplier<String>` 
   - [ ] D. `Runnable`

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. A lambda may capture 

   - [ ] A. an effectively final local, 
   - [ ] B. a reassigned local, 
   - [ ] C. an instance field, 
   - [ ] D. an untyped method reference without a target

<details>
<summary>Show answer</summary>


A and C.

</details>

<br>

3. Which interface matches `(String text) -> text.length()` without boxing the result?

   - [ ] A. `IntFunction<String>`
   - [ ] B. `ToIntFunction<String>`
   - [ ] C. `UnaryOperator<String>`
   - [ ] D. `IntPredicate`

<details>
<summary>Show answer</summary>

B. `ToIntFunction<String>` accepts a String and returns a primitive `int` through `applyAsInt`.

</details>

## Debugging

If a lambda does not compile, identify its target functional interface and compare parameter and return types. For capture errors, find every assignment to the local variable and restore effective finality.

## Practice Lab

**Challenge:** Build a text pipeline using a `UnaryOperator<String>`, two composed predicates, a `ToIntFunction<String>`, a `BiFunction<String,Integer,String>`, and one primitive specialization. **Verify:** write each interface's abstract method signature and explain why every lambda matches it.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
