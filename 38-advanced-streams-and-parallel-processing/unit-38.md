[Index](../README.md)

# Advanced Streams and Parallel Processing

## Goal

Transform nested order data with object and primitive streams, compose collectors with precise result types, inspect source splitting, and prove that a parallel reduction remains correct when work is regrouped.

## Vocabulary and Purpose

A **stream** is a single-use pipeline over a source. Intermediate operations describe transformations; a terminal operation triggers traversal and produces a result or side effect.

A **primitive stream** specializes a pipeline for `int`, `long`, or `double`, avoiding wrapper objects and adding numeric operations. A **reduction** combines many elements into one result. A **collector** describes mutable reduction through a supplier, accumulator, combiner, finisher, and characteristics.

A **spliterator** traverses a source and may partition it into independent pieces. **Encounter order** is the source-defined order observed by order-sensitive operations. A parallel pipeline may process partitions concurrently, so its behavioral parameters must be non-interfering and usually stateless.

This unit builds one order-reporting slice:

| Type | Responsibility |
| --- | --- |
| `OrderLine` | Immutable SKU, category, quantity, and unit price. |
| `SalesOrder` | Immutable region, delivery flag, and copied line list. |
| `OrderAnalytics` | Stateless stream transformations, reductions, and collectors. |
| `SplitInspection` | Immutable observations from manual source splitting. |
| `OrderAnalyticsApplication` | Creates orders and prints deterministic reports. |

## Run This Unit Independently

Open this directory and run:

```sh
javac --release 21 -Xlint:all -Werror *.java
java OrderAnalyticsApplication
```

Expected output:

```text
Ids: [O-1200, O-1201, O-1202]
Lines: count=4 unitsBySku={BOOK=3, MUG=1, LAMP=2}
Collectors: category={MEDIA=4500, HOME=6200} expedited={false=2, true=1}
Nested: {NORTH=[BOOK, LAMP], SOUTH=[MUG, BOOK]}
Reduction: sequential=10700 parallel=10700
Primitive: max=5000 empty=true stats=4/6/2
Duplicate key: IllegalStateException
Split: SplitInspection[originalEstimate=3, splitEstimate=1, remainderEstimate=2, ordered=true, traversal=[O-1200, O-1201, O-1202]]
```

Remove generated `.class` files after validation.

## Minimal Runnable Example

Flatten each order's line list into one line stream, then sum primitive revenue values:

```java
int revenue = orders.stream()
        .flatMap(order -> order.lines().stream())
        .mapToInt(OrderLine::revenueCents)
        .sum();
```

Group the same lines by category and sum each group downstream:

```java
Map<String, Integer> byCategory = orders.stream()
        .flatMap(order -> order.lines().stream())
        .collect(Collectors.groupingBy(
                OrderLine::category,
                LinkedHashMap::new,
                Collectors.summingInt(OrderLine::revenueCents)));
```

The first pipeline produces one scalar. The second preserves classification and produces one subtotal per category.

## Reading the Example

Read the feature from data shape toward result shape:

1. `OrderLine.revenueCents` multiplies quantity by unit price exactly.
2. `SalesOrder` copies its line list and calculates one order total with `mapToInt` and `sum`.
3. `concatenateIds` joins two ordered sources and maps orders to IDs.
4. `flattenLines` changes `Stream<SalesOrder>` into `Stream<OrderLine>`.
5. Revenue methods convert objects to primitive ints and reduce them sequentially or in parallel.
6. Collector methods group by category, partition by expedited status, flatten lines downstream by region, and merge duplicate SKU quantities.
7. `uniqueByRegion` deliberately omits a merge function so repeated regions reveal the default duplicate-key failure.
8. Primitive maximum and statistics represent present, empty, and aggregate numeric results.
9. `inspectSplit` records size estimates and the `ORDERED` characteristic before traversing both partitions.
10. The application materializes concatenated orders because a consumed stream cannot be reused for independent reports.

## Step-by-Step Execution Trace

### Source Composition

1. Backlog contains `O-1200`.
2. Current orders contain `O-1201` and `O-1202`.
3. `Stream.concat` visits backlog first, then current orders.
4. `toList` materializes `[O-1200, O-1201, O-1202]` as an unmodifiable list.
5. Later report methods obtain fresh streams from that reusable list.

