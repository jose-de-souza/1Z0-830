[Index](../README.md)

# Lambdas and Functional Interfaces

## Goal

Represent behavior with functional interfaces and lambda expressions. You will identify target types, match parameters and return values, use standard generic and primitive interfaces, compose behaviors, reason about capture and scope, and diagnose checked-exception and overload problems.

The promotion feature injects eligibility, pricing, labeling, campaign, and auditing behaviors into a checkout engine. Unit 24 develops method-reference forms; Unit 25 develops stream pipelines.

## First Mental Model

A lambda is an implementation of one functional-interface method. It has no complete standalone type. Context supplies its target type:

```java
Predicate<CartItem> eligible = item -> item.quantity() > 0;
```

`Predicate<CartItem>` tells the compiler that `item` is a `CartItem` and the lambda must produce a boolean-compatible result. Code invokes the lambda through the interface method, here `eligible.test(item)`.

## Glossary

| Term | Meaning |
| --- | --- |
| functional interface | An interface with exactly one abstract method after language rules are applied. |
| SAM | Single abstract method, the method implemented by a lambda. |
| lambda expression | Parameters, an arrow, and a body supplying functional behavior. |
| target type | The functional-interface type expected by context. |
| target typing | Using context to determine lambda parameter and return types. |
| capture | Access from a lambda to state declared outside its body. |
| effectively final | A local variable assigned once and therefore capturable. |
| higher-order operation | An operation that accepts or returns behavior. |
| composition | Building behavior by combining existing functions. |
| primitive specialization | A functional interface using primitive parameters or results to avoid boxing. |

## Run This Unit Independently

From this directory, compile with Java 21 and run the application:

```text
javac --release 21 -Xlint:all -Werror *.java
java PromotionApplication
```

Expected output:

```text
Campaign: CART10
Applied: [KB-21] 1200->1080
Skipped: [MS-10]
Skipped: [VIP-1]
Total: 3480
Audit count: 4
Rejected count: 2
```

`CartItem` models an immutable checkout line. `PromotionEngine` accepts standard functional interfaces and invokes their abstract methods. `PromotionApplication` composes concrete lambda policies.

## Reading the Example

The application defines three predicates:

```java
Predicate<CartItem> hasQuantity = item -> item.quantity() > 0;
Predicate<CartItem> reachesMinimum = item -> item.subtotalCents() >= minimumSubtotal;
Predicate<CartItem> publicItem = item -> !item.memberOnly();
Predicate<CartItem> eligible = hasQuantity.and(reachesMinimum).and(publicItem);
```

`minimumSubtotal` is a local variable assigned once, so it is effectively final and may be captured. Predicate `and` builds new behavior with short-circuit evaluation; it does not mutate the original predicates.

The discount uses a primitive specialization:

```java
IntUnaryOperator tenPercentOff = cents -> cents * 90 / 100;
```

Its `applyAsInt(int)` method accepts and returns primitive `int`, avoiding `Integer` boxing.

Two functions build a label pipeline:

```java
Function<CartItem, String> skuLabel = item -> item.sku().toUpperCase();
Function<String, String> bracket = text -> "[" + text + "]";
Function<CartItem, String> formattedLabel = skuLabel.andThen(bracket);
```

`andThen` first changes a `CartItem` into a string, then brackets that string. `[KB-21]` confirms the order.

Two consumers are composed:

```java
Consumer<String> storeAudit = line -> auditLines.add(line);
Consumer<String> printAudit = line -> System.out.println(line);
```

`storeAudit.andThen(printAudit)` stores each line before printing it. The captured `auditLines` variable is not reassigned; mutating the list object is allowed.

The engine invokes a supplier once for the campaign label, then examines three cart lines:

1. `kb-21` has subtotal `1200`, positive quantity, and no member restriction. Discount produces `1080`.
2. `ms-10` has subtotal `400`, below the captured minimum, so it remains `400`.
3. `vip-1` reaches the minimum but is member-only, so it remains `2000`.

Total is `1080 + 400 + 2000 = 3480`. Four audit calls were stored: one campaign and three item decisions. The negated eligibility predicate rejects two items.

## Functional Interface Mechanics

### The SAM Rule

A functional interface has one abstract method. It may also contain default, static, and private methods. Public methods matching `Object` methods do not count toward the one abstract method for functional-interface analysis.

```java
@FunctionalInterface
interface Formatter<T> {
    String format(T value);
    default boolean supportsNull() { return false; }
}
```

`@FunctionalInterface` is optional but asks the compiler to enforce the intent. An interface can be functionally compatible without the annotation.

