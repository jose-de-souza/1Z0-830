[Index](../README.md) | Previous: [20 Arrays](../20-arrays/unit-20.md) | Next: [22 Collections Overview](../22-collections-overview/unit-22.md)

# Lists and ArrayList

| | |
| --- | --- |
| Exam objective | Working with Arrays and Collections: create arrays, `List`, `Set`, `Map` and `Deque` collections, and add, remove, update, retrieve and sort their elements. This unit covers `List`. |
| Prerequisites | [Unit 20](../20-arrays/unit-20.md) (arrays), [Unit 3](../03-strings-text-blocks-and-wrappers/unit-03.md) (wrapper classes and boxing) and [Unit 9](../09-methods-and-parameter-passing/unit-09.md) (overloads). |
| Study time | About 4.5 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can create a list in each of the usual ways and say whether it can be changed afterwards. You can follow a sequence of `add`, `set` and `remove` calls and give the content of the list after each. You can say which `remove` method a call selects, what a `subList` or an `Arrays.asList` shares with its source, and which loops may remove elements safely.

## First Mental Model

A list is a row of elements with positions, like an array: the first element has index 0, duplicates are allowed, and the order is the order in which you put the elements in. The difference is that a list has no fixed length. Adding an element makes it longer, and removing one closes the gap: every element behind it moves one position forward.

`List` is an interface. It says what a list can do. `ArrayList` is the class you will use most; it keeps the elements in an array inside and replaces that array by a larger one when it is full. You never see that array.

Not every `List` object allows every operation. Some lists are fixed. They have all the methods of the interface, and the methods that would change them throw an exception. A large part of this unit is knowing which list is of which kind.

## Vocabulary

| Term | Meaning |
| --- | --- |
| `List<E>` | The interface for a sequence of elements of type `E` with positions. |
| `ArrayList<E>` | The resizable implementation of `List`. |
| type argument | The type in angle brackets: `String` in `List<String>`. It must be a reference type. |
| diamond | Empty angle brackets, `<>`: the compiler fills in the type argument from the left side. |
| size | The number of elements in a list, from `size()`. |
| unmodifiable list | A list whose changing methods throw `UnsupportedOperationException`. |
| view | A list that has no elements of its own and shows the elements of another list or of an array. |
| iterator | An object that hands out the elements of a collection one after the other. |
| `ConcurrentModificationException` | Thrown by an iterator that notices that its list was changed behind its back. |

## Run This Unit

Open a terminal in this folder. The main example is a shopping cart: `ShoppingCartService` wraps an `ArrayList` of product codes, and `ShoppingCartApplication` edits it and then shows three lists of other kinds.

```sh
javac --release 21 -Xlint:all -Werror ShoppingCartService.java ShoppingCartApplication.java
java ShoppingCartApplication
```

Expected output:

```text
Replaced: MS-10
Removed value/index: true/HD-5
Cart: [CB-7, KB-21]
Discontinued removed: 1 -> [CB-7]
Array-backed: [X, Y]
Sublist cleared: [A, D]
List.of mutation rejected
```