### Flattening and SKU Merge

1. `O-1200` contributes BOOK quantity 2.
2. `O-1201` contributes MUG quantity 1 and BOOK quantity 1.
3. `O-1202` contributes LAMP quantity 2.
4. `flatMap` removes the order-to-lines nesting and yields four lines.
5. `toMap` first associates BOOK with 2.
6. The second BOOK collides; `Math::addExact` merges 2 and 1 into 3.
7. MUG and LAMP retain quantities 1 and 2.

### Revenue Reduction

1. Order totals are 3000, 2700, and 5000 cents.
2. Sequential `sum` computes 10700.
3. Parallel reduction may partition and regroup these values.
4. Identity 0 leaves every subtotal unchanged.
5. Exact integer addition is associative when no overflow occurs.
6. The parallel result is also 10700.

### Collector Composition

1. Lines are classified as MEDIA or HOME.
2. `summingInt` reduces each category to cents: MEDIA 4500, HOME 6200.
3. Orders are partitioned by `expedited`: false count 2, true count 1.
4. Orders are grouped by region.
5. `flatMapping` converts each regional order into its SKU stream.
6. The downstream list receives NORTH `[BOOK, LAMP]` and SOUTH `[MUG, BOOK]`.

### Spliterator

1. A three-order list spliterator reports estimate 3 and `ORDERED`.
2. `trySplit` returns a prefix estimated at 1 element.
3. The original remainder estimates 2 elements.
4. Traversing the split first emits `O-1200`.
5. Traversing the remainder emits `O-1201`, then `O-1202`.

## Stream Lifecycle and Laziness

A stream does not store elements. It connects a source to operations that are usually lazy until a terminal operation begins traversal:

```java
Stream<String> ids = orders.stream()
        .filter(order -> order.expedited())
        .map(SalesOrder::orderId); // no traversal yet

List<String> result = ids.toList(); // terminal operation
```

A stream is single-use. Reusing `ids` after `toList` throws `IllegalStateException`.

Streams may optimize traversal. Do not rely on intermediate-operation side effects occurring a particular number of times when an implementation can derive the terminal answer without them.

A collection can create many streams; a stream cannot be reset. Materialize data only when multiple independent traversals are required and the memory tradeoff is acceptable.

## Concatenation and Flattening

`Stream.concat(first, second)` creates a lazy stream that visits the first source followed by the second. Operating on or closing the combined stream affects both input streams. Once combined and consumed, the inputs must not be reused.

`map` preserves one result position per input:

```java
Stream<List<OrderLine>> nested = orders.stream().map(SalesOrder::lines);
```

`flatMap` permits zero, one, or many results per input and flattens one stream layer:

```java
Stream<OrderLine> lines = orders.stream()
        .flatMap(order -> order.lines().stream());
```

If an order has no lines, it contributes zero elements. An order with three lines contributes three.

Specialized forms include `flatMapToInt`, `flatMapToLong`, and `flatMapToDouble`. Use them when each object produces a primitive stream.

## Primitive Streams

Java provides `IntStream`, `LongStream`, and `DoubleStream`. They avoid boxing and provide numeric terminal operations such as `sum`, `average`, `min`, `max`, and `summaryStatistics`.

Convert object streams with `mapToInt`, `mapToLong`, or `mapToDouble`:

```java
IntStream revenues = orders.stream().mapToInt(SalesOrder::revenueCents);
```

Convert back with `boxed()`:

```java
Stream<Integer> boxed = revenues.boxed();
```

Ranges differ at the upper bound:

```java
IntStream.range(1, 4)       // 1, 2, 3
IntStream.rangeClosed(1, 4) // 1, 2, 3, 4
```

`map` on `IntStream` remains primitive. `mapToObj` produces an object stream. `mapToLong` and `mapToDouble` change primitive specialization.

## Primitive Optionals and Statistics

`max`, `min`, `average`, and `find` operations must represent empty input. Primitive streams use `OptionalInt`, `OptionalLong`, and `OptionalDouble`.

```java
OptionalInt maximum = orders.stream()
        .mapToInt(SalesOrder::revenueCents)
        .max();
```

`OptionalInt` is not a subtype or specialization of `Optional<Integer>` in the type system. It has no generic type argument and supports a smaller primitive-focused API.

