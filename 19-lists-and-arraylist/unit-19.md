[Index](../README.md)

# Lists and ArrayList

## Goal

Use `List` when position and encounter order matter, and use `ArrayList` when that ordered sequence must grow or shrink. You will create lists, trace indexed mutations, distinguish overloaded methods, iterate safely, and recognize unmodifiable, fixed-size, copied, and backed list contracts.

The shopping-cart feature maintains an ordered sequence of SKU lines. Duplicates are valid because a customer may add the same SKU more than once. Unit 20 compares lists with the other collection families and introduces their broader selection rules.

## First Mental Model

A `List` is an ordered sequence with zero-based positions. It permits duplicates and usually permits positional access. The interface describes list behavior; `ArrayList` is a common resizable-array implementation.

```text
value:  [KB-21] [CB-7] [MS-10]
index:      0       1       2
```

Adding or removing in the middle shifts later elements. Unlike an array, an `ArrayList` changes size.

## Glossary

| Term | Meaning |
| --- | --- |
| `List<E>` | An ordered generic collection that permits duplicates. |
| `ArrayList<E>` | A resizable-array implementation of `List`. |
| element | One value stored in a list. |
| index | A zero-based position. |
| size | The current number of elements. |
| structural modification | An operation that changes list size or otherwise invalidates iteration. |
| unmodifiable list | A list whose mutating operations are rejected. |
| fixed-size list | A list that permits replacement but not size changes. |
| backed view | A list whose content is connected to another data structure. |
| defensive copy | A separate container used to prevent shared mutation. |

## Run This Unit Independently

From this directory, compile with Java 21 and run the application:

