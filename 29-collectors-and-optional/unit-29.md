[Index](../README.md) | Previous: [28 Stream Pipelines](../28-stream-pipelines/unit-28.md) | Next: [30 Advanced Streams and Parallel Processing](../30-advanced-streams-and-parallel-processing/unit-30.md)

# Collectors and Optional

| | |
| --- | --- |
| Exam objective | Working with Streams and Lambda expressions: perform decomposition, concatenation, and reduction, and grouping and partitioning on sequential and parallel streams. This unit covers `collect` with the collectors of the library, grouping and partitioning included, and the `Optional` type that many stream operations return. |
| Prerequisites | [Unit 28](../28-stream-pipelines/unit-28.md) (pipelines, terminal operations) and [Unit 24](../24-maps-and-generics/unit-24.md) (maps, `merge`). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can read a `collect` call, however deeply its collectors are nested, and give both the type and the content of its result. You can choose between `toMap`, `groupingBy` and `partitioningBy` and say what each does with duplicate keys, with groups that stay empty and with an empty stream. You can create an `Optional`, take its value out safely, and follow a chain of `map`, `filter`, `flatMap` and `or` on it. And you know when the argument of `orElse` is evaluated.

## First Mental Model

**Collectors.** `collect` is the terminal operation that builds a container. It does not know which container; a collector tells it. `Collectors.toList()` says "put everything into a list". `Collectors.groupingBy(Sale::category)` says "make a map, and put each element into the list that belongs to its category".

The collectors that make groups take a second collector, which says what to do with the elements of each group. "Group by category, and count each group." "Group by category, and of each group keep only the product codes, as a set." That second collector is called the downstream collector, and it may be another grouping collector with a downstream of its own. Read such an expression from the outside in: the outer collector decides the keys, the inner one decides what stands behind each key.

**Optional.** Some questions have no answer: the largest element of an empty stream, the first element that passes a filter nothing passes. Returning `null` in such a case leads to the `NullPointerException` you met in Unit 24. An `Optional<T>` is a box that holds either one value or nothing. A method that returns it tells its caller in the return type: there may be no result, deal with it. The box offers methods for both cases, so that the caller never has to open it without knowing.

## Vocabulary

| Term | Meaning |
| --- | --- |
| collector | An object of type `Collector` that tells `collect` how to build its result. The ready-made ones come from static methods of the class `Collectors`. |
| downstream collector | A collector given to another collector, to be applied to each group. |
| classifier | The function that computes the key of an element for `groupingBy`. |
| merge function | A `BinaryOperator` that combines two values that fall on the same key in `toMap`. |
| partition | A division into two groups by a predicate, with the keys `true` and `false`. |
| `Optional<T>` | A container for one value of type `T` or for none. |
| empty Optional | An `Optional` without a value; printed as `Optional.empty`. |
| eager, lazy | Evaluated in any case, or only when needed. |

## Run This Unit

Open a terminal in this folder. The main example reports on sales: `OrderSale` is one sold line, `OrderReportService` has nine methods that each return the result of one pipeline, and `OrderReportApplication` prints them.

```sh
javac --release 21 -Xlint:all -Werror OrderSale.java OrderReportService.java OrderReportApplication.java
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

The [Worked Trace](#worked-trace) follows the twelve lines.

## Collecting into Collections

**Rule: `Collectors.toList()` and `toSet()` build a list or a set; `toCollection(supplier)` builds the collection you name; `joining` builds one string.**

`BasicCollectors.java`:

| Collector | Result |
| --- | --- |
| `Collectors.toList()` | a `List`; in practice an `ArrayList` that can be changed, though only "a list" is promised |
| `Collectors.toSet()` | a `Set`; duplicates dropped, no order promised |
| `Collectors.toCollection(TreeSet::new)` | exactly the collection the supplier creates |
| `Collectors.toUnmodifiableList()`, `toUnmodifiableSet()` | an unmodifiable collection; `null` elements are rejected |
| `stream.toList()`, without `collect` | an unmodifiable list |
| `Collectors.joining()` | all elements concatenated |
| `Collectors.joining(", ")` | with a separator between them |
| `Collectors.joining(", ", "[", "]")` | with a separator, a prefix and a suffix |

```java
List<String> list = skus.stream().filter(sku -> sku.length() > 4).collect(Collectors.toList());
list.add("added later");
TreeSet<String> sorted = skus.stream().collect(Collectors.toCollection(TreeSet::new));
```

When the kind of collection matters, a sorted set or a list you can add to, say so with `toCollection`.

`joining` works on a stream of strings only. Other elements have to be mapped to strings first. On an empty stream, the result is the prefix and the suffix with nothing between.

```sh
javac --release 21 -Xlint:all -Werror BasicCollectors.java
java BasicCollectors
```

Expected output:

```text
[KB-21, MS-10, KB-21, added later] 3 [CB-7, KB-21, MS-10] CB-7
4 toUnmodifiableList and toList() cannot be changed
KB-21MS-10KB-21CB-7 | KB-21, MS-10, KB-21, CB-7 | [KB-21, MS-10, CB-7] | []
```

## Summarising Collectors

**Rule: `counting` returns a `Long`, `summingInt` an `Integer`, `averagingInt` a `Double`, and `minBy` and `maxBy` an `Optional`; on an empty stream the first three give zero and the last two an empty `Optional`.**

`SummaryCollectors.java`:

| Collector | Result type | On an empty stream |
| --- | --- | --- |
| `counting()` | `Long` | 0 |
| `summingInt(f)`, `summingLong(f)`, `summingDouble(f)` | `Integer`, `Long`, `Double` | 0 |
| `averagingInt(f)`, `averagingLong(f)`, `averagingDouble(f)` | always `Double` | 0.0 |
| `minBy(comparator)`, `maxBy(comparator)` | `Optional<T>` | `Optional.empty` |
| `summarizingInt(f)` | `IntSummaryStatistics`, with `getCount()`, `getMin()`, `getMax()`, `getSum()`, `getAverage()` | count 0 |

Used directly on a stream, these do what `count()`, `mapToInt(...).sum()` and `max(comparator)` do more briefly. They exist for the next sections, where they are applied to each group.

The result types matter in declarations: a count is a `Long`, and an average is a `Double` even when the values are `int`.

`Collectors.teeing` sends every element to two collectors and combines the two results with a function:

```java
String range = sales.stream().collect(Collectors.teeing(
        Collectors.minBy(Comparator.comparingInt(Sale::cents)),
        Collectors.maxBy(Comparator.comparingInt(Sale::cents)),
        (low, high) -> low.get().cents() + " to " + high.get().cents()));