The [Worked Trace](#worked-trace) follows the seven lines.

## Creating Lists

**Rule: the type argument of a list must be a reference type; for numbers you use the wrapper class, and boxing does the rest.**

`ListCreation.java`:

```java
List<String> empty = new ArrayList<>();
ArrayList<String> withCapacity = new ArrayList<>(100);
List<String> fixed = List.of("KB-21", "MS-10");
List<String> copy = new ArrayList<>(fixed);
List<String> fromArray = Arrays.asList("CB-7", "HD-5");
```

- `new ArrayList<>()` is an empty list that can grow.
- `new ArrayList<>(100)` is also empty. The number is a capacity, a hint for the array inside, and `size()` is still 0. This is unlike `new int[100]`, which has a hundred elements.
- `new ArrayList<>(fixed)` copies the elements of another collection into a new, independent list.
- `List.of(...)` and `Arrays.asList(...)` create fixed lists, described [below](#lists-that-cannot-change).

The variable is usually declared as `List`, the interface, and the object created as `ArrayList`. `List` itself cannot be created with `new`.

A list of numbers:

```java
List<Integer> quantities = new ArrayList<>();
quantities.add(8);
quantities.add(Integer.valueOf(3));
int first = quantities.get(0);
```

`List<int>` does not compile. `add(8)` boxes the `int`, and assigning `get(0)` to an `int` unboxes it. Unboxing a `null` element throws `NullPointerException`.

With `var`, be careful where the type argument stands:

```java
var inferred = new ArrayList<String>();
var objects = new ArrayList<>();
```

The first is an `ArrayList<String>`. In the second, the diamond has nothing on the left to learn from, so the compiler chooses `Object`: the list accepts anything, and `get` returns `Object`.

```sh
javac --release 21 -Xlint:all -Werror ListCreation.java
java ListCreation
```

Expected output:

```text
[] 0 0 true
[KB-21, MS-10] [KB-21, MS-10] [CB-7, HD-5]
2 3
11
5 [KB-21, 21]
```

A list prints its elements in brackets by itself; no helper like `Arrays.toString` is needed.

## Adding, Reading and Replacing

**Rule: `add(element)` appends, `add(index, element)` inserts and moves the rest back, `set(index, element)` replaces and returns the old element; only `add` may use the index `size()`.**

`ListEditing.java`:

```java
List<String> cart = new ArrayList<>();
System.out.println(cart.add("KB-21") + " " + cart.add("MS-10") + " " + cart.add("KB-21"));
cart.add(1, "CB-7");
cart.add(cart.size(), "HD-5");
```

| Method | Returns | Legal indexes |
| --- | --- | --- |
| `add(E)` | `true`, always, for a list | |
| `add(int, E)` | nothing | 0 to `size()` inclusive |
| `get(int)` | the element | 0 to `size() - 1` |
| `set(int, E)` | the element that was replaced | 0 to `size() - 1` |
| `size()` | the number of elements | |
| `isEmpty()` | `true` when the size is 0 | |
| `contains(Object)` | whether an equal element exists | |
| `indexOf(Object)`, `lastIndexOf(Object)` | the first or last position of an equal element, or -1 | |

An illegal index throws `IndexOutOfBoundsException`. `set` cannot make a list longer: on an empty list, `set(0, x)` throws.

`contains`, `indexOf` and `remove(Object)` find elements with `equals`. For strings and wrapper objects that means by content.

*Since Java 21*, a list also has methods for its two ends, from the interface `SequencedCollection`:

```java
System.out.println(cart.getFirst() + " " + cart.getLast() + " " + cart.reversed());
cart.addFirst("A-1");
System.out.println(cart.removeLast() + " " + cart);
```

`getFirst`, `getLast`, `removeFirst` and `removeLast` throw `NoSuchElementException` on an empty list. `reversed()` returns a view in the opposite order; it does not change the list.

```sh
javac --release 21 -Xlint:all -Werror ListEditing.java
java ListEditing
```

Expected output:

```text
true true true
[KB-21, CB-7, MS-10, KB-21, HD-5]
MS-10 [KB-21, CB-7, USB-3, KB-21, HD-5] 5
KB-21 true 0 3 -1
KB-21 HD-5 [HD-5, KB-21, USB-3, CB-7, KB-21]
HD-5 [A-1, KB-21, CB-7, USB-3, KB-21]
Index 5 out of bounds for length 5
Index 5 out of bounds for length 5
```

## The remove Overloads

**Rule: `remove(int)` removes the element at a position and returns it; `remove(Object)` removes the first element that equals the argument and returns whether there was one. An `int` argument always selects `remove(int)`.**

`RemoveOverloads.java`, first with strings, where no confusion is possible:

```java
List<String> cart = new ArrayList<>(List.of("KB-21", "MS-10", "KB-21", "CB-7"));
System.out.println(cart.remove("KB-21") + " " + cart.remove("none") + " " + cart);
System.out.println(cart.remove(0) + " " + cart);
```

Only the first `KB-21` is removed. Removing a value that is absent returns `false` and throws nothing.

Now a list of `Integer`:

```java
List<Integer> quantities = new ArrayList<>(List.of(30, 10, 2, 1));
quantities.remove(1);
System.out.println(quantities);
quantities.remove(Integer.valueOf(1));
System.out.println(quantities);
```

`remove(1)` removes the element at index 1, which is the 10. The compiler prefers a method that fits without boxing (Unit 9), and `remove(int)` fits an `int` exactly. To remove the value 1, pass an `Integer`. A `short`, `byte` or `char` argument is widened to `int` and also selects the index version.

Removing by index with a number that is no valid index throws `IndexOutOfBoundsException`; that is how this mistake usually shows itself.

Three methods remove several elements at once:

| Method | Effect |
| --- | --- |
| `removeAll(collection)` | Removes every element that the other collection contains, all occurrences. |
| `retainAll(collection)` | Keeps only the elements that the other collection contains. |
| `clear()` | Removes everything. |

```sh
javac --release 21 -Xlint:all -Werror RemoveOverloads.java
java RemoveOverloads
```

Expected output:

```text
true false [MS-10, KB-21, CB-7]
MS-10 [KB-21, CB-7]
[30, 2, 1]
[30, 2]
[30]
[a, c, d]
[c, d]
[] true
```

## Lists That Cannot Change

**Rule: `List.of` and `List.copyOf` give lists that reject every change and every `null`; `Arrays.asList` gives a list of fixed size that allows `set` and writes through to its array.**

| Created by | `set` | `add`, `remove` | `null` elements | Connected to its source? |
| --- | --- | --- | --- | --- |
| `new ArrayList<>(...)` | yes | yes | allowed | No, it is a copy. |
| `Arrays.asList(array)` | yes | `UnsupportedOperationException` | allowed | Yes, in both directions: list and array are the same storage. |
| `List.of(...)` | `UnsupportedOperationException` | `UnsupportedOperationException` | `NullPointerException` when created | No. |
| `List.copyOf(collection)` | `UnsupportedOperationException` | `UnsupportedOperationException` | `NullPointerException` when created | No, it is a snapshot. |
| `Collections.unmodifiableList(list)` | `UnsupportedOperationException` | `UnsupportedOperationException` | as the list behind it | Yes: it is a read-only view, and changes to the list behind it show through. |

`FixedLists.java` tries the three operations on each kind:

```java
String[] array = {"A", "B"};
List<String> backed = Arrays.asList(array);
System.out.println(attempt(backed, "set") + ", " + attempt(backed, "add") + ", " + attempt(backed, "remove"));
array[1] = "written to the array";
System.out.println(backed + " " + array[0]);
```

The `set` through the list changed `array[0]`, and the assignment to `array[1]` changed the list.

The difference between a view and a snapshot:

```java
List<String> source = new ArrayList<>(List.of("A", "B"));
List<String> view = Collections.unmodifiableList(source);
List<String> snapshot = List.copyOf(source);
source.add("C");
System.out.println(view + " " + snapshot);
```

The view shows three elements, the snapshot two. "Unmodifiable" says that you cannot change the list through this reference. It does not say that the content never changes.

All of this compiles. The compiler sees a `List`, and `List` has `add`. The failures come when the program runs. The usual way out is the copy: `new ArrayList<>(List.of(...))` is an ordinary list with the same elements.

The lists from `List.of` dislike `null` so much that even `contains(null)` throws `NullPointerException`.

```sh
javac --release 21 -Xlint:all -Werror FixedLists.java
java FixedLists
```

Expected output:

```text
set ok, add rejected, remove rejected
[changed, written to the array] changed
set rejected, add rejected, remove rejected
set rejected, add rejected
[A, B, C] [A, B]
[A, null] true
List.of rejects null
List.of rejects even the question
```

## Arrays and Sublists

**Rule: `toArray` copies the elements into a new array; `subList(from, to)` copies nothing and returns a view of a part of the list.**

`ListViews.java`:

```java
Object[] objects = stock.toArray();
String[] strings = stock.toArray(new String[0]);
strings[0] = "changed in the array";
```

`toArray()` without an argument always returns `Object[]`. To get a `String[]`, pass an array of the wanted type; an empty one is enough. The array is independent of the list.

`subList` is the opposite:

```java
List<String> middle = stock.subList(1, 4);
middle.set(0, "b");
middle.remove("C");
System.out.println(stock);
middle.clear();
System.out.println(stock);
```

The range is from index 1 up to, not including, index 4, as with `Arrays.copyOfRange`. Every change through `middle` is a change of `stock`; `middle.clear()` removes that range from `stock`. In the other direction there is a limit: after the size of the original list has been changed directly, the view is unusable, and its methods throw `ConcurrentModificationException`.

One more property of `Arrays.asList`: it needs an array of objects.

```java
Integer[] boxes = {3, 1, 2};
List<Integer> backed = Arrays.asList(boxes);
int[] primitives = {3, 1, 2};
List<int[]> oneElement = Arrays.asList(primitives);
```

For an `int[]` the result is a list with a single element, the array itself.

```sh
javac --release 21 -Xlint:all -Werror ListViews.java
java ListViews
```

Expected output:

```text
5 5 A
[B, C, D] 3
[A, b, D, E]
[A, E]
the view is no longer usable
3 1
```

## Removing While Iterating

**Rule: a list may not be changed in size inside an enhanced `for` loop over it; removing during a loop is done through the iterator, or with `removeIf`.**

The enhanced `for` loop uses an iterator behind the scenes. `IterateAndRemove.java`:

```java
for (String sku : cart) {
    if (sku.startsWith("OLD")) {
        cart.remove(sku);
    }
}
```

The removal itself succeeds. The exception comes one step later, when the iterator is asked for the next element and notices that the list has changed: `ConcurrentModificationException`. The name has nothing to do with threads here.

The check happens in `next()`, and that leaves a hole: if the removal happens while the loop is at the second-to-last element, the list has become one shorter, the iterator believes it has reached the end, and the loop stops without an exception and without visiting the last element. Question 6 of the quiz is built on that.

The two correct ways:

```java
Iterator<String> iterator = cart.iterator();
while (iterator.hasNext()) {
    if (iterator.next().startsWith("OLD")) {
        iterator.remove();
    }
}
```

```java
boolean changed = cart.removeIf(sku -> sku.startsWith("OLD"));
```

`iterator.remove()` removes the element that `next()` returned last. The argument of `removeIf` is a lambda expression: read `sku -> sku.startsWith("OLD")` as "for an element `sku`, the answer is whether it starts with `OLD`". Unit 26 explains lambdas. `removeIf` returns whether anything was removed.

A loop with an index throws nothing, and has a mistake of its own:

```java
for (int index = 0; index < cart.size(); index++) {
    if (cart.get(index).startsWith("OLD")) {
        cart.remove(index);
    }
}
```

After a removal, the next element moves into the current position, and `index++` steps over it. Of two neighbours that should go, the second stays.

```sh
javac --release 21 -Xlint:all -Werror IterateAndRemove.java
java IterateAndRemove
```

Expected output:

```text
ConcurrentModificationException, list is now [KB-21, MS-10, OLD-2]
[KB-21, MS-10]
true [KB-21, MS-10]
[KB-21, OLD-2, MS-10]
```

## Sorting and Comparing Lists

**Rule: `Collections.sort(list)` and `list.sort(null)` sort the list itself in natural order; two lists are equal when they have equal elements in the same order, whatever their classes.**

`SortAndEquals.java`:

```java
List<Integer> quantities = new ArrayList<>(List.of(8, 3, 5));
quantities.sort(null);
System.out.println(quantities + " " + Collections.binarySearch(quantities, 5)
        + " " + Collections.binarySearch(quantities, 4));
Collections.reverse(quantities);
```

The order is the natural order of Unit 20: numbers by value, strings by character codes. `Collections.binarySearch` follows the rules of `Arrays.binarySearch`, including the negative result. `Collections.reverse` turns the list around; it does not sort. Sorting in another order needs a `Comparator`, the subject of Unit 23. A fixed list cannot be sorted: `Collections.sort(List.of(...))` throws `UnsupportedOperationException`.

```java
List<String> first = new ArrayList<>(List.of("A", "B"));
List<String> second = List.of("A", "B");
List<String> third = Arrays.asList("B", "A");
System.out.println(first.equals(second) + " " + (first == second) + " " + first.equals(third)
        + " " + (first.hashCode() == second.hashCode()));
```

Unlike arrays, lists override `equals`. An `ArrayList` and a list from `List.of` with the same elements in the same order are equal. The same elements in another order are not.

```sh
javac --release 21 -Xlint:all -Werror SortAndEquals.java
java SortAndEquals
```

Expected output:

```text
[10, 9, MS, kb]
[3, 5, 8] 1 -2
[8, 5, 3]
true false false true
an immutable list cannot be sorted
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a primitive type as type argument.**

```java
List<int> quantities = new ArrayList<>();
```

```text
error: unexpected type
  required: reference
  found:    int
```

Fix: `List<Integer>`.

**Trap 2: `remove` with an `int` on a list of numbers.**

```java
List<Integer> quantities = new ArrayList<>(List.of(5, 10, 20));
quantities.remove(10);
```

Throws `IndexOutOfBoundsException`: there is no index 10. Fix: `quantities.remove(Integer.valueOf(10))`.

**Trap 3: adding to a list from `List.of`.**

```java
List<String> cart = List.of("KB-21", "MS-10");
cart.add("CB-7");
```

Compiles, and throws `UnsupportedOperationException`. Fix: `new ArrayList<>(List.of(...))`.

**Trap 4: `Arrays.asList` allows half of the changes.**

```java
List<String> cart = Arrays.asList("KB-21", "MS-10");
cart.set(0, "CB-7");
System.out.println(cart);
cart.remove(0);
```

`set` works and the list is printed; `remove` throws `UnsupportedOperationException`. Fix: copy into an `ArrayList`.

**Trap 5: `null` in `List.of`.**

```java
String missing = null;
List<String> cart = List.of("KB-21", missing);
```

Throws `NullPointerException`. Fix: `Arrays.asList` and `ArrayList` accept `null`.

**Trap 6: removing in an enhanced `for` loop.**

```java
for (String sku : cart) {
    if (sku.startsWith("OLD")) {
        cart.remove(sku);
    }
}
```

Throws `ConcurrentModificationException`. Fix: `iterator.remove()` or `removeIf`.

**Trap 7: array syntax on a list.**

```java
System.out.println(cart[0] + " " + cart.size());
```

```text
error: array required, but List<String> found
```

Fix: `cart.get(0)`. In the same way, a list has `size()` and no `length`.

**Trap 8: `var` with the diamond.**

```java
var cart = new ArrayList<>();
cart.add("KB-21");
String first = cart.get(0);
```

```text
error: incompatible types: Object cannot be converted to String
```

Fix: `var cart = new ArrayList<String>();`.

**Trap 9: `set` at the index `size()`.**

```java
List<String> cart = new ArrayList<>(List.of("KB-21", "MS-10"));
cart.set(2, "CB-7");
```

Throws `IndexOutOfBoundsException`. Fix: `cart.add(2, "CB-7")` or `cart.add("CB-7")`.

## Worked Trace

`ShoppingCartService` copies what it is given into an `ArrayList` of its own and offers one method per operation. `main` starts with `[KB-21, MS-10, KB-21]`:

| Call | Method of `List` behind it | Returns | Cart afterwards |
| --- | --- | --- | --- |
| `cart.insert(1, "CB-7")` | `add(1, "CB-7")` | | `[KB-21, CB-7, MS-10, KB-21]` |
| `cart.replace(2, "HD-5")` | `set(2, "HD-5")` | `MS-10` | `[KB-21, CB-7, HD-5, KB-21]` |
| `cart.removeSku("KB-21")` | `remove(Object)` | `true` | `[CB-7, HD-5, KB-21]`: the first occurrence went |
| `cart.removeLine(1)` | `remove(int)` | `HD-5` | `[CB-7, KB-21]` |
| `cart.removeDiscontinued(List.of("KB-21", "OLD-1"))` | `removeIf` | 1, computed from the sizes | `[CB-7]` |

`removeDiscontinued` passes `discontinuedSkus::contains` to `removeIf`. That is a method reference (Unit 27); read it as "remove every element that the list of discontinued codes contains".

`view()` returns `List.copyOf(skus)`: the caller gets a snapshot that it cannot change and that later changes of the cart do not touch.

The last three lines of the output:

- `Array-backed: [X, Y]`. `Arrays.asList(source)` and the array are one storage. `X` was written through the list, `Y` through the array, and the list shows both.
- `Sublist cleared: [A, D]`. `stock.subList(1, 3)` is a view of `B` and `C`. Clearing the view removes them from `stock`.
- `List.of mutation rejected`. `add` on a list from `List.of` throws `UnsupportedOperationException`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q01 {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        list.add("a");
        list.add(0, "b");
        list.add(list.size(), "c");
        String old = list.set(1, "d");
        list.add(1, old);
        System.out.println(list + " " + list.indexOf("a") + " " + list.indexOf("x"));
    }
}
```

- [ ] A. `[b, a, d, c] 1 -1`
- [ ] B. `[b, d, a, c] 2 -1`
- [ ] C. `[b, a, a, c] 1 -1`
- [ ] D. `[a, b, d, c] 0 -1`
- [ ] E. An `IndexOutOfBoundsException`

<details><summary>Show answer</summary>

A. After the three `add` calls the list is `[b, a, c]`: `add(0, "b")` inserts in front, and `add(list.size(), "c")` is legal and appends. `set(1, "d")` replaces `a` and returns it: `[b, d, c]`. `add(1, old)` inserts `a` at index 1 and moves `d` and `c` back. `indexOf` gives -1 for an absent value. B inserts behind index 1. C thinks `set` keeps the old element. D lets `add(0, ...)` append. E is wrong because `add` accepts the index `size()`.

[Read more](#adding-reading-and-replacing)
</details>

<br>

2. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q02 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(3, 2, 1, 0));
        list.remove(2);
        list.remove(Integer.valueOf(2));
        short index = 1;
        list.remove(index);
        System.out.println(list);
    }
}
```

- [ ] A. `[3]`
- [ ] B. `[3, 0]`
- [ ] C. `[0]`
- [ ] D. `[3, 1]`
- [ ] E. `[3, 1, 0]`

<details><summary>Show answer</summary>

A. `remove(2)` takes an `int` and removes index 2, the value 1: `[3, 2, 0]`. `remove(Integer.valueOf(2))` removes the value 2: `[3, 0]`. A `short` is widened to `int`, so the third call removes index 1, the value 0. B thinks a `short` is boxed and compared with the elements, where no `Short` would be found. C and D read the calls the other way round. E stops after the first two calls and misreads them.

[Read more](#the-remove-overloads)
</details>

<br>

3. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Q03 {
    public static void main(String[] args) {
        List<String> a = Arrays.asList("x", "y");
        List<String> b = List.of("x", "y");
        List<String> c = new ArrayList<>(b);
        List<String> d = Collections.unmodifiableList(c);
        List<String> e = List.copyOf(c);
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                switch (attempt) {
                    case 1 -> a.set(0, "z");
                    case 2 -> a.add("z");
                    case 3 -> b.set(0, "z");
                    case 4 -> c.add("z");
                    case 5 -> d.add("z");
                    default -> e.remove("x");
                }
            } catch (UnsupportedOperationException problem) {
                System.out.print(attempt + " ");
            }
        }
        System.out.println(d.size() + " " + e.size());
    }
}
```

