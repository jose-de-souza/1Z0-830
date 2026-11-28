[Index](../README.md) | Previous: [19 Try-With-Resources](../19-try-with-resources/unit-19.md) | Next: [21 Lists and ArrayList](../21-lists-and-arraylist/unit-21.md)

# Arrays

| | |
| --- | --- |
| Exam objective | Working with Arrays and Collections: create arrays, `List`, `Set`, `Map` and `Deque` collections, and add, remove, update, retrieve and sort their elements. This unit covers arrays. |
| Prerequisites | [Unit 7](../07-loops-labels-and-assertions/unit-07.md) (loops), [Unit 11](../11-classes-and-constructors/unit-11.md) (objects and references) and [Unit 18](../18-exception-basics/unit-18.md) (exceptions). |
| Study time | About 4 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1 hour for the lab. |

## Goal

After this unit you can say of any array declaration whether it compiles, and what the new array contains. You can follow code that passes arrays around, copies them and nests them, and say which changes are visible where. You can give the result of the methods of `java.util.Arrays` that the exam uses: `sort`, `binarySearch`, `equals`, `compare`, `mismatch`, `copyOf`, `copyOfRange`, `fill` and `toString`.

## First Mental Model

An array is a row of numbered boxes. All boxes have the same type, the numbers start at 0, and the number of boxes is fixed when the array is created. It never changes afterwards.

An array is an object. A variable of an array type holds a reference to it, like any variable of a class type. Everything Unit 11 said about references applies: assigning the variable copies the reference and not the boxes, `==` compares references, and a method that receives an array can change its boxes.

If the boxes have a reference type, each box holds a reference. An array of arrays is exactly that: a row of boxes, each of which refers to another row.

## Vocabulary

| Term | Meaning |
| --- | --- |
| element | One box of an array. |
| element type | The type of the boxes, written before the brackets: `int` in `int[]`. |
| index | The number of an element, from 0 to `length - 1`. |
| `length` | A final field of every array that holds the number of elements. It is not a method. |
| array initialiser | A list of values in braces: `{8, 3, 5}`. |
| multidimensional array | An array whose elements are arrays. |
| jagged array | A multidimensional array whose rows have different lengths. |
| shallow copy | A copy of the boxes only; where the boxes hold references, original and copy share the objects. |
| insertion point | The index at which a value would have to be inserted to keep a sorted array sorted. |
| `ArrayStoreException` | Thrown when an object is stored into an array whose real element type does not accept it. |

## Run This Unit

Open a terminal in this folder. The main example works with the stock of a warehouse: `WarehouseArrayService` has small operations on arrays, and `WarehouseArrayApplication` calls them.

