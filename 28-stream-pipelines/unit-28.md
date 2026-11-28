[Index](../README.md) | Previous: [27 Method References](../27-method-references/unit-27.md) | Next: [29 Collectors and Optional](../29-collectors-and-optional/unit-29.md)

# Stream Pipelines

| | |
| --- | --- |
| Exam objective | Working with Streams and Lambda expressions: use Java object and primitive streams, including lambda expressions implementing functional interfaces, to create, filter, transform, process, and sort data. Perform decomposition, concatenation, and reduction. This unit covers building and running a pipeline; collectors follow in Unit 29, flattening, primitive streams in depth and parallel streams in Unit 30. |
| Prerequisites | [Unit 26](../26-functional-interfaces-and-lambdas/unit-26.md) (lambdas, the functional interfaces), [Unit 27](../27-method-references/unit-27.md) (method references) and [Unit 23](../23-sets-queues-and-ordering/unit-23.md) (`Comparator`). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can read a stream pipeline and give its result. You can say which calls create a stream, which ones add a step and which one makes the pipeline run. You can predict the order in which the lambdas of a pipeline are called, including the cases in which some are never called. You know what each of the common steps does and what each terminal operation returns, also for a stream without elements. And you can spot the pipelines that fail: used twice, never run, or never finished.

## First Mental Model

A stream is a conveyor belt. It has three parts.

- A **source** puts elements on the belt: the elements of a list, the values of an array, or the results of a function that is called again and again.
- **Intermediate operations** are stations along the belt. A station lets elements pass or holds them back, replaces each by something else, or puts them in order. You give each station its behaviour as a lambda.
- One **terminal operation** stands at the end. It takes the elements off the belt and makes the result: a list, a number, a `boolean`, or nothing but an effect such as printing.

Two properties make streams different from loops over a collection.

The belt does not move until the terminal operation is in place. Calling `filter` or `map` only sets up a station. No lambda runs, no element moves. The terminal operation starts the belt, and then the elements travel one at a time: the first element goes through all stations before the second one starts.

And a belt runs once. A stream holds no elements of its own; it is the journey, not the storage. After the terminal operation it is used up, and the source collection is as it was.

## Vocabulary

| Term | Meaning |
| --- | --- |
| stream | A `Stream<T>`: a sequence of elements that is processed once. |
| source | Where the elements come from. |
| pipeline | A source, any number of intermediate operations and one terminal operation. |
| intermediate operation | A method that returns a stream: `filter`, `map`, `sorted`. |
| terminal operation | A method that returns something else and runs the pipeline: `toList`, `count`, `forEach`. |
| lazy | Not executed until a result is demanded. |
| short-circuiting | Said of an operation that can finish without seeing all elements: `limit`, `findFirst`, `anyMatch`. |
| stateful operation | An intermediate operation that must remember elements: `sorted`, `distinct`. |
| reduction | Combining all elements into one value. |
| `Optional<T>` | A container that holds one value or is empty; the return type of operations that may have no result. Unit 29 covers it in full. |

## Run This Unit

Open a terminal in this folder. The main example analyses the lines of an order: `OrderLine` is a record, `OrderStreamAnalytics` has five methods that each build one pipeline, and `OrderStreamApplication` calls them and adds four pipelines of its own.