- [ ] A. `2 3 5 6 3 2`
- [ ] B. `1 2 3 5 6 3 2`
- [ ] C. `2 3 5 6 2 2`
- [ ] D. `2 3 5 6 3 3`
- [ ] E. `2 3 4 5 6 2 2`

<details><summary>Show answer</summary>

A. Attempt 1 succeeds: `Arrays.asList` allows `set`. Attempt 2 fails: it does not allow `add`. Attempt 3 fails: `List.of` allows nothing. Attempt 4 succeeds: `c` is an `ArrayList`, and it now has three elements. Attempt 5 fails: `d` is a read-only view. Attempt 6 fails: `e` is unmodifiable. `d` is a view of `c` and shows 3 elements. `e` was copied before `c` grew and has 2. B rejects `set` on `Arrays.asList`. C treats the view as a snapshot. D treats the snapshot as a view. E thinks a copy of an unmodifiable list is unmodifiable.

[Read more](#lists-that-cannot-change)
</details>

<br>

4. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Q04 {
    public static void main(String[] args) {
        String[] array = {"a", "b", "c"};
        List<String> backed = Arrays.asList(array);
        List<String> copy = new ArrayList<>(backed);
        array[0] = "x";
        backed.set(1, "y");
        copy.set(2, "z");
        System.out.println(Arrays.toString(array) + " " + backed + " " + copy);
    }
}
```

- [ ] A. `[x, y, c] [x, y, c] [a, b, z]`
- [ ] B. `[x, b, c] [a, y, c] [a, b, z]`
- [ ] C. `[x, y, z] [x, y, z] [x, y, z]`
- [ ] D. `[x, y, c] [x, y, c] [x, y, z]`
- [ ] E. `[x, b, c] [x, y, c] [a, b, z]`

<details><summary>Show answer</summary>

A. `backed` and `array` are the same storage: the `x` written to the array shows in the list, and the `y` set through the list shows in the array. `copy` was made before either change and is independent; it only gets its own `z`. B treats `Arrays.asList` as a copy. C connects all three. D lets the copy follow later changes. E connects in one direction only.

[Read more](#lists-that-cannot-change)
</details>

<br>

5. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q05 {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(List.of(10, 20, 30, 40, 50));
        List<Integer> view = numbers.subList(1, 4);
        view.set(0, 21);
        view.remove(1);
        view.add(99);
        System.out.println(numbers + " " + view.size() + " " + view.get(2));
    }
}
```

- [ ] A. `[10, 21, 40, 99, 50] 3 99`
- [ ] B. `[10, 20, 30, 40, 50] 3 99`
- [ ] C. `[10, 21, 40, 50, 99] 3 99`
- [ ] D. `[10, 21, 30, 99, 50] 3 99`
- [ ] E. A `ConcurrentModificationException`

<details><summary>Show answer</summary>

A. The view covers the indexes 1 to 3: `[20, 30, 40]`. `set(0, 21)` changes index 1 of `numbers`. `view.remove(1)` takes an `int` and removes position 1 of the view, the 30. `view.add(99)` appends at the end of the view, which is before the 50 in `numbers`. B treats the view as a copy. C appends at the end of the whole list. D removes the value 1, which is absent. E is wrong because all changes went through the view.

[Read more](#arrays-and-sublists)
</details>

<br>

6. What is the result? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q06 {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("a", "b", "c"));
        for (String item : list) {
            System.out.print(item + " ");
            if (item.equals("b")) {
                list.remove(item);
            }
        }
        System.out.println(list);
    }
}
```

- [ ] A. `a b c [a, c]`
- [ ] B. `a b [a, c]`
- [ ] C. `a b `, then a `ConcurrentModificationException`
- [ ] D. `a b c [a, b, c]`
- [ ] E. `a b c`, then a `ConcurrentModificationException`

<details><summary>Show answer</summary>

B. `b` is the second-to-last element. After it is removed, the list has two elements, and the iterator has handed out two. It concludes that it is at the end, so the loop stops: no exception, and `c` is never visited. The removal itself took place. This is the one position at which the mistake goes unnoticed; at any other, C would be right. A and E visit `c`. D loses the removal.

[Read more](#removing-while-iterating)
</details>

<br>

7. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Q07 {
    public static void main(String[] args) {
        List<Integer> a = new ArrayList<>(List.of(1, 2, 3));
        List<Integer> b = Arrays.asList(1, 2, 3);
        List<Integer> c = List.of(3, 2, 1);
        List<Long> d = List.of(1L, 2L, 3L);
        System.out.println(a.equals(b) + " " + a.equals(c) + " " + a.equals(d) + " " + (a == b)
                + " " + a.equals(c.reversed()) + " " + a.contains(1L));
    }
}
```

