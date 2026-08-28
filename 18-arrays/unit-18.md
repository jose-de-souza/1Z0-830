[Index](../README.md)

# Arrays

## Goal

Use arrays when a program needs a fixed number of indexed slots. You will create primitive, reference, and multidimensional arrays; trace their defaults and mutations; use the main `Arrays` methods; and diagnose bounds, covariance, and copying failures.

The warehouse feature models a receiving batch, storage quantities, reorder thresholds, and aisles of different sizes. Unit 19 introduces lists for data that should grow and shrink dynamically.

## First Mental Model

An array is an object with a fixed number of slots and a runtime component type. Each slot has a zero-based index:

```text
value:  [8] [3] [5]
index:   0   1   2
```

The first valid index is `0`, and the last is `length - 1`. Length never changes after construction, although elements can change.

## Glossary

| Term | Meaning |
| --- | --- |
| array | A fixed-length indexed object whose slots share one component type. |
| element | The value stored in one array slot. |
| index | A zero-based integer position. |
| component type | The type permitted in the array, such as `int` in `int[]`. |
| initializer | Values supplied between braces during creation. |
| default value | The initial value Java places in a newly allocated slot. |
| covariance | The rule permitting `String[]` to be assigned to `Object[]`. |
| ragged array | A multidimensional array whose rows have different lengths. |
| shallow copy | A new outer array containing the same values or references. |
| insertion point | The index where a missing value belongs in sorted data. |

## Run This Unit Independently

From this directory, compile with Java 21 and run the application:

```text
javac --release 21 -Xlint:all -Werror *.java
java WarehouseArrayApplication
```

Expected output:

```text
Receiving: [MS-10, KB-21, CB-7, KB-21]
Sorted copy: [CB-7, KB-21, KB-21, MS-10]
Search KB-21: 1
Insert HD-5 at: 1
Expanded: [8, 3, 5, 0, 0]
Thresholds: [2, 2, 2, 2]
Aisles: [[8, 3], [5], [4, 2, 1]]
Total units: 23
Shallow row shared: true
Nested equals/deep: false/true
Rejected store: Integer into String[]
Rejected index: 3
```

`WarehouseArrayService` owns reusable operations. `WarehouseArrayApplication` creates warehouse data, calls the service, and demonstrates failure boundaries.

## Reading the Example

The application starts with this receiving batch:

```java
String[] receivingSkus = {"MS-10", "KB-21", "CB-7", "KB-21"};
String[] sortedSkus = service.sortedSkuCopy(receivingSkus);
```

1. The initializer creates one `String[]` of length four.
2. `sortedSkuCopy` copies all four references into a different array.
3. `Arrays.sort` mutates only that copied array.
4. Receiving order stays unchanged; the copy becomes sorted.

The sorted copy is `[CB-7, KB-21, KB-21, MS-10]`. Searching for `"KB-21"` returns `1` in this run. Because the value occurs twice, either matching index is permitted.

`"HD-5"` belongs at index `1`. Binary search reports a negative encoded result, which the service decodes with `-result - 1`.

`Arrays.copyOf(quantities, 5)` copies `8`, `3`, and `5` into a new `int[]`; the two extra slots retain their default `0`. `Arrays.fill` changes every reorder threshold from `0` to `2`.

The aisle layout is ragged:

```java
int[][] aisles = {{8, 3}, {5}, {4, 2, 1}};
```

The outer length is three, while row lengths are two, one, and three. Nested loops visit all six integers and calculate `23`.

`Arrays.copyOf(aisles, aisles.length)` copies three row references, not their integers. Therefore `aisles[0] == shallowCopy[0]` is `true`. A separately constructed layout has different row references, so ordinary `Arrays.equals` returns `false`; `Arrays.deepEquals` recursively compares the integers and returns `true`.

Finally, a `String[]` viewed through `Object[]` rejects an `Integer` at runtime. Index `quantities.length`, which is `3`, is one position beyond the last valid index and is also rejected.

## Array Mechanics

### Declaration and Creation

