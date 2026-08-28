[Index](../README.md)

# Stream Pipelines

## Goal

Use Java streams to describe lazy, one-use computations over order data. Trace values and types through a pipeline, choose operations that match the intended cardinality, and recognize when a terminal operation can stop early.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
java OrderStreamApplication
```

Expected output:

```text
High value: [HD-5, KB-21]
Total cents: 4300
Expanded: [KB-21, KB-21, MS-10, KB-21, HD-5, HD-5, HD-5]
Shipping window: [3, 4, 5, 6]
Generated labels: 3
Any storage: true
First accessory: KB-21
Consumed count: 4
Reuse rejected
```

## Vocabulary and Purpose

A collection stores values. A stream does not store values; it represents a route through values from a source to a result.

A stream pipeline has three parts:

1. A **source** supplies elements. `lines.stream()` uses a list as its source.
2. Zero or more **intermediate operations** describe transformations. Examples include `filter`, `map`, `distinct`, and `sorted`.
3. One **terminal operation** requests a result or side effect. Examples include `count`, `toList`, `reduce`, `findFirst`, and `anyMatch`.

Intermediate operations are lazy. Calling `filter` does not immediately inspect the list. Processing starts when a terminal operation executes. After a terminal operation, that stream is consumed and cannot be reused.

The source collection is different from the stream created from it. Consuming a stream does not consume its source. You may call `lines.stream()` again to create a fresh pipeline over the same list.

Streams are useful when a computation reads naturally as a sequence of questions: which values qualify, which property should continue, whether duplicates matter, whether order matters, and whether one answer is enough.

## Minimal Runnable Example

The shortest business pipeline in this unit selects high-value SKUs:

```java
List<String> skus = lines.stream()
        .filter(line -> line.subtotalCents() >= 1_000)
        .map(OrderLine::sku)
        .distinct()
        .sorted()
        .toList();
```

Read its type after every stage:

| Expression | Conceptual type | Meaning |
| --- | --- | --- |
| `lines.stream()` | `Stream<OrderLine>` | Order lines enter. |
| `.filter(...)` | `Stream<OrderLine>` | Some order lines remain. |
| `.map(OrderLine::sku)` | `Stream<String>` | Each remaining line becomes a SKU. |
| `.distinct()` | `Stream<String>` | Repeated SKUs are removed. |
| `.sorted()` | `Stream<String>` | SKUs follow natural string order. |
| `.toList()` | `List<String>` | The stream ends and produces a list. |

`filter` can remove elements but cannot change their type. `map` produces exactly one output for each input it receives and can change the element type.

## Reading the Example

`OrderLine` is an immutable domain value. Its `subtotalCents()` method multiplies quantity by unit price, keeping that business calculation out of pipeline expressions.

`OrderStreamAnalytics` owns reusable order computations:

- `highValueSkus` filters, maps, removes duplicates, sorts, and materializes a result.
- `totalCents` enters an `IntStream` and reduces subtotals to one integer.
- `expandedSkus` uses `mapMulti` because one order line can emit several unit-level SKU values.
- `shippingWindow` creates integer values without a collection source, then applies prefix operations.
- `generatedLabels` safely bounds a potentially infinite generated stream.

`OrderStreamApplication` supplies representative data and shows terminal operations with different result shapes. `anyMatch` returns a primitive `boolean`. `findFirst` returns an `Optional<String>` because no matching line might exist. The final block deliberately tries to reuse a consumed stream and labels the resulting `IllegalStateException`.

The service methods accept reusable collections and create fresh streams internally. Callers therefore do not need to coordinate ownership of a one-use stream.

## Step-by-Step Execution Trace

Trace `highValueSkus(lines, 1_000)` one source element at a time.

| Source line | Subtotal | Passes filter? | Mapped SKU |
| --- | ---: | --- | --- |
| `KB-21`, quantity 2, price 700 | 1400 | yes | `KB-21` |
| `MS-10`, quantity 1, price 400 | 400 | no | not evaluated |
| `KB-21`, quantity 1, price 700 | 700 | no | not evaluated |
| `HD-5`, quantity 3, price 600 | 1800 | yes | `HD-5` |

The stream reaches `sorted` with `KB-21` and `HD-5`. Sorting produces `HD-5`, then `KB-21`. `toList` returns `[HD-5, KB-21]`.

Notice that `map` never runs for filtered-out values. A value that fails one stage does not reach later stages.

Now trace the short-circuiting pipeline:

```java
boolean anyStorage = lines.stream()
        .anyMatch(line -> line.category().equals("STORAGE"));
