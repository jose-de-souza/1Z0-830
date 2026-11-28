[Index](../README.md) | Previous: [29 Collectors and Optional](../29-collectors-and-optional/unit-29.md) | Next: [31 Dates, Times, Instants, and Zones](../31-date-time/unit-31.md)

# Advanced Streams and Parallel Processing

| | |
| --- | --- |
| Exam objective | Working with Streams and Lambda expressions: use Java object and primitive streams; perform decomposition, concatenation, and reduction, and grouping and partitioning on sequential and parallel streams. This unit covers concatenating and flattening, the primitive streams, the general forms of `reduce` and `collect`, and parallel streams. |
| Prerequisites | [Unit 28](../28-stream-pipelines/unit-28.md) (pipelines, `reduce`) and [Unit 29](../29-collectors-and-optional/unit-29.md) (collectors, `Optional`). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can join streams end to end and flatten a stream of collections into a stream of their elements. You can move between `Stream`, `IntStream`, `LongStream` and `DoubleStream` with the right mapping method and name the return type of each numeric operation. You can read the three-argument forms of `reduce` and `collect`. You can say what a reduction needs in order to give the same result in a parallel stream as in a sequential one, and which operations of a parallel stream still respect the order of the elements. And you know which lambdas are unsafe in a pipeline.

## First Mental Model

A parallel stream does the same work as a sequential one with a different plan. It cuts the source into pieces, runs the pipeline on each piece in its own thread, and puts the partial results together.

Think of counting the money in a till. Alone, you go through the notes from first to last and keep a running total. With three helpers, you cut the pile into four, everyone counts their own pile starting from zero, and at the end the four totals are added. That gives the right amount because of two properties of addition: starting from zero adds nothing, and it does not matter how the notes were divided into piles.

Everything this unit says about parallel streams comes from that picture. A reduction is correct in parallel if its start value is neutral and its operation does not depend on the grouping. A lambda is safe if it looks only at its own element and does not rely on what other threads are doing. And the order of the elements is still known, because each piece knows where it came from, but an operation that insists on that order makes the helpers wait for each other.

## Vocabulary

| Term | Meaning |
| --- | --- |
| to flatten | To turn a stream of containers into one stream of their contents. |
| primitive stream | `IntStream`, `LongStream` or `DoubleStream`: a stream of primitive values, without boxing. |
| identity | The start value of a reduction. It must be neutral: combining it with any value gives that value. |
| associative | Said of an operation for which grouping makes no difference: (a + b) + c is a + (b + c). |
| accumulator | The function that takes a partial result and one element and gives the next partial result. |
| combiner | The function that joins two partial results. |
| mutable reduction | A reduction that fills a container, such as a list, instead of computing a new value at each step. |
| encounter order | The order in which the source hands out its elements. A list has one; a `HashSet` does not. |
| stateless lambda | A lambda whose result depends only on its arguments. |
| non-interference | The requirement that a pipeline does not change its own source while it runs. |

## Run This Unit

Open a terminal in this folder. The main example analyses orders that each have several lines: `OrderLine` and `SalesOrder` are the records, `OrderAnalytics` has one method per pipeline, `SplitInspection` holds the result of one of them, and `OrderAnalyticsApplication` prints the results.