Inherited abstract methods with the same signature can still represent one logical method. Incompatible inherited abstract signatures prevent functional-interface status.

### Lambda Syntax

A lambda contains parameters, `->`, and an expression or block body:

```java
item -> item.quantity() > 0
(item) -> item.quantity() > 0
(CartItem item) -> item.quantity() > 0
item -> {
    return item.quantity() > 0;
}
```

Parentheses may be omitted only for one implicitly typed parameter. Zero or multiple parameters require parentheses.

Parameter types must be all inferred or all explicit. When `var` is used, every parameter uses `var`:

```java
(var left, var right) -> left + right
```

`var` parameters require parentheses and are useful when parameter annotations are needed.

### Expression and Block Bodies

An expression body returns its expression when the target method has a value result:

```java
item -> item.subtotalCents()
```

A value-compatible block must return a value on every reachable completion path. A void-compatible block must not return a value:

```java
item -> {
    if (item.quantity() == 0) {
        return false;
    }
    return item.subtotalCents() >= 1_000;
}
```

A statement expression such as `list.add(value)` can target either a value-returning or void-returning interface when context permits. Target type decides whether its result is used.

### Target Typing

The same lambda shape can target different interfaces with compatible SAM signatures:

```java
Predicate<String> empty = text -> text.isEmpty();
Function<String, Boolean> boxedEmpty = text -> text.isEmpty();
```

The first invokes `test` and returns primitive `boolean`. The second invokes `apply` and returns boxed `Boolean`.

A lambda can appear in assignment, method invocation, return, cast, or conditional contexts that provide a functional-interface target. This is illegal because no target type exists:

```java
// var eligible = item -> item.quantity() > 0;
```

### Lambda Identity

A lambda creates behavior, not a guaranteed singleton object identity. Do not rely on reference equality, implementation class names, serialization, or synchronization identity. Capture and runtime implementation are deliberately flexible.

## Standard Functional Interfaces

### Four Core Shapes

| Interface | SAM | Shape |
| --- | --- | --- |
| `Predicate<T>` | `boolean test(T value)` | `T -> boolean` |
| `Function<T,R>` | `R apply(T value)` | `T -> R` |
| `Consumer<T>` | `void accept(T value)` | `T -> void` |
| `Supplier<T>` | `T get()` | `() -> T` |

Choose by parameter and return shape, not by lambda text alone.

### Two-Argument Shapes

| Interface | SAM | Shape |
| --- | --- | --- |
| `BiPredicate<T,U>` | `boolean test(T, U)` | `(T,U) -> boolean` |
| `BiFunction<T,U,R>` | `R apply(T, U)` | `(T,U) -> R` |
| `BiConsumer<T,U>` | `void accept(T, U)` | `(T,U) -> void` |

`BiFunction` may use three different types. There is no standard `BiSupplier` because a supplier has no input.

### Operators

An operator preserves input and output type:

| Interface | Relationship |
| --- | --- |
| `UnaryOperator<T>` | Specialized `Function<T,T>` |
| `BinaryOperator<T>` | Specialized `BiFunction<T,T,T>` |

Use operators when the same type flows through the transformation, such as normalizing a label or combining two monetary values.

### Primitive Specializations

Primitive functional interfaces avoid boxing in hot or repeated paths:

| Interface | Shape |
| --- | --- |
| `IntPredicate` | `int -> boolean` |
| `IntConsumer` | `int -> void` |
| `IntSupplier` | `() -> int` |
| `IntFunction<R>` | `int -> R` |
| `ToIntFunction<T>` | `T -> int` |
| `IntUnaryOperator` | `int -> int` |
| `IntBinaryOperator` | `(int,int) -> int` |

Naming direction matters. `IntFunction<R>` consumes an int; `ToIntFunction<T>` produces an int. Similar `Long` and `Double` families exist, plus conversion interfaces such as `IntToLongFunction`.

## Composition and Capture

### Predicate Composition

```java
Predicate<T> both = first.and(second);
Predicate<T> either = first.or(second);
Predicate<T> opposite = first.negate();
```

`and` and `or` short-circuit left to right. If the left predicate determines the answer, the right predicate is not evaluated. Order therefore matters when predicates are expensive or have side effects; pure predicates are easier to reason about.

### Function Composition

For functions `first: A -> B` and `second: B -> C`:

```java
first.andThen(second) // A -> B -> C
second.compose(first) // A -> B -> C
```

