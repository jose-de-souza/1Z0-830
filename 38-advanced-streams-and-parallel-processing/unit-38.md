# Advanced Streams and Parallel Processing

## Goal

Create primitive streams, flatten and concatenate sources, reduce values, group and partition results, and judge when parallel execution is correct and useful.

## Run This Unit Independently

```sh
javac AdvancedStreamsExample.java
java AdvancedStreamsExample
```

## Primitive Streams

`IntStream`, `LongStream`, and `DoubleStream` avoid boxing for primitive pipelines and provide numeric terminal operations such as `sum`, `average`, `min`, `max`, and `summaryStatistics`. `IntStream.range(1, 5)` excludes 5; `rangeClosed(1, 5)` includes it. `mapToInt`, `mapToLong`, and `mapToDouble` convert object streams to primitive streams; `boxed()` converts a primitive stream to its wrapper stream.

An average returns an optional primitive result because an empty stream has no average. Primitive optionals such as `OptionalInt` are distinct from `Optional<Integer>`.

`summaryStatistics` returns count, sum, minimum, maximum, and average in one traversal. Primitive optionals expose methods such as `isPresent`, `isEmpty`, `orElse`, and `ifPresent`, but they do not inherit from object `Optional` and do not support the same generic mapping API.

## Concatenation and Flattening

`Stream.concat(first, second)` lazily visits one stream followed by another. Both inputs become consumed when the combined stream is consumed. `flatMap` maps one input to a stream and flattens all resulting streams into one stream. It is appropriate for nested collections, optional zero-or-many results, and decomposition such as splitting lines into words.

`map` preserves one output position per input; `flatMap` can produce zero, one, or many outputs. Do not confuse stream flattening with `Optional.flatMap`, which removes one Optional nesting layer.

## Reduction

Reduction combines many values into one. `reduce(identity, accumulator)` starts with an identity value; the identity must leave any input unchanged under the operation. Parallel reduction additionally requires an associative accumulator and compatible combiner. Addition is associative for mathematical integers, while subtraction is not.

The three-argument object-stream reduction separates the result type from the element type and provides an accumulator plus combiner. Mutable reduction normally belongs in `collect`, not `reduce`, because collectors define supplier, accumulator, combiner, and characteristics explicitly.

## Grouping and Partitioning

`groupingBy(classifier)` creates a Map from classifier keys to lists by default. A downstream collector changes each grouped result: `counting()` produces a Long per key, while `mapping(mapper, downstream)` transforms group elements before downstream accumulation. The three-argument overload accepts a map factory when map type or iteration order is part of the requirement.

`partitioningBy(predicate)` always creates Boolean partitions and is specialized for a yes/no classification. Both keys are present even when one partition is empty. It also accepts a downstream collector.

`toMap(keyMapper, valueMapper)` throws `IllegalStateException` if mapped keys repeat. Collisions can occur even when source elements differ, such as distinct names with equal lengths. Supply a merge function only when the domain has a meaningful collision policy; its two arguments are the existing and incoming values. A fourth argument can supply the Map implementation.

Collectors such as `mapping`, `filtering`, `flatMapping`, `collectingAndThen`, `teeing`, `joining`, `summarizingInt`, and nested grouping compose larger reductions. Read them from the outer classification toward the downstream result. For `groupingBy(initial, groupingBy(length, counting()))`, derive the nested type `Map<Character, Map<Integer, Long>>` before tracing values.

## Sequential and Parallel Streams

`parallelStream()` or `parallel()` permits the pipeline to split work across threads, commonly using the common fork/join pool. Parallel does not promise faster execution or a particular thread count. Small inputs, expensive coordination, poor splitting, and ordered terminals can make it slower.

A `Spliterator<T>` traverses and optionally partitions a source. `tryAdvance` consumes one element, `forEachRemaining` consumes the rest, `trySplit` returns another partition or null, and `estimateSize` reports an estimate. Characteristics such as `ORDERED`, `SIZED`, `SUBSIZED`, `SORTED`, `DISTINCT`, `IMMUTABLE`, and `CONCURRENT` describe guarantees that algorithms may exploit; they are flags, not operations that impose those properties.