```

The predicate returns `false` for the first three lines and `true` for `HD-5`. At that point `anyMatch` has a complete answer and stops. If more elements followed, this sequential pipeline would not need to test them. By contrast, `count`, `toList`, and an ordinary total reduction require all relevant elements from a finite source.

## Language and API Mechanics

### Creating Streams

Common reference-stream sources include:

```java
lines.stream();
Stream.of("A", "B");
Stream.empty();
Stream.ofNullable(possiblyNull);
Stream.concat(first, second);
```

`Stream.ofNullable(null)` creates an empty stream. `Stream.of((String) null)` creates a one-element stream whose element is `null`.

Generated streams need a termination plan:

```java
Stream.iterate(1, value -> value <= 5, value -> value + 1);
Stream.iterate(1, value -> value + 1).limit(5);
Stream.generate(() -> "LABEL").limit(3);
```

The three-argument `iterate` stops when its predicate becomes false. The two-argument `iterate` and `generate` are potentially infinite.

### Intermediate Operations

`filter`, `map`, `flatMap`, and `mapMulti` are stateless: processing one element does not require retaining all earlier elements. `distinct` and `sorted` are stateful. `distinct` remembers values already encountered, while `sorted` generally buffers all input before emitting sorted results.

`limit` and `skip` select by count. `takeWhile` and `dropWhile` select an encounter-order prefix:

```java
Stream.of(2, 4, 1, 6).takeWhile(value -> value % 2 == 0)
```

This emits `2, 4` and stops at `1`. It does not resume at `6`. A filter with the same predicate would emit `2, 4, 6`.

Choose an operation by the number of outputs each input may produce:

| Operation | Outputs per input | Typical use |
| --- | ---: | --- |
| `filter` | zero or one unchanged value | Keep qualifying lines. |
| `map` | exactly one transformed value | Turn a line into its subtotal. |
| `flatMap` | zero or more values from a nested stream | Flatten child collections. |
| `mapMulti` | zero or more values sent to a consumer | Emit several values without a stream per input. |

If an order contains a list of lines, this removes the nesting:

```java
orders.stream().flatMap(order -> order.lines().stream())
```

Using `map(order -> order.lines().stream())` instead produces `Stream<Stream<OrderLine>>`.

### Primitive Streams

`IntStream`, `LongStream`, and `DoubleStream` avoid boxing every primitive value. Mapping reference elements to integers uses `mapToInt`:

```java
IntStream subtotals = lines.stream().mapToInt(OrderLine::subtotalCents);
```

Primitive streams provide terminals such as `sum`, `average`, `min`, and `max`. `boxed()` converts an `IntStream` to `Stream<Integer>`.

### Terminal Operations

| Terminal | Result | May short-circuit? |
| --- | --- | --- |
| `count()` | `long` | no |
| `toList()` | `List<T>` | no |
| `forEach(...)` | `void` | no |
| `reduce(...)` | one combined result | no for an ordinary finite total |
| `findFirst()` | `Optional<T>` | yes |
| `findAny()` | `Optional<T>` | yes |
| `anyMatch(...)` | `boolean` | yes |
| `allMatch(...)` | `boolean` | yes |
| `noneMatch(...)` | `boolean` | yes |

For an empty stream, `anyMatch` is `false`, while `allMatch` and `noneMatch` are `true`. No element disproves either universal statement.

### Reduction

A reduction combines many elements into one value:

```java
int total = lines.stream()
        .mapToInt(OrderLine::subtotalCents)
        .reduce(0, Integer::sum);
```

The identity `0` is neutral for addition. This reduction returns `0` for an empty stream. A reduction without an identity returns `Optional<T>` because an empty stream has no starting element:

```java
Optional<Integer> largest = Stream.of(3, 8, 5).reduce(Integer::max);
```

For parallel correctness, the accumulator must be associative and the identity must be neutral. Addition is associative in ordinary arithmetic; subtraction is not.

## Comparison Tables

### Collection Versus Stream

| Question | Collection | Stream |
| --- | --- | --- |
| Stores elements? | yes | no |
| Reusable? | normally yes | no after a terminal operation |
| Evaluation | retained state changes immediately | intermediate operations are lazy |
| Can represent unbounded input? | not as a completed collection | yes |
| Primary role | retain and organize data | describe computation |

### Similar-Looking Operations

| Pair | Distinction |
| --- | --- |
| `filter` / `takeWhile` | `filter` tests visited elements independently; `takeWhile` ends at the first failure. |
| `limit(n)` / `takeWhile(p)` | `limit` uses a count; `takeWhile` uses a predicate. |
| `map` / `flatMap` | `map` returns one output per input; `flatMap` flattens nested streams. |
| `findFirst` / `findAny` | `findFirst` respects encounter order; `findAny` permits more freedom. |
| `forEach` / `forEachOrdered` | On parallel ordered streams, only `forEachOrdered` preserves encounter order. |
| `stream` / `parallelStream` | Both build pipelines; the latter permits parallel execution. |

`unordered` does not shuffle elements. It removes an ordering constraint from the pipeline. Never infer a stable business result from unspecified ordering.

## Boundary and Failure Cases

Empty pipelines are valid. `count()` returns `0`, `toList()` returns an empty list, `reduce(identity, operator)` returns the identity, and `findFirst()` returns an empty optional.

A consumed stream fails at runtime when reused:

```java
Stream<OrderLine> stream = lines.stream();
long count = stream.count();
stream.findAny();
```

The second terminal operation throws `IllegalStateException`. Create a fresh stream from the reusable source.

A pipeline without a terminal operation performs no traversal:

```java
lines.stream().filter(line -> line.quantity() > 1);
```

This constructs a lazy pipeline and abandons it.

This infinite pipeline does not complete:

```java
Stream.generate(() -> "LABEL").count();
```

Operation order also matters. `limit(10).sorted()` can sort ten generated values. `sorted().limit(10)` cannot emit from an infinite source because `sorted` waits for exhaustion.

Pipeline functions should normally be non-interfering and stateless. Do not mutate the source while traversing it. Do not rely on `peek` for required business behavior; it is intermediate, lazy, and may observe fewer elements when a terminal short-circuits.

## Exam-Level Combinations

Determine each intermediate type before deciding whether a later method exists:

```java
long result = Stream.of("A", "BB", "CCC")
        .map(String::length)
        .filter(length -> length > 1)
        .count();