`andThen` reads in execution order. `compose` runs its argument before the receiver. Type flow must connect the intermediate result.

`Function.identity()` returns its input unchanged.

### Consumer Composition

`first.andThen(second)` performs both consumers in order. If the first throws, the second does not run. Consumers represent side effects, so ordering and failure policy should be explicit.

### Local Capture

A lambda may capture a local variable only if it is final or effectively final:

```java
int minimum = 1_000;
Predicate<CartItem> qualifies = item -> item.subtotalCents() >= minimum;
```

Reassigning `minimum` anywhere in its scope makes capture illegal. Effective finality is determined by assignments, not by whether the lambda runs before or after them.

A captured reference may point to a mutable object:

```java
List<String> audit = new ArrayList<>();
Consumer<String> store = line -> audit.add(line);
```

The variable `audit` remains unchanged while the object mutates.

### Fields and `this`

Lambdas may read and change instance or static fields. Unlike an anonymous class, a lambda does not introduce a new `this`; `this` refers to the enclosing instance. Lambda parameter and local names cannot redeclare a local name already in the enclosing method scope.

## Compare Functional Shapes

| Required behavior | Best standard interface |
| --- | --- |
| Test one cart item | `Predicate<CartItem>` |
| Convert item to label | `Function<CartItem,String>` |
| Calculate primitive subtotal | `ToIntFunction<CartItem>` |
| Transform primitive cents | `IntUnaryOperator` |
| Consume an audit line | `Consumer<String>` |
| Supply a campaign name | `Supplier<String>` |
| Combine two values of same type | `BinaryOperator<T>` |
| Compare two inputs | `BiPredicate<T,U>` |

| Feature | Lambda | Anonymous class |
| --- | --- | --- |
| Target | Functional interface only | Any extendable class or implementable interface |
| `this` | Enclosing instance | Anonymous instance |
| Syntax | Compact behavior expression | Full class body |
| Extra instance state/methods | Not declared in lambda | Can be declared |

| Interface | Generic form | Primitive alternative |
| --- | --- | --- |
| `Predicate<Integer>` | Boxes input | `IntPredicate` |
| `Consumer<Integer>` | Boxes input | `IntConsumer` |
| `Supplier<Integer>` | Boxes result | `IntSupplier` |
| `Function<T,Integer>` | Boxes result | `ToIntFunction<T>` |
| `UnaryOperator<Integer>` | Boxes both | `IntUnaryOperator` |

## Boundary and Failure Cases

### Missing or Ambiguous Target

A lambda assigned to `var` has no target type. An overloaded method accepting unrelated functional interfaces can make a lambda ambiguous. Cast the lambda or assign it to a typed variable to make intent explicit.

### Parameter Syntax Errors

Do not mix inferred and explicit parameters:

```java
// (String left, right) -> left + right
// (var left, String right) -> left + right
```

Use both explicit types, both inferred names, or `var` for every parameter.

### Return Compatibility

A block targeting a value-returning SAM must return along every reachable path. A block targeting `Consumer<T>` cannot `return value`. Verify both parameter types and return shape.

### Checked Exceptions

A lambda may throw only checked exceptions permitted by the target SAM. Standard `Function`, `Consumer`, and related interfaces do not declare checked exceptions. Handle the exception inside the lambda or define a suitable custom functional interface.

### Capture Reassignment

A captured local cannot be reassigned before or after lambda creation. Moving the value into a final local, field, or mutable holder changes the design; use a holder only when shared mutation is truly intended.

### Null Functional Values

A functional-interface variable can be null. Invoking its SAM then throws `NullPointerException`. Validate required injected behaviors at construction boundaries.

### Side Effects and Reuse

Composed predicates or functions may run more than once in algorithms. Stateful lambdas can make results depend on invocation count or order. Prefer stateless transformations and isolate necessary side effects in consumers.

## Exam-Level Combinations

### Statement Expressions and Void Compatibility

`value -> list.add(value)` can target `Predicate<T>` because `add` returns boolean, or `Consumer<T>` because a method-invocation statement expression may discard its result. The target type selects the interpretation.

### Overload Ambiguity

Given overloads for `Predicate<String>` and `Function<String,Boolean>`, `text -> text.isEmpty()` may match both. Assign it first or cast:

```java
process((Predicate<String>) text -> text.isEmpty());
```

Return type alone does not always rescue overload resolution.

### Short-Circuit Side Effects

For `first.and(second)`, `second` does not run when `first` returns false. For `first.or(second)`, `second` does not run when `first` returns true. Counter-based exam questions depend on this order.