Behavioral parameters must be non-interfering and usually stateless. Mutating an ordinary collection from `forEach` can race. Associative reduction and collector contracts are essential because partial results may combine in different groupings. `forEachOrdered` preserves encounter order at a coordination cost; `findAny` can exploit parallelism more freely than `findFirst`.

## Reading the Example

Trace the inclusive primitive range before mapping squares. Each input name then creates two outputs under `flatMap`, which are materialized so independent collector demonstrations can obtain fresh streams. `groupingBy` first counts lengths, then separately maps grouped names to lowercase. `partitioningBy` retains Lists for the two length categories, and the nested collector classifies by initial, then length, then count.

The first `toMap` deliberately collides on name length and labels the resulting exception. Primitive results then show present and empty `OptionalInt` values plus one statistics traversal. Finally, a list spliterator splits once, both partitions traverse, and the combined output preserves all four values.

## First Mental Model

A stream pipeline may split its source, transform each partition, and combine partial answers. Correctness requires operations whose meaning does not depend on accidental grouping, order, or shared mutation.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| primitive stream | A specialized stream of int, long, or double values. |
| flatten | Replace nested streams with their elements in one stream. |
| identity | A reduction value that leaves other values unchanged. |
| associative | Producing the same result under different groupings. |

## Exam Traps

- `range` excludes its upper bound; `rangeClosed` includes it.
- A stream used by `concat` cannot later be reused independently.
- Parallel reduction requires more than a convenient-looking identity.
- `partitioningBy` uses Boolean keys; `groupingBy` uses classifier results.
- One-argument `groupingBy` produces Lists; downstream collectors change the Map value type.
- `toMap` without a merge function fails on duplicate mapped keys.
- Default grouping Map types do not guarantee encounter-order iteration.
- Nested collectors are easier to type from the innermost result outward.
- Parallel side effects need the same thread-safety reasoning as other concurrent code.
- `trySplit` may return null; splitting quality and source characteristics affect parallel performance.
- A characteristic reports a source guarantee and does not sort, size, or synchronize the source.

## Quiz

1. What may `Spliterator.trySplit()` return when no useful partition is available?

   - [ ] A. `null`
   - [ ] B. An empty Optional
   - [ ] C. Always the original spliterator
   - [ ] D. A thread

<details>
<summary>Show answer</summary>

A. Callers must handle a source that cannot or should not split further.

</details>

<br>

2. What is the result type of `groupingBy(String::length, counting())` for a `Stream<String>`?

   - [ ] A. `Map<Integer, List<String>>`
   - [ ] B. `Map<Integer, Long>`
   - [ ] C. `Map<Boolean, Long>`
   - [ ] D. `List<Long>`

<details>
<summary>Show answer</summary>

B. The classifier produces Integer length keys, and downstream `counting()` produces Long values.

</details>

<br>

3. Choose two. Which properties support correct parallel reduction?

   - [ ] A. An associative accumulator
   - [ ] B. A valid identity
   - [ ] C. Mutation of one unsynchronized ArrayList
   - [ ] D. Dependence on one fixed grouping order

<details>
<summary>Show answer</summary>

A and B. Parallel execution may group and combine partial work differently.

</details>

## Debugging

For a wrong stream result, write the element type and sample values after every stage. For nested collectors, write the complete result type and trace one outer key at a time. For `toMap` failures, list each source element beside its mapped key before choosing a merge policy. For parallel-only failures, remove parallel execution to expose ordering or mutation assumptions, then replace side effects with a valid reduction or collector rather than treating sequential execution as the final repair.

## Practice Lab

Flatten sentences into words and use downstream collectors, partitioning, nested grouping, and a justified duplicate-key merge policy. Calculate primitive summary statistics and handle present and empty primitive optionals. Split an ordered source manually, record estimates and characteristics, traverse both partitions, then compare an associative sequential reduction with its parallel result without shared mutation.

**Deliverable:** Runnable code plus declared collector result types and a written justification of every classifier, downstream collector, duplicate-key policy, identity, accumulator, combiner, and ordering requirement.