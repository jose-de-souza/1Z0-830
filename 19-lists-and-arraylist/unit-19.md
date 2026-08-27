# Lists and ArrayList

## Goal

Lists preserve encounter order and allow duplicates; `ArrayList` is the standard resizable implementation.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac ListsExample.java
java ListsExample
```

## Mechanics and Example

The example starts with immutable source values but wraps them in a mutable `ArrayList`, then inserts and removes values. List methods are overloaded: `remove(int)` removes an index, while `remove(Object)` removes a matching value. `List.of` is unmodifiable and rejects nulls. `Arrays.asList` is fixed-size and is backed by the source array, which is a different contract.

## Reading the Example

The mutable list starts as `[Ada, Lin]`; inserting `"Sam"` at index `1` changes it to `[Ada, Sam, Lin]`. Removing `"Lin"` returns `true` and leaves `[Ada, Sam]`, so the output is `true [Ada, Sam]`.

## First Mental Model

`List` preserves positional order and permits duplicates. `ArrayList` is resizable. `List.of` is unmodifiable, while `Arrays.asList` is fixed-size and array-backed.

A list is an ordered, growable sequence of values. Each operation either reads a position, adds a value, removes a value, or changes a value.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| List | An ordered collection that permits duplicates. |
| ArrayList | A resizable-array implementation of List. |
| index | A zero-based position in a list. |
| unmodifiable list | A list whose mutating operations are rejected. |

## Exam Traps

Structural mutation during for-each iteration can cause `ConcurrentModificationException`. A list's indexing is zero-based. `List.of` is not a mutable convenience constructor.

`remove(1)` can select an index while `remove(Integer.valueOf(1))` selects an object.

## Quiz

1. Does a `List` allow duplicate values?

	- [ ] A. Yes
	- [ ] B. No
	- [ ] C. Only `ArrayList` does
	- [ ] D. Only immutable lists do

<details>
<summary>Show answer</summary>

A. A List preserves order and permits duplicates.

</details>

<br>

2. Choose two. Which statements about `List.of` are true?

	- [ ] A. It is mutable.
	- [ ] B. It rejects null elements.
	- [ ] C. It is unmodifiable.
	- [ ] D. It has no encounter order.

<details>
<summary>Show answer</summary>


B and C. List.of creates an ordered, unmodifiable list that rejects null elements.

</details>

<br>

3. Where does `ArrayList` indexing begin?

	- [ ] A. Zero
	- [ ] B. One
	- [ ] C. Negative one
	- [ ] D. The list size

<details>
<summary>Show answer</summary>

A. Its index rules match arrays.

</details>

## Debugging

For an unexpected removal, check whether overload resolution selected `remove(int)` or `remove(Object)`. If mutation fails, identify whether the list came from `List.of`, `Arrays.asList`, or a mutable implementation.

## Practice Lab

**Challenge:** Add three names, remove one by value, and replace one by index. **Verify:** explain position versus value removal.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
