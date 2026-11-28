[Index](../README.md) | Previous: [21 Lists and ArrayList](../21-lists-and-arraylist/unit-21.md) | Next: [23 Sets, Queues, and Ordering](../23-sets-queues-and-ordering/unit-23.md)

# Collections Overview

| | |
| --- | --- |
| Exam objective | Working with Arrays and Collections: create arrays, `List`, `Set`, `Map` and `Deque` collections, and add, remove, update, retrieve and sort their elements. This unit gives the map of the whole framework; Units 23 to 25 go into each part. |
| Prerequisites | [Unit 21](../21-lists-and-arraylist/unit-21.md) (lists), [Unit 15](../15-object-lifecycle-nested-types-and-enums/unit-15.md) (`equals` and `hashCode`) and [Unit 17](../17-records-sealed-and-patterns/unit-17.md) (records). |
| Study time | About 4 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1 hour for the lab. |

## Goal

After this unit you can name the four families of collections and say which interface and which class to use for a given need. You can use the methods that all collections share and say what each returns for a list and for a set. You can explain why a collection fails to find an object that is plainly in it, by looking at `equals` and `hashCode`. And you know which collections reject changes, duplicates or `null`, and with which exception.

## First Mental Model

A collection is an object that holds other objects. The Java library sorts collections by the promise they make about their elements:

- A **list** keeps elements in positions. Duplicates are allowed.
- A **set** holds each element at most once.
- A **queue** hands elements out in a fixed order, usually the order of arrival. A **deque** is a queue with two ends.
- A **map** holds pairs: each key leads to one value.

For each promise there is an interface, and for each interface there are several classes that keep the promise in different ways. Code is written against the interface; the class is chosen once, at the `new`.

Almost every promise rests on one question: "are these two objects the same element?" Collections do not answer it themselves. They ask the objects, through `equals` and, in the hashing classes, `hashCode`. If a class answers badly, the collection misbehaves, and the mistake is in the class and not in the collection.

## Vocabulary

| Term | Meaning |
| --- | --- |
| `Collection<E>` | The interface above `List`, `Set` and `Queue`. `Map` is not below it. |
| `Iterable<E>` | The interface above `Collection`; anything `Iterable` can stand in an enhanced `for` loop. |
| implementation | A class that implements one of the interfaces: `ArrayList`, `HashSet`, `ArrayDeque`, `HashMap`. |
| hash code | The `int` from `hashCode()`, which a hashing collection uses to decide where to look for an object. |
| encounter order | The order in which a collection hands out its elements. |
| unmodifiable | Said of a collection whose changing methods throw `UnsupportedOperationException`. |
| factory method | A static method that creates an object: `List.of`, `Set.of`, `Map.of`, `List.copyOf`. |
| sequenced collection | A collection with a defined first and last element (Java 21). |

## Run This Unit

Open a terminal in this folder. The main example keeps one stream of incoming orders in four collections at once: `FulfillmentCollections` holds a list, a set, a queue and a map, and `FulfillmentCollectionsApplication` asks each of them a question.

```sh
javac --release 21 -Xlint:all -Werror FulfillmentCollections.java FulfillmentCollectionsApplication.java
java FulfillmentCollectionsApplication
```

Expected output:

```text
Lines: [KB-21, MS-10, KB-21]
Distinct SKUs: 2
Queue: [O-100, O-101, O-102]
State O-101: ACCEPTED
Packed: O-100
Queue after pack: [O-101, O-102]
Forward/reversed: [KB-21, MS-10, KB-21, CB-7]/[CB-7, KB-21, MS-10, KB-21]
State endpoints: O-100=PACKED/O-102=ACCEPTED
```