```

```sh
javac --release 21 -Xlint:all -Werror SummaryCollectors.java
java SummaryCollectors
```

Expected output:

```text
3 3600 1200.0 HD-5 MS-10
0 0 0.0 Optional.empty
3 400 1800 3600 1200.0
400 to 1800
```

## toMap and Duplicate Keys

**Rule: `toMap(keyFunction, valueFunction)` builds a map with one entry per element and throws `IllegalStateException` when two elements have the same key; a third argument, a merge function, says how to combine their values instead.**

`ToMapCollectors.java`:

```java
Map<String, Integer> centsBySku = sales.stream().collect(Collectors.toMap(Sale::sku, Sale::cents));
Map<String, Sale> saleBySku = sales.stream().collect(Collectors.toMap(Sale::sku, Function.identity()));
```

Two functions, one for the key and one for the value. `Function.identity()` uses the element itself as the value.

The three sales have different product codes, so these calls succeed. Two of them belong to order `O-100`:

```java
sales.stream().collect(Collectors.toMap(Sale::orderId, Sale::cents));
```

This throws, with the message `Duplicate key O-100 (attempted merging values 1400 and 400)`. Unlike `map.put`, `toMap` does not silently replace.

| Form | Duplicate keys | Kind of map |
| --- | --- | --- |
| `toMap(key, value)` | `IllegalStateException` | not specified; a `HashMap` in practice |
| `toMap(key, value, merge)` | values combined by `merge(old, new)` | not specified |
| `toMap(key, value, merge, mapSupplier)` | combined | the one you name: `TreeMap::new`, `LinkedHashMap::new` |

```java
Map<String, Integer> totalByOrder = sales.stream()
        .collect(Collectors.toMap(Sale::orderId, Sale::cents, Integer::sum));
```

The merge function works like the one of `Map.merge` in Unit 24. `(first, second) -> first` keeps the first value, `(first, second) -> second` the last.

There is no form with a map supplier and without a merge function. To choose the map, you must also say what happens to duplicates.

```sh
javac --release 21 -Xlint:all -Werror ToMapCollectors.java
java ToMapCollectors
```

Expected output:

```text
{HD-5=1800, KB-21=1400, MS-10=400} O-101
Duplicate key O-100 (attempted merging values 1400 and 400)
{O-100=1800, O-101=1800} {O-100=KB-21+MS-10, O-101=HD-5} {O-100=1400, O-101=1800}
```

## Grouping and Downstream Collectors

**Rule: `groupingBy(classifier)` returns a `Map` from each key to the `List` of elements with that key; with a downstream collector, the value is whatever that collector makes of the group.**

`GroupingCollectors.java`:

```java
Map<String, List<Sale>> byCategory = sales.stream().collect(Collectors.groupingBy(Sale::category));
```

Every element lands in exactly one list. A key exists only if at least one element has it: `byCategory.get("SOFTWARE")` is `null`, not an empty list.

| Form | Result |
| --- | --- |
| `groupingBy(classifier)` | `Map<K, List<T>>` |
| `groupingBy(classifier, downstream)` | `Map<K, D>`, where `D` is the downstream result |
| `groupingBy(classifier, mapSupplier, downstream)` | the same, in the map you name |

The map supplier stands in the middle. Without it the map is a `HashMap` in practice, whose order you must not rely on; the examples use `TreeMap::new` so that the output is sorted.

The downstream collector decides the value type:

| Downstream | Value type | Meaning |
| --- | --- | --- |
| `counting()` | `Long` | elements per group |
| `summingInt(Sale::cents)` | `Integer` | sum per group |
| `averagingInt(Sale::cents)` | `Double` | average per group |
| `maxBy(comparator)` | `Optional<Sale>` | largest of each group; never empty here, since a group has at least one element |
| `toSet()` | `Set<Sale>` | the group as a set |
| `mapping(Sale::sku, toList())` | `List<String>` | a property of each element, collected further |
| `filtering(predicate, counting())` | `Long` | only some elements of each group, collected further |
| `groupingBy(Sale::sku, counting())` | `Map<String, Long>` | a second level of groups |
| `collectingAndThen(toList(), List::size)` | `Integer` | the downstream result, passed through a function |

`mapping` and `filtering` are `map` and `filter` moved inside the group. For `mapping` the difference is one of position only. For `filtering` it changes the result:

```java
Map<String, List<Sale>> filteredFirst = sales.stream()
        .filter(sale -> sale.cents() > 1000)
        .collect(Collectors.groupingBy(Sale::sku, TreeMap::new, Collectors.toList()));