Use `isPresent`, `isEmpty`, `getAsInt`, `orElse`, `orElseGet`, `orElseThrow`, and `ifPresent`. Calling `getAsInt` on empty input throws `NoSuchElementException`.

`IntSummaryStatistics` captures count, sum, minimum, maximum, and average in one terminal traversal. For an empty input, count and sum are zero, minimum is `Integer.MAX_VALUE`, maximum is `Integer.MIN_VALUE`, and average is zero.

Statistics accumulate into `long` for the sum, but the input values remain ints.

## Reduction Laws

A reduction combines elements without mutating shared external state. For parallel correctness, its algebraic contract matters.

The identity must satisfy:

$$
I \oplus x = x \quad \text{and} \quad x \oplus I = x
$$

The operation must be associative:

$$
(a \oplus b) \oplus c = a \oplus (b \oplus c)
$$

Integer addition with identity 0 satisfies these laws if arithmetic overflow does not change the intended domain semantics. Subtraction is not associative:

$$
(10 - 5) - 2 \ne 10 - (5 - 2)
$$

Therefore this is grouping-dependent:

```java
values.parallelStream().reduce(0, (left, right) -> left - right);
```

The unit uses:

```java
orders.parallelStream()
        .mapToInt(SalesOrder::revenueCents)
        .reduce(0, Math::addExact);
```

`Math.addExact` detects overflow rather than silently wrapping. A failure remains possible, but successful regroupings preserve the mathematical total.

## Reduce Overloads

Object streams provide three common forms:

```java
Optional<T> reduce(BinaryOperator<T> accumulator)
T reduce(T identity, BinaryOperator<T> accumulator)
<U> U reduce(U identity,
             BiFunction<U, ? super T, U> accumulator,
             BinaryOperator<U> combiner)
```

The no-identity overload returns Optional because an empty stream has no element to return.

The three-argument form permits a result type different from the element type. In parallel, the combiner merges partial U results. The combiner must be compatible with the accumulator and identity.

Do not use mutable identity objects carelessly:

```java
List<String> wrong = stream.parallel().reduce(
        new ArrayList<>(),
        (list, value) -> { list.add(value); return list; },
        (left, right) -> { left.addAll(right); return left; });
```

A mutable collector is the intended abstraction because it creates independent containers for partitions.

## Collector Anatomy

A `Collector<T, A, R>` has:

| Part | Role |
| --- | --- |
| Supplier | Creates a new mutable accumulation container A. |
| Accumulator | Folds one T into A. |
| Combiner | Merges two partial A containers. |
| Finisher | Converts A to result R, unless identity finish applies. |
| Characteristics | Reports properties such as unordered or concurrent accumulation. |

`collect(Collectors.toList())` lets the collector control mutable accumulation. `Stream.toList()` directly returns an unmodifiable list. Do not assume every collector-created list has one fixed implementation or mutability contract unless documented.

Useful collectors include `counting`, `summingInt`, `averagingInt`, `summarizingInt`, `joining`, `minBy`, `maxBy`, `reducing`, `mapping`, `filtering`, `flatMapping`, `collectingAndThen`, and `teeing`.

## Grouping and Downstream Collectors

The simplest grouping shape is:

```java
Map<String, List<SalesOrder>> byRegion = orders.stream()
        .collect(Collectors.groupingBy(SalesOrder::region));
```

The classifier determines key type String. The default downstream collector determines value type `List<SalesOrder>`.

A downstream collector changes the value type:

```java
Map<String, Long> counts = orders.stream().collect(
        Collectors.groupingBy(SalesOrder::region, Collectors.counting()));
```

The unit adds a map supplier:

```java
Collectors.groupingBy(
        OrderLine::category,
        LinkedHashMap::new,
        Collectors.summingInt(OrderLine::revenueCents))
```

This produces `Map<String, Integer>` and preserves deterministic key encounter order through `LinkedHashMap`.

Read collector types from inside out: downstream result first, classifier key second, final map last.

## Mapping, Filtering, and Flat-Mapping Downstream

`mapping` changes each grouped element before downstream reduction:

```java
groupingBy(SalesOrder::region,
        mapping(SalesOrder::orderId, toList()))
```