```sh
javac --release 21 -Xlint:all -Werror OrderLine.java SalesOrder.java SplitInspection.java OrderAnalytics.java OrderAnalyticsApplication.java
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

The [Worked Trace](#worked-trace) follows the eight lines.

## Concatenating and Flattening

**Rule: `Stream.concat(a, b)` gives the elements of `a` followed by those of `b`; `flatMap(f)` replaces each element by the elements of the stream that `f` returns for it.**

`FlatteningStreams.java` has orders that each hold a list of product codes:

```java
List<Order> orders = Stream.concat(backlog.stream(), current.stream()).toList();
```

`concat` is a static method with exactly two parameters. It is lazy like any other stream operation, and it uses up both streams it is given.

`map` and `flatMap` differ in what they do with a function that returns many values:

```java
Stream<List<String>> lists = orders.stream().map(Order::skus);
Stream<String> skus = orders.stream().flatMap(order -> order.skus().stream());
System.out.println(lists.count() + " " + skus.toList());
```

`map` gives one result per element: four orders, four lists. `flatMap` opens the results and puts their contents on the belt: four product codes in all, from orders with one, two, none and one. An order without codes contributes nothing and does not cause an error.

The function given to `flatMap` must return a stream, not a list: `order -> order.skus().stream()`, or `List::stream` when the elements are lists already.

The same exists as a collector, for use inside a group: `Collectors.flatMapping(function, downstream)`.

```sh
javac --release 21 -Xlint:all -Werror FlatteningStreams.java
java FlatteningStreams
```

Expected output:

```text
[O-1, O-2, O-3, O-4]
4 [BOOK, MUG, BOOK, LAMP]
[BOOK, LAMP, MUG] [a, b, c] [1, 2, 3]
{NORTH=[BOOK, LAMP], SOUTH=[MUG, BOOK]}
```

## Primitive Streams

**Rule: `IntStream`, `LongStream` and `DoubleStream` are separate types with numeric operations of their own; a mapping method whose name says `ToInt`, `ToLong`, `ToDouble` or `ToObj` changes the kind of stream, and plain `map` never does.**

How to get from one kind to another:

| From | To `Stream<T>` | To `IntStream` | To `LongStream` | To `DoubleStream` |
| --- | --- | --- | --- | --- |
| `Stream<T>` | `map` | `mapToInt` | `mapToLong` | `mapToDouble` |
| `IntStream` | `mapToObj`, `boxed` | `map` | `mapToLong`, `asLongStream` | `mapToDouble`, `asDoubleStream` |
| `LongStream` | `mapToObj`, `boxed` | `mapToInt` | `map` | `mapToDouble`, `asDoubleStream` |
| `DoubleStream` | `mapToObj`, `boxed` | `mapToInt` | `mapToLong` | `map` |

`map` on an `IntStream` takes an `IntUnaryOperator` and must return an `int`. To turn the numbers into strings, use `mapToObj`. There is no `mapToInt` on an `IntStream`.

The numeric operations and what they return:

| Operation | On `IntStream` returns | On an empty stream |
| --- | --- | --- |
| `sum()` | `int` | 0 |
| `count()` | `long` | 0 |
| `min()`, `max()` | `OptionalInt` | `OptionalInt.empty` |
| `average()` | `OptionalDouble`, for all three kinds | `OptionalDouble.empty` |
| `summaryStatistics()` | `IntSummaryStatistics` | count 0 |

`min()` and `max()` take no comparator here. `average()` is a `double` even for whole numbers, and it is optional, because an empty stream has no average; `sum()` is not optional, because the sum of nothing is 0. The primitive optionals are read with `getAsInt()`, `getAsLong()` and `getAsDouble()`, and have `orElse`, `isPresent` and `ifPresent` like `Optional`.

`PrimitiveStreams.java`:

```java
OptionalInt max = IntStream.of(8, 3, 5).max();
OptionalDouble average = IntStream.of(8, 3, 5).average();
System.out.println(max + " " + max.getAsInt() + " " + min.getAsInt() + " " + average.getAsDouble());
```

A primitive stream has no `collect(Collector)` and no `toList()`. To collect its values, call `boxed()` first.

```sh
javac --release 21 -Xlint:all -Werror PrimitiveStreams.java
java PrimitiveStreams
```

Expected output:

```text
16 10 7 3 4.0
OptionalInt[8] 8 3 5.333333333333333
0 OptionalInt.empty OptionalDouble.empty -1 0
3 16 3 8 5.333333333333333
[0, 1, 2] [n0, n1, n2] [0, 2, 4] 3.0 30 3
```

## Reduction Laws

**Rule: `reduce` gives the same result on a parallel stream as on a sequential one only if the identity is neutral for the operation and the operation is associative.**

A parallel stream reduces each piece of the source separately, each starting from the identity, and then combines the partial results with the same operation. `ReductionLaws.java` tries three reductions both ways on `[1, 2, 3, 4]`:

| Reduction | Sequential | Same in parallel? | Why |
| --- | --- | --- | --- |
| `reduce(0, Integer::sum)` | 10 | yes | 0 is neutral for addition, and addition is associative. |
| `reduce(10, Integer::sum)` | 20 | no | 10 is not neutral. Every piece starts from 10, so the 10 is added once per piece. |
| `reduce(0, (left, right) -> left - right)` | -10 | no | Subtraction is not associative: (1 - 2) - 3 is not 1 - (2 - 3). |

Nothing throws in the two bad cases. The parallel stream returns a number that depends on how the source was cut. A question of the form "which of these may give a different result when the stream is made parallel?" is answered by checking these two properties.

String concatenation is associative and has the empty string as its neutral value, so `reduce("", String::concat)` is safe in parallel, and it keeps the order of the elements.

**Rule: `reduce(identity, accumulator, combiner)` is for a result of another type than the elements: the accumulator adds one element to a partial result, and the combiner joins two partial results.**

```java
int letters = words.stream().reduce(0, (total, word) -> total + word.length(), Integer::sum);
```

The result is an `int`, the elements are strings. The accumulator is a `BiFunction<Integer, String, Integer>`; the combiner is a `BinaryOperator<Integer>`. With two arguments, `reduce` could not have a result type different from the element type.

In a sequential stream the combiner is never called, but it must be given, and it must fit: combining two partial results has to give what accumulating all their elements into one would have given.

| Form | Returns |
| --- | --- |
| `reduce(BinaryOperator<T>)` | `Optional<T>` |
| `reduce(T identity, BinaryOperator<T>)` | `T` |
| `reduce(U identity, BiFunction<U, T, U>, BinaryOperator<U>)` | `U` |

```sh
javac --release 21 -Xlint:all -Werror ReductionLaws.java
java ReductionLaws
```

Expected output:

```text
identity 0:    10 true
identity 10:   20 false
subtraction:   -10 false
three-argument: 10 true
concatenation: kbmousehub
```

## Mutable Reduction with collect

**Rule: `collect(supplier, accumulator, combiner)` builds a result by filling a container: the supplier creates an empty container, the accumulator puts one element into a container, and the combiner pours one container into another.**

A collector from `Collectors` is these three functions packed into one object. They can also be given directly. `GeneralCollect.java`:

```java
ArrayList<String> list = words.stream().collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
TreeSet<String> set = words.stream().collect(TreeSet::new, TreeSet::add, TreeSet::addAll);
StringBuilder text = words.stream().collect(StringBuilder::new, StringBuilder::append, StringBuilder::append);
```

| Argument | Type | For the list |
| --- | --- | --- |
| supplier | `Supplier<R>` | `ArrayList::new`, that is `() -> new ArrayList<>()` |
| accumulator | `BiConsumer<R, T>` | `ArrayList::add`, that is `(list, word) -> list.add(word)` |
| combiner | `BiConsumer<R, R>` | `ArrayList::addAll`, that is `(left, right) -> left.addAll(right)` |

The difference from `reduce` is in the types. The functions of `reduce` return a new value each time. Those of `collect` return nothing: they change the container they are given. The first argument of `collect` is a supplier, which is called once per piece in a parallel stream, so that each thread fills a container of its own. With `reduce` and a mutable identity such as one `ArrayList` object, all threads would share that one object.

The file runs two of the pipelines on a parallel stream as well. The results are complete and in order, because the combiner joins the containers of the pieces in the order of the pieces.

```sh
javac --release 21 -Xlint:all -Werror GeneralCollect.java
java GeneralCollect
```

Expected output:

```text
[kb, mouse, hub, kb] [hub, kb, mouse] kbmousehubkb
[2, 5, 3, 2] kbmousehubkb
[]
```

## Parallel Streams

**Rule: `collection.parallelStream()` creates a parallel stream, and `parallel()` and `sequential()` switch a stream between the two modes; a pipeline has one mode, the one set by the last of these calls before the terminal operation.**

`ParallelBasics.java`:

```java
Stream<Integer> mixed = numbers.stream().parallel().filter(number -> number > 5).sequential();
Stream<Integer> mixedBack = numbers.stream().sequential().map(number -> number + 1).parallel();
System.out.println(mixed.isParallel() + " " + mixedBack.isParallel());
```

This prints `false true`. It is not possible to run the first half of a pipeline in parallel and the second half sequentially. `parallel()` and `sequential()` set a switch for the whole pipeline, and where in the chain they stand makes no difference.

For a pipeline whose lambdas follow the rules of this unit, the mode changes how the work is done and not what comes out:

```java
List<Integer> sequential = numbers.stream().filter(number -> number % 3 == 0).map(number -> number * 2)
        .toList();