### Compose Versus AndThen

```java
Function<String, String> trim = text -> text.trim();
Function<String, Integer> length = text -> text.length();
```

`trim.andThen(length)` is valid and produces `String -> Integer`. `length.compose(trim)` is equivalent. `length.andThen(trim)` is invalid because `trim` cannot consume an `Integer`.

### Primitive Naming

`IntFunction<String>` takes an int and returns a string. `ToIntFunction<String>` takes a string and returns an int. `IntUnaryOperator` takes and returns int. Read `To` as describing the result direction.

### Effective Finality

```java
int limit;
limit = 10;
Predicate<String> test = text -> text.length() >= limit;
```

This can be effectively final because `limit` is assigned exactly once before use. A second assignment anywhere in the reachable scope prevents capture.

### `this` Resolution

Inside an instance-method lambda, `this.field` names the enclosing object's field. Inside an anonymous class, `this.field` names the anonymous object's field. This semantic difference matters when converting between forms.

### Intersection Targets

A cast can target an intersection containing one functional interface plus marker interfaces, such as `(Predicate<String> & Serializable)`. The intersection must still induce one compatible abstract method.

## Practical Design Tradeoffs

The promotion engine receives behavior instead of hard-coding one campaign. This supports focused tests and configurable policies without creating a class for every tiny strategy. Named classes remain preferable when behavior has substantial state, lifecycle, documentation, or multiple cooperating methods.

Use standard interfaces when their shapes communicate intent. Define a domain-specific functional interface when the method name, checked exception, or domain contract adds real clarity. Avoid wrapping every lambda in a custom type without benefit.

Keep predicates and functions pure when possible. Pure behavior is easier to compose, retry, parallelize, and test. Consumers make side effects explicit; the engine's audit consumer deliberately owns storage and printing order.

Primitive specializations can avoid allocation and unboxing overhead, but use them where measurement or repeated numeric processing justifies the reduced generic flexibility.

Validate injected functional dependencies. A constructor accepting six behaviors is educational here; production design might group stable promotion policy into a cohesive object once parameters begin changing together.

## Exam Traps

- A functional interface has one abstract method, not necessarily one method total.
- `@FunctionalInterface` is optional but compiler-checked when present.
- A lambda requires a target functional-interface type.
- `var lambda = x -> x` is illegal because no target exists.
- One inferred parameter may omit parentheses; zero or multiple parameters may not.
- Parameter types are all inferred, all explicit, or all `var`.
- Value-returning blocks must return on every reachable path.
- Standard functional interfaces generally do not declare checked exceptions.
- `Predicate<T>` returns primitive boolean; `Function<T,Boolean>` returns boxed Boolean.
- `UnaryOperator<T>` preserves one type; `BinaryOperator<T>` preserves one type across two inputs and one result.
- `IntFunction<R>` consumes int; `ToIntFunction<T>` produces int.
- Predicate `and` and `or` short-circuit.
- `andThen` runs the receiver first; `compose` runs its argument first.
- Captured locals must be final or effectively final.
- A captured object's state may mutate while its local reference remains effectively final.
- Lambda `this` refers to the enclosing instance.
- Lambda identity and implementation class should not be relied upon.

## Quiz

1. Which interface matches `item -> item.quantity() > 0` without boxing the result?

    - [ ] A. `Consumer<CartItem>`
    - [ ] B. `Predicate<CartItem>`
    - [ ] C. `Supplier<CartItem>`
    - [ ] D. `UnaryOperator<CartItem>`

<details>
<summary>Show answer</summary>

B. `Predicate<T>.test` accepts one `T` and returns primitive boolean.

