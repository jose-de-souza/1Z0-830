# Streams and Optional

## Goal

Streams describe a pipeline over data; they do not store it.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac StreamsExample.java
java StreamsExample
```

## Pipeline Semantics

A stream pipeline has a source, zero or more intermediate operations, and one terminal operation. Intermediate operations such as `filter`, `map`, `sorted`, and `distinct` are lazy: they describe work that begins when a terminal operation such as `findFirst`, `count`, `reduce`, or `collect` executes. A stream is consumed after a terminal operation and cannot be reused.

The example filters the immutable list for even values, maps each matching value to its square, and terminates with `findFirst`. Because the first even input is 2, the optional contains 4. Encounter order matters to `findFirst`; `findAny` may return any element, especially in parallel. Stateless operations process each element independently; `sorted` and `distinct` are stateful and may need to inspect more input.

`takeWhile` emits the longest encounter-ordered prefix that matches; `dropWhile` discards that prefix and emits the rest. They are not general replacements for `filter`. `iterate(seed, predicate, next)` creates a bounded generated stream, while two-argument `iterate` and `generate` are potentially infinite and require a short-circuiting terminal or an operation such as `limit`. `mapMulti` can emit zero or more outputs per input without creating a nested stream.

## Optional and Collecting

`Optional<T>` represents a possibly absent result. Use `orElse` for an eager fallback, `orElseGet` for a lazy supplier, `orElseThrow` for a deliberate failure, `map` to transform a present value, and `flatMap` when the mapper already returns Optional. Do not use `get` without a proven presence condition. `collect` creates a result, often with `Collectors.toList`, `joining`, `groupingBy`, or a map collector. The accumulator used by `reduce` must be associative for parallel correctness.

## Reading the Example

A **collection** such as `List` stores values and can be used again. A **stream** is not a second collection; it is a one-time route through values. A **pipeline** is a sequence of operations attached to that route. The pipeline in this example has three stages:

1. `values.stream()` creates a stream whose input values are `1`, `2`, `3`, and `4` in that order.
2. `filter(value -> value % 2 == 0)` asks a yes-or-no question about each input. `% 2` is the remainder after dividing by two. Only `2` and `4` have remainder zero, so only they continue.
3. `map(value -> value * value)` replaces each surviving input with a new output. It changes `2` to `4` and `4` to `16`.
4. `findFirst()` starts the work and selects the first mapped value, `4`. Java wraps that result in `Optional<Integer>` because an empty input would not have a first value.
5. `orElse(-1)` reads the optional. Here it returns 4; if the optional were empty, it would return -1 instead.

Read a lambda from left to right: the name before `->` is a temporary input variable, and the expression after `->` produces that operation's result. The lambda does not run when Java reads the line; it runs later, when `findFirst()` triggers pipeline evaluation.

The second pipeline iterates from 1 through 8, drops the prefix below 3, takes the prefix below 7, and uses `mapMulti` to emit each value plus a negative copy of each even value. The generated stream is safely bounded by `limit(3)`.

## First Mental Model

A stream pipeline moves each input value through ordered stages. Keep track of which values survive, which values change, and which operation finally asks for a result.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| stream | A one-use sequence of values processed through a pipeline. |
| intermediate operation | A lazy operation that transforms or filters a stream. |
| terminal operation | An operation that starts processing and produces a result or side effect. |
| Optional | A container representing a present or absent result. |

## Exam Traps

- `filter` does not change the element type; `map` can.
- `peek` is intermediate and should not establish required side effects.
- `Stream.ofNullable(null)` is empty, unlike `Stream.of((Object) null)`.
- `orElse` evaluates its argument even when the Optional is present.
- `takeWhile` and `dropWhile` operate on an encounter-order prefix; `filter` tests every visited element.
- An infinite stream needs a limiting or short-circuiting path before a completion-requiring terminal operation.

## Quiz

1. Which operation starts a stream pipeline? 

   - [ ] A. `filter` 
   - [ ] B. `map` 
   - [ ] C. `count` 
   - [ ] D. `sorted`

<details>
<summary>Show answer</summary>

C. It is terminal.

</details>

<br>

2. Choose two. After `findFirst`, a stream 

   - [ ] A. can be used again, 
   - [ ] B. is consumed, 
   - [ ] C. returns an Optional, 
   - [ ] D. always has a value

<details>
<summary>Show answer</summary>


B and C.

</details>

<br>

3. What prevents `Stream.generate(supplier).count()` from completing forever?

   - [ ] A. Add `limit` before `count`
   - [ ] B. Add `peek` before `count`
   - [ ] C. Call `parallel`
   - [ ] D. Store the stream in `var`

<details>
<summary>Show answer</summary>

A. `generate` is unbounded; `limit` makes this counting pipeline finite.

</details>

## Debugging

If a pipeline appears not to run, find its terminal operation. If reuse throws `IllegalStateException`, create a new stream; if an Optional may be empty, choose an explicit fallback or failure instead of an unchecked `get()`.

## Practice Lab

**Challenge:** Keep odd values, cube them, and use `findFirst` with a fallback. Add bounded `iterate`, `generate` plus `limit`, prefix operations, and one `mapMulti` expansion. **Verify:** identify laziness, stateful/prefix behavior, and what guarantees termination.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
