[Index](../README.md)

# Collectors and Optional

## Goal

Build typed reports from stream elements with collectors, then handle possibly absent query results with explicit `Optional` transformations, fallbacks, and failure policies.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
java OrderReportApplication
```

Expected output:

```text
Revenue: {ACCESSORY=2500, STORAGE=1800}
SKUs: {ACCESSORY=[KB-21, MS-10], STORAGE=[HD-5]}
Value partitions: {false=2, true=2}
Nested counts: {ACCESSORY={KB-21=2, MS-10=1}, STORAGE={HD-5=1}}
Order totals: {O-100=1800, O-101=1800, O-102=700}
Statistics: 4/400/1800/4300
Orders: [O-100, O-101, O-102]
Highest order: O-101
Missing category: NONE
Fallback evaluated
Eager result: KB-21
Lazy result: KB-21
```

## Vocabulary and Purpose

A terminal operation ends a stream pipeline. `collect` is a mutable reduction: it accumulates elements into a result such as a list, set, map, string, or statistics object.

A `Collector<T, A, R>` describes three important types:

- `T` is the stream element type.
- `A` is the mutable accumulation type used internally.
- `R` is the final result type.

Most application code uses collector factories from `java.util.stream.Collectors` and does not name `A` directly.

A **classifier** maps each element to a group key. A **downstream collector** determines what each group stores. A **merge function** resolves duplicate keys in `toMap`. A **map factory** selects a map implementation when iteration order or sorted keys matter.

`Optional<T>` represents either one non-null `T` or no value. It makes absence part of the API instead of using `null` as an undocumented signal. It is intended mainly as a return type for queries that may have no answer.

## Minimal Runnable Example

This collector groups sales by category and sums each category's revenue:

```java
Map<String, Integer> revenue = sales.stream().collect(Collectors.groupingBy(
        OrderSale::category,
        LinkedHashMap::new,
        Collectors.summingInt(OrderSale::subtotalCents)));
```

Read the collector from the outside inward:

1. `groupingBy` classifies each `OrderSale` by category.
2. `LinkedHashMap::new` requests a map with predictable insertion-order iteration.
3. `summingInt` receives the sales in each category and totals their subtotals.
4. The result type is `Map<String, Integer>`.

This query may find no sale, so its result is optional:

```java
Optional<OrderSale> highest = sales.stream()
        .max(Comparator.comparingInt(OrderSale::subtotalCents));