Brackets may follow the type or variable name, but placing them with the type is clearer:

```java
int[] quantities;
int quantitiesAgain[];
```

Neither declaration creates an array. Create one with a length or initializer:

```java
quantities = new int[3];
int[] initial = {8, 3, 5};
int[] explicit = new int[] {8, 3, 5};
```

An initializer without `new` is allowed only in a declaration. A later assignment needs an anonymous array object:

```java
int[] values;
values = new int[] {8, 3, 5};
```

The initializer determines length, so `new int[3] {8, 3, 5}` is illegal. Supply a length or initializer values, not both.

### Default Values

| Component type | Default value |
| --- | --- |
| Integer numeric primitives | `0` |
| Floating-point primitives | `0.0` |
| `char` | `'\u0000'` |
| `boolean` | `false` |
| Reference type | `null` |

Local variables receive no default, but elements inside a newly allocated array do. After `String[] labels = new String[2]`, both elements are `null`.

### Indexes and Length

Array access uses brackets; length is a final field:

```java
int first = quantities[0];
int last = quantities[quantities.length - 1];
```

Write `quantities.length`, not `quantities.length()`. Reads and writes check bounds at runtime. Negative indexes and indexes greater than or equal to length throw `ArrayIndexOutOfBoundsException`.

### Identity, Aliasing, and Mutation

Assignment copies a reference, not an array:

```java
int[] original = {8, 3, 5};
int[] alias = original;
alias[0] = 9;
```

Both variables identify the same object, so `original[0]` becomes `9` and `original == alias` is `true`.

`Arrays.sort`, `Arrays.fill`, and `Arrays.setAll` mutate their array. `Arrays.copyOf` and `Arrays.copyOfRange` return a separate outer array.

### Sorting and Binary Search

`Arrays.sort(array)` sorts in place. `Arrays.binarySearch` requires data sorted with the same ordering. A found value produces a nonnegative matching index. Duplicate values may produce any matching index.

For a missing value, the result is:

$$
-(\text{insertion point}) - 1
$$

Decode it with:

$$
\text{insertion point} = -\text{result} - 1
$$

The extra subtraction distinguishes a missing value belonging at index `0` from a found value at index `0`. Searching unsorted data need not throw; its result is simply not meaningful.

### Copying and Ranges

```java
int[] whole = Arrays.copyOf(quantities, quantities.length);
int[] larger = Arrays.copyOf(quantities, 5);
int[] middle = Arrays.copyOfRange(quantities, 1, 3);
```

`copyOf` truncates a shorter result and pads a longer result with defaults. `copyOfRange` includes its start and excludes its end, so `middle` contains indexes `1` and `2`.

Reference-array copies copy references, not the referenced objects. Copying a multidimensional outer array still shares its rows.

### Comparison and Inspection

`==` asks whether two variables identify the same array. `Arrays.equals` compares corresponding top-level elements. `Arrays.deepEquals` recursively compares nested arrays.

`Arrays.compare` compares lexicographically. Test only whether its result is negative, zero, or positive. `Arrays.mismatch` returns the first differing index or `-1` when no mismatch exists.

`Arrays.toString` renders one level. `Arrays.deepToString` recursively renders nested arrays. Calling an array's inherited `toString()` does not list its elements usefully.

### Multidimensional and Ragged Arrays

Java multidimensional arrays are arrays of array references:

```java
int[][] rectangular = new int[2][3];
int[][] ragged = new int[3][];
ragged[0] = new int[2];
ragged[1] = new int[1];
ragged[2] = new int[3];
```

After `new int[3][]`, the outer array exists, but each row is `null`. Reading `ragged[0].length` before assigning that row throws `NullPointerException`.

Each dimension has its own length. `ragged.length` counts rows; `ragged[row].length` counts one row's elements.

### Covariance and Runtime Types

Reference arrays are covariant:

```java
Object[] labels = new String[1];
```

The assignment compiles because `String` is a subtype of `Object`. The runtime object still has component type `String`, so this store fails:

```java
labels[0] = Integer.valueOf(7); // ArrayStoreException
```