Map<String, Long> filteredInside = sales.stream()
        .collect(Collectors.groupingBy(Sale::sku, TreeMap::new,
                Collectors.filtering(sale -> sale.cents() > 1000, Collectors.counting())));
```

A filter before `collect` removes elements before they are grouped, and a group that loses all its elements does not appear: the first map has the keys `HD-5` and `KB-21`. `filtering` inside lets every element create its key first and then looks at it: the second map has all three keys, `MS-10` with the count 0.

To work out the type of a nested expression, go from the inside out: `counting()` gives a `Long`; `groupingBy(Sale::sku, counting())` gives a `Map<String, Long>`; `groupingBy(Sale::category, groupingBy(Sale::sku, counting()))` gives a `Map<String, Map<String, Long>>`.

```sh
javac --release 21 -Xlint:all -Werror GroupingCollectors.java
java GroupingCollectors
```

Expected output:

```text
3 1 null HashMap
{ACCESSORY=3, STORAGE=1} {ACCESSORY=2500, STORAGE=1800}
{ACCESSORY=[KB-21, MS-10, KB-21], STORAGE=[HD-5]} {ACCESSORY=[KB-21, MS-10], STORAGE=[HD-5]}
[HD-5, KB-21] {HD-5=1, KB-21=1, MS-10=0}
1400 {ACCESSORY={KB-21=2, MS-10=1}, STORAGE={HD-5=1}} {ACCESSORY=3, STORAGE=1}
```

## Partitioning

**Rule: `partitioningBy(predicate)` returns a `Map<Boolean, List<T>>` that always has both keys, `false` and `true`, even when one group, or the whole stream, is empty.**

`Partitioning.java`:

```java
Map<Boolean, List<Integer>> byValue = cents.stream()
        .collect(Collectors.partitioningBy(amount -> amount >= 1000));
```

It takes a downstream collector like `groupingBy`: `partitioningBy(predicate, counting())` gives a `Map<Boolean, Long>`. It takes no map supplier. The map prints `false` first.

The difference from grouping by a `boolean` function is in the missing group:

```java
Map<Boolean, List<Integer>> allSmall = cents.stream()
        .collect(Collectors.partitioningBy(amount -> amount > 5000));
Map<Boolean, List<Integer>> grouped = cents.stream()
        .collect(Collectors.groupingBy(amount -> amount > 5000));