- [ ] A. `true false false false true false`
- [ ] B. `false false false false true false`
- [ ] C. `true true false false true false`
- [ ] D. `true false true false true true`
- [ ] E. `true false false false false false`

<details><summary>Show answer</summary>

A. An `ArrayList` and an `Arrays.asList` list with equal elements in the same order are equal. The same numbers in another order are not. An `Integer` never equals a `Long`, so the list of `Long` is not equal, and `contains(1L)` is `false`. `==` compares references. `c.reversed()` is `[1, 2, 3]`, which equals `a`. B requires the same class. C ignores the order. D compares the numbers by value across types. E thinks a reversed view cannot be equal to a list.

[Read more](#sorting-and-comparing-lists)
</details>

<br>

8. Choose three. Which lines do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q08 {
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>();
        numbers.add(1);
        numbers.add(null);
        numbers.add('a');
        numbers.add(2.0);
        int first = numbers.get(0);
        long second = numbers.get(0);
        Long third = numbers.get(0);
        Object fourth = numbers.get(0);
        System.out.println(first + second + " " + third + fourth);
    }
}
```

- [ ] A. `numbers.add(null);`
- [ ] B. `numbers.add('a');`
- [ ] C. `numbers.add(2.0);`
- [ ] D. `long second = numbers.get(0);`
- [ ] E. `Long third = numbers.get(0);`
- [ ] F. `Object fourth = numbers.get(0);`

<details><summary>Show answer</summary>

B, C and E. Boxing goes from a primitive type to its own wrapper only: a `char` would become a `Character` and a `double` a `Double`, and neither is an `Integer`. An `Integer` cannot be assigned to a `Long` variable; the two classes are unrelated. A compiles: `null` fits any reference type. D compiles: the `Integer` is unboxed to `int`, and the `int` is widened to `long`. F compiles: every `Integer` is an `Object`.

[Read more](#creating-lists)
</details>

<br>

9. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Q09 {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("b", "C", "a", "1"));
        String[] array = list.toArray(new String[0]);
        Collections.sort(list);
        list.addFirst("z");
        System.out.println(list.getFirst() + list.getLast() + " " + list.reversed().get(1) + " "
                + Arrays.toString(array) + " " + list.removeLast() + list.size());
    }
}
```