Primitive arrays are different. An `int[]` is an `Object`, but it is not an `Object[]`.

## Compare Array Operations

| Operation | Mutates input? | Result |
| --- | --- | --- |
| `Arrays.sort(array)` | Yes | Sorts the same array. |
| `Arrays.fill(array, value)` | Yes | Replaces elements in the same array. |
| `Arrays.binarySearch(array, key)` | No | Matching index or encoded insertion point. |
| `Arrays.copyOf(array, length)` | No | New array with requested length. |
| `Arrays.copyOfRange(array, from, to)` | No | New array for `[from, to)`. |
| `Arrays.equals(left, right)` | No | One-level equality. |
| `Arrays.deepEquals(left, right)` | No | Recursive nested equality. |
| `Arrays.compare(left, right)` | No | Negative, zero, or positive ordering. |
| `Arrays.mismatch(left, right)` | No | First differing index or `-1`. |
| `Arrays.deepToString(array)` | No | Recursive text representation. |

| Expression | Question answered |
| --- | --- |
| `left == right` | Are these references to the same array? |
| `Arrays.equals(left, right)` | Do top-level elements compare equally? |
| `Arrays.deepEquals(left, right)` | Do nested contents compare recursively? |

| Storage | Size | Primitive elements | Type checking |
| --- | --- | --- | --- |
| Array | Fixed after creation | Yes | Runtime component checks remain. |
| `ArrayList` | Can grow and shrink | No; use wrappers | Generic element checks are primarily compile time. |

## Boundary and Failure Cases

### Empty, Negative, and Invalid Positions

`new int[0]` is valid and has no valid index. A computed negative length throws `NegativeArraySizeException`. Every valid index satisfies:

$$
0 \leq \text{index} < \text{array.length}
$$

The common loop mistake is `index <= array.length`; use `<`.

### Null Arrays and Rows

An array variable may be `null`, and reading its length or elements then throws `NullPointerException`. A non-null multidimensional outer array may contain null rows, so incomplete layouts require row checks.

### Range Boundaries

Range APIs normally use an inclusive start and exclusive end. Reversed, negative, or excessive boundaries can throw `IllegalArgumentException` or `ArrayIndexOutOfBoundsException`, depending on the API contract.

### Search Boundaries

Sorting with one ordering and searching with another violates the precondition. Duplicate searches do not promise the first or last match. Missing results must be decoded; not every negative result is `-1`.

### Store Boundaries

Covariance applies only to reference arrays and can shift a type error from compilation to runtime. The runtime component type controls the store even when the variable has a broader declared type.

## Exam-Level Combinations

### Brackets Bind Per Declarator

Read each variable separately:

```java
int[] first, second;   // both int[]
int third[], fourth;  // third is int[]; fourth is int
```

### `var` Needs a Complete Expression

This compiles because the initializer expression has type `int[]`:

```java
var quantities = new int[] {8, 3, 5};
```

`var quantities = {8, 3, 5};` does not compile because braces alone have no standalone target type.

### Enhanced Loops Copy Element Values

For primitives, assigning to the loop variable does not update the array:

```java
for (int quantity : quantities) {
    quantity++;
}
```

Use an indexed loop to replace slots. For references, the loop variable receives a copied reference: mutating its object is visible, but assigning a different object to the variable does not replace the slot.

### Partial Multidimensional Creation

`new int[2][3]` creates an outer array and two row arrays. `new int[2][]` creates only the outer array with two null rows. Later rows may have different lengths.

### Nested Copies

After a shallow outer copy, changing `copy[0][0]` changes the shared row seen by both outer arrays. Replacing `copy[0]` changes only the copied outer array's row reference.

### Search Result Reasoning

For sorted values `[10, 20, 30]`:

| Key | Meaning | Result |
| --- | --- | --- |
| `20` | Found at index 1 | `1` |
| `5` | Insert at 0 | `-1` |
| `25` | Insert at 2 | `-3` |
| `40` | Insert at 3 | `-4` |