```sh
javac --release 21 -Xlint:all -Werror OrderLine.java OrderStreamAnalytics.java OrderStreamApplication.java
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

The [Worked Trace](#worked-trace) follows the nine lines.

## Creating Streams

**Rule: a stream comes from a collection with `stream()`, from an array with `Arrays.stream`, from listed values with `Stream.of`, or from a function with `Stream.iterate` and `Stream.generate`.**

`StreamSources.java`:

| Call | Stream of |
| --- | --- |
| `list.stream()`, `set.stream()` | the elements of the collection |
| `map.keySet().stream()`, `map.entrySet().stream()` | keys or entries; a map itself has no `stream()` |
| `Arrays.stream(array)` | the elements of the array |
| `Stream.of("a", "b")` | the listed values |
| `Stream.empty()` | nothing |
| `Stream.iterate(1, n -> n * 2)` | 1, 2, 4, 8, ... without end: a start value, and a function from each element to the next |
| `Stream.iterate(1, n -> n < 50, n -> n * 3)` | the same with a condition in the middle; the stream ends when the condition fails, like a `for` loop |
| `Stream.generate(() -> "x")` | the results of calling the supplier, without end |
| `IntStream.range(1, 4)` | the `int` values 1, 2, 3 |
| `IntStream.rangeClosed(1, 4)` | the `int` values 1, 2, 3, 4 |
| `"abc".chars()`, `text.lines()` | the characters as an `IntStream`, the lines as a `Stream<String>` |

`IntStream` is a stream of primitive `int` values, a type of its own with methods such as `sum()`. `boxed()` turns it into a `Stream<Integer>`, and `mapToInt` goes the other way. Unit 30 treats the primitive streams in detail.

One distinction to keep in mind:

```java
int[] numbers = {1, 2, 3};
System.out.println(Stream.of(numbers).count() + " " + Arrays.stream(numbers).count() + " "
```

`Stream.of` with an `int[]` gives a stream of one element, the array. `Arrays.stream` with an `int[]` gives an `IntStream` of three. With a `String[]` both give a stream of the strings.

```sh
javac --release 21 -Xlint:all -Werror StreamSources.java
java StreamSources
```

Expected output:

```text
3 3 2 3 0
1 1 5 2
[1, 2, 4, 8, 16] [1, 3, 9, 27] [x, x, x]
[1, 2, 3] [1, 2, 3, 4] 15
1 3 [MS-10, CB-7]
```

## One Pipeline, One Use

**Rule: every intermediate operation returns a new stream; a stream object can have one operation called on it, and after the terminal operation the whole pipeline is used up.**

`PipelineBasics.java` first writes a pipeline the usual way, as one chain:

```java
List<String> result = skus.stream()
        .filter(sku -> sku.startsWith("k") || sku.startsWith("c"))
        .map(String::toUpperCase)
        .distinct()
        .sorted()
        .toList();
System.out.println(result + " " + skus);
```

The list `skus` is unchanged afterwards. A stream never modifies its source.

The chain can be taken apart into variables. Each variable is then a different object:

```java
Stream<String> source = skus.stream();
Stream<String> filtered = source.filter(sku -> sku.length() > 4);
Stream<Integer> lengths = filtered.map(String::length);
System.out.println(lengths.toList());
```

After this, `source`, `filtered` and `lengths` are all used up. Calling any method on any of them throws `IllegalStateException`. That includes calling a second intermediate operation on `source`: a stream cannot be forked into two pipelines.

To run a pipeline again, build it again from the collection. A collection can produce as many streams as you like.

Because nothing happens before the terminal operation, a stream sees the collection as it is when the pipeline runs:

```java
Stream<String> late = skus.stream();
skus.add("hd-5");
System.out.println(late.count());
```

This prints 5. The element was added after `stream()` was called and before the stream was used.

```sh
javac --release 21 -Xlint:all -Werror PipelineBasics.java
java PipelineBasics
```

Expected output:

```text
[CB-7, KB-21] [kb-21, ms-10, cb-7, kb-21]
[5, 5, 5]
5
5
a stream can be used once
and each step can be continued once
```

## Laziness

**Rule: intermediate operations run only when a terminal operation asks for elements, and then each element passes through the whole pipeline before the next one starts.**

`Laziness.java` puts a `println` into each lambda:

```java
Stream<String> pipeline = Stream.of("kb", "ms", "cb")
        .filter(sku -> {
            System.out.println("filter " + sku);
            return !sku.equals("ms");
        })
        .map(sku -> {
            System.out.println("map " + sku);
            return sku.toUpperCase();
        });
System.out.println("nothing has run yet");
List<String> result = pipeline.toList();
```

The output starts with `nothing has run yet`. Then come `filter kb`, `map kb`, `filter ms`, `filter cb`, `map cb`: element by element, not station by station. `ms` is held back by the filter and never reaches `map`.

A pipeline without a terminal operation therefore does nothing at all. It compiles, it runs, and none of its lambdas is called.

**Rule: a short-circuiting operation stops the pipeline as soon as its result is known; elements that are not needed never enter the pipeline.**

```java
System.out.println(Stream.of("kb", "ms", "cb", "hd")
        .peek(sku -> System.out.println("looked at " + sku))
        .filter(sku -> sku.contains("s"))
        .findFirst()
        .orElse("none"));
```

`peek` is a station that lets every element pass and runs a lambda on it; it exists for looking into a pipeline. Here it prints `kb` and `ms`. With `ms`, `findFirst` has its answer, and `cb` and `hd` are never looked at.

**Rule: a stateful operation such as `sorted` has to receive all elements before it can pass on the first one.**

```java
System.out.println(Stream.of(3, 1, 2)
        .peek(number -> System.out.println("before sorted " + number))
        .sorted()
        .peek(number -> System.out.println("after sorted " + number))
        .limit(2)
        .toList());
```

All three elements pass the first `peek` before any reaches the second. After `sorted`, the element-by-element travel resumes, and `limit(2)` stops it after two: the third element is sorted and then never moves on.

```sh
javac --release 21 -Xlint:all -Werror Laziness.java
java Laziness
```

Expected output:

```text
nothing has run yet
filter kb
map kb
filter ms
filter cb
map cb
[KB, CB]
looked at kb
looked at ms
ms
before sorted 3
before sorted 1
before sorted 2
after sorted 1
after sorted 2
[1, 2]
```

## Intermediate Operations

**Rule: an intermediate operation returns a stream; `filter` keeps elements, `map` replaces them, `distinct` and `sorted` remember them, `limit` and `skip` count them, `takeWhile` and `dropWhile` cut at the first element that fails a test.**

`IntermediateSteps.java` applies each to the list `[5, 3, 8, 3, 1, 9, 2]`:

| Operation | Takes | Effect | Result here |
| --- | --- | --- | --- |
| `filter(n -> n > 2)` | `Predicate` | keeps the elements for which it is `true` | `[5, 3, 8, 3, 9]` |
| `map(n -> n * 10)` | `Function` | replaces each element by the result; the type may change | `[50, 30, 80, 30, 10, 90, 20]` |
| `distinct()` | | drops elements equal to an earlier one, by `equals` | `[5, 3, 8, 1, 9, 2]` |
| `sorted()` | | natural order; the elements must be `Comparable` | `[1, 2, 3, 3, 5, 8, 9]` |
| `sorted(comparator)` | `Comparator` | the given order | `[9, 8, 5, 3, 3, 2, 1]` |
| `limit(3)` | `long` | the first three elements | `[5, 3, 8]` |
| `skip(3)` | `long` | everything after the first three; more than there are gives an empty stream | `[3, 1, 9, 2]` |
| `takeWhile(n -> n > 2)` | `Predicate` | elements from the start, up to the first one that fails | `[5, 3, 8, 3]` |
| `dropWhile(n -> n > 2)` | `Predicate` | everything from the first one that fails | `[1, 9, 2]` |
| `peek(action)` | `Consumer` | passes every element on unchanged, after running the action | |
| `mapToInt(n -> n)` | `ToIntFunction` | an `IntStream` | sum 31 |

`takeWhile` and `dropWhile` are not filters. They test from the start and stop testing at the first failure. `takeWhile(n -> n > 2)` ends at the 1, and the 9 behind it is not taken although it passes the test. Together the two cut the stream into a front part and a rest.

`mapMulti` appears in the main example. For each element it is handed the element and a consumer, and it may hand any number of values to the consumer: none, one or several.

The order of the steps is part of the meaning. `sorted().distinct().skip(1).limit(3)` on the list gives `[2, 3, 5]`: sorted, without the second 3, without the first element, three of the rest. The file squares them.

```sh
javac --release 21 -Xlint:all -Werror IntermediateSteps.java
java IntermediateSteps
```

Expected output:

```text
filter    [5, 3, 8, 3, 9]
map       [50, 30, 80, 30, 10, 90, 20]
map       [n5, n3, n8, n3, n1, n9, n2]
distinct  [5, 3, 8, 1, 9, 2]
sorted    [1, 2, 3, 3, 5, 8, 9]
sorted    [9, 8, 5, 3, 3, 2, 1]
limit     [5, 3, 8]
skip      [3, 1, 9, 2]
skip      []
takeWhile [5, 3, 8, 3]
dropWhile [1, 9, 2]
mapToInt  31
mapMulti  [ab, AB, c, C]
[4, 9, 25]
```

## Terminal Operations

**Rule: a terminal operation runs the pipeline and returns something that is not a stream; operations that may have no answer return an `Optional`.**

| Operation | Returns | Short-circuits? |
| --- | --- | --- |
| `forEach(action)` | nothing | no |
| `count()` | `long` | no |
| `toList()` | an unmodifiable `List` | no |
| `toArray()` | `Object[]`; `toArray(String[]::new)` gives a `String[]` | no |
| `min(comparator)`, `max(comparator)` | `Optional<T>` | no |
| `findFirst()`, `findAny()` | `Optional<T>` | yes |
| `anyMatch(predicate)`, `allMatch(predicate)`, `noneMatch(predicate)` | `boolean` | yes |
| `reduce(...)` | a value or an `Optional<T>`, see [Reduction](#reduction) | no |
| `collect(collector)` | whatever the collector builds; Unit 29 | no |

Details that questions use:

- `count()` returns a `long`. Assigning it to an `int` does not compile.
- `min` and `max` on a `Stream` always need a comparator. Only the primitive streams have `min()` and `max()` without one.
- `toList()` returns a list that cannot be changed.
- `findAny()` may return any element. On an ordinary sequential stream you will get the first, but only `findFirst()` promises it.

An `Optional` is asked for its content: `isPresent()` tells whether there is a value, `get()` returns it or throws `NoSuchElementException` if there is none, and `orElse(other)` returns the value or the given default. An empty one prints as `Optional.empty`, a full one as `Optional[value]`.

**Rule: on an empty stream, `allMatch` and `noneMatch` return `true`, `anyMatch` returns `false`, `count` returns 0, and the operations with an `Optional` return an empty one.**

`TerminalSteps.java`:

```java
System.out.println(Stream.<String>empty().anyMatch(sku -> true) + " "
        + Stream.<String>empty().allMatch(sku -> false) + " "
        + Stream.<String>empty().noneMatch(sku -> true) + " " + Stream.<String>empty().count() + " "
```

`allMatch` on nothing is `true` even with a predicate that is always `false`: no element contradicts it. The predicate is never called.

The three matching operations stop early in the general case as well: `anyMatch` at the first `true`, `allMatch` at the first `false`, `noneMatch` at the first `true`.

```sh
javac --release 21 -Xlint:all -Werror TerminalSteps.java
java TerminalSteps
```

Expected output:

```text
KB-21 MS-10 CB-7 HD-5
4 4 [KB-21, MS-10, CB-7, HD-5] 4
CB-7 KB-21 MS-10 true
true true true
false true true 0 Optional.empty false none []
```

## Reduction

**Rule: `reduce(identity, operator)` starts with the identity value and combines it with each element in turn; `reduce(operator)` starts with the first element and returns an `Optional`, which is empty for an empty stream.**

`Reduction.java`:

```java
int sum = numbers.stream().reduce(0, (total, number) -> total + number);
int product = numbers.stream().reduce(1, (total, number) -> total * number);
```

The operator is a `BinaryOperator`: it takes the result so far and the next element and returns the new result. The trace in the file makes the order visible:

```java
String traced = Stream.of("a", "b", "c").reduce(">", (text, letter) -> "(" + text + letter + ")");
```

This gives `(((>a)b)c)`: the start value with `a`, that result with `b`, that result with `c`.

The identity should be a value that changes nothing: 0 for a sum, 1 for a product, the empty string for concatenation. It is also the result for an empty stream.

Without an identity there may be nothing to return:

| Call | On `[4, 1, 3]` | On an empty stream | On a stream of one element |
| --- | --- | --- | --- |
| `reduce(0, Integer::sum)` | 8 | 0 | the element plus 0 |
| `reduce(Integer::sum)` | `Optional[8]` | `Optional.empty` | an `Optional` of the element; the operator is not called |

For numbers there is a shorter way. `mapToInt` gives an `IntStream`, which has `sum()`, `max()`, `min()` and `average()` built in:

```java
numbers.stream().mapToInt(Integer::intValue).sum()
```

`sum()` returns an `int`, 0 for an empty stream. `max()`, `min()` and `average()` return optional values, read with `getAsInt()` and `getAsDouble()`.

There is a third form of `reduce`, with three arguments, for results of a type other than the elements. It belongs to Unit 30.

```sh
javac --release 21 -Xlint:all -Werror Reduction.java
java Reduction
```

Expected output:

```text
8 12 4 abc (((>a)b)c)
Optional[8] 8 Optional.empty 0 Optional[7]
8 4 2.6666666666666665
```

## Infinite Streams

**Rule: a stream from `iterate` without a condition, or from `generate`, never ends by itself; the pipeline ends only if a short-circuiting operation stops it.**

`InfiniteStreams.java`:

```java
System.out.println(Stream.iterate(1, number -> number + 1)
        .filter(number -> number % 2 == 0)
        .limit(3)
        .toList());

System.out.println(Stream.iterate(1, number -> number + 1)
        .limit(3)
        .filter(number -> number % 2 == 0)
        .toList());
```

The first gives `[2, 4, 6]`: the limit counts what the filter lets through, so six elements are produced. The second gives `[2]`: the limit counts the elements 1, 2, 3, and the filter keeps one of them.

What ends an infinite stream, and what does not:

| Pipeline on an infinite stream | Ends? |
| --- | --- |
| `.limit(5).toList()` | Yes. |
| `.takeWhile(n -> n < 20).toList()` | Yes, when an element fails the test. |
| `.findFirst()` | Yes. |
| `.anyMatch(n -> n > 100)` | Yes, at the first `true`. If none ever comes, no. |
| `.allMatch(n -> n > 0)` when every element passes | No: there is always a next element to check. |
| `.count()`, `.toList()`, `.forEach(...)`, `.reduce(...)` | No. |
| `.sorted().limit(5)` | No: `sorted` waits for the last element before it passes on the first. |
| `.filter(n -> n < 0).limit(1)` when no element passes | No. |

A pipeline that does not end is not a compile error. The program hangs, or it runs out of memory. In a question, "the program does not terminate" is the answer to look for.

```sh
javac --release 21 -Xlint:all -Werror InfiniteStreams.java
java InfiniteStreams
```

Expected output:

```text
[1, 2, 3, 4, 5]
[2, 4, 6]
[2]
true 1 30 [1, 2, 4, 8, 16]
4
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a stream used twice.**

```java
Stream<String> skus = Stream.of("KB-21", "MS-10");
System.out.println(skus.count());
System.out.println(skus.toList());
```

Prints `2`, then throws `IllegalStateException`. Fix: keep the list in the variable and call `stream()` for each pipeline.

**Trap 2: a pipeline without a terminal operation.**

```java
Stream.of("KB-21", "MS-10")
        .filter(sku -> sku.startsWith("K"))
        .peek(sku -> System.out.println("kept " + sku));
System.out.println("done");
```

Prints only `done`. Fix: end the pipeline, for example with `forEach`.

**Trap 3: `Stream.of` with an array of primitives.**

```java
int[] quantities = {8, 3, 5};
System.out.println(Stream.of(quantities).count());
```

Prints `1`: a `Stream<int[]>` with the array as its only element. Fix: `Arrays.stream(quantities)`.

**Trap 4: adding to the result of `toList()`.**

```java
List<String> skus = Stream.of("KB-21", "MS-10").filter(sku -> sku.contains("-")).toList();
skus.add("CB-7");
```

Throws `UnsupportedOperationException`. Fix: copy into a `new ArrayList<>(...)`.

**Trap 5: `sorted()` on elements without a natural order.**

```java
Stream<Label> sorted = Stream.of(new Label("b"), new Label("a")).sorted();
System.out.println("the pipeline was built");
System.out.println(sorted.toList());
```

Compiles, prints the first line, and throws `ClassCastException` when the pipeline runs. The failure comes at the terminal operation, not at `sorted()`. Fix: `sorted(Comparator.comparing(Label::text))`.

**Trap 6: `peek` before `count`.**

```java
long count = List.of("KB-21", "MS-10", "CB-7").stream()
        .peek(sku -> System.out.println("counting " + sku))
        .count();
System.out.println(count);
```

Prints `3` and nothing else. The list knows its size, no step of the pipeline can change the number of elements, and so `count()` takes the size without moving a single element; the `peek` never runs. Fix: do not rely on `peek` for anything but looking. With a `filter` in the pipeline the elements have to travel, and the lines appear.

**Trap 7: `limit` before `filter`.**

```java
System.out.println(Stream.iterate(1, number -> number + 1)
        .limit(4)
        .filter(number -> number % 2 == 0)
        .toList());
```

Prints `[2, 4]`: four elements are let in, and two of them are even. Fix, if four even numbers are wanted: `filter` first, then `limit`.

**Trap 8: adding up in a local variable.**

```java
int total = 0;
List.of(8, 3, 5).stream().forEach(quantity -> total += quantity);
```

```text
error: local variables referenced from a lambda expression must be final or effectively final
```

Fix: let the stream compute the result, `mapToInt(quantity -> quantity).sum()`.

**Trap 9: `max()` without a comparator.**

```java
System.out.println(Stream.of(8, 3, 5).max());
```

```text
error: method max in interface Stream<T> cannot be applied to given types;
  required: Comparator<? super Integer>
```

Fix: `max(Comparator.naturalOrder())`, which returns an `Optional`.

## Worked Trace

The four order lines of the main example:

| SKU | Category | Quantity | Unit price | Subtotal |
| --- | --- | --- | --- | --- |
| `KB-21` | `ACCESSORY` | 2 | 700 | 1400 |
| `MS-10` | `ACCESSORY` | 1 | 400 | 400 |
| `KB-21` | `ACCESSORY` | 1 | 700 | 700 |
| `HD-5` | `STORAGE` | 3 | 600 | 1800 |

**`High value: [HD-5, KB-21]`**

```java
return lines.stream()
        .filter(line -> line.subtotalCents() >= minimumCents)
        .map(OrderLine::sku)
        .distinct()
        .sorted()
        .toList();
```

With a minimum of 1000, the filter keeps the first and the fourth line. `map` replaces each line by its code: `KB-21`, `HD-5`. `distinct` has nothing to remove, and `sorted` puts `HD-5` first.

**`Total cents: 4300`**: `mapToInt(OrderLine::subtotalCents)` gives the four subtotals as an `IntStream`, and `reduce(0, Integer::sum)` adds them.

**`Expanded: [...]`**: `mapMulti` hands each code to the output as many times as the quantity says: two, one, one and three, seven in all. The `<String>` before `mapMulti` tells the compiler the element type of the new stream.

**`Shipping window: [3, 4, 5, 6]`**: `IntStream.rangeClosed(1, 8)` gives 1 to 8. `dropWhile(day -> day < 3)` drops 1 and 2. `takeWhile(day -> day < 7)` takes 3 to 6 and stops at 7; the 8 is never looked at. `boxed()` makes `Integer` objects for the list.

**`Generated labels: 3`**: an infinite `generate`, cut by `limit(3)`.

**`Any storage: true`**: `anyMatch` stops at the fourth line, the first with the category `STORAGE`.

**`First accessory: KB-21`**: `filter`, `map` and `findFirst`. Only the first line travels down the pipeline; `orElse("NONE")` would supply the text for an order without accessories.

**`Consumed count: 4`** and **`Reuse rejected`**: `count()` uses the stream up, and `findAny()` on the same stream throws `IllegalStateException`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.stream.Stream;

public class Q01 {
    public static void main(String[] args) {
        long count = Stream.of("a", "bb", "c", "dd", "e")
                .filter(text -> {
                    System.out.print("F" + text + " ");
                    return text.length() == 1;
                })
                .map(text -> {
                    System.out.print("M" + text + " ");
                    return text.toUpperCase();
                })
                .limit(2)
                .count();
        System.out.println(count);
    }
}
```

- [ ] A. `Fa Ma Fbb Fc Mc 2`
- [ ] B. `Fa Fbb Fc Fdd Fe Ma Mc Me 2`
- [ ] C. `Fa Ma Fbb Fc Mc Fdd Fe Me 2`
- [ ] D. `Fa Fbb Fc Ma Mc 2`
- [ ] E. `2`

<details><summary>Show answer</summary>

A. Elements travel one at a time. `a` passes the filter and is mapped. `bb` is held back. `c` passes and is mapped, and with it `limit(2)` is full: the pipeline stops, and `dd` and `e` never enter it. B runs each station over all elements. C ignores the short circuit. D filters three elements before mapping any. E would be right without the `filter`: then `count()` could take the size without running anything, but a filter makes the number of elements unknown.

[Read more](#laziness)
</details>

<br>

2. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.Stream;

public class Q02 {
    public static void main(String[] args) {
        List<String> skus = List.of("kb", "ms", "cb");
        Stream<String> first = skus.stream().peek(sku -> System.out.print("A" + sku + " "));
        Stream<String> second = skus.stream().filter(sku -> {
            System.out.print("B" + sku + " ");
            return true;
        });
        long third = skus.stream().peek(sku -> System.out.print("C" + sku + " ")).count();
        System.out.println(third + " " + second.count());
    }
}
```

- [ ] A. `Bkb Bms Bcb 3 3`
- [ ] B. `Akb Ams Acb Bkb Bms Bcb Ckb Cms Ccb 3 3`
- [ ] C. `Ckb Cms Ccb Bkb Bms Bcb 3 3`
- [ ] D. `3 3`
- [ ] E. `Akb Ams Acb Ckb Cms Ccb 3 3`

<details><summary>Show answer</summary>

A. `first` never gets a terminal operation, so its `peek` never runs. `second` runs when `count()` is called on it in the last line, and its filter must look at every element. The third pipeline has only a `peek` between a list of known size and `count()`, so the count is taken from the size and the `peek` is skipped. The `B` texts are printed while the argument of `println` is being computed, before the line `3 3`. B runs everything. C runs the `peek` before `count`. D runs nothing. E runs the pipeline that has no end.

[Read more](#laziness)
</details>

<br>

3. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;

public class Q03 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(7, 2, 9, 2, 4, 7, 1, 8);
        System.out.println(numbers.stream()
                .filter(number -> number > 1)
                .distinct()
                .sorted()
                .skip(1)
                .limit(3)
                .map(number -> number * 2)
                .toList());
    }
}
```

- [ ] A. `[8, 14, 16]`
- [ ] B. `[4, 8, 14]`
- [ ] C. `[4, 14, 18]`
- [ ] D. `[8, 14, 14]`
- [ ] E. `[4, 7, 8]`

<details><summary>Show answer</summary>

A. The filter removes the 1. `distinct` leaves 7, 2, 9, 4, 8. Sorted: 2, 4, 7, 8, 9. `skip(1)` drops the 2, `limit(3)` keeps 4, 7, 8, and `map` doubles them. B forgets the `skip`. C skips and limits before sorting. D leaves out `distinct`. E forgets the `map`.

[Read more](#intermediate-operations)
</details>

<br>

4. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;

public class Q04 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(2, 4, 5, 6, 1, 8);
        System.out.println(numbers.stream().takeWhile(number -> number % 2 == 0).toList() + " "
                + numbers.stream().dropWhile(number -> number % 2 == 0).toList() + " "
                + numbers.stream().filter(number -> number % 2 == 0).toList() + " "
                + numbers.stream().dropWhile(number -> number > 9).takeWhile(number -> number < 5).count());
    }
}
```

- [ ] A. `[2, 4] [5, 6, 1, 8] [2, 4, 6, 8] 2`
- [ ] B. `[2, 4, 6, 8] [5, 1] [2, 4, 6, 8] 2`
- [ ] C. `[2, 4] [5, 6, 1, 8] [2, 4, 6, 8] 3`
- [ ] D. `[2, 4] [5, 1] [2, 4, 6, 8] 2`
- [ ] E. `[2, 4] [5, 6, 1, 8] [2, 4, 6, 8] 0`

<details><summary>Show answer</summary>

A. `takeWhile` takes 2 and 4 and stops at 5. `dropWhile` drops the same two and passes on everything from 5, even numbers included. `filter` tests every element. In the last pipeline, `dropWhile(n > 9)` fails at the very first element and so drops nothing; `takeWhile(n < 5)` takes 2 and 4. B treats `takeWhile` as a filter. C counts the 1 behind the 5. D treats `dropWhile` as a filter. E lets `dropWhile` drop everything.

[Read more](#intermediate-operations)
</details>

<br>

5. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.Stream;

public class Q05 {
    public static void main(String[] args) {
        List<Integer> none = List.of();
        List<Integer> some = List.of(3, 6);
        System.out.println(none.stream().allMatch(number -> number > 5) + " "
                + none.stream().anyMatch(number -> number > 5) + " "
                + none.stream().noneMatch(number -> number > 5) + " "
                + some.stream().allMatch(number -> number > 5) + " "
                + some.stream().anyMatch(number -> number > 5) + " "
                + some.stream().noneMatch(number -> number > 5) + " "
                + Stream.empty().findFirst().isPresent() + " " + none.stream().count());
    }
}
```

- [ ] A. `true false true false true false false 0`
- [ ] B. `false false false false true false false 0`
- [ ] C. `true false true true true false false 0`
- [ ] D. `false false true false true false false 0`
- [ ] E. `true true true false true false false 0`

<details><summary>Show answer</summary>

A. On the empty list: `allMatch` is `true`, since no element fails; `anyMatch` is `false`, since no element passes; `noneMatch` is `true`. On 3 and 6: not all are greater than 5, one is, so "none" is `false`. An empty stream has no first element. B and D take `allMatch` on nothing for `false`. C lets `allMatch` pass with one failing element. E takes `anyMatch` on nothing for `true`.

[Read more](#terminal-operations)
</details>

<br>

6. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        System.out.println(Stream.of(1, 2, 3).reduce(10, (a, b) -> a + b) + " "
                + Stream.of("x", "y", "z").reduce("", (a, b) -> b + a) + " "
                + Stream.of(5).reduce((a, b) -> a * b) + " "
                + Stream.<Integer>empty().reduce((a, b) -> a * b) + " "
                + Stream.<Integer>empty().reduce(1, (a, b) -> a * b) + " "
                + Stream.of(4, 9, 2).reduce(Integer::min).get());
    }
}
```

- [ ] A. `16 zyx Optional[5] Optional.empty 1 2`
- [ ] B. `6 xyz Optional[5] Optional.empty 1 2`
- [ ] C. `16 zyx 5 null 1 2`
- [ ] D. `16 zyx Optional[5] Optional.empty 0 2`
- [ ] E. `16 xyz Optional[25] Optional.empty 1 2`

<details><summary>Show answer</summary>

A. The identity 10 takes part in the sum: 10 + 1 + 2 + 3. The operator `b + a` puts each new letter in front: `x`, `yx`, `zyx`. A stream of one element without identity gives that element in an `Optional`, and the operator is not called. An empty stream without identity gives an empty `Optional`; with the identity 1 it gives 1. The smallest of 4, 9 and 2 is 2. B drops the identity and the reversal. C prints the bare values. D uses 0 for the empty product. E applies the operator to the single element.

[Read more](#reduction)
</details>

<br>

7. What is the result? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.Stream;

public class Q07 {
    public static void main(String[] args) {
        Stream<String> stream = List.of("kb", "ms").stream();
        Stream<String> upper = stream.map(String::toUpperCase);
        System.out.println(upper.findFirst().get());
        System.out.println(stream.count());
    }
}
```

- [ ] A. `KB`, then `2`
- [ ] B. `KB`, then an `IllegalStateException`
- [ ] C. `KB`, then `1`
- [ ] D. An `IllegalStateException`, and nothing is printed
- [ ] E. It does not compile.

<details><summary>Show answer</summary>

B. `stream.map(...)` used the stream object `stream`: it now has an operation attached. `upper.findFirst()` runs the pipeline and prints `KB`. Calling `count()` on `stream` is a second operation on the same object and throws. A treats the stream like a collection. C thinks the stream continues behind the element that was found. D lets `map` fail. E is wrong: the compiler does not track the use of streams.

[Read more](#one-pipeline-one-use)
</details>

<br>

8. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.Comparator;
import java.util.stream.Stream;

public class Q08 {
    public static void main(String[] args) {
        System.out.println(Stream.of("b", "d", "a", "c")
                .peek(letter -> System.out.print(letter))
                .sorted(Comparator.reverseOrder())
                .peek(letter -> System.out.print(letter.toUpperCase()))
                .limit(2)
                .toList());
    }
}
```

- [ ] A. `bdacDC[d, c]`
- [ ] B. `bdacDCBA[d, c]`
- [ ] C. `bDdCac[d, c]`
- [ ] D. `bdDC[d, c]`
- [ ] E. `bdacDC[b, d]`

<details><summary>Show answer</summary>

A. `sorted` needs all elements, so the first `peek` prints all four in source order. Then the sorted elements travel one at a time, in reverse order: `d` and `c` pass the second `peek`, and `limit(2)` stops the pipeline before `b` and `a` move. B lets all four pass the second `peek`. C interleaves the two `peek` calls as if `sorted` were not there. D lets the limit reach back before `sorted`. E limits before sorting.

[Read more](#laziness)
</details>

<br>

9. Choose three. Which lines do not compile? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q09 {
    public static void main(String[] args) {
        Stream<String> a = List.of("x").stream();
        Stream<int> b = Stream.of(1, 2);
        IntStream c = Stream.of(1, 2);
        long d = Stream.of(1).count();
        int e = Stream.of(1).count();
        Stream<Integer> f = IntStream.range(0, 2).boxed();
        List<Integer> g = Stream.of(1).toList();
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `Stream<int> b = Stream.of(1, 2);`
- [ ] B. `IntStream c = Stream.of(1, 2);`
- [ ] C. `long d = Stream.of(1).count();`
- [ ] D. `int e = Stream.of(1).count();`
- [ ] E. `Stream<Integer> f = IntStream.range(0, 2).boxed();`
- [ ] F. `List<Integer> g = Stream.of(1).toList();`

<details><summary>Show answer</summary>

A, B and D. A type argument cannot be a primitive type. `Stream.of(1, 2)` is a `Stream<Integer>`, which is not an `IntStream`; the two types are unrelated. `count()` returns a `long`, which is not assigned to an `int` without a cast. C is the right type for `count()`. E turns an `IntStream` into a `Stream<Integer>` with `boxed()`. F is what `toList()` returns.

[Read more](#terminal-operations)
</details>

<br>

10. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q10 {
    public static void main(String[] args) {
        System.out.println(Stream.iterate(1, n -> n * 3).limit(4).toList() + " "
                + Stream.iterate(1, n -> n < 30, n -> n * 3).toList() + " "
                + Stream.iterate(2, n -> n + 2).skip(3).limit(2).toList() + " "
                + IntStream.range(2, 5).sum() + " " + IntStream.rangeClosed(2, 5).sum() + " "
                + Stream.generate(() -> "z").limit(2).reduce("", String::concat));
    }
}
```

- [ ] A. `[1, 3, 9, 27] [1, 3, 9, 27] [8, 10] 9 14 zz`
- [ ] B. `[1, 3, 9, 27] [1, 3, 9, 27, 81] [8, 10] 9 14 zz`
- [ ] C. `[3, 9, 27, 81] [1, 3, 9, 27] [8, 10] 9 14 zz`
- [ ] D. `[1, 3, 9, 27] [1, 3, 9, 27] [6, 8] 9 14 zz`
- [ ] E. `[1, 3, 9, 27] [1, 3, 9, 27] [8, 10] 14 14 zz`

<details><summary>Show answer</summary>

A. `iterate` starts with the seed itself: 1, 3, 9, 27. The form with a condition stops before the first element that fails it; 81 is not less than 30. The even numbers 2, 4, 6 are skipped, then 8 and 10 are taken. `range(2, 5)` is 2 + 3 + 4; `rangeClosed(2, 5)` includes the 5. Two `z` are concatenated. B includes the element that fails. C leaves out the seed. D skips two elements. E includes the end in `range`.

[Read more](#creating-streams)
</details>

## Practice Lab

Write `OrderReport.java` in a folder of your own: one class with a `main` method, a nested record and three static methods. Write no loops; every result is to come from a stream.

1. The record `Line` has a product code, a category, a quantity and a unit price in cents, and a method `subtotal()`.
2. `static List<String> skusOver(List<Line> lines, int minimum)` returns the codes of the lines whose subtotal is at least the minimum, each code once, sorted.
3. `static int total(List<Line> lines)` returns the sum of the subtotals, with `map` and `reduce`. It must return 0 for an empty list.
4. `static Optional<Line> largest(List<Line> lines, String category)` returns the line of that category with the largest subtotal.
5. In `main`, create the four lines of this unit's main example: `KB-21`, `ACCESSORY`, 2 at 700; `MS-10`, `ACCESSORY`, 1 at 400; `KB-21`, `ACCESSORY`, 1 at 700; `HD-5`, `STORAGE`, 3 at 600.
6. Print, on one line: `skusOver` with 1000 and with 5000, the total, and the total of an empty list.
7. Print the code of the largest accessory line, the subtotal of the largest storage line, and whether there is a largest line in the category `SOFTWARE`.
8. Print whether any line has a quantity above 2, whether all lines cost at least 400 cents a piece, the number of different categories, and the codes of the second and third line.
9. Print a list of week labels `W1`, `W2`, ... with as many entries as there are lines, made from an infinite stream; and the code of the line with the largest subtotal, found by sorting.
10. Write down the four lines you expect before you run it with `java OrderReport.java`. Then, in step 9, move the `limit` behind a `sorted()` that you add to the week labels, think about what will happen, and only then try it. Stop the program with Ctrl+C.

Try it before you open the model solution in [`solution/OrderReport.java`](solution/OrderReport.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 29](../29-collectors-and-optional/unit-29.md) covers the terminal operation left out here, `collect`, which builds lists, sets, maps and groups, and the `Optional` type in full.