List<Integer> parallel = numbers.parallelStream().filter(number -> number % 3 == 0)
        .map(number -> number * 2).toList();
System.out.println(sequential + " " + sequential.equals(parallel));
```

`toList()`, `collect`, `sum()`, `count()`, `max`, the matching operations: all give the same result in both modes. What does change is the order in which the lambdas are called, and on which thread. A `peek` or `forEach` that prints will show the elements in an order that differs from run to run.

A parallel stream is not automatically faster. Cutting the source and joining the results costs time, and for a short list it costs more than it saves.

```sh
javac --release 21 -Xlint:all -Werror ParallelBasics.java
java ParallelBasics
```

Expected output:

```text
false true true false
false true
[6, 12, 18, 24, 30, 36] true
210 20 20 true 50
```

## Order in Parallel Pipelines

**Rule: a parallel stream over an ordered source keeps the encounter order in its results; `forEach` and `findAny` are the two operations that ignore it.**

| Operation on a parallel stream | Respects encounter order? |
| --- | --- |
| `toList()`, `collect(toList())`, `toArray()` | Yes: the result is in source order. |
| `forEachOrdered(action)` | Yes: the action sees the elements in order, at the cost of the threads waiting for each other. |
| `forEach(action)` | No: any order. |
| `findFirst()` | Yes: the first in encounter order. |
| `findAny()` | No: whichever a thread finds first. |
| `limit(n)`, `skip(n)`, `takeWhile`, `dropWhile` | Yes: the first `n`, counted in encounter order. |
| `sorted()`, `distinct()` | Yes: the result is sorted; of equal elements the first is kept. |
| `reduce`, `collect` with ordered collectors | Yes: partial results are combined in order. |

`ParallelOrder.java` shows the left column with results that are the same on every run:

```java
System.out.println(numbers.parallelStream().filter(number -> number > 7).findFirst().get() + " "
        + numbers.parallelStream().limit(3).toList() + " " + numbers.parallelStream().skip(17).toList()
        + " " + numbers.parallelStream().takeWhile(number -> number < 4).toList());