The result `-1` specifically encodes insertion point `0`; it is not a generic failure code.

## Practical Design Tradeoffs

Arrays suit fixed warehouse snapshots: a receiving batch has a known number of entries, and each physical aisle has a fixed number of locations.

Use an array when length is fixed at construction, index access is central, primitive storage matters, an API requires arrays, or a multidimensional layout clearly expresses the domain. Prefer a collection when elements must be inserted or removed frequently or size changes throughout the workflow.

Protect ownership at API boundaries. `sortedSkuCopy` copies before sorting because callers may still need receiving order. Returning or retaining a caller's mutable array creates aliasing. Decide whether an API transfers ownership, shares state, or makes a defensive copy.

Ragged arrays avoid unused slots when rows naturally differ, but each traversal must use the current row's length. Rectangular arrays simplify algorithms that genuinely require a matrix.

Array covariance supports older APIs but permits runtime store failures. Generic collections usually catch comparable element-type mistakes earlier.

## Exam Traps

- Indexes begin at `0`; the final valid index is `length - 1`.
- Array `length` is a field, not a method.
- Length is fixed, but elements remain mutable.
- `new int[-1]` compiles and fails at runtime.
- Local variables lack defaults; allocated array elements have defaults.
- Assignment aliases an array; it does not copy elements.
- `Arrays.sort` and `Arrays.fill` mutate their input.
- Binary search requires sorted data and encodes a missing insertion point.
- Duplicate search may return any matching index.
- `copyOfRange` excludes its end index.
- Multidimensional arrays may be ragged and contain null rows.
- An outer-array copy does not copy its rows.
- `Arrays.equals` is one level; `Arrays.deepEquals` is recursive.
- Reference-array covariance can cause `ArrayStoreException`.
- `int[]` is an `Object`, but not an `Object[]`.

## Quiz

1. Which statement creates an `int[]` with three elements initially containing zero?

    - [ ] A. `int values = new int[3];`
    - [ ] B. `int[] values = new int[3];`
    - [ ] C. `int[] values = new int(3);`
    - [ ] D. `int[3] values = new int[];`

<details>
<summary>Show answer</summary>

B. The brackets declare an array type, and `new int[3]` creates three primitive slots with default value zero.