[Read more](#four-core-shapes)

</details>

2. Which statement about a functional interface is true?

    - [ ] A. It may declare only one method of any kind.
    - [ ] B. It must use `@FunctionalInterface`.
    - [ ] C. It has one logical abstract method and may have default methods.
    - [ ] D. It cannot extend another interface.

<details>
<summary>Show answer</summary>

C. Default, static, and private methods do not prevent functional-interface status.

[Read more](#the-sam-rule)

</details>

3. Why does `var test = text -> text.isEmpty();` fail?

    - [ ] A. Lambdas cannot return boolean.
    - [ ] B. `var` supplies no functional-interface target type.
    - [ ] C. Lambda parameters must always be explicit.
    - [ ] D. `String.isEmpty` is inaccessible.

<details>
<summary>Show answer</summary>

B. A lambda needs contextual target typing, which this initializer lacks.

[Read more](#target-typing)

</details>

4. Choose two. Which parameter lists are valid lambda syntax?

    - [ ] A. `(String left, String right)`
    - [ ] B. `(String left, right)`
    - [ ] C. `(var left, var right)`
    - [ ] D. `(var left, String right)`

<details>
<summary>Show answer</summary>

A and C. Parameter declarations cannot mix inferred, explicit, or `var` styles.

[Read more](#lambda-syntax)

</details>

5. Which interface accepts a `CartItem` and returns primitive `int`?

    - [ ] A. `IntFunction<CartItem>`
    - [ ] B. `ToIntFunction<CartItem>`
    - [ ] C. `IntSupplier`
    - [ ] D. `IntPredicate`

<details>
<summary>Show answer</summary>

B. `ToIntFunction<T>.applyAsInt` converts `T` to int.

[Read more](#primitive-specializations)

</details>

6. For predicates `first` and `second`, when does `second` run in `first.and(second)`?

    - [ ] A. Always before `first`
    - [ ] B. Only when `first` returns true
    - [ ] C. Only when `first` returns false
    - [ ] D. Never

<details>
<summary>Show answer</summary>

B. Predicate `and` short-circuits when the first result is false.

[Read more](#predicate-composition)

</details>

7. Given `trim: String -> String` and `length: String -> Integer`, which composition is valid?

    - [ ] A. `trim.andThen(length)`
    - [ ] B. `length.andThen(trim)`
    - [ ] C. `trim.compose(length)`
    - [ ] D. None

<details>
<summary>Show answer</summary>

A. Trim produces the string that length consumes.

[Read more](#compose-versus-andthen)

</details>

8. Which local variable can a lambda capture?

    - [ ] A. A local assigned once and never reassigned
    - [ ] B. Any local reassigned after lambda creation
    - [ ] C. Only a static field
    - [ ] D. Only a method parameter named `final`

<details>
<summary>Show answer</summary>

A. Captured locals must be final or effectively final.

[Read more](#local-capture)

</details>

9. What does `firstConsumer.andThen(secondConsumer)` do if the first consumer throws?

    - [ ] A. Runs the second first
    - [ ] B. Suppresses the exception and runs the second
    - [ ] C. Does not run the second
    - [ ] D. Retries both consumers

<details>
<summary>Show answer</summary>

C. Composition executes in order; abrupt completion prevents the later consumer.

[Read more](#consumer-composition)

</details>

10. Which statement about checked exceptions in lambdas is true?

    - [ ] A. Every lambda may throw any checked exception.
    - [ ] B. A lambda may throw checked exceptions allowed by its target SAM.
    - [ ] C. Standard `Function` declares `throws Exception`.
    - [ ] D. Checked exceptions are ignored in lambda bodies.

<details>
<summary>Show answer</summary>

B. The target method's throws clause controls checked exceptions from the lambda.

[Read more](#checked-exceptions)

</details>

## Debugging

When a lambda does not compile, write the target SAM signature first. Compare parameter count, parameter types, return type, and checked exceptions with the lambda body.

For ambiguous overloads, assign the lambda to a typed local or cast it to the intended functional interface. Do not guess from lambda text without target context.

For capture errors, find every assignment to the local variable across its scope. Move a stable value into a final local or redesign changing state explicitly rather than hiding it in a mutable array workaround.

For unexpected composition results, write each function as `Input -> Output`, then trace `compose` or `andThen` one stage at a time. For predicates, account for short-circuiting.

For missing side effects, inspect consumer order and exceptions. If a first composed consumer fails, later consumers do not execute.

## Practice Lab

Extend checkout with a shipping-rule pipeline.

1. Create an immutable `ShipmentQuote` containing destination, weight, subtotal, and member status.
2. Compose at least three `Predicate<ShipmentQuote>` values for free-shipping eligibility.
3. Use short-circuiting to guard a later predicate that assumes an earlier validation passed.
4. Use `ToIntFunction<ShipmentQuote>` to calculate base shipping cents.
5. Use `IntUnaryOperator` to apply a numeric surcharge or discount.
6. Compose two `Function` values to build a printable quote label.
7. Use a `Supplier<String>` for a policy version and composed consumers for audit destinations.
8. Capture an effectively final threshold and demonstrate which reassignment would make capture illegal.
9. Write one custom functional interface that permits a checked exception, then compare it with standard `Function`.
10. Record expected invocation order and output before running the pipeline.

Compile after each focused change and compare actual behavior with your prediction. For every behavior, identify the target interface, its abstract method, and the order in which composed functions run.