```

It cannot print the result of `findAny()` or the output of `forEach`, since those may differ from run to run. It prints only that the element from `findAny()` passed the filter.

`unordered()` tells the pipeline that the order does not matter. It changes no element and does not shuffle. It allows the ordered operations to do less work: after `unordered()`, `limit(3)` on a parallel stream may return any three elements, and `takeWhile` may return any elements that pass its test before it meets one that fails. A source without encounter order, such as a `HashSet`, is unordered from the start.

When a question shows a parallel stream and asks what is printed, look at the terminal operation first. With `forEach`, the answer is that the order cannot be predicted. With `forEachOrdered`, `toList()` or `findFirst()`, it can.

```sh
javac --release 21 -Xlint:all -Werror ParallelOrder.java
java ParallelOrder
```

Expected output:

```text
12345
[1, 2, 3, 4, 5]
8 [1, 2, 3] [18, 19, 20] [1, 2, 3]
[1, 2, 3, 4, 5, 6, 7, 8, 9, 0] [20, 19]
true 3
```

## Side Effects and Interference

**Rule: the lambdas of a pipeline must not change the source of the stream, and should not depend on, or change, anything outside their own arguments.**

Changing the source is the hard error. `SideEffects.java`:

```java
skus.stream().forEach(sku -> {
    if (sku.equals("kb")) {
        skus.add("hd");
    }
});
```

This throws `ConcurrentModificationException`, in a sequential stream too. It is the mistake of Unit 21, removing from a list inside a loop over it, in a new form.

Writing to something else is legal and fragile:

```java
List<String> filledFromOutside = new ArrayList<>();
skus.stream().map(String::toUpperCase).forEach(filledFromOutside::add);
List<String> collected = skus.stream().map(String::toUpperCase).collect(Collectors.toList());
```

The first form works here. Make the stream parallel and it breaks: several threads call `add` on one `ArrayList`, which is not built for that, and elements get lost or arrive in any order. The second form states the result as the result of the pipeline, and is correct in both modes, as the file checks with a parallel stream.

The same goes for a lambda that keeps state between calls:

```java
int[] position = {0};
List<String> numbered = skus.stream().map(sku -> ++position[0] + ":" + sku).toList();
```

Sequentially the elements are numbered 1, 2, 3, 4. In parallel, which element gets which number depends on the timing of the threads.

The pattern to recognise: a pipeline that fills a list, adds to a counter or numbers its elements through a variable from outside is suspect, and wrong as soon as the stream is parallel. The correct version lets `collect`, `reduce`, `count` or `sum` produce the result.

```sh
javac --release 21 -Xlint:all -Werror SideEffects.java
java SideEffects
```

Expected output:

```text
the source was changed while the pipeline ran: [kb, ms, cb, hd]
[KB, MS, CB, HD] true true
[1:kb, 2:ms, 3:cb, 4:hd]
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `map` where `flatMap` is needed.**

```java
System.out.println(orders.stream().map(order -> order.skus()).count());
```

Prints `2`, the number of orders: the stream holds two lists. Fix: `flatMap(order -> order.skus().stream())`, which counts the three product codes.

**Trap 2: `map` on an `IntStream` with a result that is not an `int`.**

```java
List<String> labels = IntStream.rangeClosed(1, 3).map(number -> "W" + number).toList();
```

```text
error: method map in interface IntStream cannot be applied to given types;
  reason: argument mismatch; bad return type in lambda expression
```

Fix: `mapToObj`.

**Trap 3: `sum()` on a stream of objects.**

```java
System.out.println(List.of(8, 3, 5).stream().sum());
```

```text
error: cannot find symbol
  symbol:   method sum()
  location: interface Stream<Integer>
```

A `Stream<Integer>` is not an `IntStream`. Fix: `mapToInt(Integer::intValue).sum()`.

**Trap 4: `average()` assigned to a `double`.**

```java
double average = IntStream.of(8, 3, 5).average();
```

```text
error: incompatible types: OptionalDouble cannot be converted to double
```

Fix: `average().orElse(0)` or `average().getAsDouble()`.

**Trap 5: `getAsInt()` on the maximum of nothing.**

```java
List<Integer> quantities = List.of();
System.out.println(quantities.stream().mapToInt(Integer::intValue).max().getAsInt());
```

Throws `NoSuchElementException`. Fix: `orElse(0)`.

**Trap 6: an identity that is not neutral, in a parallel stream.**

```java
List<Integer> quantities = List.of(1, 2, 3, 4);
int withBonus = quantities.parallelStream().reduce(100, Integer::sum);
System.out.println(withBonus == 110);
```

Prints `false`: the 100 was added in every piece. Fix: reduce with the identity 0 and add the 100 afterwards.

**Trap 7: changing the source inside the pipeline.**