```

| | No element is above 5000 | Empty stream |
| --- | --- | --- |
| `partitioningBy` | `{false=[...all...], true=[]}` | `{false=[], true=[]}` |
| `groupingBy` | `{false=[...all...]}`; `get(true)` is `null` | `{}` |

```sh
javac --release 21 -Xlint:all -Werror Partitioning.java
java Partitioning
```

Expected output:

```text
{false=[400, 700], true=[1400, 1800]} [1400, 1800]
{false=2, true=2} {false=1100, true=3200}
{false=[1400, 400, 1800, 700], true=[]} {false=[1400, 400, 1800, 700]} {false=[], true=[]}
```

## Creating and Reading an Optional

**Rule: `Optional.of(value)` needs a value and throws for `null`; `Optional.ofNullable(value)` gives an empty `Optional` for `null`; `Optional.empty()` is the empty one.**

`OptionalBasics.java`:

```java
Optional<String> full = Optional.of("KB-21");
Optional<String> empty = Optional.empty();
Optional<String> fromNull = Optional.ofNullable(null);
```

An `Optional` never contains `null`. It has a value or it is empty.

**Rule: `get()` and `orElseThrow()` return the value or throw `NoSuchElementException`; `orElse` and `orElseGet` return the value or a default; `ifPresent` runs a consumer only if there is a value.**

| Method | With a value | Empty |
| --- | --- | --- |
| `isPresent()`, `isEmpty()` | `true`, `false` | `false`, `true` |
| `get()`, `orElseThrow()` | the value | `NoSuchElementException` |
| `orElseThrow(supplier)` | the value | the exception that the supplier creates |
| `orElse(other)` | the value | `other`, which may be `null` |
| `orElseGet(supplier)` | the value | the result of the supplier |
| `ifPresent(consumer)` | runs the consumer | does nothing |
| `ifPresentOrElse(consumer, runnable)` | runs the consumer | runs the runnable |

`orElse` and `orElseGet` return the same thing and differ in when the default is computed:

```java
System.out.println(full.orElse(fallback()));
System.out.println(full.orElseGet(() -> fallback()));
```

The argument of `orElse` is an ordinary method argument. It is evaluated before `orElse` is called, whether the `Optional` is empty or not; the first line calls `fallback()` and then discards its result. `orElseGet` receives a supplier and calls it only for an empty `Optional`; the second line never calls `fallback()`. When the default is a constant, the difference does not show. When computing it prints, counts or costs time, it does.

`orElseThrow(supplier)` takes a supplier of the exception, such as `() -> new IllegalStateException("no sku")` or `IllegalStateException::new`. It does not take an exception object.

For primitive results there are `OptionalInt`, `OptionalLong` and `OptionalDouble`, with `getAsInt()`, `getAsLong()` and `getAsDouble()` in place of `get()`.

```sh
javac --release 21 -Xlint:all -Werror OptionalBasics.java
java OptionalBasics
```

Expected output:

```text
Optional[KB-21] Optional.empty Optional.empty Optional[MS-10]
true false false true true true
KB-21 KB-21 KB-21 NONE null
[fallback computed] KB-21
KB-21
[fallback computed] NONE
present: KB-21
nothing there
get: No value present
orElseThrow: no sku
Optional.of rejects null
```

## Transforming an Optional

**Rule: `map`, `filter` and `flatMap` on an `Optional` apply their function to the value if there is one and return a new `Optional`; on an empty one they do nothing and return an empty one.**

These are the stream operations of the same names, for a "stream" of at most one element. `OptionalChains.java`:

| Call on `Optional.of("kb-21")` | Result |
| --- | --- |
| `map(String::toUpperCase)` | `Optional[KB-21]` |
| `map(String::length)` | `Optional[5]`: the type changes to `Optional<Integer>` |
| `map(text -> null)` | `Optional.empty`: a `null` result makes the `Optional` empty |
| `filter(text -> text.startsWith("kb"))` | `Optional[kb-21]` |
| `filter(text -> text.startsWith("ms"))` | `Optional.empty` |
| `or(() -> Optional.of("fallback"))` | `Optional[kb-21]`; on an empty one, the supplied `Optional` |
| `stream()` | a stream of one element; of none for an empty one |

None of them throws for an empty `Optional`, and none calls its function then.

`flatMap` is for a function that itself returns an `Optional`:

```java
record Customer(String name, String email) {
    Optional<String> emailAddress() {
        return Optional.ofNullable(email);
    }
}
```

```java
System.out.println(find("ana").map(Customer::emailAddress) + " "
        + find("ana").flatMap(Customer::emailAddress) + " " + find("bo").flatMap(Customer::emailAddress)
```

With `map`, the result of the function is put into a box, and since that result is already a box, the outcome is an `Optional<Optional<String>>`. `flatMap` uses the box that the function returns as it is.

A chain reads like a pipeline, and one `orElse` at the end covers every way in which it can come up empty:

```java
String text = find(name)
        .flatMap(Customer::emailAddress)
        .filter(email -> email.contains("@"))
        .map(email -> email.substring(email.indexOf('@') + 1))
        .orElse("no domain");
```

No customer, a customer without an address, an address without `@`: each leaves the chain empty at some point, the later steps do nothing, and `orElse` supplies the text.

```sh
javac --release 21 -Xlint:all -Werror OptionalChains.java
java OptionalChains
```

Expected output:

```text
Optional[KB-21] Optional[5] Optional.empty Optional.empty
Optional[kb-21] Optional.empty Optional.empty
Optional[Optional[ana@example.com]] Optional[ana@example.com] Optional.empty Optional.empty
Optional[fallback] Optional[kb-21] 1 0
ana: example.com; bo: no domain; cy: no domain;
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `toMap` with keys that repeat.**

```java
Map<String, String> byPrefix = skus.stream()
        .collect(Collectors.toMap(sku -> sku.substring(0, 2), sku -> sku));
```

`KB-21` and `KB-22` have the same prefix: `IllegalStateException`. Fix: a merge function as third argument, or `groupingBy` if all values are wanted.

**Trap 2: `Optional.of` with a value that may be `null`.**

```java
Optional<String> name = Optional.of(lookup("MS-10"));
```

`lookup` returns `null`, and `Optional.of` throws `NullPointerException`. Fix: `Optional.ofNullable`.

**Trap 3: `get()` on an empty `Optional`.**

```java
Optional<String> first = List.of("KB-21", "MS-10").stream().filter(sku -> sku.startsWith("HD")).findFirst();
System.out.println(first.get());
```

Throws `NoSuchElementException`. Fix: `orElse("no such sku")`.

**Trap 4: `orElse` with a method call that has an effect.**

```java
Optional<String> existing = Optional.of("KB-21");
String sku = existing.orElse(reserveNewSku());
System.out.println(sku + " " + reservations);
```

Prints `KB-21 1`: the existing code is used, and a new one was reserved anyway. Fix: `orElseGet(() -> reserveNewSku())`.

**Trap 5: the result of `counting()` in an `int`.**

```java
int count = List.of("KB-21", "MS-10").stream().collect(Collectors.counting());
```

```text
error: incompatible types: inferred type does not conform to upper bound(s)
    inferred: Long
```

Fix: `long`.

**Trap 6: `groupingBy` with a `boolean` key, and no element for one of the two values.**

```java
Map<Boolean, List<Integer>> byValue = List.of(400, 700).stream()
        .collect(Collectors.groupingBy(cents -> cents >= 1000));
System.out.println(byValue.get(true).size());
```

There is no key `true`; `get` returns `null`, and `size()` throws `NullPointerException`. Fix: `partitioningBy`, which always has both keys.

**Trap 7: `map` with a function that returns an `Optional`.**

```java
Optional<String> zone = sku.map(code -> zoneOf(code));
```

```text
error: incompatible types: inference variable U has incompatible bounds
    equality constraints: String
    lower bounds: Optional<String>
```

The result is an `Optional<Optional<String>>`, which does not fit the variable. Fix: `flatMap`.

**Trap 8: `joining` on a stream that is not of strings.**

```java
String text = List.of(8, 3, 5).stream().collect(Collectors.joining(", "));
```

```text
error: no suitable method found for collect(Collector<CharSequence,CAP#1,String>)
```

Fix: `map(String::valueOf)` before `collect`.

## Worked Trace

The four sales of the main example:

| Order | Category | SKU | Quantity | Unit price | Subtotal |
| --- | --- | --- | --- | --- | --- |
| `O-100` | `ACCESSORY` | `KB-21` | 2 | 700 | 1400 |
| `O-100` | `ACCESSORY` | `MS-10` | 1 | 400 | 400 |
| `O-101` | `STORAGE` | `HD-5` | 3 | 600 | 1800 |
| `O-102` | `ACCESSORY` | `KB-21` | 1 | 700 | 700 |

| Line of output | Collector | Why |
| --- | --- | --- |
| `Revenue: {ACCESSORY=2500, STORAGE=1800}` | `groupingBy(category, LinkedHashMap::new, summingInt(subtotal))` | 1400 + 400 + 700, and 1800. The `LinkedHashMap` keeps the order in which the categories first appear. |
| `SKUs: {ACCESSORY=[KB-21, MS-10], STORAGE=[HD-5]}` | `groupingBy(category, LinkedHashMap::new, mapping(sku, toCollection(TreeSet::new)))` | Of each sale only the code is kept; the `TreeSet` drops the second `KB-21` and sorts. |
| `Value partitions: {false=2, true=2}` | `partitioningBy(subtotal >= 1000, counting())` | 400 and 700 are below, 1400 and 1800 are not. |
| `Nested counts: {ACCESSORY={KB-21=2, MS-10=1}, STORAGE={HD-5=1}}` | `groupingBy(category, ..., groupingBy(sku, ..., counting()))` | A map of maps: categories outside, codes inside. |
| `Order totals: {O-100=1800, O-101=1800, O-102=700}` | `toMap(orderId, subtotal, Integer::sum, LinkedHashMap::new)` | `O-100` occurs twice; the merge function adds 1400 and 400. |
| `Statistics: 4/400/1800/4300` | `summarizingInt(subtotal)` | Count, minimum, maximum and sum in one pass. |
| `Orders: [O-100, O-101, O-102]` | `joining(", ", "[", "]")` after `distinct()` | The brackets are the prefix and suffix; this is a `String`, not a list. |

The last five lines are about `Optional`:

- `Highest order: O-101`. `highestValueLine` returns `max(...)`, an `Optional<OrderSale>`; `map(OrderSale::orderId)` turns it into an `Optional<String>`, and `orElse("NONE")` takes the value out.
- `Missing category: NONE`. No sale has the category `BOOK`, `findFirst()` returns an empty `Optional`, and `orElseGet` calls its supplier.
- `Fallback evaluated`, then `Eager result: KB-21`. There is an accessory, so the result is `KB-21`. But the argument of `orElse` is `fallbackSku()`, a method call, and it runs before `orElse` does.
- `Lazy result: KB-21`. The same with `orElseGet(OrderReportApplication::fallbackSku)`: the method reference is only a description of the call, and the call is never made. No `Fallback evaluated` line precedes this one.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q01 {
    public static void main(String[] args) {
        List<String> words = List.of("ant", "bear", "cat", "deer", "elk", "fox", "goose");
        Map<Integer, Long> counts = words.stream()
                .collect(Collectors.groupingBy(String::length, TreeMap::new, Collectors.counting()));
        Map<Integer, String> joined = words.stream()
                .collect(Collectors.groupingBy(String::length, TreeMap::new,
                        Collectors.mapping(word -> word.substring(0, 1), Collectors.joining())));
        System.out.println(counts + " " + joined);
    }
}
```

- [ ] A. `{3=4, 4=2, 5=1} {3=acef, 4=bd, 5=g}`
- [ ] B. `{3=4, 4=2, 5=1} {3=[a, c, e, f], 4=[b, d], 5=[g]}`
- [ ] C. `{3=[ant, cat, elk, fox], 4=[bear, deer], 5=[goose]} {3=acef, 4=bd, 5=g}`
- [ ] D. `{5=1, 4=2, 3=4} {5=g, 4=bd, 3=acef}`
- [ ] E. `{3=3, 4=2, 5=1} {3=ace, 4=bd, 5=g}`

<details><summary>Show answer</summary>

A. Four words have three letters, two have four, one has five. `counting()` gives the size of each group. `mapping` replaces each word by its first letter, and `joining()` concatenates the letters of a group into one string. The `TreeMap` sorts the keys. B collects the letters into lists. C ignores the first downstream collector. D sorts downwards. E misses `fox`.

[Read more](#grouping-and-downstream-collectors)
</details>

<br>

2. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q02 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(3, 8, 5, 12);
        Map<Boolean, List<Integer>> a = numbers.stream().collect(Collectors.partitioningBy(n -> n > 4));
        Map<Boolean, Long> b = numbers.stream().collect(Collectors.partitioningBy(n -> n > 20, Collectors.counting()));
        Map<Boolean, List<Integer>> c = numbers.stream().collect(Collectors.groupingBy(n -> n > 20));
        System.out.println(a + " " + b + " " + c + " " + c.containsKey(true));
    }
}
```

- [ ] A. `{false=[3], true=[8, 5, 12]} {false=4, true=0} {false=[3, 8, 5, 12]} false`
- [ ] B. `{false=[3], true=[8, 5, 12]} {false=4} {false=[3, 8, 5, 12]} false`
- [ ] C. `{false=[3], true=[8, 5, 12]} {false=4, true=0} {false=[3, 8, 5, 12], true=[]} true`
- [ ] D. `{true=[8, 5, 12], false=[3]} {true=0, false=4} {false=[3, 8, 5, 12]} false`
- [ ] E. `{false=[3], true=[5, 8, 12]} {false=4, true=0} {false=[3, 8, 5, 12]} false`

<details><summary>Show answer</summary>

A. A partition always has both keys, so the empty group shows as `true=0`. `groupingBy` creates a key only when an element has it, so its map has the key `false` alone. Within a group the elements keep their order from the stream. B drops the empty partition. C adds an empty group to the grouping. D prints `true` first. E sorts the group.

[Read more](#partitioning)
</details>

<br>

3. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q03 {
    public static void main(String[] args) {
        List<String> codes = List.of("kb-2", "ms-1", "kb-7", "cb-4", "ms-9");
        Map<String, Integer> result = codes.stream().collect(Collectors.toMap(
                code -> code.substring(0, 2),
                code -> Integer.parseInt(code.substring(3)),
                (first, second) -> first * 10 + second,
                LinkedHashMap::new));
        System.out.println(result);
    }
}
```

- [ ] A. `{kb=27, ms=19, cb=4}`
- [ ] B. `{kb=9, ms=10, cb=4}`
- [ ] C. `{cb=4, kb=27, ms=19}`
- [ ] D. `{kb=72, ms=91, cb=4}`
- [ ] E. An `IllegalStateException`

<details><summary>Show answer</summary>

A. The key is the prefix, the value the digit. For `kb` the values 2 and 7 meet: 2 * 10 + 7. For `ms`: 1 * 10 + 9. `cb` occurs once, and the merge function is not called. The `LinkedHashMap` keeps the order of first appearance. B adds. C sorts the keys. D passes the new value first. E would be right without the merge function.

[Read more](#tomap-and-duplicate-keys)
</details>

<br>

4. What is the result? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q04 {
    public static void main(String[] args) {
        List<String> words = List.of("ant", "bear", "cat");
        Map<Integer, String> byLength = words.stream()
                .peek(word -> System.out.print(word + " "))
                .collect(Collectors.toMap(String::length, word -> word));
        System.out.println(byLength.size());
    }
}
```

- [ ] A. `ant bear cat 2`
- [ ] B. `ant bear cat 3`
- [ ] C. `ant bear cat `, then an `IllegalStateException`
- [ ] D. An `IllegalStateException`, and nothing is printed
- [ ] E. `ant bear 2`

<details><summary>Show answer</summary>

C. The keys are the lengths: 3, 4 and 3 again. `ant` and `bear` go in; `cat` has passed the `peek` when `toMap` finds the key 3 taken and throws. There is no merge function. A lets the later value replace the earlier one, as `put` would. B stores two entries under one key. D checks before any element travels. E drops the duplicate quietly.

[Read more](#tomap-and-duplicate-keys)
</details>

<br>

5. Choose three. Which lines do not compile? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Q05 {
    public static void main(String[] args) {
        List<String> words = List.of("ant", "bear");
        Map<Integer, List<String>> a = words.stream().collect(Collectors.groupingBy(String::length));
        Map<Integer, Long> b = words.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
        Map<Integer, Integer> c = words.stream().collect(Collectors.groupingBy(String::length, Collectors.counting()));
        Map<Boolean, List<String>> d = words.stream().collect(Collectors.partitioningBy(String::isEmpty));
        Map<String, List<String>> e = words.stream().collect(Collectors.partitioningBy(String::isEmpty));
        Double f = words.stream().collect(Collectors.averagingInt(String::length));
        int g = words.stream().collect(Collectors.averagingInt(String::length));
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `Map<Integer, List<String>> a = ... groupingBy(String::length)`
- [ ] B. `Map<Integer, Long> b = ... groupingBy(String::length, Collectors.counting())`
- [ ] C. `Map<Integer, Integer> c = ... groupingBy(String::length, Collectors.counting())`
- [ ] D. `Map<Boolean, List<String>> d = ... partitioningBy(String::isEmpty)`
- [ ] E. `Map<String, List<String>> e = ... partitioningBy(String::isEmpty)`
- [ ] F. `int g = ... averagingInt(String::length)`

<details><summary>Show answer</summary>

C, E and F. `counting()` makes `Long` values, not `Integer`. The keys of a partition are `Boolean`. An average is a `Double`, which is not assigned to an `int`. A is the plain form: lists of the elements. B has the right value type for a count. D is what `partitioningBy` returns.

[Read more](#summarising-collectors)
</details>

<br>

6. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        List<String> skus = List.of("kb", "ms", "kb", "cb");
        System.out.println(skus.stream().collect(Collectors.joining("-")) + " "
                + skus.stream().distinct().sorted().collect(Collectors.joining("|", "<", ">")) + " "
                + Stream.<String>empty().collect(Collectors.joining(",", "(", ")")) + " "
                + skus.stream().map(String::length).map(String::valueOf).collect(Collectors.joining()) + " "
                + skus.stream().collect(Collectors.toSet()).size());
    }
}
```

- [ ] A. `kb-ms-kb-cb <cb|kb|ms> () 2222 3`
- [ ] B. `kb-ms-kb-cb- <cb|kb|ms> () 2222 3`
- [ ] C. `kb-ms-kb-cb <cb|kb|kb|ms>  2222 3`
- [ ] D. `kb-ms-kb-cb <cb|kb|ms>  8 3`
- [ ] E. `kb-ms-kb-cb <kb|ms|cb> () 2222 4`

<details><summary>Show answer</summary>

A. The separator stands between elements only. With `distinct()` and `sorted()` three codes remain, inside the prefix and suffix. An empty stream gives the prefix and the suffix alone. The four lengths are mapped to strings and concatenated: `2222`. A set of the four codes has three elements. B puts a separator at the end. C keeps the duplicate and drops the brackets of the empty result. D adds the lengths. E does not sort and counts the duplicate.

[Read more](#collecting-into-collections)
</details>

<br>

7. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.Optional;

public class Q07 {
    public static void main(String[] args) {
        Optional<String> value = Optional.of("  ")
                .filter(text -> !text.isBlank())
                .or(() -> Optional.of("fallback"));
        int length = value.map(String::length).orElseThrow();
        String other = Optional.of("kb-21")
                .map(text -> text.substring(3))
                .filter(text -> text.length() > 2)
                .map(String::toUpperCase)
                .orElse("short");
        System.out.println(length + " " + other + " " + Optional.empty().isPresent());
    }
}
```

- [ ] A. `8 short false`
- [ ] B. `2 short false`
- [ ] C. `8 21 false`
- [ ] D. `8 short true`
- [ ] E. A `NoSuchElementException`

<details><summary>Show answer</summary>

A. The two spaces are blank, so the filter empties the `Optional`, and `or` supplies one with `fallback`, whose length is 8. In the second chain, `substring(3)` gives `21`; its length is not greater than 2, the filter empties the `Optional`, the `map` does nothing, and `orElse` gives `short`. `Optional.empty()` has no value. B skips the filter. C lets `21` pass. D takes an empty `Optional` for a present one. E is wrong: `or` filled the first `Optional` before `orElseThrow`.

[Read more](#transforming-an-optional)
</details>

<br>

8. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.Optional;

public class Q08 {
    static String make(String label) {
        System.out.print(label + " ");
        return label.toUpperCase();
    }

    public static void main(String[] args) {
        Optional<String> full = Optional.of("x");
        Optional<String> empty = Optional.empty();
        String a = full.orElse(make("a"));
        String b = full.orElseGet(() -> make("b"));
        String c = empty.orElse(make("c"));
        String d = empty.orElseGet(() -> make("d"));
        System.out.println(a + b + c + d);
    }
}
```

- [ ] A. `a c d xxCD`
- [ ] B. `c d xxCD`
- [ ] C. `a b c d xxCD`
- [ ] D. `a c d AxCD`
- [ ] E. `a c xxCD`

<details><summary>Show answer</summary>

A. The argument of `orElse` is evaluated in every case: `make("a")` runs although `full` has a value, and its result is thrown away. `orElseGet` on `full` never calls its supplier, so no `b`. On the empty `Optional`, both run. The values are `x`, `x`, `C`, `D`. B treats `orElse` as lazy. C treats `orElseGet` as eager. D uses the discarded result. E forgets that the supplier runs for an empty `Optional`.

[Read more](#creating-and-reading-an-optional)
</details>

<br>

9. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.NoSuchElementException;
import java.util.Optional;

public class Q09 {
    public static void main(String[] args) {
        String missing = null;
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> Optional.ofNullable(missing).orElse("x");
                    case 2 -> Optional.of(missing).orElse("x");
                    case 3 -> Optional.ofNullable(missing).get();
                    case 4 -> Optional.of("kb").map(text -> missing).isPresent();
                    case 5 -> Optional.empty().orElseThrow();
                    default -> Optional.ofNullable(missing).orElse(null);
                };
                System.out.print(result + " ");
            } catch (NullPointerException problem) {
                System.out.print("NPE ");
            } catch (NoSuchElementException problem) {
                System.out.print("NSEE ");
            }
        }
        System.out.println();
    }
}
```

- [ ] A. `x NPE NSEE false NSEE null`
- [ ] B. `x x NSEE false NSEE null`
- [ ] C. `x NPE NPE false NSEE null`
- [ ] D. `x NPE NSEE true NSEE null`
- [ ] E. `x NPE NSEE false NSEE NPE`

<details><summary>Show answer</summary>

A. `ofNullable(null)` is empty, and `orElse` gives `x`. `Optional.of(null)` throws `NullPointerException`. `get()` on an empty `Optional` throws `NoSuchElementException`. A `map` whose function returns `null` gives an empty `Optional`, so `isPresent()` is `false`. `orElseThrow()` on an empty one throws `NoSuchElementException`. `orElse(null)` is allowed and returns `null`. B lets `of` accept `null`. C names the wrong exception for `get`. D puts a `null` into an `Optional`. E forbids `null` as a default.

[Read more](#creating-and-reading-an-optional)
</details>

<br>

10. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q10 {
    record Sale(String zone, String sku, int quantity) {
    }

    public static void main(String[] args) {
        List<Sale> sales = List.of(new Sale("A", "kb", 5), new Sale("B", "ms", 1), new Sale("A", "cb", 1),
                new Sale("A", "kb", 2));
        Map<String, Integer> first = sales.stream()
                .filter(sale -> sale.quantity() > 1)
                .collect(Collectors.groupingBy(Sale::zone, TreeMap::new, Collectors.summingInt(Sale::quantity)));
        Map<String, Integer> second = sales.stream()
                .collect(Collectors.groupingBy(Sale::zone, TreeMap::new,
                        Collectors.filtering(sale -> sale.quantity() > 1, Collectors.summingInt(Sale::quantity))));
        Map<String, List<String>> third = sales.stream()
                .collect(Collectors.groupingBy(Sale::zone, TreeMap::new,
                        Collectors.mapping(Sale::sku, Collectors.toList())));
        System.out.println(first + " " + second + " " + third);
    }
}
```

- [ ] A. `{A=7} {A=7, B=0} {A=[kb, cb, kb], B=[ms]}`
- [ ] B. `{A=7} {A=7} {A=[kb, cb, kb], B=[ms]}`
- [ ] C. `{A=7, B=0} {A=7, B=0} {A=[kb, cb, kb], B=[ms]}`
- [ ] D. `{A=8, B=1} {A=7, B=0} {A=[kb, cb, kb], B=[ms]}`
- [ ] E. `{A=7} {A=7, B=0} {A=[cb, kb], B=[ms]}`

<details><summary>Show answer</summary>

A. With `filter` in front, the only sale of zone `B` is gone before the grouping, and no key `B` is created. With `filtering` as downstream, every sale creates its key and is filtered afterwards: `B` is there with the sum 0. `mapping` with `toList()` keeps duplicates and order. B and C treat the two positions of the filter alike. D does not filter at all in the first pipeline. E collects into a sorted set.

[Read more](#grouping-and-downstream-collectors)
</details>

## Practice Lab

Write `SalesBoard.java` in a folder of your own: one class with a `main` method, a nested record and four static methods. Write no loops.

1. The record `Sale` has an order id, a category, a product code, a quantity and a unit price in cents, and a method `subtotal()`.
2. `revenueByCategory` returns a map from category to the sum of the subtotals, sorted by category.
3. `skusByCategory` returns a map from category to the set of product codes, both sorted.
4. `totalByOrder` returns a map from order id to the sum of the subtotals, sorted by order id, built with `toMap`.
5. `largest(sales, category)` returns an `Optional` of the sale with the largest subtotal in that category.
6. Write the return type of each method before you write its body.
7. In `main`, create the four sales of this unit's main example and print the results of the first two methods on one line.
8. Print the result of `totalByOrder` and, on the same line, the number of sales with a subtotal below 1000 and of those from 1000 up, as a map with both groups.
9. Print the order ids, each once, in the form `[O-100, O-101, O-102]` built by a collector, and the average subtotal.
10. On one line, print: the code of the largest accessory sale, or `none`; the same for the category `SOFTWARE`; whether the largest storage sale has a quantity above 5, without taking the sale out of its `Optional`; and the subtotal of the largest storage sale in whole euros. Write down the four lines before you run it with `java SalesBoard.java`. Then remove the merge function from `totalByOrder` and read the compiler's message; put the merge function back and remove the `TreeMap::new` instead.

Try it before you open the model solution in [`solution/SalesBoard.java`](solution/SalesBoard.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 30](../30-advanced-streams-and-parallel-processing/unit-30.md) completes the picture: streams of streams, the primitive streams, the general forms of `reduce` and `collect`, and what changes when a pipeline runs in parallel.