```

`max` cannot return an `OrderSale` directly for an empty source. The caller must choose how to transform, default, consume, or reject absence.

## Reading the Example

`OrderSale` is an immutable completed order line. `subtotalCents()` centralizes quantity-times-price calculation.

`OrderReportService` owns reporting rules:

- `revenueByCategory` combines `groupingBy` with `summingInt`.
- `skusByCategory` combines `groupingBy`, `mapping`, and `toCollection`.
- `lineCountsByValue` partitions by a predicate and counts both partitions.
- `lineCountsByCategoryAndSku` nests one grouping inside another.
- `totalsByOrder` uses a merge function because several lines can share an order ID.
- `subtotalStatistics` produces count, minimum, maximum, sum, and average data.
- `joinedOrderIds` creates one delimited string.
- The two query methods return `Optional` because their filters or source may produce no answer.

`OrderReportApplication` prints each report and demonstrates present and empty optional paths. `fallbackSku()` prints when invoked. The `orElse` call evaluates it even though `KB-21` is present; `orElseGet` does not invoke it when the same present value exists.

## Step-by-Step Execution Trace

Trace `revenueByCategory` with the four sales:

| Sale | Category key | Subtotal | Category total afterward |
| --- | --- | ---: | ---: |
| `O-100 / KB-21` | `ACCESSORY` | 1400 | 1400 |
| `O-100 / MS-10` | `ACCESSORY` | 400 | 1800 |
| `O-101 / HD-5` | `STORAGE` | 1800 | 1800 |
| `O-102 / KB-21` | `ACCESSORY` | 700 | 2500 |

The resulting map is `{ACCESSORY=2500, STORAGE=1800}`. The first occurrence of each category determines iteration position in the requested `LinkedHashMap`.

Now trace `totalsByOrder`. The first `O-100` maps to `1400`. The second maps to `400` and collides with the existing key. The merge function receives existing value `1400` and incoming value `400`, returning `1800`. Unique keys `O-101` and `O-102` need no merge.

For the Optional fallback demonstration:

1. `firstSkuInCategory(..., "ACCESSORY")` returns `Optional.of("KB-21")`.
2. Java evaluates the argument to `orElse` before calling the method, so `fallbackSku()` prints `Fallback evaluated`.
3. Because the optional is present, `orElse` returns `KB-21`, discarding the evaluated fallback value.
4. `orElseGet` receives a supplier and invokes it only if the optional is empty. No second fallback message appears.

## Language and API Mechanics

### Collector Structure

A collector coordinates four functions:

| Part | Purpose |
| --- | --- |
| supplier | Creates a mutable result container. |
| accumulator | Incorporates one stream element. |
| combiner | Merges partial containers, especially in parallel. |
| finisher | Converts the accumulation container to the final result when needed. |

Collector characteristics may declare properties such as `UNORDERED`, `CONCURRENT`, or `IDENTITY_FINISH`. These are guarantees to the stream implementation, not decorative labels.

### Basic Collector Factories

Common factories include:

```java
Collectors.toList()
Collectors.toSet()
Collectors.toCollection(TreeSet::new)
Collectors.joining(", ", "[", "]")
Collectors.counting()
Collectors.summingInt(OrderSale::subtotalCents)
Collectors.averagingInt(OrderSale::subtotalCents)
Collectors.summarizingInt(OrderSale::subtotalCents)
```

`toSet()` does not promise a particular set implementation. Use `toCollection` when the concrete collection's behavior matters.

`joining` accepts strings. Map domain objects to text before collecting them. Its three-argument overload adds a delimiter, prefix, and suffix.

`summarizingInt` returns `IntSummaryStatistics`, whose empty result has count and sum zero. Its minimum and maximum sentinel values require care when count is zero.

### Grouping and Downstream Collectors

The simplest grouping stores lists:

```java
Map<String, List<OrderSale>> byCategory = sales.stream()
        .collect(Collectors.groupingBy(OrderSale::category));
```

A downstream collector changes each map value:

```java
Map<String, Long> counts = sales.stream().collect(
        Collectors.groupingBy(OrderSale::category, Collectors.counting()));
```

Collector composition is type composition. For

```java
Collectors.groupingBy(
        OrderSale::category,
        Collectors.mapping(OrderSale::sku, Collectors.toSet()))
```

trace inward:

1. `toSet()` collects `String` elements into `Set<String>`.
2. `mapping(OrderSale::sku, ...)` adapts the downstream collector to receive `OrderSale` and pass each SKU string inward.
3. `groupingBy` creates `Map<String, Set<String>>`.

`filtering(predicate, downstream)` filters within each group rather than removing elements before grouping. This distinction matters because downstream filtering can retain a group key with an empty result.

`flatMapping(mapper, downstream)` flattens multiple downstream values per upstream element. `collectingAndThen(downstream, finisher)` applies a final transformation after collection.

### Grouping Versus Partitioning

`groupingBy` can produce any classifier keys that occur. `partitioningBy` uses a predicate and always returns Boolean keys `true` and `false`, even when one side receives no elements.

```java
Map<Boolean, Long> counts = sales.stream().collect(
        Collectors.partitioningBy(
                sale -> sale.subtotalCents() >= 1_000,
                Collectors.counting()));
```

The result therefore has exactly two logical partitions.

### Building Maps and Handling Collisions

The two-argument form requires unique mapped keys:

```java
Collectors.toMap(OrderSale::orderId, OrderSale::subtotalCents)
```

It throws `IllegalStateException` when two sales map to `O-100`. The source elements need not be equal; only their mapped keys must collide.

A merge function defines policy:

```java
Collectors.toMap(
        OrderSale::orderId,
        OrderSale::subtotalCents,
        Integer::sum,
        LinkedHashMap::new)