```java
List<String> skus = new ArrayList<>(List.of("kb", "ms"));
skus.stream().forEach(sku -> skus.add(sku.toUpperCase()));
```

Throws `ConcurrentModificationException`. Fix: build the new elements with the stream, then add them: `skus.addAll(skus.stream().map(String::toUpperCase).toList())`.

**Trap 8: `parallel()` early in the chain, `sequential()` later.**

```java
Stream<Integer> stream = List.of(1, 2, 3).stream().parallel().map(number -> number * 2).sequential();
System.out.println(stream.isParallel());
```

Prints `false`: the last call decides for the whole pipeline, the `map` included. Fix: decide once.

**Trap 9: a collector on a primitive stream.**

```java
List<Integer> numbers = IntStream.range(0, 3).collect(Collectors.toList());
```

```text
error: method collect in interface IntStream cannot be applied to given types;
  required: Supplier<R>,ObjIntConsumer<R>,BiConsumer<R,R>
```

`IntStream` has only the three-argument `collect`. Fix: `boxed()` before `collect`.

## Worked Trace

The three orders of the main example:

| Order | Region | Expedited | Lines | Revenue |
| --- | --- | --- | --- | --- |
| `O-1200`, from the backlog | `NORTH` | no | `BOOK` (`MEDIA`), 2 at 1500 | 3000 |
| `O-1201` | `SOUTH` | yes | `MUG` (`HOME`), 1 at 1200; `BOOK` (`MEDIA`), 1 at 1500 | 2700 |
| `O-1202` | `NORTH` | no | `LAMP` (`HOME`), 2 at 2500 | 5000 |

| Line of output | Pipeline | Why |
| --- | --- | --- |
| `Ids: [O-1200, O-1201, O-1202]` | `Stream.concat(backlog.stream(), current.stream())` | Backlog first, then the current orders. |
| `Lines: count=4 unitsBySku={BOOK=3, MUG=1, LAMP=2}` | `flatMap(order -> order.lines().stream())`, then `toMap` with a merge function | Three orders have four lines. `BOOK` occurs twice, and `Math::addExact` adds 2 and 1. |
| `Collectors: category={MEDIA=4500, HOME=6200} expedited={false=2, true=1}` | `groupingBy` with `summingInt`; `partitioningBy` with `counting` | `MEDIA`: 3000 + 1500. `HOME`: 1200 + 5000. |
| `Nested: {NORTH=[BOOK, LAMP], SOUTH=[MUG, BOOK]}` | `groupingBy(region, ..., flatMapping(...))` | Each order contributes all its product codes to the list of its region. |
| `Reduction: sequential=10700 parallel=10700` | `mapToInt(...).sum()`, and on a parallel stream `reduce(0, Math::addExact)` | 0 is neutral and addition is associative, so the parallel result is the same. |
| `Primitive: max=5000 empty=true stats=4/6/2` | `mapToInt(...).max()`; `summaryStatistics()` | The maximum is an `OptionalInt`, empty for an empty list. The four lines have the quantities 2, 1, 1 and 2: sum 6, largest 2. |
| `Duplicate key: IllegalStateException` | `toMap(region, identity)` without a merge function | Two orders are from `NORTH`. |

The last line shows the mechanism behind parallel streams. Every collection can hand out a `Spliterator`, an iterator that can also split itself. `trySplit()` cuts off a part and returns it as a new spliterator; a parallel stream calls it again and again until the pieces are small enough, and gives each piece to a thread. The method `inspectSplit` does one such split by hand: of three orders, one goes to the new spliterator and two stay. `ORDERED` is the characteristic that says the source has an encounter order, and traversing the split part and then the rest gives the orders in their original sequence. You will not be asked to write a spliterator; it is enough to know that this is how a source is divided.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.Stream;

public class Q01 {
    public static void main(String[] args) {
        List<List<String>> boxes = List.of(List.of("b", "a"), List.of(), List.of("c", "a"));
        System.out.println(boxes.stream().count() + " " + boxes.stream().flatMap(List::stream).count() + " "
                + boxes.stream().flatMap(List::stream).distinct().sorted().toList() + " "
                + boxes.stream().map(List::size).toList() + " "
                + Stream.of("x y", "z").flatMap(text -> Stream.of(text.split(" "))).count());
    }
}
```

- [ ] A. `3 4 [a, b, c] [2, 0, 2] 3`
- [ ] B. `3 3 [a, b, c] [2, 0, 2] 3`
- [ ] C. `4 4 [a, b, c] [2, 0, 2] 3`
- [ ] D. `3 4 [b, a, c] [2, 0, 2] 2`
- [ ] E. `3 4 [a, b, c] [2, 2] 3`

<details><summary>Show answer</summary>

A. There are three lists, the empty one included. Flattened, they give four elements; the empty list adds none. `distinct` drops the second `a`, and `sorted` orders the rest. `map(List::size)` keeps one result per list, also for the empty one. The two strings split into `x`, `y` and `z`. B counts lists where it should count elements. C counts elements where it should count lists. D forgets to sort and counts two strings. E drops the empty list from a `map`.

[Read more](#concatenating-and-flattening)
</details>

<br>

2. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.Stream;

public class Q02 {
    public static void main(String[] args) {
        Stream<String> first = Stream.of("a", "b").peek(letter -> System.out.print("1" + letter + " "));
        Stream<String> second = Stream.of("c", "d").peek(letter -> System.out.print("2" + letter + " "));
        Stream<String> both = Stream.concat(first, second);
        System.out.print("joined ");
        List<String> result = both.skip(1).limit(2).toList();
        System.out.println(result);
    }
}
```

