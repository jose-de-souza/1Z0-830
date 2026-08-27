# Collectors and Optional

## Goal

Collectors create result containers from stream elements, while `Optional` represents a deliberately absent result.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac CollectorsOptionalExample.java
java CollectorsOptionalExample
```

## Mechanics and Example

`Collectors.joining` combines encounter-ordered strings. `findFirst` returns an Optional because a stream may be empty. `orElse` supplies a fallback eagerly; `orElseGet` invokes a supplier only when no value is present. `map` transforms present values and `flatMap` avoids nested Optionals.

`groupingBy(classifier)` maps each classifier key to a List by default. A downstream collector changes the values: `counting()` produces group sizes, while `mapping(mapper, downstream)` transforms group elements before the next collector receives them. The three-argument `groupingBy` overload also accepts a map factory when map type or iteration order matters.

`partitioningBy(predicate)` always produces Boolean keys for the true and false partitions, including an empty result for either side when necessary. It also accepts a downstream collector. `toMap(keyMapper, valueMapper)` requires unique keys and throws `IllegalStateException` when two elements produce the same key. Its merge-function overload resolves duplicates; the merge function receives the existing and incoming values and must return the value to retain.

Collectors compose from the outside inward. For example, `groupingBy(initial, groupingBy(length, counting()))` creates a map whose values are maps of counts. Name the result type at each layer before tracing the data.

## Reading the Example

The source contains repeated initials, lengths, and the duplicate word `ant`. The first result groups by initial and counts; the second groups by length and maps words to uppercase lists. Partitioning with downstream counting produces both Boolean keys. The nested collector groups first by initial, then by length, then counts each inner group.

The first `toMap` call deliberately maps every word length to one word. Duplicate lengths make it throw `IllegalStateException`, which the example catches and labels. The next call supplies a merge function that joins colliding words and requests a `LinkedHashMap`. Finally, `joining` creates one String, and the empty stream's `findFirst` uses the `none` fallback.

## First Mental Model

A collector gathers many stream values into one result. Optional makes absence explicit, so code must choose a fallback or an error strategy.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| collector | An object describing how stream values become a result. |
| Optional | A container representing a present or absent result. |
| downstream collector | A collector used inside another collector. |
| fallback | A value or action used when an Optional is empty. |

## Exam Traps

- Do not call `Optional.get` without proving presence.
- A stream is consumed after a terminal operation.
- `orElse` evaluates its fallback even when an Optional has a value; `orElseGet` is lazy.
- One-argument `groupingBy` collects Lists, not counts.
- `partitioningBy` produces Boolean keys and differs from arbitrary classification.
- Two-argument `toMap` throws when mapped keys repeat; repeated source elements are not the only way to create duplicate keys.
- A merge function's argument order matters when the operation is not commutative.
- Default collector map types generally do not promise encounter-order iteration.

## Quiz

1. What does `Stream.findFirst()` return?

	- [ ] A. An `Optional`
	- [ ] B. A `List`
	- [ ] C. The first element directly in every case
	- [ ] D. A `Map`

<details>
<summary>Show answer</summary>

A. The stream might be empty, so the result is optional.

</details>

<br>

2. Choose two. Which operations are appropriate on `Optional`?

	- [ ] A. `map`
	- [ ] B. `get` is always safe
	- [ ] C. `orElse`
	- [ ] D. Storing a null value inside Optional

<details>
<summary>Show answer</summary>


A and C. `get` requires a proven value and Optional itself should not contain null.

</details>

<br>

3. What happens when two stream elements produce the same key in `Collectors.toMap(keyMapper, valueMapper)`?

	- [ ] A. The later value always replaces the earlier value.
	- [ ] B. Both values are stored in a List automatically.
	- [ ] C. Collection throws `IllegalStateException`.
	- [ ] D. The duplicate element is silently discarded.

<details>
<summary>Show answer</summary>

C. The overload has no policy for resolving duplicate keys, so a merge-function overload is required when collisions are possible.

</details>

## Debugging

For an empty Optional, trace the operation that could remove the value before choosing a fallback. For a collector mismatch, write its full result type and a sample result after each composition layer. For `toMap` failure, print the mapped key beside each source element and decide whether duplicates indicate invalid input or require an explicit merge policy. If output order matters, request an appropriate map supplier instead of relying on a default map's display order.

## Practice Lab

**Challenge:** Build a small report from a list containing repeated category keys and repeated item identifiers.

1. Group by category with downstream `counting`.
2. Group by category with downstream `mapping` into a collection of item names.
3. Partition items by a numeric predicate and count both partitions.
4. Nest a second grouping inside the category grouping.
5. Run `toMap` without a merge function on duplicate identifiers, catch and label the failure, then choose and justify a merge function.
6. Preserve a joining result and demonstrate both a present and empty Optional fallback path.

**Deliverable:** A modified, independently compiling example with labeled output and the declared result type of every collector.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error. Explain why each classifier can collide and what each downstream collector receives.
