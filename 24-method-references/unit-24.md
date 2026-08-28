[Index](../README.md)

# Method References

## Goal

Use method references when an existing method or constructor already supplies a required behavior. You will first read the functional-interface and lambda forms that method references abbreviate, then use all four reference forms, map receiver and argument positions, let target types select overloads and constructors, create arrays, and diagnose ambiguity and exception compatibility.

The order-import feature parses rows, labels summaries, tests quantities, constructs requests, and allocates a typed batch through references. Unit 25 develops stream pipelines; this unit invokes references directly through functional interfaces so target typing remains visible.

## First Mental Model

A functional interface describes one operation. For example, `Function<String, OrderRequest>` describes an operation that accepts a `String` and returns an `OrderRequest`. Its abstract method is:

```java
OrderRequest apply(String value)
```

A lambda expression supplies that operation directly. The parameter is written before `->`, and the behavior is written after it:

```java
Function<String, OrderRequest> parserLambda =
    row -> OrderRequestParser.parse(row);
```

Read this as: accept one value named `row`, pass it to `parse`, and return the resulting `OrderRequest`. Code invokes the behavior with `parserLambda.apply("O-100:2")`.

A method reference is a shorter form for this forwarding lambda when one existing method already performs the complete operation:

```java
Function<String, OrderRequest> parser = OrderRequestParser::parse;
```

The lambda and method reference above implement the same `Function` operation. Think in three steps when reading a reference:

1. Write the functional interface's abstract method signature.
2. Expand the reference into a lambda with `->` so every argument is visible.
3. Verify that the lambda merely forwards those arguments to the named method or constructor.

Here, `Function<String,OrderRequest>` requires `OrderRequest apply(String)`, so the equivalent lambda is `row -> OrderRequestParser.parse(row)`.

The application also uses these standard functional-interface shapes:

| Interface | Abstract operation | Behavior shape |
| --- | --- | --- |
| `Function<T,R>` | `R apply(T value)` | One input, one result |
| `BiFunction<T,U,R>` | `R apply(T first, U second)` | Two inputs, one result |
| `BiPredicate<T,U>` | `boolean test(T first, U second)` | Two inputs, boolean result |
| `IntFunction<R>` | `R apply(int value)` | Primitive `int` input, one result |

## Glossary

| Term | Meaning |
| --- | --- |
| functional interface | An interface whose one abstract operation can be supplied by a lambda or method reference. |
| lambda expression | A target-typed behavior written with parameters, `->`, and a body. |
| method reference | Compact syntax naming a method to implement a functional-interface target. |
| target type | The functional interface supplying parameter and return types. |
| static reference | `TypeName::staticMethod`. |
| bound reference | `expression::instanceMethod`, with receiver captured in the reference. |
| unbound reference | `TypeName::instanceMethod`, with receiver supplied as the first SAM argument. |
| constructor reference | `TypeName::new`, selecting a constructor from the target signature. |
| array constructor reference | `ElementType[]::new`, creating an array from a length. |
| receiver | The object on which an instance method executes. |
| exact reference | A reference whose compile-time declaration is known without target-driven search. |
| inexact reference | A reference needing the target type to select among overloads or forms. |

## Run This Unit Independently

From this directory, compile with Java 21 and run the application:

```text
javac --release 21 -Xlint:all -Werror *.java
java OrderReferenceApplication
```

Expected output:

```text
Parsed row: O-100 x2
Parsed fields: O-101 x3
Bound label: [IMPORT] O-100 x2
Minimum 2: true
Constructed: O-102 x4
Array: 2/null
```

`OrderRequest` supplies instance behavior and a two-argument canonical constructor. `OrderRequestParser` supplies overloaded static methods. `OrderLabeler` supplies bound instance behavior. `OrderReferenceApplication` assigns and invokes each reference.

## Reading the Example

Two target types select two overloads with the same method name:

```java
Function<String, OrderRequest> parseRow = OrderRequestParser::parse;
BiFunction<String, Integer, OrderRequest> parseFields = OrderRequestParser::parse;
```

For `parseRow`, the target requires one string input, so Java selects `parse(String)`. For `parseFields`, the target requires a string and an integer-compatible argument, so Java selects `parse(String,int)`. Creating the references does not parse anything; invocation begins when `apply` is called.