- [ ] A. `joined 1a 1b 2c [b, c]`
- [ ] B. `1a 1b 2c 2d joined [b, c]`
- [ ] C. `joined 1b 2c [b, c]`
- [ ] D. `joined 1a 1b 2c 2d [b, c]`
- [ ] E. `joined 1a 1b [a, b]`

<details><summary>Show answer</summary>

A. `concat` runs nothing; `joined` is printed first. Then the elements travel one at a time. `a` passes its `peek` and is dropped by `skip(1)`. `b` and `c` pass and fill `limit(2)`, which stops the pipeline before `d` moves. B runs the streams when they are concatenated. C thinks a skipped element does not pass the `peek` in front of `skip`. D ignores the short circuit. E skips nothing.

[Read more](#concatenating-and-flattening)
</details>

<br>

3. Choose three. Which lines do not compile? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class Q03 {
    public static void main(String[] args) {
        IntStream a = Stream.of("a", "bb").mapToInt(String::length);
        Stream<String> b = IntStream.range(0, 2).map(i -> "x" + i);
        Stream<String> c = IntStream.range(0, 2).mapToObj(i -> "x" + i);
        DoubleStream d = IntStream.range(0, 2).asDoubleStream();
        IntStream e = DoubleStream.of(1.5).map(x -> x * 2);
        Stream<Integer> f = IntStream.range(0, 2);
        LongStream g = IntStream.range(0, 2).mapToLong(i -> i);
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `IntStream a = Stream.of("a", "bb").mapToInt(String::length);`
- [ ] B. `Stream<String> b = IntStream.range(0, 2).map(i -> "x" + i);`
- [ ] C. `Stream<String> c = IntStream.range(0, 2).mapToObj(i -> "x" + i);`
- [ ] D. `DoubleStream d = IntStream.range(0, 2).asDoubleStream();`
- [ ] E. `IntStream e = DoubleStream.of(1.5).map(x -> x * 2);`
- [ ] F. `Stream<Integer> f = IntStream.range(0, 2);`

<details><summary>Show answer</summary>

B, E and F. `map` never changes the kind of stream: on an `IntStream` it must return an `int`, and on a `DoubleStream` its result is a `DoubleStream`. An `IntStream` is not a `Stream<Integer>`; `boxed()` would make one. A goes from objects to `int` with `mapToInt`. C goes from `int` to objects with `mapToObj`. D widens every `int` to a `double`.

[Read more](#primitive-streams)
</details>

<br>

4. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.stream.IntStream;

public class Q04 {
    public static void main(String[] args) {
        System.out.println(IntStream.of(4, 1).average() + " " + IntStream.empty().average() + " "
                + IntStream.empty().sum() + " " + IntStream.of(4, 1).max() + " "
                + IntStream.empty().min().orElse(9) + " " + IntStream.rangeClosed(1, 3).summaryStatistics().getMax()
                + IntStream.range(1, 3).count());
    }
}
```

- [ ] A. `OptionalDouble[2.5] OptionalDouble.empty 0 OptionalInt[4] 9 32`
- [ ] B. `2.5 0.0 0 4 9 32`
- [ ] C. `OptionalDouble[2.5] OptionalDouble.empty OptionalInt.empty OptionalInt[4] 9 32`
- [ ] D. `OptionalDouble[2.0] OptionalDouble.empty 0 OptionalInt[4] 9 32`
- [ ] E. `OptionalDouble[2.5] OptionalDouble.empty 0 OptionalInt[4] 9 33`

<details><summary>Show answer</summary>

A. `average()` returns an `OptionalDouble`, empty for an empty stream; the average of 4 and 1 is 2.5. `sum()` returns a plain `int`, 0 for nothing. `max()` returns an `OptionalInt`. `orElse(9)` gives 9 for the empty minimum. The largest of 1, 2, 3 is 3, and `range(1, 3)` has two elements; the two are printed side by side. B prints bare values. C makes the sum optional. D divides as whole numbers. E counts the end of `range`.

[Read more](#primitive-streams)
</details>

<br>

5. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;

public class Q05 {
    public static void main(String[] args) {
        List<String> words = List.of("kb", "mouse", "hub");
        int a = words.stream().reduce(0, (total, word) -> total + word.length(), (left, right) -> left * 1000 + right);
        int b = words.stream().map(String::length).reduce(1, (left, right) -> left * right);
        String c = words.stream().reduce("", (text, word) -> text + word.charAt(0), (left, right) -> right + left);
        System.out.println(a + " " + b + " " + c);
    }
}
```

- [ ] A. `10 30 kmh`
- [ ] B. `2005003 30 kmh`
- [ ] C. `10 30 hmk`
- [ ] D. `10 10 kmh`
- [ ] E. `10 31 kmh`

<details><summary>Show answer</summary>

A. All three streams are sequential, and in a sequential stream the combiner is not called. The first reduction adds the lengths 2, 5 and 3. The second multiplies them, starting from 1. The third appends the first letters in order. B and C apply the combiners. D adds where the operator multiplies. E adds the identity.

[Read more](#reduction-laws)
</details>

<br>

6. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.function.BinaryOperator;

public class Q06 {
    static boolean same(List<Integer> numbers, int identity, BinaryOperator<Integer> operator) {
        int sequential = numbers.stream().reduce(identity, operator);
        int parallel = numbers.parallelStream().reduce(identity, operator);
        return sequential == parallel;
    }

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2, 3, 4);
        System.out.println(same(numbers, 0, Integer::sum) + " " + same(numbers, 1, Integer::sum) + " "
                + same(numbers, 0, (left, right) -> left - right) + " "
                + same(numbers, 1, (left, right) -> left * right) + " "
                + same(numbers, Integer.MIN_VALUE, Integer::max));
    }
}
```

- [ ] A. `true false false true true`
- [ ] B. `true true true true true`
- [ ] C. `true false true true true`
- [ ] D. `true true false true true`
- [ ] E. `true false false true false`

<details><summary>Show answer</summary>

A. Addition with the identity 0 and multiplication with the identity 1 are associative operations with neutral start values. So is `max` with the smallest `int` as start. Addition with the identity 1 is counted once per piece in parallel. Subtraction is not associative. B assumes that parallel never changes a result. C trusts subtraction. D trusts the identity 1. E distrusts `max`.

[Read more](#reduction-laws)
</details>

<br>

7. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.IntStream;

public class Q07 {
    public static void main(String[] args) {
        List<Integer> numbers = IntStream.rangeClosed(1, 12).boxed().toList();
        StringBuilder ordered = new StringBuilder();
        numbers.parallelStream().filter(number -> number % 4 == 0).forEachOrdered(ordered::append);
        System.out.println(numbers.parallelStream().map(number -> number * 2).limit(3).toList() + " "
                + numbers.parallelStream().filter(number -> number > 9).findFirst().get() + " " + ordered + " "
                + numbers.parallelStream().skip(10).toList());
    }
}
```

- [ ] A. `[2, 4, 6] 10 4812 [11, 12]`
- [ ] B. The output cannot be predicted, because the stream is parallel.
- [ ] C. `[2, 4, 6] 10 1284 [11, 12]`
- [ ] D. `[2, 4, 6] 12 4812 [11, 12]`
- [ ] E. `[24, 22, 20] 10 4812 [11, 12]`

<details><summary>Show answer</summary>

A. Every operation used here respects the encounter order: `limit(3)` takes the first three, `toList()` keeps the order, `findFirst()` gives the first element above 9, `forEachOrdered` appends 4, 8, 12 in that order, and `skip(10)` leaves the last two. B would be right with `forEach` or `findAny`. C reverses `forEachOrdered`. D takes `findFirst` for "any". E takes `limit` for "any three".

[Read more](#order-in-parallel-pipelines)
</details>

<br>

8. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.stream.Stream;

public class Q08 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2, 3);
        Stream<Integer> a = numbers.stream().parallel().map(number -> number + 1);
        Stream<Integer> b = numbers.parallelStream().map(number -> number + 1).sequential();
        Stream<Integer> c = numbers.stream().sequential().parallel().sequential().parallel();
        Stream<Integer> d = numbers.stream().filter(number -> number > 1);
        System.out.println(a.isParallel() + " " + b.isParallel() + " " + c.isParallel() + " " + d.isParallel()
                + " " + numbers.parallelStream().unordered().isParallel());
    }
}
```

- [ ] A. `true false true false true`
- [ ] B. `true true true false true`
- [ ] C. `true false false false true`
- [ ] D. `true false true false false`
- [ ] E. `false false true false true`

<details><summary>Show answer</summary>

A. `a`: `parallel()` was the last switch. `b`: it started parallel, and `sequential()` came last. `c`: four switches, the last one `parallel()`. `d`: `stream()` is sequential and nothing changed it. `unordered()` has nothing to do with the mode. B thinks the `map` before `sequential()` stays parallel. C counts switches instead of taking the last. D takes `unordered()` for sequential. E thinks an intermediate operation resets the mode.

[Read more](#parallel-streams)
</details>

<br>

9. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class Q09 {
    public static void main(String[] args) {
        List<String> words = List.of("ab", "c", "def");
        StringBuilder text = words.stream()
                .collect(StringBuilder::new, (builder, word) -> builder.append(word.length()), StringBuilder::append);
        ArrayList<Integer> numbers = IntStream.rangeClosed(1, 4).boxed()
                .collect(ArrayList::new, (list, number) -> list.add(0, number), ArrayList::addAll);
        System.out.println(text + " " + numbers + " " + text.length());
    }
}
```

- [ ] A. `213 [4, 3, 2, 1] 3`
- [ ] B. `abcdef [1, 2, 3, 4] 6`
- [ ] C. `213 [1, 2, 3, 4] 3`
- [ ] D. `6 [4, 3, 2, 1] 1`
- [ ] E. `213213 [4, 3, 2, 1] 6`

<details><summary>Show answer</summary>

A. The accumulator appends the length of each word to the builder: `2`, `1`, `3`, as characters next to each other. The second accumulator inserts every number at index 0, so the list ends up reversed. The streams are sequential, and the combiners are not called. B appends the words. C adds at the end. D adds the lengths up. E calls the combiner on the result.

[Read more](#mutable-reduction-with-collect)
</details>

<br>

10. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q10 {
    record Order(String region, List<Integer> quantities) {
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(new Order("N", List.of(2, 5)), new Order("S", List.of(1)),
                new Order("N", List.of(3)), new Order("S", List.of()));
        Map<String, List<Integer>> a = orders.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new,
                        Collectors.flatMapping(order -> order.quantities().stream(), Collectors.toList())));
        Map<String, Long> b = orders.stream()
                .collect(Collectors.groupingBy(Order::region, TreeMap::new, Collectors.counting()));
        int c = orders.stream().flatMap(order -> order.quantities().stream()).mapToInt(Integer::intValue).sum();
        System.out.println(a + " " + b + " " + c + " "
                + orders.stream().mapToInt(order -> order.quantities().size()).max().getAsInt());
    }
}
```

- [ ] A. `{N=[2, 5, 3], S=[1]} {N=2, S=2} 11 2`
- [ ] B. `{N=[2, 5, 3], S=[1]} {N=3, S=1} 11 2`
- [ ] C. `{N=[[2, 5], [3]], S=[[1], []]} {N=2, S=2} 11 2`
- [ ] D. `{N=[2, 5, 3]} {N=2, S=2} 11 2`
- [ ] E. `{N=[2, 5, 3], S=[1]} {N=2, S=2} 11 3`

<details><summary>Show answer</summary>

A. `flatMapping` puts the quantities of all orders of a region into one list; the order with no quantities adds nothing to `S`, whose key exists because of the other order. `counting()` counts orders, two per region. The quantities add up to 11. The longest quantity list has two entries. B counts quantities. C uses `mapping` where the code has `flatMapping`. D drops a region. E gives the number of quantities in region `N` where the code asks for the longest list of a single order.

[Read more](#concatenating-and-flattening)
</details>

## Practice Lab

Write `RegionReport.java` in a folder of your own: one class with a `main` method, two nested records and three static methods. Write no loops.

1. The record `Line` has a product code, a quantity and a unit price in cents, and a method `revenue()`. The record `Order` has an id, a region and a list of lines, and a method `revenue()` that adds up its lines with a primitive stream.
2. `allLines` returns the lines of all orders as one list.
3. `skusByRegion` returns a map, sorted by region, from region to the list of all product codes ordered there. Use `flatMapping`.
4. `largestRevenue` returns the largest order revenue as an `OptionalInt`.
5. In `main`, create a backlog list with order `O-1`, `NORTH`, with the line `BOOK`, 2 at 1500; and a current list with `O-2`, `SOUTH`, with `MUG`, 1 at 1200 and `BOOK`, 1 at 1500, and `O-3`, `NORTH`, with `LAMP`, 2 at 2500. Join the two lists with `Stream.concat`.
6. Print the ids, the number of lines and the result of `skusByRegion` on one line.
7. Compute the total revenue with a sequential primitive stream, and again with `reduce` on a parallel stream of orders. Compute the total number of units with the three-argument `reduce` on a parallel stream of orders. Print the revenue, whether the two revenues agree, and the units.
8. Print the largest revenue, whether an empty list has one, the count, sum and maximum of the quantities in the form `4/6/2` from one `summaryStatistics()`, and the average unit price.
9. Collect the ids of a parallel stream of orders into an `ArrayList` with the three-argument `collect`. Print that list, the labels `#1 #2 #3` made from an `IntStream` with `mapToObj` and `joining`, and the id of the first order from `NORTH`, found on a parallel stream.
10. Write down the four lines you expect before you run it with `java RegionReport.java`. Then change the identity of the revenue `reduce` in step 7 to 100, run it several times, and explain what you see.

Try it before you open the model solution in [`solution/RegionReport.java`](solution/RegionReport.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 31](../31-date-time/unit-31.md) starts a new part: dates, times and time zones.