```sh
javac --release 21 -Xlint:all -Werror WarehouseArrayService.java WarehouseArrayApplication.java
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

The [Worked Trace](#worked-trace) follows the twelve lines.

## Creating Arrays

**Rule: `new int[3]` creates an array of three elements, each with the default value of its type; the length is fixed from then on.**

`ArrayBasics.java`:

```java
int[] quantities = new int[3];
double[] prices = new double[2];
boolean[] flags = new boolean[2];
char[] letters = new char[2];
String[] names = new String[2];
```

The default values are those of fields (Unit 10): `0` for the whole-number types, `0.0` for `float` and `double`, `false` for `boolean`, the character with the code 0 for `char`, and `null` for every reference type. A new `String[2]` contains two `null` references and no strings.

The length may be any `int` expression, including 0. A negative length compiles and throws `NegativeArraySizeException`.

**Rule: an array initialiser lists the elements and gives the length; it may not be combined with a length in brackets.**

```java
int[] listed = {8, 3, 5};
int[] alsoListed = new int[] {8, 3, 5};
int[] empty = {};
```

The short form, braces alone, is allowed only in a declaration. Everywhere else, in an assignment, a `return` statement or an argument, the form with `new int[]` is required. A comma after the last value is allowed: `{8, 3, 5,}` has three elements.

Which declarations compile:

| Declaration | Compiles? | Why |
| --- | --- | --- |
| `int[] a = new int[3];` | Yes | |
| `int[] a = new int[] {1, 2};` | Yes | |
| `int[] a = {1, 2};` | Yes | |
| `int[] a = new int[];` | No | There is neither a length nor an initialiser. |
| `int[] a = new int[2] {1, 2};` | No | Both a length and an initialiser. |
| `int[] a; a = {1, 2};` | No | Braces alone outside a declaration. |
| `var a = {1, 2};` | No | `var` needs a type on the right: `var a = new int[] {1, 2};` |
| `int a[] = new int[3];` | Yes | The brackets may follow the name. |

**Rule: brackets after the type apply to every variable of the declaration; brackets after a name apply to that variable only.**

```java
int[] first, second;
int third[], fourth;
```

`first`, `second` and `third` are arrays. `fourth` is a plain `int`. The file proves it by assigning `first.length` to it.

Elements are read and written with an index in brackets. `length` is a field, without parentheses; the last element is at `length - 1`. An index below 0 or at `length` and above throws `ArrayIndexOutOfBoundsException` when the program runs. The compiler does not check indexes, not even constant ones.

```java
int[] sameArray = quantities;
sameArray[1] = 100;
System.out.println(quantities[1] + " " + (sameArray == quantities) + " " + (listed == alsoListed));
```

One array, two variables: the change is visible through both. `listed` and `alsoListed` have equal content and are still two objects, so `==` gives `false`.

The enhanced `for` loop reads each element into its variable. Assigning to that variable changes the variable and not the array.

```sh
javac --release 21 -Xlint:all -Werror ArrayBasics.java
java ArrayBasics
```

Expected output:

```text
[0, 0, 0] [0.0, 0.0] [false, false] 0 [null, null]
3 3 0
[7, 0, 9]
100 true false
1 1 int[]
16
```

`Arrays.toString` gives the readable form in brackets. Printing an array directly calls the `toString()` of `Object` and gives something like `[I@1b6d3586`, which no question expects you to predict, only to recognise.

## Arrays of Subtypes

**Rule: an array of a subtype can be assigned to a variable for an array of its supertype; the array keeps its real element type and checks every store against it.**

`ArrayTypes.java`:

```java
String[] names = {"KB-21", "MS-10"};
Object[] objects = names;
```

This compiles because `String` is a subtype of `Object`. There is still one array, and it is a `String[]`. Storing a string through `objects` is fine. Storing anything else compiles, since the variable says `Object[]`, and fails when it runs:

```java
try {
    objects[1] = Integer.valueOf(7);
} catch (ArrayStoreException problem) {
```

The cast back works by the rules of Unit 16: `(String[]) objects` succeeds, because the object is a `String[]`. An array that was created as `Object[]` cannot be cast to `String[]`, even when every element in it happens to be a string; that cast throws `ClassCastException`.

This applies to reference types only. An `int[]` is not a `long[]` and not an `Integer[]`; there is no conversion between arrays of primitives. Every array, an `int[]` included, is an `Object`.

```sh
javac --release 21 -Xlint:all -Werror ArrayTypes.java
java ArrayTypes
```

Expected output:

```text
true String[] true true
[CB-7, MS-10]
ArrayStoreException: java.lang.Integer
4
ClassCastException
true
```

## Arrays of Arrays

**Rule: a multidimensional array is an array whose elements are references to arrays; only the first length must be given when it is created.**

`JaggedArrays.java`:

```java
int[][] grid = new int[2][3];
```

This creates three objects: one array of two references, and two arrays of three `int` each. `grid.length` is 2, `grid[0].length` is 3.

With an initialiser, the rows can differ in length:

```java
int[][] aisles = {{8, 3}, {5}, {4, 2, 1}};
```

And the rows can be left out altogether:

```java
int[][] rows = new int[3][];
rows[0] = new int[2];
rows[2] = new int[] {7, 7, 7};
```

After the first line, `rows` holds three `null` references. `rows[1]` stays `null`, and `rows[1][0]` throws `NullPointerException`. The lengths are given from the left: `new int[3][]` is legal, `new int[][3]` is not.

Since a row is an object of its own, it can be shared:

```java
int[] firstRow = aisles[0];
firstRow[0] = 80;
aisles[1] = firstRow;
```

Now `aisles[0]` and `aisles[1]` refer to the same row.

```sh
javac --release 21 -Xlint:all -Werror JaggedArrays.java
java JaggedArrays
```

Expected output:

```text
[[0, 0, 0], [0, 0, 9]] 2 3
3 2 1 3
[null, null, null]
[[0, 0], null, [7, 7, 7]]
23
[[80, 3], [80, 3], [4, 2, 1]]
NullPointerException: row 1 was never created
```

`Arrays.deepToString` prints nested arrays. `Arrays.toString` on `aisles` would print three texts of the kind `[I@1b6d3586`.

## Sorting and Searching

**Rule: `Arrays.sort` sorts the array itself, in ascending natural order; for strings that is the order of the character codes: digits, then capital letters, then small letters.**

`SortAndSearch.java`:

```java
String[] codes = {"kb", "MS", "10", "Kb", "9", "KB"};
Arrays.sort(codes);
```

The result is `[10, 9, KB, Kb, MS, kb]`. Strings are compared character by character, so `"10"` comes before `"9"`, because `'1'` is less than `'9'`. Every capital letter comes before every small letter.

`sort` returns nothing and changes its argument. `Arrays.sort(part, 1, 4)` sorts the elements from index 1 up to, but not including, index 4. An array of a reference type can be sorted only if its elements can be compared (Unit 23); if one element is `null`, `sort` throws `NullPointerException`.

**Rule: `Arrays.binarySearch` needs a sorted array; it returns the index of the value, or, if the value is absent, the negative number `-(insertion point) - 1`.**

```java
int[] sorted = {10, 20, 30, 40};
```

| Search for | Found? | Insertion point | Result |
| --- | --- | --- | --- |
| 10 | yes, at index 0 | | 0 |
| 40 | yes, at index 3 | | 3 |
| 5 | no | 0 | -1 |
| 25 | no | 2 | -3 |
| 50 | no | 4 | -5 |

The `- 1` in the formula is there so that "absent, belongs at index 0" is not confused with "found at index 0". To get the insertion point back, compute `-result - 1`.

On an array that is not sorted, the result is undefined: the method does not throw, it returns some number. If the value occurs several times, any of its indexes may be returned.

```sh
javac --release 21 -Xlint:all -Werror SortAndSearch.java
java SortAndSearch
```

Expected output:

```text
[1, 3, 5, 8]
[10, 9, KB, Kb, MS, kb]
0 3
-1 -3 -5
25 belongs at index 2
[9, 3, 5, 7, 1]
```

## Comparing Arrays

**Rule: `==` and `equals` on arrays compare references; `Arrays.equals` compares length and elements.**

`CompareArrays.java`:

```java
int[] first = {1, 2, 3};
int[] second = {1, 2, 3};
System.out.println((first == second) + " " + first.equals(second) + " " + Arrays.equals(first, second));
```

Arrays do not override `equals`, so `first.equals(second)` is the `equals` of `Object`, which is `==`.

**Rule: `Arrays.compare` returns a negative number, zero or a positive number, like `compareTo`; `Arrays.mismatch` returns the first index at which two arrays differ, or -1.**

Both go through the arrays from the left.

| Arrays | `compare` | `mismatch` | Why |
| --- | --- | --- | --- |
| `{1, 2, 3}` and `{1, 2, 3}` | 0 | -1 | Equal. |
| `{1, 2}` and `{1, 2, 3}` | negative | 2 | One is the beginning of the other: the shorter is smaller, and they differ at the index where the shorter ends. |
| `{1, 9}` and `{1, 2, 3}` | positive | 1 | The first different pair decides; the lengths do not matter then. |
| `{1, 2, 3}` and `{1, 5}` | negative | 1 | 2 is less than 5. |

Only the sign of `compare` is specified. For `int` arrays you will see -1, 0 and 1; for strings the number is whatever `compareTo` gives, 32 for `"b"` against `"B"` in the file. With `compare`, `null` is smaller than any array. With `mismatch`, `null` throws `NullPointerException`.

For nested arrays, `Arrays.equals` compares the rows with `equals`, that is by reference. `Arrays.deepEquals` compares their contents.

```sh
javac --release 21 -Xlint:all -Werror CompareArrays.java
java CompareArrays
```

Expected output:

```text
false false true
0 -1 1 -1
32 -1
-1 1 2 0
false true
```

## Copying and Ranges

**Rule: every way of copying an array makes a shallow copy: a new array with the same element values; if the values are references, both arrays refer to the same objects.**

`CopyArrays.java` uses the four ways:

| Call | Result |
| --- | --- |
| `original.clone()` | A new array of the same type and length. |
| `Arrays.copyOf(original, newLength)` | A new array of the given length: cut off if shorter, filled with default values if longer. |
| `Arrays.copyOfRange(original, from, to)` | The elements from `from` up to, not including, `to`. `to` may be past the end; the rest is filled with default values. `from` may not be past the end. |
| `System.arraycopy(source, sourceIndex, target, targetIndex, count)` | Copies into an existing array. Throws if either array is too short. |

```java
int[] numbers = {10, 20, 30, 40, 50};
System.out.println(Arrays.toString(Arrays.copyOfRange(numbers, 1, 3)) + " "
        + Arrays.toString(Arrays.copyOfRange(numbers, 3, 7)) + " "
        + Arrays.toString(Arrays.copyOfRange(numbers, 5, 5)));
```

The three results are `[20, 30]`, `[40, 50, 0, 0]` and the empty array. In every range of the Java library the start is included and the end is not.

For an `int[]`, a copy is independent of the original. For an array of references it is independent only one level deep:

```java
int[][] aisles = {{8, 3}, {5}};
int[][] shallow = Arrays.copyOf(aisles, aisles.length);
shallow[0][0] = 99;
shallow[1] = new int[] {7};
```

`shallow[0]` and `aisles[0]` are the same row, so the 99 shows in the original. The assignment to `shallow[1]` replaces a reference in the copy only, and the original keeps its row `{5}`.

`Arrays.fill(array, value)` puts one value into every element.

```sh
javac --release 21 -Xlint:all -Werror CopyArrays.java
java CopyArrays
```

Expected output:

```text
[8, 3, 5] [80, 3, 5]
[8, 3] [8, 3, 5, 0, 0] [a, null]
[20, 30] [40, 50, 0, 0] []
[0, 0, 10, 20, 30]
[2, 2, 2, 2]
KB-21 false true
[[99, 3], [5]]
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a length and an initialiser together.**

```java
int[] quantities = new int[3] {8, 3, 5};
```

```text
error: array creation with both dimension expression and initialization is illegal
```

Fix: `new int[] {8, 3, 5}`.

**Trap 2: `length` with parentheses.**

```java
System.out.println(quantities.length() + Arrays.toString(quantities));
```

```text
error: cannot find symbol
  symbol:   method length()
```

An array has the field `length`, a `String` has the method `length()`, and a collection has `size()`. Fix: `quantities.length`.

**Trap 3: a loop that runs to `length` inclusive.**

```java
for (int index = 0; index <= quantities.length; index++) {
    System.out.println(quantities[index]);
}
```

Prints the three elements and then throws `ArrayIndexOutOfBoundsException`. Fix: `<`.

**Trap 4: `equals` on an array.**

```java
int[] first = {8, 3, 5};
int[] second = {8, 3, 5};
System.out.println(first.equals(second) + " " + Arrays.toString(first));
```

Prints `false`. Fix: `Arrays.equals(first, second)`.

**Trap 5: storing through a supertype array.**

```java
Object[] labels = new String[2];
labels[0] = "KB-21";
labels[1] = 21;
```

Compiles, and throws `ArrayStoreException` at the third line. Fix: `new Object[2]`, if both kinds are wanted.

**Trap 6: `binarySearch` on an array that is not sorted.**

```java
int[] quantities = {30, 10, 20};
System.out.println(Arrays.binarySearch(quantities, 30));
```

Prints `-4`, although 30 is in the array. No exception warns you. Fix: sort first; then the result is 2.

**Trap 7: brackets after the name.**

```java
int quantities[], reserved;
quantities = new int[2];
reserved = new int[2];
```

```text
error: incompatible types: int[] cannot be converted to int
```

`reserved` is an `int`. Fix: `int[] quantities, reserved;`.

**Trap 8: `Arrays.equals` on nested arrays.**

```java
int[][] first = {{8, 3}, {5}};
int[][] second = {{8, 3}, {5}};
System.out.println(Arrays.equals(first, second));
```

Prints `false`: the rows are different objects. Fix: `Arrays.deepEquals`.

**Trap 9: braces alone in an assignment.**

```java
int[] quantities;
quantities = {8, 3, 5};
```

```text
error: illegal start of expression
```

Fix: `quantities = new int[] {8, 3, 5};`.

## Worked Trace

`WarehouseArrayApplication.java` starts with four codes, one of them twice:

```java
String[] receivingSkus = {"MS-10", "KB-21", "CB-7", "KB-21"};
String[] sortedSkus = service.sortedSkuCopy(receivingSkus);
```

The service copies before it sorts, so the caller's array keeps its order:

```java
public String[] sortedSkuCopy(String[] skus) {
    String[] sorted = Arrays.copyOf(skus, skus.length);
    Arrays.sort(sorted);
    return sorted;
}
```

| Line of output | How it comes about |
| --- | --- |
| `Receiving: [MS-10, KB-21, CB-7, KB-21]` | The original, untouched by the sort of the copy. |
| `Sorted copy: [CB-7, KB-21, KB-21, MS-10]` | `C` before `K` before `M`. |
| `Search KB-21: 1` | The value is at the indexes 1 and 2. The search looks at index 1 first and stops. With duplicates, which index you get is not specified. |
| `Insert HD-5 at: 1` | `binarySearch` gives -2, because `HD-5` belongs between `CB-7` and `KB-21`, at index 1. The service turns the result into `-(-2) - 1`. |
| `Expanded: [8, 3, 5, 0, 0]` | `Arrays.copyOf` with a larger length fills up with 0. |
| `Thresholds: [2, 2, 2, 2]` | `new int[4]`, then `Arrays.fill`. |
| `Aisles: [[8, 3], [5], [4, 2, 1]]` | `Arrays.deepToString` on a jagged array. |
| `Total units: 23` | Two nested enhanced `for` loops; the inner one runs as often as each row is long. |
| `Shallow row shared: true` | `Arrays.copyOf` on the outer array copies three references; the rows are shared. |
| `Nested equals/deep: false/true` | `Arrays.equals` compares the rows by reference, `Arrays.deepEquals` by content. |
| `Rejected store: Integer into String[]` | A `String[]` behind an `Object[]` variable refuses an `Integer`: `ArrayStoreException`. |
| `Rejected index: 3` | `quantities[quantities.length]` is one past the end. |

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Arrays and Collections)

```java
public class Q01 {
    public static void main(String[] args) {
        int[] counts = new int[3];
        String[] names = new String[2];
        boolean[] flags = new boolean[1];
        double[] prices = new double[1];
        counts[1]++;
        System.out.println(counts[0] + counts[1] + " " + names[0] + names.length + " " + flags[0] + " " + prices[0]);
    }
}
```

- [ ] A. `1 null2 false 0.0`
- [ ] B. `01 null2 false 0.0`
- [ ] C. `1 2 false 0.0`
- [ ] D. `1 null2 false 0`
- [ ] E. A `NullPointerException`

<details><summary>Show answer</summary>

A. All three counters start at 0; `counts[1]++` makes the second one 1, and 0 + 1 is added as numbers, because no string stands before them. `names[0]` is `null`, which concatenation turns into the text `null`; `names.length` is 2. The defaults for `boolean` and `double` are `false` and `0.0`. B concatenates the two numbers. C takes the default of a `String` element for an empty string. D prints a `double` like an `int`. E is wrong because nothing is called on the `null`.

[Read more](#creating-arrays)
</details>

<br>

2. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Arrays;

public class Q02 {
    static void restock(int[] stock) {
        stock[0] = 50;
        stock = new int[] {7, 7, 7};
        stock[1] = 60;
    }

    public static void main(String[] args) {
        int[] shelf = {1, 2, 3};
        int[] same = shelf;
        restock(shelf);
        same[2] = 30;
        System.out.println(Arrays.toString(shelf) + " " + (same == shelf));
    }
}
```

- [ ] A. `[50, 2, 30] true`
- [ ] B. `[50, 60, 30] true`
- [ ] C. `[7, 60, 7] false`
- [ ] D. `[1, 2, 30] true`
- [ ] E. `[50, 2, 3] true`

<details><summary>Show answer</summary>

A. The method receives a copy of the reference. `stock[0] = 50` changes the caller's array. The next line points the parameter at a new array, so the 60 goes into that one and is lost when the method ends. `same` and `shelf` refer to one array, so the 30 is visible through `shelf`. B writes the 60 into the caller's array. C lets the method replace the caller's array. D thinks the method cannot change the array at all. E treats `same` as a copy.

[Read more](#creating-arrays)
</details>

<br>

3. Choose three. Which lines do not compile? (Objective: Working with Arrays and Collections)

```java
public class Q03 {
    public static void main(String[] args) {
        int[] a = new int[0];
        int[] b = new int[];
        int[] c = {1, 2, };
        int[] d = new int[2] {1, 2};
        int e[] = new int[] {};
        int[][] f = new int[][3];
        int[][] g = new int[3][];
        System.out.println(a.length + c.length + e.length + g.length);
    }
}
```

- [ ] A. `int[] b = new int[];`
- [ ] B. `int[] c = {1, 2, };`
- [ ] C. `int[] d = new int[2] {1, 2};`
- [ ] D. `int e[] = new int[] {};`
- [ ] E. `int[][] f = new int[][3];`
- [ ] F. `int[][] g = new int[3][];`

<details><summary>Show answer</summary>

A, C and E. A gives neither a length nor an initialiser. C gives both. E gives the second length without the first; the lengths must be given from the left. B compiles: a comma after the last value is allowed. D compiles: brackets after the name, and an empty initialiser. F compiles: three rows that are `null` for now.

[Read more](#creating-arrays)
</details>

<br>

4. What is the result? (Objective: Working with Arrays and Collections)

```java
public class Q04 {
    public static void main(String[] args) {
        int[][] grid = new int[3][];
        grid[0] = new int[2];
        grid[1] = new int[] {4, 5, 6};
        System.out.println(grid.length + " " + grid[0][1] + " " + grid[1].length);
        System.out.println(grid[2].length);
    }
}
```

- [ ] A. `3 0 3`, then `0`
- [ ] B. `3 0 3`, then a `NullPointerException`
- [ ] C. `3 0 3`, then an `ArrayIndexOutOfBoundsException`
- [ ] D. `2 0 3`, then a `NullPointerException`
- [ ] E. It does not compile, because the second length is missing.

<details><summary>Show answer</summary>

B. `new int[3][]` creates three references that are `null`. Two of them are given rows; `grid[2]` is not, and reading its `length` throws `NullPointerException`. A assumes an empty row. C is wrong because index 2 exists in the outer array. D counts only the rows that were created. E is wrong: only the first length is required.

[Read more](#arrays-of-arrays)
</details>

<br>

5. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Arrays;

public class Q05 {
    public static void main(String[] args) {
        String[] codes = {"b2", "B1", "a10", "A", "10", "2"};
        Arrays.sort(codes);
        System.out.println(Arrays.toString(codes) + " " + Arrays.binarySearch(codes, "B1")
                + " " + Arrays.binarySearch(codes, "C"));
    }
}
```

- [ ] A. `[10, 2, A, B1, a10, b2] 3 -5`
- [ ] B. `[2, 10, A, B1, a10, b2] 3 -5`
- [ ] C. `[10, 2, A, a10, B1, b2] 4 -6`
- [ ] D. `[10, 2, A, B1, a10, b2] 3 -4`
- [ ] E. `[A, B1, a10, b2, 10, 2] 1 -3`

<details><summary>Show answer</summary>

A. Digits come before capital letters, capital letters before small letters. `"10"` is before `"2"` because `'1'` is less than `'2'`. `B1` is at index 3. `"C"` would belong after `B1` and before `a10`, at index 4, so the result is -4 - 1. B sorts the digits as numbers. C ignores case. D forgets the `- 1`. E puts letters before digits.

[Read more](#sorting-and-searching)
</details>

<br>

6. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Arrays;

public class Q06 {
    public static void main(String[] args) {
        int[] a = {1, 2, 3};
        int[] b = {1, 2, 3, 0};
        int[] c = {1, 3};
        System.out.println(Arrays.compare(a, b) + " " + Arrays.compare(c, a) + " " + Arrays.compare(a, a.clone())
                + " " + Arrays.mismatch(a, b) + " " + Arrays.mismatch(a, c) + " " + Arrays.mismatch(a, a));
    }
}
```

- [ ] A. `-1 1 0 3 1 -1`
- [ ] B. `-1 -1 0 3 1 -1`
- [ ] C. `-1 1 0 -1 1 0`
- [ ] D. `0 1 0 3 1 -1`
- [ ] E. `-1 1 0 3 1 0`

<details><summary>Show answer</summary>

A. `a` is the beginning of `b`, so `a` is smaller: -1, and they differ at index 3, where `a` ends. `c` against `a`: the pair at index 1 is 3 against 2, so `c` is larger although it is shorter: 1. A clone is equal: 0. `a` against `c` differs at index 1. An array against itself has no mismatch: -1. B lets the shorter array be the smaller one in every case. C and E use 0 for "no mismatch"; index 0 would mean that the first elements differ. D ignores the extra element of `b`.

[Read more](#comparing-arrays)
</details>

<br>

7. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Arrays;

public class Q07 {
    public static void main(String[] args) {
        int[][] original = {{1, 2}, {3, 4}};
        int[][] copy = original.clone();
        copy[0][0] = 9;
        copy[1] = new int[] {7, 8};
        int[] part = Arrays.copyOfRange(new int[] {10, 20, 30}, 1, 5);
        System.out.println(Arrays.deepToString(original) + " " + Arrays.toString(part));
    }
}
```

- [ ] A. `[[9, 2], [3, 4]] [20, 30, 0, 0]`
- [ ] B. `[[1, 2], [3, 4]] [20, 30, 0, 0]`
- [ ] C. `[[9, 2], [7, 8]] [20, 30, 0, 0]`
- [ ] D. `[[9, 2], [3, 4]] [20, 30]`
- [ ] E. `[[9, 2], [3, 4]]`, then an `ArrayIndexOutOfBoundsException`

<details><summary>Show answer</summary>

A. `clone()` copies the two references of the outer array. `copy[0]` is the same row as `original[0]`, so the 9 shows in the original. `copy[1] = ...` replaces a reference in the copy only. `copyOfRange(..., 1, 5)` has the length 4; the end may lie past the end of the source, and the missing elements are 0. B takes the clone for a deep copy. C lets the copy's new row appear in the original. D and E are wrong about a range that ends past the array.

[Read more](#copying-and-ranges)
</details>

<br>

8. What is the result? (Objective: Working with Arrays and Collections)

```java
public class Q08 {
    public static void main(String[] args) {
        Integer[] numbers = {1, 2};
        Number[] wider = numbers;
        Object[] widest = wider;
        widest[0] = 5;
        System.out.println(numbers[0] + " " + (widest == numbers));
        wider[1] = 2.5;
        System.out.println(numbers[1]);
    }
}
```

- [ ] A. `5 true`, then `2.5`
- [ ] B. `5 true`, then an `ArrayStoreException`
- [ ] C. `5 true`, then a `ClassCastException`
- [ ] D. It does not compile, because of `wider[1] = 2.5;`.
- [ ] E. An `ArrayStoreException`, and nothing is printed

<details><summary>Show answer</summary>

B. There is one array, an `Integer[]`, behind three variables. `widest[0] = 5` boxes 5 to an `Integer`, which the array accepts. `wider[1] = 2.5` compiles, because a `Double` is a `Number`, and the array rejects it when the program runs. A forgets the check. C names the wrong exception: no cast is involved. D is wrong because the compiler sees only `Number[]`. E is wrong because the first store is legal.

[Read more](#arrays-of-subtypes)
</details>

<br>

9. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Arrays;

public class Q09 {
    public static void main(String[] args) {
        String[][] a = {{"x"}, {"y", "z"}};
        String[][] b = {{"x"}, {"y", "z"}};
        String[][] c = a.clone();
        System.out.println((a == c) + " " + a.equals(c) + " " + Arrays.equals(a, b) + " " + Arrays.equals(a, c)
                + " " + Arrays.deepEquals(a, b) + " " + (a[1] == c[1]));
    }
}
```

- [ ] A. `false false false true true true`
- [ ] B. `false false true true true true`
- [ ] C. `false true false true true true`
- [ ] D. `false false false false true false`
- [ ] E. `true true false true true true`

<details><summary>Show answer</summary>

A. `c` is a new outer array, so `==` and `equals` are both `false`. `Arrays.equals(a, b)` compares rows by reference, and `a` and `b` have different rows: `false`. `a` and `c` share their rows, so `Arrays.equals(a, c)` is `true`. `deepEquals` compares content: `true`. `a[1]` and `c[1]` are the same row. B lets `Arrays.equals` look into the rows. C thinks arrays override `equals`. D takes the clone for a deep copy. E takes the clone for the same object.

[Read more](#comparing-arrays)
</details>

<br>

10. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Arrays;

public class Q10 {
    public static void main(String[] args) {
        int[] values = {1, 2, 3, 4};
        for (int value : values) {
            value = value * 10;
        }
        int index = 0;
        values[index++] = values[index] + 5;
        values[index] = index++;
        System.out.println(Arrays.toString(values) + " " + index);
    }
}
```

- [ ] A. `[7, 1, 3, 4] 2`
- [ ] B. `[70, 10, 30, 40] 2`
- [ ] C. `[6, 1, 3, 4] 2`
- [ ] D. `[1, 7, 3, 4] 2`
- [ ] E. `[7, 2, 3, 4] 2`

<details><summary>Show answer</summary>

A. The loop assigns to its own variable and leaves the array as it was. In `values[index++] = values[index] + 5`, the left side is evaluated first: the target is element 0, and `index` becomes 1. The right side then reads element 1, which is 2, and adds 5. In `values[index] = index++`, the target is element 1, the value is the old `index`, 1, and `index` becomes 2. B lets the loop change the array. C reads element 0 on the right. D takes the incremented index as the target. E stores the new value of `index`.

[Read more](#creating-arrays)
</details>

## Practice Lab

Write `StockShelf.java` in a folder of your own: one class with a `main` method and three static methods.

1. `static int[] sortedCopy(int[] quantities)` returns a sorted copy and leaves its argument unchanged.
2. `static int[] insert(int[] sorted, int quantity)` returns a new array, one longer, with the quantity at its sorted position. Find the position with `Arrays.binarySearch`; it must work whether or not the quantity is already there. Copy the two parts with `System.arraycopy`.
3. `static int total(int[][] aisles)` adds up all quantities. A row may be `null` and counts as empty.
4. In `main`, start with `{8, 3, 5, 1}`. Print the original and its sorted copy on one line.
5. Insert 4, then 9, then 0, each into the result of the step before. Print the array after the first insertion and after the last.
6. Print the result of `binarySearch` for 5 and for 6 in the final array.
7. Create an `int[3][]`. Row 0 is the original array itself; row 2 is the range from index 1 to 3 of the sorted copy; row 1 stays empty. Print it with `Arrays.deepToString`, and the total.
8. Now set element 0 of the original array to 80. Print element 0 of row 0, element 3 of the sorted copy, and the `mismatch` between the old sorted copy and a new sorted copy of the changed original.
9. Write down the six lines you expect before you run it with `java StockShelf.java`.
10. Replace `sortedCopy` by a version that sorts its argument directly and returns it. Which lines of the output change, and why?

Try it before you open the model solution in [`solution/StockShelf.java`](solution/StockShelf.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 21](../21-lists-and-arraylist/unit-21.md) introduces `List`, which holds a sequence like an array and can grow and shrink.