`filtering` retains the outer groups while selecting elements downstream. This differs from filtering before grouping: downstream filtering can leave an existing key mapped to an empty result.

`flatMapping` maps each grouped input to a stream and flattens those streams into the downstream collector:

```java
Collectors.flatMapping(
        order -> order.lines().stream().map(OrderLine::sku),
        Collectors.toList())
```

This lets regional grouping operate on orders while each map value contains SKUs rather than orders or nested lists.

`collectingAndThen(downstream, finisher)` applies a final transformation, such as `List::copyOf`. `teeing` runs two downstream collectors and merges their results.

## Partitioning

`partitioningBy(predicate)` specializes grouping for a Boolean decision:

```java
Map<Boolean, Long> counts = orders.stream().collect(
        Collectors.partitioningBy(
                SalesOrder::expedited,
                Collectors.counting()));
```

Both Boolean keys are present even if one partition is empty. The one-argument overload produces `Map<Boolean, List<T>>`.

Use partitioning when the domain question is truly binary. Use grouping when classifier values form a wider key space.

The returned map type is an implementation detail unless a documented overload lets you supply it. Do not rely on its iteration order.

## `toMap` and Duplicate Keys

`toMap(keyMapper, valueMapper)` requires unique mapped keys. Source elements can be distinct while keys collide:

```java
orders.stream().collect(Collectors.toMap(
        SalesOrder::region,
        Function.identity()));
```

Two NORTH orders cause `IllegalStateException`.

A merge function defines domain policy:

```java
Collectors.toMap(
        OrderLine::sku,
        OrderLine::quantity,
        Math::addExact,
        LinkedHashMap::new)
```

The merge receives existing and incoming values. Summing duplicate SKU quantities is meaningful; arbitrarily retaining the first order for a supposedly unique region could hide invalid data.

A fourth argument supplies the map implementation. Without it, do not assume insertion ordering.

## Nested Collector Types

For nested grouping, derive types one layer at a time:

```java
Map<String, Map<Boolean, Long>> counts = orders.stream().collect(
        Collectors.groupingBy(
                SalesOrder::region,
                Collectors.partitioningBy(
                        SalesOrder::expedited,
                        Collectors.counting())));
```

1. `counting()` produces Long.
2. `partitioningBy` wraps it as `Map<Boolean, Long>`.
3. `groupingBy` wraps that as `Map<String, Map<Boolean, Long>>`.

Long collector expressions become easier to reason about when you first write the complete target type and sample values for one key.

## Spliterator Mechanics

`Spliterator<T>` supports traversal and partitioning:

| Method | Meaning |
| --- | --- |
| `tryAdvance(action)` | Consume at most one element; report whether one existed. |
| `forEachRemaining(action)` | Consume all remaining elements. |
| `trySplit()` | Return a partition, or null when splitting is unsuitable. |
| `estimateSize()` | Estimate remaining elements. |
| `characteristics()` | Return source-property flags. |
| `hasCharacteristics(mask)` | Test whether all requested flags are present. |

After successful splitting, the returned spliterator and original remainder cover disjoint elements. For an ordered source, the returned split commonly covers a prefix, but custom implementations must honor their declared contracts.

Size is an estimate unless `SIZED` guarantees exactness. `SUBSIZED` means child spliterators produced by splitting are also sized.

Do not use a spliterator after handing it to `StreamSupport.stream`; traversal ownership belongs to the stream pipeline.

## Spliterator Characteristics

Common flags include:

| Characteristic | Guarantee |
| --- | --- |
| `ORDERED` | Elements have a defined encounter order. |
| `DISTINCT` | Encountered elements are unequal according to the source contract. |
| `SORTED` | Elements follow a defined sort order. |
| `SIZED` | Estimate is exact before traversal. |
| `SUBSIZED` | Split children are also sized. |
| `NONNULL` | Source guarantees no null elements. |
| `IMMUTABLE` | Source cannot be structurally modified. |
| `CONCURRENT` | Source permits specified concurrent modification. |

A flag reports a property; it does not impose one. `SORTED` does not sort an unsorted source, and `CONCURRENT` does not make arbitrary side effects thread-safe.

When `SORTED` is present, `getComparator()` returns the comparator or null for natural ordering. Calling it on a spliterator without `SORTED` throws `IllegalStateException`.

## Sequential and Parallel Execution