```

The merge receives existing and incoming values. Policies such as "keep first," "keep latest," and "sum" are different business rules. Choose explicitly rather than merely suppressing an exception.

`toMap` does not accept null values reliably because its map-merge mechanics reject them. Model absence before collection instead of mapping values to null.

### Optional Creation

Factory methods establish the null policy:

```java
Optional.of(value)          // value must be non-null
Optional.ofNullable(value)  // null becomes empty
Optional.empty()            // no value
```

`Optional.of(null)` throws `NullPointerException`. An Optional should never conceptually contain null.

Stream terminals such as `findFirst`, `findAny`, `min`, `max`, and identity-free `reduce` return Optional because an empty stream has no direct result.

### Optional Consumption and Transformation

| Method | Present value | Empty optional |
| --- | --- | --- |
| `get()` | returns value | throws `NoSuchElementException` |
| `orElse(value)` | returns value | returns fallback |
| `orElseGet(supplier)` | returns value | invokes supplier |
| `orElseThrow()` | returns value | throws `NoSuchElementException` |
| `orElseThrow(factory)` | returns value | throws supplied exception |
| `ifPresent(consumer)` | invokes consumer | does nothing |
| `ifPresentOrElse(c, r)` | invokes consumer | runs empty action |

Prefer a method that states the intended absence policy. `get()` is appropriate only when presence has already been established by a reliable invariant; it is rarely the clearest general choice.

`map` transforms a present value and preserves absence:

```java
Optional<String> orderId = highest.map(OrderSale::orderId);
```

If the mapper returns null, `Optional.map` produces an empty optional.

Use `flatMap` when the mapper already returns an Optional:

```java
Optional<String> sku = optionalCategory
        .flatMap(category -> reports.firstSkuInCategory(sales, category));
```

Using `map` there would conceptually nest the result as `Optional<Optional<String>>`.

`filter` retains a present value only when its predicate is true. `or` lazily supplies another Optional when empty. `stream` converts an Optional to a zero-or-one-element stream.

## Comparison Tables

### Collector Choices

| Desired result | Collector pattern |
| --- | --- |
| Reusable list | `toList()` |
| Explicit collection type | `toCollection(factory)` |
| Delimited text | `joining(delimiter, prefix, suffix)` |
| Groups containing lists | `groupingBy(classifier)` |
| Groups containing totals | `groupingBy(classifier, summingInt(mapper))` |
| Exactly two predicate groups | `partitioningBy(predicate, downstream)` |
| Unique-key map | `toMap(keyMapper, valueMapper)` |
| Collision-aware map | `toMap(keyMapper, valueMapper, mergeFunction)` |
| Count/min/max/sum/average | `summarizingInt(mapper)` |

### Optional Fallbacks

| Need | Preferred operation |
| --- | --- |
| Already computed cheap fallback | `orElse` |
| Expensive or side-effecting fallback | `orElseGet` |
| Another optional query | `or` |
| Domain-specific failure | `orElseThrow(exceptionFactory)` |
| Transform present value | `map` |
| Chain optional-returning query | `flatMap` |

### `map` in Three Contexts

| API | Input and output |
| --- | --- |
| `Stream.map` | transforms every stream element |
| `Optional.map` | transforms one present value, if any |
| `Collectors.mapping` | transforms elements before a downstream collector |

The shared name describes transformation, but the container and evaluation rules differ.

## Boundary and Failure Cases

An empty input to `groupingBy` produces an empty map. An empty input to `partitioningBy` still produces both Boolean keys. An empty `joining` result is the collector's prefix plus suffix; with no prefix or suffix it is an empty string.

A classifier returning null may fail depending on the collector contract and implementation. Use meaningful non-null grouping keys.

Default `groupingBy` and `toMap` overloads do not promise encounter-order map iteration. Request `LinkedHashMap`, `TreeMap`, or another suitable implementation when order is observable.

Duplicate keys in two-argument `toMap` throw at the terminal operation. Inspect mapped keys, not just source equality.

`Optional.of(null)` throws immediately. `Optional.empty().get()` throws when consumed. `orElse(expensiveFallback())` evaluates the fallback even when present. `orElseGet` delays evaluation but does not cache its supplier across separate calls.

Optional variables themselves can still be assigned null because Java's type system permits it. Do not do so; it creates two representations of absence and defeats the API.

Avoid Optional fields, method parameters, and collections of Optional unless the model has a strong reason. Optional is primarily a query return contract, not a universal replacement for every nullable reference.

## Exam-Level Combinations

Determine this nested result type from the inside outward:

```java
Map<String, Map<String, Long>> result = sales.stream().collect(
        Collectors.groupingBy(
                OrderSale::category,
                Collectors.groupingBy(OrderSale::sku, Collectors.counting())));