The [Worked Trace](#worked-trace) follows the eight lines.

## The Four Families

**Rule: `List`, `Set` and `Queue` extend `Collection`; `Map` does not.**

```text
Iterable
└── Collection
    ├── List     ArrayList, LinkedList
    ├── Set      HashSet, LinkedHashSet, TreeSet
    └── Queue    ArrayDeque, LinkedList, PriorityQueue
        └── Deque    ArrayDeque, LinkedList

Map              HashMap, LinkedHashMap, TreeMap
```

`CollectionFamilies.java` gives the same four arrivals, one of them twice, to one collection of each family:

```java
for (String sku : arrivals) {
    list.add(sku);
    set.add(sku);
    queue.offer(sku);
    map.put(sku, sku.length());
}
```

| Family | What happened to the duplicate | How you get an element out |
| --- | --- | --- |
| list | kept: four elements | by position: `list.get(2)` |
| set | ignored: three elements | you do not; you ask `contains` or iterate |
| queue | kept: four elements | from the head: `peek()` looks, `poll()` takes |
| map | the second `put` replaced the value of the same key: three pairs | by key: `map.get("CB-7")`; an absent key gives `null` |

A `Map` is not a `Collection` and cannot be assigned to a `Collection` variable. Its parts can: `map.keySet()` is a `Set`, and `map.values()` is a `Collection`.

```sh
javac --release 21 -Xlint:all -Werror CollectionFamilies.java
java CollectionFamilies
```

Expected output:

```text
list  [KB-21, MS-10, KB-21, CB-7] 4 KB-21
set   [KB-21, MS-10, CB-7] 3 true
queue [KB-21, MS-10, KB-21, CB-7] KB-21 KB-21 [MS-10, KB-21, CB-7]
map   {KB-21=5, MS-10=5, CB-7=4} 3 4 null
3 true true false true
```

## Methods Every Collection Has

**Rule: the methods of `Collection` that change it return `true` exactly when the collection was changed by the call.**

`CollectionMethods.java` runs one method on an `ArrayList` and on a `LinkedHashSet`. The method knows only that it has a `Collection<String>`:

```java
System.out.print(label + ": " + items.add("a") + " " + items.add("b") + " " + items.add("a"));
```

For the list, the third `add` returns `true`; for the set it returns `false`, because `a` is already there and nothing changed. Adding a duplicate to a set is not an error.

| Method | Returns | Notes |
| --- | --- | --- |
| `add(e)` | whether the collection changed | Always `true` for a list. |
| `remove(object)` | whether an element was removed | Removes one occurrence. |
| `contains(object)` | whether an equal element exists | |
| `size()`, `isEmpty()` | | |
| `clear()` | nothing | |
| `addAll(other)` | whether the collection changed | |
| `removeAll(other)` | whether the collection changed | Removes every element that `other` contains. |
| `retainAll(other)` | whether the collection changed | Keeps only what `other` contains. |
| `containsAll(other)` | whether every element of `other` is present | |
| `removeIf(condition)` | whether the collection changed | Takes a lambda (Unit 26). |
| `iterator()` | an `Iterator` | Used by the enhanced `for` loop. |
| `toArray()` | an `Object[]` | |

`Collection` has no `get`. Access by position belongs to `List` alone.

```sh
javac --release 21 -Xlint:all -Werror CollectionMethods.java
java CollectionMethods
```

Expected output:

```text
list: true true true [a, b, a] 3 true true false [b, a] true true true false [a, c, d] true [a, c]
set : true true false [a, b] 2 true true false [b] true true true false [c, d] true [c]
x y 2 true
```

Follow the list line once from left to right with the table; then explain each place where the set line differs.

## Equality and Hashing

**Rule: `contains`, `remove` and `indexOf` compare with `equals`; `HashSet` and `HashMap` first use `hashCode` to decide where to look, and only then `equals`.**

`EqualityAndHashing.java` has four small classes with one field, `code`, and asks a list and a `HashSet` whether they contain a second object with the same code:

| Class | `equals` | `hashCode` | Found in the list | Found in the `HashSet` |
| --- | --- | --- | --- | --- |
| `PlainSku` | from `Object`: same object only | from `Object` | no | no |
| `EqualsOnlySku` | compares the code | from `Object` | yes | no |
| `Sku` | compares the code | computed from the code | yes | yes |
| `SkuRecord`, a record | generated | generated | yes | yes |

The second row is the instructive one. The list walks through its elements and calls `equals` on each, so `equals` is enough. The `HashSet` computes the hash code of the object it is asked about, goes to the place where an object with that hash code would be, and finds nothing there, because the stored object has a different hash code. `equals` is never called.

In the file, `EqualsOnlySku` writes out a `hashCode` that returns what `Object` would. That is only because the compiler, with `-Xlint:all`, warns about a class that overrides `equals` alone.

From this follows the contract that every class must keep:

- Objects that are equal by `equals` must have the same hash code.
- Objects with the same hash code need not be equal. A `hashCode` that returns 42 for every object is legal and slow.
- `equals` and `hashCode` should use the same fields.

Strings, the wrapper classes, records and enums keep the contract. For a class of your own you write both methods, or neither.

A set uses the same test to decide what a duplicate is:

```java
Set<Object> distinct = new HashSet<>();
System.out.println(distinct.add(new Sku("MS")) + " " + distinct.add(new Sku("MS")) + " "
        + distinct.add(new PlainSku("MS")) + " " + distinct.add(new PlainSku("MS")) + " " + distinct.size());
```

The second `Sku` is a duplicate. The second `PlainSku` is not, as far as the set can tell.

```sh
javac --release 21 -Xlint:all -Werror EqualityAndHashing.java
java EqualityAndHashing
```

Expected output:

```text
plain:       false false
equals only: true false
both:        true true
record:      true true
true false true true 3
```

## Mutable Keys and Elements

**Rule: an object in a `HashSet`, or a key in a `HashMap`, must not change in the fields that `equals` and `hashCode` use.**

`MutableElements.java` has a `Sku` with a correct `equals` and `hashCode` and a field that is not final:

```java
Sku sku = new Sku("KB-21");
Set<Sku> shelf = new HashSet<>();
shelf.add(sku);
sku.code = "KB-22";
```

The set stored the object at the place for the hash code of `KB-21`. The object now has the hash code of `KB-22`.

```java
System.out.println(shelf.contains(sku) + " " + shelf.contains(new Sku("KB-22")) + " "
        + shelf.contains(new Sku("KB-21")) + " " + shelf.remove(sku));
```

All four are `false`. Asking with the new code leads to a place where nothing is stored. Asking with the old code leads to the right place, where the object no longer equals what is asked for. The object is in the set, as printing the set shows, and can neither be found nor removed. It can even be added a second time.

The cure is to use objects that cannot change as elements and keys: strings, wrapper objects, records with immutable components.

```sh
javac --release 21 -Xlint:all -Werror MutableElements.java
java MutableElements
```

Expected output:

```text
true true
[KB-22] 1
false false false false
true [KB-22, KB-22] 2
```

## Unsupported Operations

**Rule: `List.of`, `Set.of` and `Map.of`, and the `copyOf` methods, create unmodifiable collections that reject `null`; `Set.of` and `Map.of` also reject duplicates.**

Unit 21 covered the list side. `UnsupportedOperations.java` shows the rest:

| Call | Result |
| --- | --- |
| a changing method on any of them, `add`, `put`, `remove`, `clear` | `UnsupportedOperationException` |
| `iterator.remove()` on any of them | `UnsupportedOperationException` |
| `Set.of("a", "a")` | `IllegalArgumentException`: duplicate element |
| `Map.of("a", 1, "a", 2)` | `IllegalArgumentException`: duplicate key |
| `List.of("a", "a")` | fine; a list may have duplicates |
| any of them with a `null` | `NullPointerException` |
| `Set.copyOf(collectionWithDuplicates)` | fine; the duplicates are dropped |

The difference between `Set.of` and `Set.copyOf` is deliberate. When you write the elements out yourself, a duplicate is taken for a mistake. When you copy a collection, dropping duplicates is the purpose.

`Collections.unmodifiableCollection`, `unmodifiableSet` and `unmodifiableMap` create read-only views, like `unmodifiableList`: changes to the collection behind the view show through, while a `copyOf` is a snapshot.

The iteration order of `Set.of` and `Map.of` is not specified and can differ from one run of a program to the next. The file therefore prints sizes and lookups, never such a set itself.

```sh
javac --release 21 -Xlint:all -Werror UnsupportedOperations.java
java UnsupportedOperations
```

Expected output:

```text
2 true 2
Set.of: add rejected
Map.of: put rejected
List.of: iterator.remove rejected
Set.of: duplicate element: a
Map.of: duplicate key: a
2 4
```

## Order and null

**Rule: the implementation decides the encounter order: insertion order, sorted order, or no order you may rely on.**

| Class | Encounter order | `null` |
| --- | --- | --- |
| `ArrayList`, `LinkedList` | by position | allowed |
| `HashSet` | not specified | one `null` element allowed |
| `LinkedHashSet` | insertion order | one `null` element allowed |
| `TreeSet` | sorted | `NullPointerException` |
| `ArrayDeque` | insertion order, from the head | `NullPointerException` |
| `HashMap` | not specified | one `null` key, `null` values allowed |
| `LinkedHashMap` | insertion order of the keys | as `HashMap` |
| `TreeMap` | sorted by key | `null` key: `NullPointerException`; `null` values allowed |
| `List.of`, `Set.of`, `Map.of` | lists by position; sets and maps not specified | `NullPointerException` |

Two reasons explain the rejections. A sorted collection has to compare every new element with the others, and `null` cannot be compared. A queue uses `null` as the answer of `poll()` and `peek()` for "empty", so it cannot allow `null` as an element.

`OrderAndNull.java` builds five collections from the same list and then tries to add `null` to an empty one of each kind. When a question prints a `HashSet` of several elements, look for an answer that does not depend on the order.

```sh
javac --release 21 -Xlint:all -Werror OrderAndNull.java
java OrderAndNull
```

Expected output:

```text
ArrayList     [MS-10, KB-21, CB-7, KB-21]
LinkedHashSet [MS-10, KB-21, CB-7]
TreeSet       [CB-7, KB-21, MS-10]
ArrayDeque    [MS-10, KB-21, CB-7, KB-21]
HashSet       3 elements, order not specified
ArrayList     null accepted
HashSet       null accepted
LinkedHashSet null accepted
TreeSet       null rejected
ArrayDeque    null rejected
HashMap       1 null 2
TreeMap       null key rejected
```

## Sequenced Collections

*Since Java 21.*

**Rule: every collection with a defined encounter order implements `SequencedCollection`, which adds methods for the first and the last element and a reversed view.**

| Interface | Implemented by | Methods |
| --- | --- | --- |
| `SequencedCollection` | `List`, `Deque`, `LinkedHashSet`, `TreeSet` | `getFirst`, `getLast`, `addFirst`, `addLast`, `removeFirst`, `removeLast`, `reversed` |
| `SequencedSet` | `LinkedHashSet`, `TreeSet` | the same; `reversed` returns a `SequencedSet` |
| `SequencedMap` | `LinkedHashMap`, `TreeMap` | `firstEntry`, `lastEntry`, `pollFirstEntry`, `pollLastEntry`, `putFirst`, `putLast`, `reversed` |

`HashSet` and `HashMap` have no defined order and are not sequenced.

`SequencedTypes.java`:

```java
SequencedSet<String> set = new LinkedHashSet<>(List.of("a", "b", "c"));
set.addFirst("c");
set.addLast("a");
System.out.println(set + " " + set.reversed());
```

In a `LinkedHashSet`, `addFirst` and `addLast` with an element that is already present move it to that end. The plain `add` leaves an existing element where it is.

`reversed()` is a view, not a copy:

```java
SequencedCollection<String> reversed = list.reversed();
reversed.addFirst("z");
System.out.println(list + " " + reversed);
```

The first position of the reversed view is the last position of the list, so `z` arrives at the end of `list`.

The `get` and `remove` methods throw `NoSuchElementException` on an empty collection; `firstEntry` and `pollFirstEntry` of a map return `null`. A sorted collection keeps its own order, so `addFirst`, `addLast`, `putFirst` and `putLast` throw `UnsupportedOperationException` on `TreeSet` and `TreeMap`.

```sh
javac --release 21 -Xlint:all -Werror SequencedTypes.java
java SequencedTypes
```

Expected output:

```text
[a, b, c, d] a d [d, c, b, a]
a d [b, c]
[c, b, a] [a, b, c]
[b, c, z] [z, c, b]
{CB-7=5, KB-21=8, MS-10=3} CB-7=5 MS-10=3 CB-7=5 {KB-21=8, MS-10=3}
a [c, b, a]
a sorted set decides the position itself
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a duplicate in `Set.of`.**

```java
String again = "KB-21";
Set<String> skus = Set.of("KB-21", "MS-10", again);
```

Compiles, and throws `IllegalArgumentException`. Fix: `Set.copyOf(List.of(...))`, or a `HashSet`, both of which drop the duplicate quietly.

**Trap 2: a class without `equals` in a list.**

```java
List<Sku> shelf = new ArrayList<>();
shelf.add(new Sku("KB-21"));
System.out.println(shelf.contains(new Sku("KB-21")) + " " + shelf.indexOf(new Sku("KB-21")));
```

Prints `false -1`: `Sku` is a plain class and inherits the `equals` of `Object`. Fix: a record, or `equals` and `hashCode` written by hand.

**Trap 3: `equals` without `hashCode` in a `HashSet`.**

```java
Set<Sku> shelf = new HashSet<>();
shelf.add(new Sku("KB-21"));
shelf.add(new Sku("KB-21"));
System.out.println(shelf.size() + " " + shelf.contains(new Sku("KB-21")));
```

Prints `2 false`, although `Sku` has a correct `equals`. Fix: add `hashCode`.

**Trap 4: changing an element that is in a `HashSet`.**

```java
List<String> basket = new ArrayList<>(List.of("KB-21"));
Set<List<String>> baskets = new HashSet<>();
baskets.add(basket);
basket.add("MS-10");
System.out.println(baskets.contains(basket) + " " + baskets.size());
```

Prints `false 1`. The hash code of a list is computed from its elements, so adding to the list changed it. Fix: store an unmodifiable copy.

**Trap 5: a map as a `Collection`.**

```java
Collection<String> stock = new HashMap<String, Integer>();
```

```text
error: incompatible types: HashMap<String,Integer> cannot be converted to Collection<String>
```

Fix: a `Map` variable; `keySet()` or `values()` when a collection is needed.

**Trap 6: `null` in a `TreeSet`.**

```java
Set<String> skus = new TreeSet<>();
skus.add("KB-21");
skus.add(null);
```

Throws `NullPointerException`. Fix: a `HashSet` or `LinkedHashSet`, if `null` must be stored.

**Trap 7: `get` on a set.**

```java
Set<String> skus = new LinkedHashSet<>(Set.of("KB-21"));
System.out.println(skus.get(0));
```

```text
error: cannot find symbol
  symbol:   method get(int)
```

A set has no positions. Fix: iterate; or, for a sequenced set, declare the variable as `LinkedHashSet` or `SequencedSet` and call `getFirst()`.

**Trap 8: `iterator.remove()` on an unmodifiable list.**

```java
List<String> skus = List.of("KB-21", "MS-10");
Iterator<String> iterator = skus.iterator();
System.out.println(iterator.next());
iterator.remove();
```

Prints `KB-21`, then throws `UnsupportedOperationException`. Reading through the iterator is fine; removing is a change. Fix: copy into an `ArrayList`.

## Worked Trace

`FulfillmentCollections` has four fields, one of each family:

```java
private final List<String> orderLines = new ArrayList<>();
private final Set<String> distinctSkus = new LinkedHashSet<>();
private final Queue<String> packingQueue = new ArrayDeque<>();
private final SequencedMap<String, String> orderStates = new LinkedHashMap<>();
```

`accept(orderId, sku)` writes to all four. `main` accepts `O-100` with `KB-21`, `O-101` with `MS-10` and `O-102` with `KB-21`.

| Line of output | Collection | Why |
| --- | --- | --- |
| `Lines: [KB-21, MS-10, KB-21]` | list | Keeps duplicates and order. |
| `Distinct SKUs: 2` | set | The second `KB-21` changed nothing. |
| `Queue: [O-100, O-101, O-102]` | queue | Order of arrival. |
| `State O-101: ACCEPTED` | map | Lookup by key. |
| `Packed: O-100` | queue, map | `poll()` takes the head; `put` with an existing key replaces its value by `PACKED`. |
| `Queue after pack: [O-101, O-102]` | queue | The head is gone. |
| `Forward/reversed: [KB-21, MS-10, KB-21, CB-7]/[CB-7, KB-21, MS-10, KB-21]` | list | `addFirst` on the reversed view appends to the list itself. |
| `State endpoints: O-100=PACKED/O-102=ACCEPTED` | map | `firstEntry()` of the map, and `firstEntry()` of its reversed view, which is the last entry. Replacing the value of `O-100` did not move it. |

The getters `orderLines()`, `distinctSkus()`, `queuedOrders()` and `orderStates()` return `copyOf` snapshots, so a caller cannot change the fields through them. The two methods whose names start with `mutable` hand out the real objects, and the last two lines of the output use them to show that a reversed view writes through.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

public class Q01 {
    public static void main(String[] args) {
        List<Collection<String>> all = List.of(new ArrayList<>(), new LinkedHashSet<>(), new TreeSet<>(),
                new ArrayDeque<>());
        for (Collection<String> collection : all) {
            for (String item : new String[] {"c", "a", "c", "b"}) {
                collection.add(item);
            }
            System.out.print(collection + " ");
        }
        System.out.println();
    }
}
```

- [ ] A. `[c, a, c, b] [c, a, b] [a, b, c] [c, a, c, b]`
- [ ] B. `[c, a, c, b] [a, b, c] [a, b, c] [c, a, c, b]`
- [ ] C. `[c, a, c, b] [c, a, b] [a, b, c] [c, a, b]`
- [ ] D. `[c, a, c, b] [a, c, b] [a, b, c] [b, c, a, c]`
- [ ] E. `[a, b, c, c] [c, a, b] [a, b, c] [c, a, c, b]`

<details><summary>Show answer</summary>

A. The list keeps everything in order. The `LinkedHashSet` drops the second `c` and keeps insertion order, with `c` at its first position. The `TreeSet` drops the duplicate and sorts. The `ArrayDeque` is no set: it keeps the duplicate, in order of arrival. B sorts the `LinkedHashSet`. C takes the duplicate out of the deque. D moves the repeated element and reverses the deque. E sorts the list.

[Read more](#order-and-null)
</details>

<br>

2. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

public class Q02 {
    static String run(Collection<Integer> numbers) {
        String result = "" + numbers.add(7) + numbers.add(7) + numbers.remove(7) + numbers.remove(8);
        return result + numbers.size();
    }

    public static void main(String[] args) {
        System.out.println(run(new ArrayList<>()));
        System.out.println(run(new HashSet<>()));
    }
}
```

- [ ] A. `truetruetruefalse1`, then `truefalsetruefalse0`
- [ ] B. `truetruetruefalse1`, then `truetruetruefalse1`
- [ ] C. `truetruetruefalse1`, then `truefalsetruefalse1`
- [ ] D. `truetruetruetrue0`, then `truefalsetruefalse0`
- [ ] E. An `IndexOutOfBoundsException`

<details><summary>Show answer</summary>

A. In the list, both `add` calls change it; `remove(7)` removes one 7, and `remove(8)` finds nothing: one element is left. In the set, the second `add` changes nothing and returns `false`; after the `remove` the set is empty. B treats the set like a list. C forgets that the set held only one 7. D lets `remove` of an absent value return `true`. E would be right for a variable of type `List`, where `remove(7)` would select the index version. Here the variable is a `Collection`, which has only `remove(Object)`, so the 7 is boxed.

[Read more](#methods-every-collection-has)
</details>

<br>

3. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Q03 {
    static class Tag {
        final String name;

        Tag(String name) {
            this.name = name;
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    record Label(String name) {
    }

    public static void main(String[] args) {
        List<Object> list = new ArrayList<>(List.of(new Tag("x"), new Label("x")));
        Set<Object> set = new HashSet<>(list);
        set.add(new Tag("x"));
        set.add(new Label("x"));
        System.out.println(list.contains(new Tag("x")) + " " + set.contains(new Tag("x")) + " "
                + list.contains(new Label("x")) + " " + set.contains(new Label("x")) + " " + set.size());
    }
}
```

- [ ] A. `false false true true 3`
- [ ] B. `true true true true 2`
- [ ] C. `false true true true 2`
- [ ] D. `false false true true 4`
- [ ] E. `false false false false 4`

<details><summary>Show answer</summary>

A. `Tag` overrides `hashCode` only. Its `equals` is the one from `Object`, so no second `Tag` is ever equal to the first, in the list or in the set; the same hash code only sends them to the same place, where `equals` then says no. A record has both methods. The set ends with two different `Tag` objects and one `Label`. B and C take an equal hash code for equality. D counts the second `Label` as new. E forgets what a record generates.

[Read more](#equality-and-hashing)
</details>

<br>

4. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Q04 {
    static class Box {
        int weight;

        Box(int weight) {
            this.weight = weight;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Box box && weight == box.weight;
        }

        @Override
        public int hashCode() {
            return Objects.hash(weight);
        }
    }

    public static void main(String[] args) {
        Box box = new Box(5);
        Set<Box> boxes = new HashSet<>();
        boxes.add(box);
        box.weight = 9;
        boolean first = boxes.contains(box);
        boolean second = boxes.contains(new Box(5));
        box.weight = 5;
        System.out.println(first + " " + second + " " + boxes.contains(box) + " " + boxes.add(new Box(5)) + " "
                + boxes.size());
    }
}
```

- [ ] A. `false false true false 1`
- [ ] B. `true false true false 1`
- [ ] C. `false true true false 1`
- [ ] D. `false false true true 2`
- [ ] E. `false false false true 2`

<details><summary>Show answer</summary>

A. The box is stored at the place for weight 5. While its weight is 9, a search for it looks at the place for 9 and finds nothing; a search for a box of weight 5 looks at the right place and finds an object that does not equal it. When the weight is 5 again, everything fits once more: the box is found, and another box of weight 5 is a duplicate. B thinks the set tracks the object. C thinks the set remembers the old state. D and E do not see that the mutation was undone.

[Read more](#mutable-keys-and-elements)
</details>

<br>

5. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Q05 {
    public static void main(String[] args) {
        String a = "a";
        String none = null;
        List<String> withNull = new ArrayList<>(Arrays.asList("x", none));
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object made = switch (attempt) {
                    case 1 -> Set.of("a", "b", a);
                    case 2 -> List.of("a", "b", a);
                    case 3 -> Set.copyOf(List.of("a", "b", a));
                    case 4 -> Map.of("k", 1, "k", 2);
                    case 5 -> List.copyOf(withNull);
                    default -> Arrays.asList("a", none);
                };
                System.out.print(attempt + ":ok ");
            } catch (IllegalArgumentException problem) {
                System.out.print(attempt + ":IAE ");
            } catch (NullPointerException problem) {
                System.out.print(attempt + ":NPE ");
            }
        }
        System.out.println();
    }
}
```

- [ ] A. `1:IAE 2:ok 3:ok 4:IAE 5:NPE 6:ok`
- [ ] B. `1:IAE 2:IAE 3:IAE 4:IAE 5:NPE 6:NPE`
- [ ] C. `1:ok 2:ok 3:ok 4:ok 5:NPE 6:ok`
- [ ] D. `1:IAE 2:ok 3:IAE 4:IAE 5:ok 6:ok`
- [ ] E. `1:IAE 2:ok 3:ok 4:IAE 5:NPE 6:NPE`

<details><summary>Show answer</summary>

A. `Set.of` rejects a duplicate element and `Map.of` a duplicate key, each with `IllegalArgumentException`. `List.of` accepts duplicates. `Set.copyOf` drops them. `List.copyOf` rejects a `null` in its source. `Arrays.asList` accepts `null`. B forbids duplicates in lists and `null` everywhere. C thinks sets and maps drop duplicates in every case. D mixes up `of` and `copyOf`. E forbids `null` in `Arrays.asList`.

[Read more](#unsupported-operations)
</details>

<br>

6. Choose three. Which lines do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.SequencedCollection;
import java.util.Set;
import java.util.TreeSet;

public class Q06 {
    public static void main(String[] args) {
        Collection<String> a = new ArrayList<>();
        Collection<String> b = new HashMap<String, String>();
        List<String> c = new HashSet<String>();
        Set<String> d = new TreeSet<>();
        Queue<String> e = new ArrayDeque<>();
        Iterable<String> f = new HashSet<>();
        SequencedCollection<String> g = new HashSet<String>();
        SequencedCollection<String> h = new TreeSet<>();
        System.out.println("" + a + b + c + d + e + f + g + h);
    }
}
```

- [ ] A. `Collection<String> b = new HashMap<String, String>();`
- [ ] B. `List<String> c = new HashSet<String>();`
- [ ] C. `Queue<String> e = new ArrayDeque<>();`
- [ ] D. `Iterable<String> f = new HashSet<>();`
- [ ] E. `SequencedCollection<String> g = new HashSet<String>();`
- [ ] F. `SequencedCollection<String> h = new TreeSet<>();`

<details><summary>Show answer</summary>

A, B and E. A map is not a collection. A set is not a list. A `HashSet` has no defined order and is not sequenced. C compiles: `ArrayDeque` implements `Deque`, which extends `Queue`. D compiles: every collection is `Iterable`. F compiles: a `TreeSet` has a first and a last element.

[Read more](#the-four-families)
</details>

<br>

7. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet;

public class Q07 {
    public static void main(String[] args) {
        Collection<Integer> stock = new TreeSet<>(List.of(5, 1, 3));
        Collection<Integer> order = new ArrayList<>(List.of(3, 3, 4));
        System.out.print(stock.addAll(order) + " " + stock + " ");
        System.out.print(order.removeAll(List.of(3)) + " " + order + " ");
        System.out.print(stock.containsAll(order) + " " + stock.retainAll(List.of(1, 4, 9)) + " " + stock + " ");
        System.out.println(stock.addAll(List.of(1, 4)));
    }
}
```

- [ ] A. `true [1, 3, 4, 5] true [4] true true [1, 4] false`
- [ ] B. `true [1, 3, 3, 4, 5] true [4] true true [1, 4] false`
- [ ] C. `true [1, 3, 4, 5] true [3, 4] false true [1, 4] false`
- [ ] D. `true [5, 1, 3, 4] true [4] true true [1, 4] true`
- [ ] E. `true [1, 3, 4, 5] true [4] true false [1, 4, 9] true`

<details><summary>Show answer</summary>

A. `addAll` adds only the 4 to the sorted set, which is a change. `removeAll(List.of(3))` removes both 3s from the list. The set contains the remaining 4. `retainAll` removes 3 and 5; it never adds, so no 9 appears. The last `addAll` changes nothing and returns `false`. B keeps duplicates in a set. C removes one occurrence only. D keeps insertion order in a `TreeSet`. E lets `retainAll` add.

[Read more](#methods-every-collection-has)
</details>

<br>

8. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedSet;

public class Q08 {
    public static void main(String[] args) {
        SequencedSet<String> set = new LinkedHashSet<>(List.of("a", "b", "c", "d"));
        set.addLast("b");
        set.add("a");
        SequencedSet<String> back = set.reversed();
        back.addFirst("e");
        System.out.println(set + " " + back.getFirst() + set.getFirst() + " " + set.removeLast() + back.removeLast());
    }
}
```

- [ ] A. `[a, c, d, b, e] ea ea`
- [ ] B. `[a, b, c, d, e] ea ea`
- [ ] C. `[e, a, c, d, b] ee ba`
- [ ] D. `[c, d, b, a, e] ec ec`
- [ ] E. An `UnsupportedOperationException`

<details><summary>Show answer</summary>

A. `addLast("b")` moves the existing `b` to the end: `[a, c, d, b]`. The plain `add("a")` leaves `a` where it is. `addFirst` on the reversed view adds at the end of the set itself. The view's first element is `e`, the set's is `a`. `set.removeLast()` takes `e`; the view's last element is the set's first, `a`. B leaves `b` in place. C adds `e` at the front of the set. D lets `add` move `a`. E would be right for a `TreeSet`.

[Read more](#sequenced-collections)
</details>

<br>

9. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

public class Q09 {
    public static void main(String[] args) {
        List<Collection<String>> all = List.of(new ArrayList<>(), new HashSet<>(), new LinkedHashSet<>(),
                new TreeSet<>(), new ArrayDeque<>());
        int attempt = 0;
        for (Collection<String> collection : all) {
            attempt++;
            try {
                collection.add(null);
                collection.add(null);
                System.out.print(attempt + ":" + collection.size() + " ");
            } catch (NullPointerException problem) {
                System.out.print(attempt + ":NPE ");
            }
        }
        System.out.println();
    }
}
```

- [ ] A. `1:2 2:1 3:1 4:NPE 5:NPE`
- [ ] B. `1:2 2:2 3:2 4:NPE 5:NPE`
- [ ] C. `1:2 2:1 3:1 4:1 5:2`
- [ ] D. `1:2 2:NPE 3:NPE 4:NPE 5:NPE`
- [ ] E. `1:2 2:1 3:1 4:NPE 5:2`

<details><summary>Show answer</summary>

A. A list accepts `null` twice. `HashSet` and `LinkedHashSet` accept one `null`; the second is a duplicate. `TreeSet` cannot compare `null`, and `ArrayDeque` reserves `null` for "empty": both throw. B forgets that `null` is an element like any other in a set. C lets every collection accept `null`. D forbids `null` in all sets. E allows it in a deque.

[Read more](#order-and-null)
</details>

<br>

10. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q10 {
    public static void main(String[] args) {
        List<Integer> list = List.of(1, 2, 3);
        Set<Integer> hashed = Set.of(3, 2, 1);
        Set<Integer> sorted = new TreeSet<>(list);
        Set<Integer> linked = new LinkedHashSet<>(List.of(2, 3, 1));
        System.out.println(hashed.equals(sorted) + " " + sorted.equals(linked) + " " + list.equals(sorted) + " "
                + list.equals(new ArrayList<>(sorted)) + " " + list.equals(new ArrayList<>(linked)) + " "
                + (hashed.hashCode() == linked.hashCode()));
    }
}
```

- [ ] A. `true true false true false true`
- [ ] B. `false false false true false false`
- [ ] C. `true true true true true true`
- [ ] D. `true false false true false true`
- [ ] E. `true true false true true true`

<details><summary>Show answer</summary>

A. Two sets are equal when they contain the same elements; neither the class nor the order matters. A list is never equal to a set. Two lists are equal when the elements agree position by position: a list built from the sorted set is `[1, 2, 3]`, and one built from the linked set is `[2, 3, 1]`. Equal sets have equal hash codes. B requires the same class. C ignores the difference between list and set, and the order in lists. D lets the order matter for sets. E ignores the order in lists.

[Read more](#the-four-families)
</details>

## Practice Lab

Write `PackingBoard.java` in a folder of your own: one class with a `main` method, a nested record and four fields.

1. The record `Line` has the components `orderId` and `sku`.
2. The fields are a list of lines, a set of distinct product codes that keeps insertion order, a queue of order ids that wait for packing, and a map from order id to state that keeps insertion order. Declare each with its interface.
3. `boolean accept(String orderId, String sku)` returns `false` and changes nothing if exactly this line is already in the list. Otherwise it adds the line and the product code; if the order id is new, it also puts the id into the queue and sets its state to `ACCEPTED`. Use `contains` and `containsKey`.
4. `String packNext()` takes the next order id from the queue, sets its state to `PACKED` and returns the id. On an empty queue it returns `null`.
5. `List<Line> lines()` returns a snapshot that cannot be changed.
6. In `main`, accept `O-1` with `KB-21`, `O-1` with `MS-10`, `O-2` with `KB-21`, and `O-1` with `KB-21` again. Print the four results on one line.
7. Print the number of lines, the set and the queue.
8. Pack once and print the id, the map and the queue. Then pack twice more and print both ids and the map.
9. Take a snapshot, accept `O-3` with `CB-7`, and print the size of the snapshot, the size of a new snapshot, and whether the old one contains a new `Line` object for `O-2` and `KB-21`. Then try to clear the snapshot.
10. Write down the six lines you expect before you run it with `java PackingBoard.java`. Then turn `Line` into a plain class with two fields and no methods, and explain each line of the output that changes.

Try it before you open the model solution in [`solution/PackingBoard.java`](solution/PackingBoard.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 23](../23-sets-queues-and-ordering/unit-23.md) goes into sets and queues, and into the two ways of telling Java in which order objects belong: `Comparable` and `Comparator`.