`parallelStream()` or `.parallel()` permits a pipeline to partition work, often on the common fork/join pool. It does not promise multiple threads, a fixed schedule, or improved speed.

Parallel processing is most promising when:

- The source is large enough.
- Per-element work is substantial and independent.
- The source splits efficiently.
- Reduction is associative and has a valid identity.
- Ordering constraints are limited.
- Coordination cost is small relative to useful work.

Small lists, blocking operations, poor splitting, shared mutation, and order-sensitive terminals can make parallel execution slower or incorrect.

Measure realistic workloads. Do not select parallel streams from input size alone.

## Non-Interference and Statelessness

Behavioral parameters should not modify the source during traversal. They should also avoid mutable external state:

```java
List<String> unsafe = new ArrayList<>();
orders.parallelStream()
        .map(SalesOrder::orderId)
        .forEach(unsafe::add); // data race
```

Possible failures include lost elements, corrupted collection state, exceptions, or nondeterministic order.

Prefer a collector:

```java
List<String> ids = orders.parallelStream()
        .map(SalesOrder::orderId)
        .toList();
```

Stateful intermediate operations such as `distinct`, `sorted`, `limit`, and `skip` may require coordination. They are legal but can reduce parallel benefit, especially on ordered pipelines.

## Order in Parallel Pipelines

Encounter order and execution order are different. An ordered source may process elements in any thread order while an order-preserving terminal reconstructs encounter order.

`forEach` does not preserve encounter order. `forEachOrdered` does, often at a coordination cost.

`findFirst` respects encounter order when one exists. `findAny` may return any element and can permit more freedom in parallel execution.

Calling `unordered()` removes an ordering constraint when semantics permit; it does not randomly shuffle elements.

The unit avoids printing from parallel operations. It computes a scalar whose addition contract is independent of encounter order.

## Comparison Tables

### Pipeline Shape

| Operation | Input | Output |
| --- | --- | --- |
| `map` | one T | one R |
| `flatMap` | one T | zero or more R |
| `mapToInt` | one T | one int |
| `filter` | one T | zero or one T |
| `collect` | many T | mutable reduction result |
| `reduce` | many T | one immutable-style result or Optional |

### Collector Choice

| Requirement | Collector |
| --- | --- |
| Classifier to lists | `groupingBy(classifier)` |
| Binary classification | `partitioningBy(predicate)` |
| Unique key/value mapping | `toMap(key, value)` |
| Duplicate keys with policy | `toMap(key, value, merge)` |
| Transform inside each group | `mapping` |
| Filter while retaining groups | `filtering` |
| Flatten inside each group | `flatMapping` |
| Two aggregates in one pass | `teeing` |

### Sequential and Parallel

| Concern | Sequential | Parallel |
| --- | --- | --- |
| Grouping | One traversal order | Multiple partial groupings possible |
| Shared side effect | Still brittle | Can become a data race |
| Associativity | Often hidden by fixed order | Required for regrouping correctness |
| Encounter-order cost | Usually direct | May require coordination |
| Performance | Lower setup cost | Potential speedup only after measurement |

## Boundary and Failure Cases

### Reused Stream

A second terminal operation on the same stream throws `IllegalStateException`. Create a fresh stream from the collection.

### Empty Primitive Result

`max` on an empty `IntStream` returns empty `OptionalInt`. Calling `getAsInt` throws `NoSuchElementException`.

### Duplicate `toMap` Key

Without a merge function, repeated mapped keys throw `IllegalStateException`. Add a merge only when the domain defines one.

### Invalid Identity

Using 1 as the identity for addition injects extra values into parallel partial results. The identity must be neutral for every partition.

### Non-Associative Accumulator

Subtraction can produce different answers under different grouping. Sequential agreement on one input does not prove parallel validity.

### Mutable Reduction

Sharing one mutable identity or external list among partitions can race or duplicate data. Use a collector with independent accumulation containers.

### Null Mapper Result

Some collectors reject null keys or values depending on their implementation and downstream map. Prefer explicit domain handling rather than relying on incidental null behavior.

### Weak Split

`trySplit` may return null. A source that splits poorly limits parallelism even when the pipeline is otherwise correct.

### Misread Characteristic

A spliterator characteristic describes its source. It does not transform or synchronize the source.

