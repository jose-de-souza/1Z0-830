# Arrays

## Goal

Arrays are fixed-size indexed containers and remain a separate exam topic from collections.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac ArraysExample.java
java ArraysExample
```

## Mechanics and Example

An array has a component type and a `length` field. It can hold primitives directly or references. `Arrays.sort` and `Arrays.fill` mutate an existing array. `Arrays.copyOf` returns a new requested-length array, truncating or padding with default values, while `Arrays.copyOfRange` copies from an inclusive start to an exclusive end.

`Arrays.binarySearch` requires the searched range to be sorted. A found value produces a nonnegative matching index. A missing value produces `-(insertion point) - 1`, so decode it with `-result - 1`. When duplicates exist, any matching index may be returned; do not assume the first or last duplicate.

`Arrays.equals` compares one-dimensional contents. `Arrays.deepEquals` recursively compares nested array contents. `Arrays.compare` performs lexicographic comparison and returns a negative, zero, or positive result; code should normally test its sign rather than an exact magnitude. `Arrays.mismatch` returns the first differing index, or `-1` when no mismatch exists. `Arrays.deepToString` renders nested arrays by content.

A multidimensional array is an array whose elements are array references. Rows can therefore have different lengths, creating a ragged array. Arrays are covariant, so a `String[]` can be viewed as `Object[]`; an incompatible store then fails at runtime with `ArrayStoreException`. Generic collections instead reject comparable mistakes at compilation.

## Reading the Example

The example sorts `scores` into `[1, 3, 7, 7]`. Searching for `3` returns index `1`; searching for missing `5` returns `-3`, which decodes to insertion point `2`. Searching for duplicate `7` demonstrates that the returned matching index is not promised to be the first duplicate.

`copyOf` grows a copy to length six and pads it with zeroes, while `copyOfRange(scores, 1, 3)` produces `[3, 7]`. The example fills another array with nines, compares flat arrays with `equals`, `compare`, and `mismatch`, then uses `deepEquals` and `deepToString` for a ragged `int[][]` whose row lengths are `3`, `1`, and `2`.

## First Mental Model

Arrays have a fixed length and indexed elements. Their runtime component type is reified, and covariance can defer an incompatible store to `ArrayStoreException`. `Arrays` supplies searching, copying, filling, comparison, and rendering helpers.

An array is a fixed number of slots of one type. Start counting at index zero and remember that sorting changes the contents of the same array.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| array | A fixed-length indexed object holding values of one component type. |
| index | A zero-based position in an array. |
| length | The fixed number of elements in an array. |
| component type | The type of values an array can hold. |
| insertion point | The index where a missing value would be inserted while preserving sorted order. |
| ragged array | A multidimensional array whose row arrays have different lengths. |

## Exam Traps

Indexes begin at zero and end at `length - 1`. `length` has no parentheses. Invalid indexing throws `ArrayIndexOutOfBoundsException`. Binary search on unsorted data has no useful guarantee. Its negative result is encoded, not simply the negative insertion index, and duplicate matches do not guarantee the first occurrence.

`copyOfRange` excludes its end index. `equals` on a nested array compares row references, while `deepEquals` compares nested contents. Rows in a multidimensional array need not have equal lengths. Arrays can hold primitives unlike generic collections.

## Quiz

1. What is the first valid index of a Java array?

	- [ ] A. `0`
	- [ ] B. `1`
	- [ ] C. `-1`
	- [ ] D. `array.length`

<details>
<summary>Show answer</summary>

A. Array indexing begins at zero.

</details>

<br>

2. Choose two. Which statements about `Arrays.binarySearch` are true?

	- [ ] A. The searched data must be sorted for a meaningful result.
	- [ ] B. A missing value returns `-(insertion point) - 1`.
	- [ ] C. Duplicate values always return the first matching index.
	- [ ] D. A missing value always returns `-1`.

<details>
<summary>Show answer</summary>


A and B. Decode a negative result with `-result - 1`; duplicate matches may return any matching index.

</details>

<br>

3. What happens when code accesses an index outside an array's valid range?

	- [ ] A. `ArrayIndexOutOfBoundsException`
	- [ ] B. `ClassCastException`
	- [ ] C. The array grows automatically
	- [ ] D. The expression returns null

<details>
<summary>Show answer</summary>

A. Valid indexes run from zero through `length - 1`.

</details>

## Debugging

For an array failure, print or calculate the relevant row's length and verify that every index satisfies `0 <= index < length`. Before diagnosing an unexpected binary-search result, print the array and confirm it is sorted, then decode a negative result with `-result - 1`. Use `deepToString` rather than `toString` when inspecting nested arrays. For reference arrays, also check the runtime component type before storing a value.

## Practice Lab

**Challenge:** Start with an unsorted array containing duplicates. Sort it; search for one present and one absent value; decode the absent value's insertion point; make whole and ranged copies; fill a new array; and report `equals`, `compare`, and `mismatch` results. Add a ragged two-dimensional array and render it with `deepToString`. **Verify:** explain why a duplicate search cannot promise the first match, why the ranged copy excludes its end index, and why nested content comparison uses `deepEquals`.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