Two unbound references use `OrderRequest` as a type name:

```java
Function<OrderRequest, String> summarize = OrderRequest::summary;
BiPredicate<OrderRequest, Integer> hasMinimum = OrderRequest::hasMinimumQuantity;
```

The functional method's first argument supplies the receiver. Their lambda equivalents are:

```java
request -> request.summary()
(request, minimum) -> request.hasMinimumQuantity(minimum)
```

The bound reference captures one particular labeler:

```java
var labeler = new OrderLabeler("IMPORT");
Function<String, String> addLabel = labeler::label;
```

Because the receiver already exists, the functional argument maps only to `label`'s string parameter. Invoking it produces `[IMPORT] O-100 x2`.

The object constructor reference uses the target's two parameters to select the record constructor:

```java
BiFunction<String, Integer, OrderRequest> construct = OrderRequest::new;
```

Its equivalent lambda is `(orderId, quantity) -> new OrderRequest(orderId, quantity)`.

Finally, `OrderRequest[]::new` targets `IntFunction<OrderRequest[]>`. The functional integer supplies array length. A length-two reference array starts with both elements null; after assigning index zero, index one remains null.

## Reference Forms

### Static Method References

Form:

```java
TypeName::staticMethod
```

Equivalent pattern:

```java
(args) -> TypeName.staticMethod(args)
```

Example:

```java
Function<String, Integer> parse = Integer::parseInt;
// text -> Integer.parseInt(text)
```

Static references do not capture an object receiver. Target parameters map directly to method parameters.

### Bound Instance References

Form:

```java
expression::instanceMethod
```

Equivalent pattern:

```java
(args) -> expression.instanceMethod(args)
```

Example:

```java
var prefix = "ORDER-";
Function<String, String> label = prefix::concat;
// suffix -> prefix.concat(suffix)
```

The receiver expression is evaluated when the reference is created, not every time it is invoked. If the evaluated receiver is null, reference creation throws `NullPointerException` immediately.

Bound references capture a receiver similarly to lambdas capturing a local reference. The functional parameter count matches only the named method's explicit parameters.

### Unbound Instance References

Form:

```java
TypeName::instanceMethod
```

Equivalent pattern:

```java
(receiver, args) -> receiver.instanceMethod(args)
```

Examples:

```java
Function<String, String> trim = String::trim;
BiPredicate<String, String> startsWith = String::startsWith;
```

Their equivalent lambdas are `text -> text.trim()` and `(text, prefix) -> text.startsWith(prefix)`. The first functional argument becomes the receiver; remaining arguments become method parameters.

A type-name reference may also find a static method. The target type and applicable declarations determine which interpretation works.

### Constructor References

Form:

```java
TypeName::new
```

Equivalent pattern:

```java
(args) -> new TypeName(args)
```

Examples:

```java
Supplier<ArrayList<String>> empty = ArrayList::new;
IntFunction<ArrayList<String>> withCapacity = ArrayList::new;
BiFunction<String, Integer, OrderRequest> request = OrderRequest::new;
```

The target parameter list selects the matching constructor. The target return type must be compatible with the constructed object.

### Array Constructor References

Form:

```java
ElementType[]::new
```

The target has one `int`-compatible length input and returns the array type:

```java
IntFunction<String[]> strings = String[]::new;
String[] result = strings.apply(3);
```

This is equivalent to `length -> new String[length]`. A negative length throws `NegativeArraySizeException` when invoked.

## Target Typing and Resolution

### References Need Functional Targets

Like lambdas, references are poly expressions in target-typing contexts. This is illegal because `var` does not provide a target:

```java
// var parser = OrderRequestParser::parse;
```

Supply an assignment type, method-argument target, return context, or explicit cast.

### Parameter and Return Compatibility

A candidate method must accept arguments compatible with the functional parameters after receiver mapping. Its result must be compatible with the functional return type, unless a statement-expression result is legally discarded for a void target.

Autoboxing, unboxing, primitive widening, and reference conversion may participate. For example, `BiFunction<String,Integer,OrderRequest>` can target a method whose second parameter is `int` because `Integer` is unboxed.

### Overload Selection

The target signature helps select overloaded methods:

```java
Function<String, OrderRequest> one = OrderRequestParser::parse;
BiFunction<String, Integer, OrderRequest> two = OrderRequestParser::parse;
```

If several overloads remain applicable and none is most specific, compilation fails as ambiguous. Assign to a more precise target or use an equivalent lambda with explicit parameter types.

### Invocation Timing

Creating a reference does not invoke its method or constructor. Side effects, argument validation, and ordinary exceptions happen when the SAM is invoked. The important exception is bound receiver evaluation: dereferencing a null receiver fails during reference creation.

### Access and Context

A referenced member must be accessible at the reference location. Static context cannot use `this::method` because no enclosing instance exists. `super::method` can form a bound reference in an instance context and deliberately target superclass behavior.

## Compare References and Lambdas

| Reference | Equivalent lambda shape |
| --- | --- |
| `Type::staticMethod` | `args -> Type.staticMethod(args)` |
| `object::instanceMethod` | `args -> object.instanceMethod(args)` |
| `Type::instanceMethod` | `(object, args) -> object.instanceMethod(args)` |
| `Type::new` | `args -> new Type(args)` |
| `Type[]::new` | `length -> new Type[length]` |

| Example | Target | Receiver source |
| --- | --- | --- |
| `labeler::label` | `Function<String,String>` | Captured `labeler` |
| `OrderRequest::summary` | `Function<OrderRequest,String>` | First SAM argument |
| `OrderRequest::hasMinimumQuantity` | `BiPredicate<OrderRequest,Integer>` | First SAM argument |
| `OrderRequestParser::parse` | `Function<String,OrderRequest>` | No receiver; static |

| Prefer reference when | Prefer lambda when |
| --- | --- |
| Behavior simply forwards arguments. | Arguments must be reordered or transformed. |
| Existing method name communicates intent. | Additional validation or branching is needed. |
| Target makes overload selection clear. | Reference would be ambiguous or obscure. |
| Constructor directly matches factory shape. | Construction requires setup after `new`. |

## Boundary and Failure Cases

### Null Bound Receiver

```java
String prefix = null;
// Function<String,String> add = prefix::concat;
```

Creating this bound reference throws `NullPointerException`. An equivalent lambda `suffix -> prefix.concat(suffix)` defers failure until invocation because it dereferences inside the body.

### Ambiguous Overloads

Overloaded methods with equally applicable signatures may make a reference ambiguous. Expand to a lambda, add explicit parameter types, or assign through an exact functional interface.

### Checked Exceptions

The referenced declaration may throw checked exceptions only if the target SAM permits them. Standard `Function` does not declare checked exceptions, so a reference to a checked-throwing method needs handling or a custom functional interface.

### Void and Value Adaptation

A value-returning method can sometimes implement a void-returning SAM because a method invocation's result may be discarded. A void method cannot implement a value-returning SAM.

### Generic Methods

References to generic methods use target context and argument inference. In difficult cases, an explicit type witness can precede the method name, such as `Utility::<String>copy`, if syntax and declaration permit it.

### Constructor Accessibility and Abstract Types

A constructor reference must name an accessible concrete class or valid array type. Interfaces and abstract classes cannot be instantiated with `Type::new`, though the target return type may itself be an interface implemented by the concrete result.

### Primitive and Wrapper Mismatch

Boxing and unboxing can make candidates applicable, but overloads involving primitive and wrapper types can still become surprising or ambiguous. Write the target signature and inspect each conversion.

## Exam-Level Combinations

### Receiver Adds a Parameter

For unbound `String::substring`, target arity determines the method:

```java
BiFunction<String, Integer, String> tail = String::substring;
```

The first functional input is the receiver, and the second is the method's `beginIndex`. This selects the one-argument instance overload.

### Bound Versus Unbound Arity

`text::startsWith` can target `Predicate<String>` because only the prefix remains. `String::startsWith` can target `BiPredicate<String,String>` because it needs receiver and prefix.

### Static and Instance Name Collision

For `Type::name`, Java can consider applicable static methods and unbound instance methods under the language's exact rules. Do not decide only from syntax; map the target parameters and declarations.

### Overloaded Constructors

```java
Supplier<ArrayList<String>> first = ArrayList::new;
IntFunction<ArrayList<String>> second = ArrayList::new;
```