- [ ] A. `zb a [b, C, a, 1] b4`
- [ ] B. `zb a [1, C, a, b] b4`
- [ ] C. `1z b [b, C, a, 1] z4`
- [ ] D. `zb 1 [b, C, a, 1] b4`
- [ ] E. `zb a [b, C, a, 1] b5`

<details><summary>Show answer</summary>

A. The array is filled before the sort and is independent of the list, so it keeps the old order. Sorted, the list is `[1, C, a, b]`; `addFirst` puts `z` in front without sorting again. First and last are `z` and `b`. The reversed view is `[b, a, C, 1, z]`, whose index 1 is `a`. `removeLast()` returns `b` and leaves four elements, and `size()` is evaluated after it. B sorts the array too. C sorts the `z` to the end. D indexes the unreversed list. E evaluates the size before the removal.

[Read more](#arrays-and-sublists)
</details>

<br>

10. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q10 {
    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(List.of(0, 20, 10, 40, 40));
        for (int index = 0; index < list.size(); index++) {
            if (list.get(index) % 20 == 0) {
                list.remove(index);
            }
        }
        System.out.println(list + " " + list.contains(20) + " " + list.indexOf(40));
    }
}
```

- [ ] A. `[10] false -1`
- [ ] B. `[20, 10, 40] true 2`
- [ ] C. `[20, 10] true -1`
- [ ] D. `[10, 40] false 1`
- [ ] E. A `ConcurrentModificationException`

<details><summary>Show answer</summary>

B. At index 0, the 0 is removed; the 20 moves to index 0, and the loop goes on at index 1, so the 20 is never tested. At index 1 stands the 10. At index 2, the first 40 is removed; the second 40 moves to index 2, and the loop goes on at index 3, which no longer exists. A is what the code was meant to do. C and D each skip only once. E is wrong: a loop with an index uses no iterator, so nothing notices the changes.

[Read more](#removing-while-iterating)
</details>

## Practice Lab

Write `CartLines.java` in a folder of your own: one class with a `main` method and two static methods.

1. `static List<String> withoutDuplicates(List<String> skus)` returns a new list with the first occurrence of each code, in the original order. Use `contains`.
2. `static int removeShort(List<String> skus, int minimumLength)` removes every code that is shorter than the minimum from the list it is given, with an iterator, and returns how many it removed.
3. In `main`, create `received` with `List.of("KB-21", "MS-10", "KB-21", "X", "CB-7", "MS-10")` and copy it into an `ArrayList` named `cart`.
4. Insert `HD-5` at index 1, then replace index 0 by `KB-22`. Print what was replaced, and the cart.
5. Remove the value `KB-21`, then remove index 0. Print both results and the cart, on one line.
6. Print the cart without duplicates, the result of `removeShort` with the minimum 4 on that new list, and the new list again.
7. Sort the new list. Take a snapshot with `List.copyOf`. Then add `AA-1` at the front of the list. Print the list, the snapshot, and whether the snapshot equals the list from index 1 on.
8. Create a list of the quantities 4, 2, 1, 2. Remove index 2, then remove the value 2. Print the list and the size of `received`.
9. Try to add to the snapshot, and print `the snapshot cannot change` when that fails.
10. Write down the six lines you expect before you run it with `java CartLines.java`. Then rewrite `removeShort` with an enhanced `for` loop and observe what happens.

Try it before you open the model solution in [`solution/CartLines.java`](solution/CartLines.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 22](../22-collections-overview/unit-22.md) puts `List` next to the other collection types, `Set`, `Queue` and `Map`, and explains what `equals` and `hashCode` have to do with them.