```

`counting` produces `Long`; inner grouping maps SKU to `Long`; outer grouping maps category to the inner map.

Downstream filtering differs from upstream filtering:

```java
sales.stream()
        .filter(sale -> sale.subtotalCents() > 10_000)
        .collect(Collectors.groupingBy(OrderSale::category));
```

This can produce no category keys. In contrast:

```java
sales.stream().collect(Collectors.groupingBy(
        OrderSale::category,
        Collectors.filtering(
                sale -> sale.subtotalCents() > 10_000,
                Collectors.toList())));
```

This retains categories encountered upstream and gives them empty downstream lists when no sale qualifies.

Optional transformations are lazy with respect to absence:

```java
Optional<String> result = Optional.<OrderSale>empty()
        .map(OrderSale::orderId)
        .filter(id -> id.startsWith("O-"));
```

Neither mapper nor predicate executes, and the result remains empty.

This compiles but evaluates both argument expressions before `orElse` runs:

```java
String id = Optional.of("O-100").orElse(createFallback());
```

Replacing it with `orElseGet(() -> createFallback())` defers fallback creation until absence.

Collector operations used in parallel must obey their contracts. Merge functions should be associative when partial maps can combine in different groupings. A `LinkedHashMap` supplier does not by itself make arbitrary parallel side effects ordered or safe.

## Practical Design Tradeoffs

Collectors express report shapes concisely when their nested result types remain understandable. Name complicated collector results or extract report methods instead of placing deeply nested compositions in presentation code.

Choose a map implementation because clients need its behavior, not merely to make one console run look stable. If order is part of a public contract, return a type and implementation policy that support it and test that contract.

A merge function is domain policy. Summing duplicate order lines, rejecting duplicate product identifiers, and retaining the latest update are not interchangeable. Document the chosen rule through method names, types, and tests.

Return Optional when normal execution can legitimately produce no single result and callers must decide what absence means. Throwing may be better when absence violates an invariant. An empty collection is usually clearer than `Optional<List<T>>` because the collection already represents zero results.

Do not use Optional merely to support fluent syntax. If callers always replace absence with the same domain default, the service may be better positioned to return that default directly.

## Quiz

1. What does one-argument `groupingBy(classifier)` store as each map value?

   - [ ] A. A count
   - [ ] B. A list of grouped elements
   - [ ] C. The final grouped element
   - [ ] D. An Optional

<details>
<summary>Show answer</summary>

B. Without a downstream collector, each group accumulates its elements into a list.

[Read more](#grouping-and-downstream-collectors)

</details>

<br>

2. What is the result type of `groupingBy(OrderSale::category, counting())`?

   - [ ] A. `Map<String, Integer>`
   - [ ] B. `Map<String, Long>`
   - [ ] C. `Map<OrderSale, Long>`
   - [ ] D. `List<Long>`

<details>
<summary>Show answer</summary>

B. Category supplies `String` keys and `counting()` produces `Long` values.

[Read more](#grouping-and-downstream-collectors)

</details>

<br>

3. What distinguishes `partitioningBy` from `groupingBy`?

   - [ ] A. It never accepts a downstream collector.
   - [ ] B. It always produces integer keys.
   - [ ] C. It uses Boolean keys for true and false partitions.
   - [ ] D. It cannot process an empty stream.

<details>
<summary>Show answer</summary>

C. A predicate divides elements into Boolean partitions, and both keys are represented.

[Read more](#grouping-versus-partitioning)

</details>

<br>

4. What happens when two elements map to the same key in two-argument `toMap`?

   - [ ] A. The later value silently replaces the first.
   - [ ] B. Both values become a list.
   - [ ] C. The terminal operation throws `IllegalStateException`.
   - [ ] D. The duplicate source element is skipped.

<details>
<summary>Show answer</summary>

C. That overload has no collision policy. Supply a merge function when duplicate mapped keys are valid.

[Read more](#building-maps-and-handling-collisions)

</details>

<br>

5. Which collector requests a specific mutable collection implementation?

   - [ ] A. `toSet()`
   - [ ] B. `toCollection(TreeSet::new)`
   - [ ] C. `counting()`
   - [ ] D. `joining()`

<details>
<summary>Show answer</summary>

B. The supplied factory creates the desired collection type.

[Read more](#basic-collector-factories)

</details>

<br>

6. What does `Optional.of(null)` do?

   - [ ] A. Creates an empty Optional.
   - [ ] B. Creates an Optional containing null.
   - [ ] C. Throws `NullPointerException`.
   - [ ] D. Returns null.

<details>
<summary>Show answer</summary>

C. Use `ofNullable` when the input reference may be null.

[Read more](#optional-creation)

</details>

<br>

7. Why is `orElseGet` preferable for an expensive fallback?

   - [ ] A. It always runs the fallback first.
   - [ ] B. It invokes the supplier only when the Optional is empty.
   - [ ] C. It stores null inside the Optional.
   - [ ] D. It converts the Optional to a stream.

<details>
<summary>Show answer</summary>

B. `orElseGet` is lazy; `orElse` receives an already evaluated argument.

[Read more](#optional-consumption-and-transformation)

</details>

<br>

8. When should `Optional.flatMap` be used instead of `map`?

   - [ ] A. When the mapper already returns an Optional.
   - [ ] B. When the Optional is known to be present.
   - [ ] C. When a primitive sum is required.
   - [ ] D. When a map collector needs duplicate keys.

<details>
<summary>Show answer</summary>

A. `flatMap` avoids nesting an optional-returning query inside another Optional.

[Read more](#optional-consumption-and-transformation)

</details>

<br>

9. What does `Optional.empty().filter(predicate)` return?

   - [ ] A. `null`
   - [ ] B. An empty Optional without invoking the predicate
   - [ ] C. `false`
   - [ ] D. It throws `NoSuchElementException`.

<details>
<summary>Show answer</summary>

B. There is no value to test, so the predicate is not invoked and absence is preserved.

[Read more](#exam-level-combinations)

</details>

<br>

10. What is the main effect of `Collectors.mapping(mapper, downstream)`?

   - [ ] A. It maps the final Map's keys.
   - [ ] B. It transforms elements before the downstream collector receives them.
   - [ ] C. It replaces duplicate map values.
   - [ ] D. It turns an Optional into a stream.

<details>
<summary>Show answer</summary>

B. It adapts a downstream collector to consume mapped values.

[Read more](#grouping-and-downstream-collectors)

</details>

## Debugging

For a collector type mismatch, write the element type entering every collector and the result type produced from the innermost collector outward. For nested grouping, name the inner map before the outer map.

When `toMap` fails, print each source element beside its mapped key. Decide whether collision means invalid data or requires an explicit merge policy. Test the merge with at least three values sharing one key so argument order and associativity are visible.

If output order changes, inspect the requested map or collection factory. Do not infer ordering guarantees from one run.

For an unexpected empty Optional, trace the source and every `filter`, `map`, or `flatMap` step that can preserve or create absence. For an unexpectedly executed fallback, check whether `orElse` eagerly evaluated its argument. Replace it with `orElseGet` only when lazy fallback semantics are intended.

## Practice Lab

Extend the reporting feature with product and fulfillment summaries.

1. Group sales by category into lists, counts, and summed revenue, declaring each full result type.
2. Use `mapping` with `toCollection` to produce sorted unique SKUs per category.
3. Use downstream `filtering` and compare its retained group keys with an upstream `filter`.
4. Partition sales by a fulfillment predicate and prove that both Boolean keys exist when one side is empty.
5. Create a nested category-then-SKU report with counts.
6. Attempt a two-argument `toMap` on duplicate order IDs, label the failure, then implement and justify a merge policy.
7. Produce joined identifiers and integer summary statistics, including an empty-input case.
8. Demonstrate present and empty paths for `map`, `filter`, `flatMap`, `or`, and `orElseThrow`.
9. Use a visible fallback method to prove the evaluation difference between `orElse` and `orElseGet`.
10. Add focused tests for duplicate keys, empty sources, deterministic iteration order, and absent query results.

Keep responsibilities separated across immutable domain values, a reporting service, and an application or test entry point. Compile with `javac --release 21 -Xlint:all -Werror *.java`, write exact expected output first, and verify every collector's declared result type.