The first selects the no-argument constructor. The second selects the capacity constructor. Capacity does not create elements.

### Array Runtime Type

```java
IntFunction<OrderRequest[]> factory = OrderRequest[]::new;
Object array = factory.apply(2);
```

The runtime object is still `OrderRequest[]`, preserving array component checks.

### Return Value Discard

```java
Consumer<List<String>> clear = List::clear;
BiConsumer<List<String>, String> add = List::add;
```

`List.add` returns boolean, but the `BiConsumer` target discards it. The invocation still performs the addition.

### Method Reference Does Not Capture Arguments

A bound reference captures only its receiver. Method arguments arrive on every SAM invocation. To fix an ordinary argument, use a lambda such as `request -> request.hasMinimumQuantity(2)`.

### Evaluation Order

For `expression::method`, Java evaluates `expression` once at creation. For a lambda `arg -> expression.method(arg)`, `expression` inside the body is evaluated on every invocation. This can change side effects and object selection.

## Practical Design Tradeoffs

Method references remove forwarding noise when the existing method name already states the behavior. `OrderRequest::summary` is clearer than `request -> request.summary()` once receiver mapping is understood.

Do not force conversion. A lambda is clearer when it binds ordinary arguments, reorders values, performs validation, combines calls, or clarifies an overload. Concision is not the only goal.

Constructor references are useful for injectable factories and generic APIs because callers provide creation behavior without exposing construction inside the consumer. Prefer named factories over constructors when validation, caching, or a more descriptive creation concept matters.

Bound references retain their receiver. Long-lived references can therefore extend an object's lifetime. Be deliberate when storing references to large stateful services or short-lived resources.

Target types are part of readable design. Assigning a complex or overloaded reference to a named functional variable can make the selected signature obvious and produce better diagnostics.

## Exam Traps

- A method reference requires a functional-interface target type.
- `var reference = Type::method` is illegal without target context.
- Reference creation usually does not invoke the member.
- A bound receiver expression is evaluated once during reference creation.
- A null bound receiver throws during creation, earlier than an equivalent lambda may.
- Static reference parameters map directly to method parameters.
- An unbound instance reference adds the receiver as the first SAM parameter.
- A bound instance reference already owns its receiver.
- Target types select overloaded methods and constructors.
- Boxing, unboxing, widening, and reference conversion may participate.
- A value-returning invocation may target a void SAM by discarding the result.
- Checked exceptions must fit the target SAM declaration.
- `Type::new` constructs objects; `Type[]::new` constructs arrays.
- Array constructor references accept one length argument.
- Method references cannot directly bind ordinary non-receiver arguments.
- `this::method` is unavailable where no `this` exists.

## Quiz

1. Which form names a static method reference?

    - [ ] A. `object::method`
    - [ ] B. `Type::method`
    - [ ] C. `Type::new`
    - [ ] D. `Type[]::new`

<details>
<summary>Show answer</summary>

B. A type name followed by a static method name is the static reference form, subject to declaration resolution.