[Read more](#declaration-and-creation)

</details>

2. Given `String[] skus = new String[2];`, what are `skus.length` and `skus[0]`?

    - [ ] A. `2` and `null`
    - [ ] B. `2` and `""`
    - [ ] C. `1` and `null`
    - [ ] D. The code does not compile.

<details>
<summary>Show answer</summary>

A. The length is two, and reference-array elements default to `null`.

[Read more](#default-values)

</details>

3. What does this code print?

```java
int[] original = {8, 3};
int[] alias = original;
alias[0] = 5;
System.out.println(original[0] + ":" + (original == alias));
```

    - [ ] A. `8:false`
    - [ ] B. `8:true`
    - [ ] C. `5:false`
    - [ ] D. `5:true`

<details>
<summary>Show answer</summary>

D. Both variables identify the same mutated array.

[Read more](#identity-aliasing-and-mutation)

</details>

4. A sorted array contains `[10, 20, 30]`. What does `Arrays.binarySearch(values, 25)` return?

    - [ ] A. `2`
    - [ ] B. `-2`
    - [ ] C. `-3`
    - [ ] D. `-4`

<details>
<summary>Show answer</summary>

C. Insertion point `2` is encoded as `-2 - 1`, which is `-3`.

[Read more](#sorting-and-binary-search)

</details>

5. Choose two. Which statements describe `Arrays.copyOf(source, 5)` when `source` is an `int[]` of length three?

    - [ ] A. It changes `source.length` to five.
    - [ ] B. It returns a different outer array.
    - [ ] C. Its final two elements are zero.
    - [ ] D. It throws because array lengths cannot change.

<details>
<summary>Show answer</summary>

B and C. The source keeps its length; the method returns a new array padded with primitive defaults.

[Read more](#copying-and-ranges)

</details>

6. What does `Arrays.copyOfRange(new int[] {4, 5, 6, 7}, 1, 3)` contain?

    - [ ] A. `[4, 5, 6]`
    - [ ] B. `[5, 6]`
    - [ ] C. `[5, 6, 7]`
    - [ ] D. `[6, 7]`

<details>
<summary>Show answer</summary>

B. The start is inclusive and the end is exclusive.

[Read more](#copying-and-ranges)

</details>

7. Given `int[][] aisles = new int[2][];`, which expression throws `NullPointerException` before a row is assigned?

    - [ ] A. `aisles.length`
    - [ ] B. `aisles[0]`
    - [ ] C. `aisles[0].length`
    - [ ] D. `aisles == null`

<details>
<summary>Show answer</summary>

C. The outer array exists, but `aisles[0]` is `null`; reading that row's length dereferences it.

[Read more](#multidimensional-and-ragged-arrays)

</details>

8. Which method recursively compares two independently created `int[][]` objects by nested values?

    - [ ] A. `left == right`
    - [ ] B. `Arrays.equals(left, right)`
    - [ ] C. `Arrays.deepEquals(left, right)`
    - [ ] D. `left.equals(right)`

<details>
<summary>Show answer</summary>

C. `deepEquals` descends into the row arrays.

[Read more](#comparison-and-inspection)

</details>

9. What happens here?

```java
Object[] labels = new String[1];
labels[0] = Integer.valueOf(7);
```

    - [ ] A. Compilation fails.
    - [ ] B. The integer is stored.
    - [ ] C. `ArrayStoreException` is thrown.
    - [ ] D. `ClassCastException` is thrown.

<details>
<summary>Show answer</summary>

C. The runtime object is a `String[]` and rejects the incompatible store.

[Read more](#covariance-and-runtime-types)

</details>

10. What does this loop do to `quantities`?

```java
int[] quantities = {1, 2, 3};
for (int quantity : quantities) {
    quantity++;
}
```

    - [ ] A. Changes it to `[2, 3, 4]`.
    - [ ] B. Changes only its first element.
    - [ ] C. Leaves it as `[1, 2, 3]`.
    - [ ] D. Fails because enhanced loops cannot traverse arrays.

<details>
<summary>Show answer</summary>

C. Each iteration copies an integer into the loop variable; incrementing it does not replace the array slot.

[Read more](#enhanced-loops-copy-element-values)

</details>

## Debugging

For a bounds failure, identify the exact array and verify `0 <= index && index < array.length`. In nested traversal, use the current row's length rather than assuming all rows match.

For `NullPointerException`, distinguish a null outer array from a null row or element. `Arrays.deepToString` helps reveal nested contents and null rows.

For an unexpected binary-search result, print the data and confirm it is sorted with the same ordering. Decode negative results with `-result - 1`, and do not expect the first duplicate index.

For unexpected mutation, check aliases and mutating methods. On nested arrays, compare row identities as well as outer identities because `copyOf` copies only the outer array.

For `ArrayStoreException`, inspect the runtime class, not only the variable's declared type:

```java
System.out.println(labels.getClass());
```

## Practice Lab

Extend the warehouse feature with a fixed weekly sales grid.

1. Create `WeeklySalesAnalyzer` to receive a ragged `int[][]`, with one row per product and one element per recorded day.
2. Return a new `int[]` of product totals without assuming equal row lengths.
3. Return a sorted totals copy without changing product order in the original totals.
4. Search the sorted copy for one present and one missing target, decoding both outcomes correctly.
5. Make a shallow grid copy, mutate a shared row element, and explain why both outer arrays observe it.
6. Make a row-by-row copy and prove that a later mutation no longer affects the original.
7. Handle a null row by either rejecting it clearly or treating it as no recorded days.
8. Add the workflow to `WarehouseArrayApplication` and keep the unit independently compilable.

Before coding, predict output for `{{2, 4, 3}, {5}, {1, 1}}`. Compile after each focused change and compare actual output with the prediction. Include one boundary check for an empty row or zero-length outer array.