### Overflow

Integer sum and ordinary addition wrap on overflow. The unit uses exact arithmetic where order revenue and parallel combination must fail visibly instead.

## Exam-Level Combinations

Derive every collector result type before tracing values:

```java
Map<String, Map<Boolean, Long>> result = ...;
```

Then read inside out: `counting` gives Long, `partitioningBy` gives the Boolean map, and `groupingBy` gives the regional outer map.

For primitive pipelines, track specialization after every stage:

```java
orders.stream()                       // Stream<SalesOrder>
      .flatMap(o -> o.lines().stream()) // Stream<OrderLine>
      .mapToInt(OrderLine::quantity)    // IntStream
      .boxed()                          // Stream<Integer>
```

For reductions, test identity and associativity rather than relying on familiar syntax. Then verify that accumulator and combiner agree for three-argument reduce.

For parallel questions, separate these concerns:

1. Is the result mathematically grouping-independent?
2. Does any lambda mutate shared or source state?
3. Does encounter order affect semantics?
4. Can the source split usefully?
5. Is performance measured rather than assumed?

For spliterators, remember that `trySplit` mutates the original spliterator's remaining range and returns another range. Traverse each partition once.

## Practical Design Tradeoffs

Keep source records immutable and copy nested collections. Parallel reads are then easier to reason about, although immutability alone does not validate reduction algebra.

Put reusable pipelines in a stateless service. Give methods domain result types such as `Map<String, Integer>` rather than leaking streams whose ownership and lifetime callers must manage.

Select map implementations when deterministic display or iteration is part of the contract. Otherwise avoid depending on unspecified ordering.

Treat duplicate keys as a domain decision. Merge quantities because addition has meaning; reject duplicate uniqueness keys when merging would hide bad data.

Prefer primitive streams for numeric aggregation, but do not force them when object operations dominate or optional conversion would obscure the design.

Use parallel streams for CPU-bound, splittable, stateless work after measurement. Keep blocking I/O, request isolation, pool selection, and operational control in abstractions designed for those concerns.

## Quiz

1. What is the result type after `orders.stream().flatMap(order -> order.lines().stream())`?

   - [ ] A. `Stream<SalesOrder>`
   - [ ] B. `Stream<List<OrderLine>>`
   - [ ] C. `Stream<OrderLine>`
   - [ ] D. `IntStream`

<details>
<summary>Show answer</summary>

C. `flatMap` flattens the streams of lines into one line stream.