[Read more](#static-method-references)

</details>

2. What is the equivalent lambda shape for `labeler::label`?

    - [ ] A. `labeler -> labeler.label()`
    - [ ] B. `text -> labeler.label(text)`
    - [ ] C. `(labeler, text) -> labeler.label(text)`
    - [ ] D. `() -> new labeler()`

<details>
<summary>Show answer</summary>

B. The bound receiver is captured; the SAM argument supplies only the method argument.

[Read more](#bound-instance-references)

</details>

3. Which target fits unbound `OrderRequest::summary`?

    - [ ] A. `Supplier<String>`
    - [ ] B. `Function<OrderRequest,String>`
    - [ ] C. `Consumer<String>`
    - [ ] D. `BiFunction<OrderRequest,String,String>`

<details>
<summary>Show answer</summary>

B. The function input supplies the receiver, and `summary` supplies the string result.

[Read more](#unbound-instance-references)

</details>

4. For `BiPredicate<OrderRequest,Integer> test = OrderRequest::hasMinimumQuantity`, what supplies the receiver?

    - [ ] A. The captured target object
    - [ ] B. The first functional argument
    - [ ] C. The second functional argument
    - [ ] D. The method return value

<details>
<summary>Show answer</summary>

B. Unbound instance references use their first SAM argument as receiver.

[Read more](#unbound-instance-references)

</details>

5. Why can the same `OrderRequestParser::parse` select one- and two-argument overloads?

    - [ ] A. References invoke every overload.
    - [ ] B. Runtime reflection chooses randomly.
    - [ ] C. Different target signatures guide overload resolution.
    - [ ] D. Return values are ignored.

<details>
<summary>Show answer</summary>

C. `Function` and `BiFunction` provide different parameter lists that select applicable overloads.

[Read more](#overload-selection)

</details>

6. Which target fits `OrderRequest[]::new`?

    - [ ] A. `Supplier<OrderRequest>`
    - [ ] B. `Function<OrderRequest,Integer>`
    - [ ] C. `IntFunction<OrderRequest[]>`
    - [ ] D. `Consumer<OrderRequest[]>`

<details>
<summary>Show answer</summary>

C. An array constructor consumes a length and returns the typed array.

[Read more](#array-constructor-references)

</details>

7. When is the receiver expression in `expression::method` evaluated?

    - [ ] A. Never
    - [ ] B. Once when the reference is created
    - [ ] C. Twice per invocation
    - [ ] D. Only after the SAM returns

<details>
<summary>Show answer</summary>

B. A bound reference captures the receiver value established at creation.

[Read more](#bound-instance-references)

</details>

8. What happens when a bound receiver evaluates to null?

    - [ ] A. The reference safely returns null.
    - [ ] B. Failure is deferred until invocation in all cases.
    - [ ] C. Reference creation throws `NullPointerException`.
    - [ ] D. The reference becomes static.

<details>
<summary>Show answer</summary>

C. Bound-reference creation checks the evaluated receiver.

[Read more](#null-bound-receiver)

</details>

9. Choose two. Which constructor references can target the shown interfaces?

    - [ ] A. `Supplier<ArrayList<String>> empty = ArrayList::new`
    - [ ] B. `IntFunction<ArrayList<String>> sized = ArrayList::new`
    - [ ] C. `Predicate<String> list = ArrayList::new`
    - [ ] D. `Consumer<Integer> list = ArrayList::new`

<details>
<summary>Show answer</summary>

A and B. Their target signatures select the no-argument and integer-capacity constructors.

[Read more](#overloaded-constructors)

</details>

10. What is the best first debugging step for an ambiguous method reference?

    - [ ] A. Remove its target type.
    - [ ] B. Expand it into a lambda and write the SAM signature.
    - [ ] C. Convert every parameter to `Object`.
    - [ ] D. Invoke it through reflection.

<details>
<summary>Show answer</summary>

B. Receiver and argument positions become explicit in the expanded lambda and target signature.

[Read more](#ambiguous-overloads)

</details>

## Debugging

For a compile failure, write the target SAM signature, classify the reference as static, bound, unbound, constructor, or array constructor, and expand it into a lambda.

For an unbound reference, place the receiver in the first functional parameter. For a bound reference, remove the receiver from the parameter list and verify the captured expression's type and nullability.

For overload ambiguity, list candidate parameter types after receiver mapping. Assign the reference to a precise functional interface or use an explicitly typed lambda.

For unexpected timing or side effects, remember that a bound receiver expression runs at creation while method arguments and the method body run at invocation.

For checked-exception errors, compare the referenced declaration's `throws` clause with the target SAM. Use a compatible custom interface or handle the exception through an ordinary lambda.

## Practice Lab

Extend order import with shipment creation references.

1. Add a `Shipment` type with overloaded constructors for an order ID alone and an order ID plus carrier.
2. Use `Function` and `BiFunction` constructor targets to select both overloads.
3. Add one static parser reference for shipment rows.
4. Add a bound label reference using a configured warehouse object.
5. Add an unbound no-argument instance reference for shipment summary.
6. Add an unbound instance reference with one ordinary argument and identify receiver position.
7. Create a typed shipment array with an array constructor reference.
8. Demonstrate one overloaded method reference whose target removes ambiguity.
9. Demonstrate null bound-receiver timing and compare it with an equivalent lambda.
10. Write and invoke the equivalent lambda beside every reference, proving equal successful output.

Write each target SAM signature before coding. Compile after each focused change, then expand every reference into an equivalent lambda and verify that both forms produce the same result.