```

After `map`, the elements are `Integer`; `count` returns primitive `long`. In this variation, `mapToInt` creates `IntStream`, so `sum` is available:

```java
int result = Stream.of("A", "BB", "CCC")
        .mapToInt(String::length)
        .filter(length -> length > 1)
        .sum();
```

Laziness combines with short-circuiting:

```java
long result = Stream.of(1, 2, 3, 4)
        .peek(System.out::print)
        .filter(value -> value % 2 == 0)
        .limit(1)
        .count();
```

The pipeline visits `1`, then `2`, prints `12`, and returns `1`. It does not need `3` or `4`.

Reference streams have three reduction forms:

```java
Optional<T> reduce(BinaryOperator<T> accumulator)
T reduce(T identity, BinaryOperator<T> accumulator)
<U> U reduce(U identity,
             BiFunction<U, ? super T, U> accumulator,
             BinaryOperator<U> combiner)
```

The three-argument form can produce a different result type. Its combiner merges partial results in parallel execution, so the accumulator and combiner must agree on the result representation.

`parallel()` permits but does not guarantee concurrent processing. It does not automatically improve performance. Correct parallel pipelines avoid unsafe shared mutation, use associative reductions and neutral identities, and state ordering requirements explicitly.

## Practical Design Tradeoffs

Streams suit transformations, selections, flattening, matching, and reductions. A loop can be clearer when control flow requires several mutations, checked exception handling, indexed updates, or early exits with several distinct reasons.

Do not force every operation into one long pipeline. Extract domain methods such as `subtotalCents()` and name intermediate business rules when that improves readability.

Prefer application-service methods that accept reusable data and create streams internally. Returning or accepting streams can support deliberate lazy APIs, but it transfers one-use lifecycle responsibilities to callers.

Choose operation order for meaning and cost. Filtering before an expensive map avoids unnecessary transformations. Sorting after a selective filter buffers fewer elements. Reorder stages only when doing so preserves the intended result and side-effect behavior.

Use primitive streams for numeric aggregation when they improve clarity and avoid boxing. Use `mapMulti` when one input emits several outputs and a nested stream per input would be noisy. Use `flatMap` when nested stream or collection structure already belongs to the model.

## Quiz

1. Which statement best describes a stream?

   - [ ] A. It stores elements permanently.
   - [ ] B. It is a reusable collection subtype.
   - [ ] C. It represents a one-use computation over values.
   - [ ] D. It executes every intermediate operation immediately.

<details>
<summary>Show answer</summary>

C. A stream describes a one-use computation; it does not store source elements.

[Read more](#vocabulary-and-purpose)

</details>

<br>

2. Given `lines.stream().filter(p).map(f).count()`, which operation starts traversal?

   - [ ] A. `stream`
   - [ ] B. `filter`
   - [ ] C. `map`
   - [ ] D. `count`

<details>
<summary>Show answer</summary>

D. `count` is terminal. The intermediate operations are lazy.

[Read more](#vocabulary-and-purpose)

</details>

<br>

3. What is the element type after `Stream.of("a", "bb").map(String::length)`?

   - [ ] A. `String`
   - [ ] B. `Integer`
   - [ ] C. `int`
   - [ ] D. `Long`

<details>
<summary>Show answer</summary>

B. Reference-stream `map` produces `Integer` elements. `mapToInt` would produce an `IntStream`.

[Read more](#primitive-streams)

</details>

<br>

4. What does `Stream.of(2, 4, 1, 6).takeWhile(n -> n % 2 == 0).count()` return?

   - [ ] A. `2`
   - [ ] B. `3`
   - [ ] C. `4`
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

A. `takeWhile` emits the matching prefix `2, 4` and stops at `1`.

[Read more](#intermediate-operations)

</details>

<br>

5. Choose two. Which terminal operations can short-circuit?

   - [ ] A. `findFirst`
   - [ ] B. `toList`
   - [ ] C. `anyMatch`
   - [ ] D. `count`

<details>
<summary>Show answer</summary>

A and C. Each can stop once it has enough information to determine its result.

[Read more](#terminal-operations)

</details>

<br>

6. What happens when a second terminal operation is invoked on a consumed stream?

   - [ ] A. The source is traversed again.
   - [ ] B. The terminal result is cached.
   - [ ] C. An `IllegalStateException` is thrown.
   - [ ] D. The compiler rejects the code.

<details>
<summary>Show answer</summary>

C. Stream reuse is a runtime lifecycle error. Create a fresh stream from the source.

[Read more](#boundary-and-failure-cases)

</details>

<br>

7. Why can `Stream.generate(() -> "x").sorted().limit(3).count()` fail to complete?

   - [ ] A. `generate` cannot produce strings.
   - [ ] B. `sorted` waits for the infinite source to end.
   - [ ] C. `limit` is terminal.
   - [ ] D. `count` cannot follow `limit`.

<details>
<summary>Show answer</summary>

B. The stateful sort cannot finish reading an infinite source. Limiting before sorting makes the input finite.

[Read more](#boundary-and-failure-cases)

</details>

<br>

8. Which operation flattens `Stream<List<OrderLine>>` into `Stream<OrderLine>`?

   - [ ] A. `filter`
   - [ ] B. `distinct`
   - [ ] C. `flatMap`
   - [ ] D. `peek`

<details>
<summary>Show answer</summary>

C. `flatMap(list -> list.stream())` emits each nested list's elements into one stream.

[Read more](#intermediate-operations)

</details>

<br>

9. What does `Stream.<String>empty().allMatch(value -> false)` return?

   - [ ] A. `true`
   - [ ] B. `false`
   - [ ] C. `null`
   - [ ] D. It throws an exception.

<details>
<summary>Show answer</summary>

A. No element violates the predicate, so `allMatch` is true for an empty stream.

[Read more](#terminal-operations)

</details>

<br>

10. Which requirement is essential for a parallel reduction?

   - [ ] A. The accumulator must use subtraction.
   - [ ] B. The operation must be associative and the identity neutral.
   - [ ] C. The stream must contain strings.
   - [ ] D. The result must preserve insertion order.

<details>
<summary>Show answer</summary>

B. Partial reductions can be grouped differently, so associativity and a valid identity are required.

[Read more](#reduction)

</details>

## Debugging

When a pipeline produces the wrong result, write the element type and values after every stage. Check these failure patterns:

1. No work appears to happen: locate the terminal operation.
2. A later stage receives the wrong type: compare `map`, `mapToInt`, and `flatMap`.
3. Values disappear too early: distinguish `filter` from prefix operations and inspect operation order.
4. Execution never ends: find an unbounded source before `sorted`, `count`, `toList`, or another exhaustion-requiring operation.
5. Reuse throws `IllegalStateException`: create a new stream from the source.
6. Parallel output changes: remove shared mutation, verify associativity, and make ordering requirements explicit.

Use `peek` only as a temporary observation aid. Place it between suspected stages, attach a terminal operation, and remove it after the trace is understood. Do not turn diagnostic observation into required application behavior.

## Practice Lab

Extend the order analytics feature with a fulfillment report.

1. Add a `backordered` component to a suitable domain value or introduce a separate immutable fulfillment value.
2. Filter to backordered items before performing expensive transformations.
3. Produce sorted, distinct category names.
4. Flatten unit quantities into one SKU per physical unit using either `flatMap` or `mapMulti`, then explain the choice.
5. Compute total backordered value with a primitive stream and reduction.
6. Use `anyMatch`, `allMatch`, and `noneMatch` on populated and empty inputs, predicting each result first.
7. Demonstrate the difference between `filter` and `takeWhile` with an order in which a later element matches after the first failure.
8. Build one finite `iterate` pipeline and one bounded `generate` pipeline.
9. Deliberately reuse a consumed stream, label the exception, then replace the design with fresh streams from a reusable source.
10. Expand one pipeline into an equivalent loop and compare readability, lifecycle, and short-circuit behavior.

Keep the application independently runnable. Compile with `javac --release 21 -Xlint:all -Werror *.java`, record exact expected output before running it, and trace the element type after every intermediate operation.