[Read more](#concatenation-and-flattening)

</details>

<br>

2. Which range contains 1, 2, and 3 but not 4?

   - [ ] A. `IntStream.range(1, 4)`
   - [ ] B. `IntStream.rangeClosed(1, 4)`
   - [ ] C. `IntStream.of(4)`
   - [ ] D. `IntStream.iterate(4, value -> value + 1)`

<details>
<summary>Show answer</summary>

A. `range` excludes its upper bound.

[Read more](#primitive-streams)

</details>

<br>

3. What does `IntStream.empty().max()` return?

   - [ ] A. 0
   - [ ] B. `null`
   - [ ] C. Empty `OptionalInt`
   - [ ] D. It always throws

<details>
<summary>Show answer</summary>

C. The primitive optional represents the absence of a maximum.

[Read more](#primitive-optionals-and-statistics)

</details>

<br>

4. What is the type produced by `groupingBy(SalesOrder::region, counting())`?

   - [ ] A. `Map<String, List<SalesOrder>>`
   - [ ] B. `Map<String, Long>`
   - [ ] C. `Map<Boolean, Long>`
   - [ ] D. `List<Map<String, Long>>`

<details>
<summary>Show answer</summary>

B. The classifier creates String keys and downstream counting creates Long values.

[Read more](#grouping-and-downstream-collectors)

</details>

<br>

5. Which statement about `partitioningBy` is true?

   - [ ] A. It permits any key type
   - [ ] B. It omits an empty Boolean partition
   - [ ] C. It creates Boolean keys and includes both partitions
   - [ ] D. It cannot use a downstream collector

<details>
<summary>Show answer</summary>

C. Partitioning is specialized for a Boolean predicate and represents both sides.

[Read more](#partitioning)

</details>

<br>

6. What happens when two elements map to the same key in two-argument `toMap`?

   - [ ] A. The first always wins
   - [ ] B. The last always wins
   - [ ] C. The values become a list
   - [ ] D. Collection throws `IllegalStateException`

<details>
<summary>Show answer</summary>

D. A merge function is required when duplicate mapped keys are valid.

[Read more](#tomap-and-duplicate-keys)

</details>

<br>

7. Choose two requirements for a correct parallel reduction.

   - [ ] A. A valid identity
   - [ ] B. An associative operation
   - [ ] C. One fixed thread count
   - [ ] D. Mutation of one shared ArrayList

<details>
<summary>Show answer</summary>

A and B. Parallel partitions may regroup values, so identity and associativity are essential.

[Read more](#reduction-laws)

</details>

<br>

8. Which terminal operation preserves encounter order on an ordered parallel stream?

   - [ ] A. `forEach`
   - [ ] B. `forEachOrdered`
   - [ ] C. `findAny`
   - [ ] D. `unordered`

<details>
<summary>Show answer</summary>

B. It preserves encounter order, potentially with additional coordination.

[Read more](#order-in-parallel-pipelines)

</details>

<br>

9. What may `Spliterator.trySplit()` return?

   - [ ] A. Only the original spliterator
   - [ ] B. A thread
   - [ ] C. Another spliterator or null
   - [ ] D. Always two lists

<details>
<summary>Show answer</summary>

C. Null indicates that no useful or supported split is available.

[Read more](#spliterator-mechanics)

</details>

<br>

10. What does the `SORTED` spliterator characteristic do?

   - [ ] A. Sorts the source during traversal
   - [ ] B. Reports that the source already follows a defined sort order
   - [ ] C. Makes parallel reduction associative
   - [ ] D. Removes encounter order

<details>
<summary>Show answer</summary>

B. Characteristics report guarantees; they do not impose transformations.

[Read more](#spliterator-characteristics)

</details>

## Debugging

For a wrong stream result, write the exact element type and two sample values after each pipeline stage. Mark where the stream changes from object to primitive or from nested to flat.

For collector failures, derive the complete result type from inside out. List every source element beside its classifier or mapped key. When `toMap` collides, decide whether the domain requires rejection, merging, grouping, or a different key.

For parallel-only failures, first verify identity, associativity, accumulator/combiner compatibility, and absence of shared mutation. Sequential execution can help expose a parallel assumption, but merely removing `.parallel()` is not a complete repair when the contract claims parallel safety.

For ordering bugs, identify source encounter order and each order-sensitive operation. Replace diagnostic printing inside parallel lambdas with a collected result so observation does not alter scheduling or output stability.

For spliterator bugs, record size and characteristics before and after `trySplit`, then traverse the returned partition and original remainder exactly once. Never assume splitting succeeds.

## Practice Lab

Extend the analytics service with profitability and fulfillment reports.

**Expected behavior:** reports flatten nested data, use primitive aggregation, reject or merge duplicate keys according to explicit domain rules, preserve order only where required, and produce identical sequential and parallel totals.

**Requirements:**

1. Write exact expected output before changing code.
2. Add discounts and shipping costs without floating-point currency arithmetic.
3. Use `flatMap`, `mapToInt`, and `IntSummaryStatistics`.
4. Handle present and empty `OptionalInt` results without unchecked access.
5. Add one `groupingBy` with `mapping` and one with `filtering`.
6. Add a nested collector and write its complete declared type first.
7. Add a `teeing` collector that creates a named immutable result.
8. Demonstrate `partitioningBy` with an empty side and verify both keys.
9. Demonstrate a duplicate `toMap` key, then choose rejection, merge, or grouping from domain meaning.
10. Compare one associative reduction sequentially and in parallel.
11. Show why subtraction fails the associativity test without presenting it as production logic.
12. Inspect `ORDERED`, `SIZED`, and `SUBSIZED`, and handle a null `trySplit` result.
13. Replace every external mutable side effect with a reduction or collector.
14. Compile with strict Java 21 lint settings and run repeatedly.
15. Remove generated `.class` files after validation.

**Transfer question:** A report performs blocking database calls per order. Explain why a parallel stream using the common pool is a poor operational fit, then select an execution model that provides explicit concurrency limits, cancellation, failure handling, and lifecycle control.