```text
javac --release 21 -Xlint:all -Werror *.java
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

`ShoppingCartService` owns mutable cart operations and exposes snapshots. `ShoppingCartApplication` composes the workflow and demonstrates alternative list contracts.

## Reading the Example

The cart begins from an unmodifiable source list:

```java
var cart = new ShoppingCartService(List.of("KB-21", "MS-10", "KB-21"));
```

The constructor passes those elements to `new ArrayList<>(initialSkus)`. The service therefore owns a mutable copy; it does not try to mutate the `List.of` object.

Trace the mutations:

1. Initial cart: `[KB-21, MS-10, KB-21]`.
2. `insert(1, "CB-7")` shifts later elements right: `[KB-21, CB-7, MS-10, KB-21]`.
3. `replace(2, "HD-5")` returns old value `"MS-10"`: `[KB-21, CB-7, HD-5, KB-21]`.
4. `removeSku("KB-21")` selects value removal and deletes the first match: `[CB-7, HD-5, KB-21]`.
5. `removeLine(1)` selects index removal and returns `"HD-5"`: `[CB-7, KB-21]`.
6. `removeIf` safely removes the remaining discontinued `"KB-21"`: `[CB-7]`.

`view()` uses `List.copyOf(skus)`. Callers can inspect the current elements but cannot mutate the service's internal list through that result.

Next, `Arrays.asList(source)` creates a fixed-size list backed by `source`. Replacing list index `0` updates the array; replacing array index `1` updates the list. The output is `[X, Y]`. An `add` or `remove` would fail because those operations change size.

`stock.subList(1, 3)` is a backed view containing `[B, C]`. Clearing that view removes those elements from `stock`, leaving `[A, D]`.

Finally, `List.of("fixed")` is unmodifiable. Its `add` call throws `UnsupportedOperationException`, which the application reports.

## List Mechanics

### Interface and Implementation

Prefer the interface as the variable or field type when implementation-specific operations are unnecessary:

```java
List<String> skus = new ArrayList<>();
```

The left side states the required contract. The right side chooses a mutable resizable implementation. The diamond operator infers `String` from the target type.

Common constructors include:

```java
new ArrayList<>()
new ArrayList<>(20)
new ArrayList<>(sourceList)
```

The integer constructor sets initial capacity, not size. `new ArrayList<String>(20)` is empty, so `get(0)` still fails. Capacity is internal storage; size counts actual elements.

### Core Operations

| Operation | Behavior |
| --- | --- |
| `add(element)` | Appends and returns `true`. |
| `add(index, element)` | Inserts and shifts later elements right. |
| `get(index)` | Returns an element without changing the list. |
| `set(index, element)` | Replaces and returns the old element. |
| `remove(index)` | Removes by position and returns the old element. |
| `remove(object)` | Removes the first equal value and returns success. |
| `size()` | Returns the current element count. |
| `isEmpty()` | Tests whether size is zero. |
| `clear()` | Removes all elements. |
| `contains(object)` | Uses equality to test membership. |
| `indexOf(object)` | Returns first matching index or `-1`. |
| `lastIndexOf(object)` | Returns last matching index or `-1`. |

Valid element indexes satisfy:

$$
0 \leq \text{index} < \text{list.size()}
$$

For insertion with `add(index, element)`, `index == size()` is also valid because it appends at the end.

### Duplicates, Null, and Equality

A list preserves duplicate elements. Search and value removal use `equals`; `remove(object)` deletes only the first equal element.

Many mutable implementations, including `ArrayList`, permit `null`. Factory methods `List.of` and `List.copyOf` reject null elements. Program to the actual list contract rather than assuming all lists treat null identically.

Two lists are equal when they have the same size and corresponding elements are equal in the same order. Therefore `[A, B]` does not equal `[B, A]`.

### The `remove` Overloads

For `List<Integer>`, overload resolution is an exam favorite:

```java
List<Integer> numbers = new ArrayList<>(List.of(10, 20, 30));
numbers.remove(1);                  // removes index 1, value 20
numbers.remove(Integer.valueOf(10)); // removes value 10
```

An `int` argument selects `remove(int)`. An `Integer` argument selects `remove(Object)`. The first returns the removed element; the second returns `boolean`.

### Iteration and Safe Removal

An enhanced loop is appropriate for reading:

```java
for (String sku : skus) {
    System.out.println(sku);
}
```

Structurally modifying the list directly during that traversal usually triggers `ConcurrentModificationException` on a later iterator operation. It is a runtime fail-fast check, not a synchronization guarantee.

Use `removeIf` when removal is predicate-based:

```java
skus.removeIf(discontinuedSkus::contains);
```

Or use the iterator that owns the traversal:

```java
for (var iterator = skus.iterator(); iterator.hasNext();) {
    if (iterator.next().startsWith("OLD-")) {
        iterator.remove();
    }
}
```

Do not call `skus.remove(...)` inside that iterator loop.

### Factories and Copies

`List.of` creates an unmodifiable list and rejects null arguments:

```java
List<String> fixed = List.of("A", "B");
```

`List.copyOf(source)` creates an unmodifiable snapshot and rejects null elements. If the source later changes, the snapshot does not. The element references are copied, not the mutable objects they may identify.

A mutable copy can be made with:

```java
List<String> mutable = new ArrayList<>(source);
```

This creates a new list structure but is still a shallow copy of element references.

### `Arrays.asList`

`Arrays.asList(array)` returns a fixed-size list backed by the array. `set` is allowed because it does not change size; `add`, `remove`, and `clear` are rejected.

```java
String[] array = {"A", "B"};
List<String> backed = Arrays.asList(array);
backed.set(0, "X"); // array[0] is now X
```

With a primitive array, type inference treats the entire array as one element:

```java
int[] values = {1, 2};
List<int[]> oneElement = Arrays.asList(values);
```

The list size is `1`, not `2`, because generic type parameters cannot be primitive types.

### `subList` Views

`list.subList(fromIndex, toIndex)` returns a view for the half-open range `[fromIndex, toIndex)`. Mutations through the view affect the original, and valid original-list structural changes outside the view should be avoided while the view is in use because they can invalidate it.

Use a copy when independent storage is required:

```java
List<String> independent = new ArrayList<>(list.subList(1, 3));
```

### Converting Between Lists and Arrays

```java
Object[] objects = skus.toArray();
String[] exact = skus.toArray(String[]::new);
List<String> mutable = new ArrayList<>(Arrays.asList(exact));
```

The zero-argument `toArray()` returns `Object[]`. The typed overload or generator form returns the requested array type. Converting to an array produces a new array container; later structural list changes do not resize that array.

## Compare List Creation Choices

| Creation | Size changes? | `set`? | Null elements? | Connected to source? |
| --- | --- | --- | --- | --- |
| `new ArrayList<>()` | Yes | Yes | Yes | No |
| `new ArrayList<>(source)` | Yes | Yes | Yes | No; shallow copy |
| `List.of(values...)` | No | No | No | No |
| `List.copyOf(source)` | No | No | No | No snapshot connection |
| `Arrays.asList(array)` | No | Yes | Yes | Yes, array-backed |
| `list.subList(from, to)` | Through view rules | Yes | Follows parent | Yes, parent-backed |

| Method | Return value | Main effect |
| --- | --- | --- |
| `add(element)` | `boolean` | Appends. |
| `add(index, element)` | `void` | Inserts. |
| `set(index, element)` | Old element | Replaces. |
| `remove(index)` | Old element | Removes by position. |
| `remove(object)` | `boolean` | Removes first equal value. |
| `removeIf(predicate)` | `boolean` | Removes all matches safely. |

## Boundary and Failure Cases

### Index Boundaries

`get`, `set`, and `remove(index)` require an existing element index from `0` through `size() - 1`. `add(index, element)` additionally permits `size()`. Invalid positions throw `IndexOutOfBoundsException`.

### Unsupported Mutation

`List.of` and `List.copyOf` reject every mutator. `Arrays.asList` rejects size-changing mutators but permits `set`. The declared type `List<String>` does not reveal mutability; the object and creation method determine the contract.

### Null Rejection

`List.of("A", null)` and `List.copyOf` over a source containing null throw `NullPointerException`. `new ArrayList<>()` accepts null, so copying into an unmodifiable factory can expose a latent null problem.

### Concurrent Modification

Direct structural mutation during enhanced-for or iterator traversal can throw `ConcurrentModificationException`. The exception is best-effort and should diagnose a bug; never rely on it for correctness.

### Backed View Invalidation

An array-backed list reflects array replacement. A `subList` reflects parent mutations performed through the view, but unrelated structural changes to the parent can make later view operations fail with `ConcurrentModificationException`.

### Self-Reference

A mutable list can contain itself as an element. Recursive traversal, equality, or string conversion may then behave unexpectedly. Avoid self-containing structures in ordinary domain models.

## Exam-Level Combinations

### Overload Resolution with Wrappers

```java
var values = new ArrayList<>(List.of(1, 2, 3));
values.remove(1);                   // [1, 3]
values.remove(Integer.valueOf(1)); // [3]
```

Autoboxing does not force value removal when an exact primitive-index overload exists.

### Constructor Capacity Is Not Size

```java
var values = new ArrayList<String>(10);
System.out.println(values.size()); // 0
values.set(0, "A");               // IndexOutOfBoundsException
```

Capacity reserves storage; only `add` creates elements.

### Generic Invariance

`List<String>` is not a subtype of `List<Object>`. If it were, a caller could add an `Integer` through the broader reference and corrupt the string list. Unit 37 develops generic bounds and wildcards in depth.

### Factory Type Inference

```java
var values = List.of(1, 2.0);
```

The compiler infers a common reference type capable of representing both elements. The exact inferred type may be broader than either argument type, and the returned list remains unmodifiable.

### `replaceAll` Versus Reassignment

```java
skus.replaceAll(String::toLowerCase);
```

`replaceAll` uses a unary operator and replaces each list slot. By contrast, assigning a new value only to an enhanced-loop variable does not replace that slot.

### Sorting in Place

```java
skus.sort(String::compareTo);
```

`List.sort` mutates the list. An unmodifiable list rejects it even if the values already appear sorted because sorting is a mutating operation.

### View Range Reasoning

For `[A, B, C, D]`, `subList(1, 3)` represents `[B, C]`. Removing index `0` through that view removes `B` from the parent, leaving `[A, C, D]`; the view then represents `[C]`.

## Practical Design Tradeoffs

The cart uses `List` because line order and duplicates are meaningful. `ArrayList` provides fast positional reads and appends, while middle insertions and removals shift elements. A linked structure may avoid array shifts but has slower positional access and greater per-element overhead; choose from measured access patterns, not from one isolated operation.

The service makes a mutable constructor copy so callers can pass `List.of` safely and cannot later change the cart by mutating their source list. Its `view()` method returns `List.copyOf`, preventing callers from modifying internal structure. These copies are shallow: mutable element objects would still require a separate ownership decision.

Return a backed view only when shared mutation is an intentional contract. `subList` is efficient for operating on a range, but returning it from a domain service exposes coupling to the parent list. A defensive copy is usually clearer at application boundaries.

Use `removeIf` for bulk predicate removal. It communicates intent and cooperates with iteration machinery. Use indexed mutation when position is part of the domain, and value mutation when identity or equality is the real concern.

## Exam Traps

- `ArrayList` capacity is not list size.
- List positions begin at `0` and end at `size() - 1`.
- `add(size(), value)` is valid; `get(size())` is not.
- Lists permit duplicates, and value removal deletes the first match.
- `remove(int)` removes an index; `remove(Object)` removes a value.
- `set` replaces an existing element and does not change size.
- `List.of` and `List.copyOf` are unmodifiable and reject nulls.
- `Arrays.asList` is fixed-size, allows `set`, and is array-backed.
- `subList` is a backed view with an exclusive end index.
- `new ArrayList<>(source)` makes a mutable shallow copy.
- Direct structural mutation during iteration can fail fast.
- `removeIf` and `Iterator.remove` are safe removal mechanisms.
- `toArray()` returns `Object[]`; use a typed overload for `String[]`.
- `Arrays.asList(intArray)` creates a one-element `List<int[]>`.
- `List<String>` is not a subtype of `List<Object>`.

## Quiz

1. Which declaration best allows implementation replacement while creating a mutable empty string list?

    - [ ] A. `ArrayList<Object> skus = new List<>();`
    - [ ] B. `List<String> skus = new ArrayList<>();`
    - [ ] C. `List<String> skus = List.of();`
    - [ ] D. `String[] skus = new ArrayList<>();`

<details>
<summary>Show answer</summary>

B. The interface type states the contract, while `ArrayList` provides a mutable implementation.

[Read more](#interface-and-implementation)

</details>

2. What is the size of `new ArrayList<String>(20)` immediately after construction?

    - [ ] A. `0`
    - [ ] B. `1`
    - [ ] C. `20`
    - [ ] D. It depends on available memory.

<details>
<summary>Show answer</summary>

A. The argument sets initial capacity, not element count.

[Read more](#constructor-capacity-is-not-size)

</details>

3. What is the list after this code?

```java
List<String> skus = new ArrayList<>(List.of("A", "C"));
skus.add(1, "B");
skus.set(2, "D");
```

    - [ ] A. `[A, B, C, D]`
    - [ ] B. `[A, B, D]`
    - [ ] C. `[B, A, D]`
    - [ ] D. `[A, C, D]`

<details>
<summary>Show answer</summary>

B. Indexed `add` inserts and shifts; `set` then replaces `C` with `D`.

[Read more](#core-operations)

</details>

4. What is printed?

```java
List<Integer> values = new ArrayList<>(List.of(10, 20, 30));
System.out.println(values.remove(1) + ":" + values);
```

    - [ ] A. `true:[20, 30]`
    - [ ] B. `20:[10, 30]`
    - [ ] C. `1:[10, 30]`
    - [ ] D. `false:[10, 20, 30]`

<details>
<summary>Show answer</summary>

B. Primitive `1` selects `remove(int)`, which removes and returns the element at index one.

[Read more](#the-remove-overloads)

</details>

5. Choose two. Which operations are supported by the result of `Arrays.asList(array)`?

    - [ ] A. `set`
    - [ ] B. `add`
    - [ ] C. `remove`
    - [ ] D. Changes reflected in the backing array

<details>
<summary>Show answer</summary>

A and D. The list is fixed-size and array-backed, so replacement is shared but size changes are rejected.

[Read more](#arraysaslist)

</details>

6. Which statement about `List.of("A", "B")` is true?

    - [ ] A. It permits `set` but not `add`.
    - [ ] B. It permits null values.
    - [ ] C. It is unmodifiable.
    - [ ] D. It is backed by an accessible array.

<details>
<summary>Show answer</summary>

C. `List.of` rejects mutators and null elements.

[Read more](#factories-and-copies)

</details>

7. Given `List<String> view = list.subList(1, 3);`, which original indexes initially belong to the view?

    - [ ] A. `0`, `1`, and `2`
    - [ ] B. `1` and `2`
    - [ ] C. `1`, `2`, and `3`
    - [ ] D. `2` and `3`

<details>
<summary>Show answer</summary>

B. The start is inclusive and the end is exclusive.

[Read more](#sublist-views)

</details>

8. Which technique safely removes every matching element while traversing a mutable `ArrayList`?

    - [ ] A. Call `list.remove` inside an enhanced loop.
    - [ ] B. Assign `null` to the enhanced-loop variable.
    - [ ] C. Use `list.removeIf(predicate)`.
    - [ ] D. Call `list.clear` from `forEach`.

<details>
<summary>Show answer</summary>

C. `removeIf` performs predicate-based structural removal through the collection's supported mechanism.

[Read more](#iteration-and-safe-removal)

</details>

9. What is the size of this list?

```java
int[] values = {1, 2, 3};
List<int[]> list = Arrays.asList(values);
```

    - [ ] A. `0`
    - [ ] B. `1`
    - [ ] C. `3`
    - [ ] D. The code does not compile.

<details>
<summary>Show answer</summary>

B. The primitive array is one reference element because generic type arguments cannot be primitive types.

[Read more](#arraysaslist)

</details>

10. Which expression returns a `String[]` rather than an `Object[]` from `List<String> skus`?

    - [ ] A. `skus.toArray()`
    - [ ] B. `(String[]) skus.toArray()`
    - [ ] C. `skus.toArray(String[]::new)`
    - [ ] D. `Arrays.asList(skus)`

<details>
<summary>Show answer</summary>

C. The generator overload creates an array with the requested runtime component type. Casting the `Object[]` result would fail.

[Read more](#converting-between-lists-and-arrays)

</details>

## Debugging

For an index failure, print `size()` and remember that read, replace, and remove indexes must be less than size. Only indexed insertion also accepts `size()`.

For an unexpected removal from `List<Integer>`, inspect the argument's compile-time type. Primitive `int` selects index removal; use `Integer.valueOf(value)` for value removal.

For `UnsupportedOperationException`, identify how the list was created. `List.of` and `List.copyOf` reject all mutation; `Arrays.asList` permits replacement but rejects size changes.

For `ConcurrentModificationException`, find structural changes made outside the iterator during traversal. Replace direct removal with `removeIf` or the active iterator's `remove` method.

For surprising shared changes, determine whether the value is an `Arrays.asList` or `subList` backed view. Make `new ArrayList<>(view)` when independent list storage is required.

## Practice Lab

Extend the cart with quantity lines represented by a `CartLine` class or record containing a SKU and quantity.

1. Store lines in `List<CartLine>` and preserve insertion order.
2. Add two equal SKU values at different positions to demonstrate duplicates.
3. Replace one line by index and print the returned old line.
4. Remove one line by value and explain which equal occurrence is removed.
5. Remove all zero-quantity lines with `removeIf`.
6. Return an unmodifiable snapshot with `List.copyOf`.
7. Create a `subList` for a checkout range, mutate it, and show the parent effect.
8. Then make an independent `ArrayList` copy of that range and prove later mutations are isolated.
9. Convert the final list to a typed `CartLine[]`.
10. Include boundary demonstrations for `get(size())` and mutation of the snapshot.

Write the expected sequence after each mutation before coding. Compile after each focused change and compare actual output with the prediction.
