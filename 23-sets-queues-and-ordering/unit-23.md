[Index](../README.md) | Previous: [22 Collections Overview](../22-collections-overview/unit-22.md) | Next: [24 Maps and Generics](../24-maps-and-generics/unit-24.md)

# Sets, Queues, and Ordering

| | |
| --- | --- |
| Exam objective | Working with Arrays and Collections: create arrays, `List`, `Set`, `Map` and `Deque` collections, and add, remove, update, retrieve and sort their elements. This unit covers `Set`, `Queue`, the first part of `Deque`, and sorting with `Comparable` and `Comparator`. |
| Prerequisites | [Unit 22](../22-collections-overview/unit-22.md) (the collection families, `equals` and `hashCode`) and [Unit 21](../21-lists-and-arraylist/unit-21.md) (lists). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can say what a `HashSet`, a `LinkedHashSet` and a `TreeSet` contain after a series of calls, and in which order. You can find neighbours and ranges in a `TreeSet`. You can give a class a natural order, write a `Comparator` for any other order, and combine comparators. You can say which elements a sorted set treats as duplicates, and why that can differ from `equals`. And you can follow a queue, a deque used as a stack, and a priority queue through any sequence of calls, including the calls on an empty queue.

## First Mental Model

Three questions sort out everything in this unit.

**Is it there already?** A set answers this for every element you add. `HashSet` and `LinkedHashSet` ask `equals` and `hashCode`. `TreeSet` asks its ordering: two elements that compare as equal are one element to it.

**Which comes first?** Java does not know how to order your objects until you say so. There are two ways to say it. The class itself can state its one natural order by implementing `Comparable`. Or a separate object, a `Comparator`, can state any order you like, and there can be many of them for the same class.

**Who is next?** A queue hands out one element at a time. An `ArrayDeque` hands them out in the order of arrival, or, used as a stack, in the opposite order. A `PriorityQueue` hands out the smallest one, by the same ordering rules as a `TreeSet`.

## Vocabulary

| Term | Meaning |
| --- | --- |
| natural order | The order a class defines for its own objects through `Comparable`. |
| `Comparable<T>` | The interface with `int compareTo(T other)`. |
| `Comparator<T>` | The interface with `int compare(T first, T second)`; an order defined outside the class. |
| consistent with equals | Said of an ordering in which two objects compare as 0 exactly when they are equal. |
| `NavigableSet` | The interface of `TreeSet` with the methods for neighbours and ranges. |
| head | The element of a queue that is handed out next. |
| FIFO | First in, first out: the order of a queue. |
| LIFO | Last in, first out: the order of a stack. |
| deque | A double-ended queue; pronounced "deck". |
| priority queue | A queue whose head is always its smallest element. |

## Run This Unit

Open a terminal in this folder. The main example schedules dispatch tasks: `DispatchTask` is a record with a natural order, `DispatchScheduler` holds two queues and a comparator, and `DispatchOrderingApplication` puts three tasks through sets and queues.

```sh
javac --release 21 -Xlint:all -Werror DispatchTask.java DispatchScheduler.java DispatchOrderingApplication.java
java DispatchOrderingApplication
```

Expected output:

```text
Unique/insertion: 3/[O-100, O-101, O-102]
Natural IDs: [O-100, O-101, O-102]
Dispatch ranking: [O-102, O-101, O-100]
Priority-only distinct: 2
FIFO next: O-100
Priority order: [O-102, O-101, O-100]
Priority next: O-102
Empty peek/poll: null/null
Empty remove rejected
```

The [Worked Trace](#worked-trace) follows the nine lines.

## Hash, Linked and Sorted Sets

**Rule: all three set classes hold each element once; they differ in the order of iteration and in how they recognise a duplicate.**

| Class | Order of iteration | Duplicate test | Needs |
| --- | --- | --- | --- |
| `HashSet` | not specified | `hashCode`, then `equals` | a correct `equals` and `hashCode` |
| `LinkedHashSet` | insertion order | `hashCode`, then `equals` | the same |
| `TreeSet` | sorted | the ordering: `compareTo` or `compare` gives 0 | comparable elements or a comparator; no `null` |

`SetKinds.java` builds all three from the same list of five arrivals with two duplicates. Each has three elements. The sets are equal to each other, since equality of sets looks only at the elements.

Adding an element that is present returns `false` and changes nothing, not even the position in a `LinkedHashSet`.

Sets do the operations of set theory with the bulk methods of `Collection`. Each of them changes the set it is called on, so work on a copy:

```java
Set<String> union = new TreeSet<>(warehouse);
union.addAll(shop);
Set<String> intersection = new TreeSet<>(warehouse);
intersection.retainAll(shop);
Set<String> difference = new TreeSet<>(warehouse);
difference.removeAll(shop);
```

```sh
javac --release 21 -Xlint:all -Werror SetKinds.java
java SetKinds
```

Expected output:

```text
3 [MS-10, KB-21, CB-7] [CB-7, KB-21, MS-10]
true true false true true [KB-21, CB-7, HD-5]
[A, B, C, D, E] [C, D] [A, B] [A, B, C, D]
```

## Navigating a TreeSet

**Rule: `lower` and `higher` exclude the value you ask about, `floor` and `ceiling` include it; all four return `null` when there is no such element.**

`TreeSetNavigation.java` works on the set `[10, 20, 30, 40]`:

| Method | Meaning | For 20 | For 25 |
| --- | --- | --- | --- |
| `lower(x)` | the greatest element less than `x` | 10 | 20 |
| `floor(x)` | the greatest element less than or equal to `x` | 20 | 20 |
| `ceiling(x)` | the least element greater than or equal to `x` | 20 | 30 |
| `higher(x)` | the least element greater than `x` | 30 | 30 |

`first()` and `last()` give the two ends and throw `NoSuchElementException` on an empty set. `pollFirst()` and `pollLast()` remove an end and return it, or `null` on an empty set.

**Rule: `headSet`, `tailSet` and `subSet` return views of a range; the start of a range is included and the end is not, unless a `boolean` argument says otherwise.**

| Call | Result for `[10, 20, 30, 40]` |
| --- | --- |
| `headSet(30)` | `[10, 20]`: everything below 30 |
| `tailSet(30)` | `[30, 40]`: everything from 30 on |
| `subSet(20, 40)` | `[20, 30]` |
| `headSet(30, true)` | `[10, 20, 30]` |
| `tailSet(30, false)` | `[40]` |
| `descendingSet()` | `[40, 30, 20, 10]` |

`headSet` excludes its argument and `tailSet` includes it. That is the same convention as everywhere else: start included, end excluded.

The results are views. An element added to the set appears in the view if it lies in the range, and a removal through the view removes from the set. Adding to a view an element outside its range throws `IllegalArgumentException`.

```java
NavigableSet<Integer> cheap = prices.headSet(30, false);
prices.add(5);
cheap.remove(10);
System.out.println(cheap + " " + prices);
```

```sh
javac --release 21 -Xlint:all -Werror TreeSetNavigation.java
java TreeSetNavigation
```

Expected output:

```text
[10, 20, 30, 40] 10 40
10 20 20 30
null 20 30 null
[10, 20] [30, 40] [20, 30]
[10, 20, 30] [40] [40, 30, 20, 10]
[5, 20] [5, 20, 30, 40]
35 is outside the range of the view
5 40 [20, 30]
```

## Comparable

**Rule: `a.compareTo(b)` returns a negative number when `a` comes before `b`, zero when they have the same rank, and a positive number when `a` comes after `b`.**

Only the sign counts. `"a".compareTo("b")` is -1 and `"apple".compareTo("apply")` is -20, the difference of the two characters where the strings first differ; both mean "before".

`String`, the wrapper classes, enums and the date classes implement `Comparable`. A class of your own does it like this, in `NaturalOrder.java`:

```java
record Parcel(String id, int weight) implements Comparable<Parcel> {
    @Override
    public int compareTo(Parcel other) {
        return Integer.compare(weight, other.weight);
    }
}
```

The type argument in `Comparable<Parcel>` is what makes the parameter a `Parcel`. `Integer.compare(x, y)` is the safe way to compare two `int` values.

With a natural order, objects can be sorted without further help: `Collections.sort(parcels)`, `Collections.max(parcels)`, `new TreeSet<>(parcels)`, `Arrays.sort(array)`.

Without one, the two kinds of failure differ:

- `Collections.sort(list)` and `Collections.max(list)` do not compile for a list of a type that is not `Comparable`. Their declarations demand it.
- `new TreeSet<Label>()` compiles, and so does `add`. The first `add` throws `ClassCastException`, because the set tries to cast the element to `Comparable`.

```sh
javac --release 21 -Xlint:all -Werror NaturalOrder.java
java NaturalOrder
```

Expected output:

```text
-1 1 0 -1 1 -20
1 -1 0
P-2 P-3 P-1 P-1 P-2
a Label cannot be compared
```

## Comparator

**Rule: a `Comparator` is an object with the method `compare(first, second)`, which returns a negative number, zero or a positive number by the same convention as `compareTo`.**

A comparator is used when a class has no natural order, or when you want another one. It is passed where the sorting happens: `list.sort(comparator)`, `Collections.sort(list, comparator)`, `Arrays.sort(array, comparator)`, `new TreeSet<>(comparator)`, `new PriorityQueue<>(comparator)`.

`Comparators.java` writes the first one as a lambda (Unit 26):

```java
Comparator<Parcel> byWeight = (first, second) -> Integer.compare(first.weight(), second.weight());
```

Read it as: "given two parcels, the answer is the comparison of their weights."

Usually you do not write `compare` yourself. You name the property to sort by, and a static method of `Comparator` builds the comparator:

```java
parcels.sort(Comparator.comparing(Parcel::id).reversed());
```

`Parcel::id` is a method reference (Unit 27); read it as "the id of a parcel".

| Method | Gives |
| --- | --- |
| `Comparator.comparing(property)` | order by a property that is itself comparable |
| `Comparator.comparingInt(property)` | the same for an `int` property, without boxing; also `comparingLong`, `comparingDouble` |
| `Comparator.naturalOrder()` | the natural order as a comparator |
| `Comparator.reverseOrder()` | the natural order backwards |
| `comparator.reversed()` | this comparator backwards |
| `comparator.thenComparing(next)` | this comparator, and for elements it calls equal, the next one |
| `Comparator.nullsFirst(comparator)`, `nullsLast` | a comparator that accepts `null` and puts it first or last |
| `String.CASE_INSENSITIVE_ORDER` | strings without regard to case |

A chain is read from left to right, and each method applies to everything before it:

```java
Comparator<Parcel> byZone = Comparator.comparing(Parcel::zone, Comparator.nullsFirst(Comparator.naturalOrder()));
parcels.sort(byZone.thenComparing(Comparator.comparingInt(Parcel::weight).reversed()));
```

This sorts by zone, with a missing zone first; within a zone, the heaviest parcel first. The `reversed()` stands inside the parentheses and reverses the weight only. Written at the very end of the chain, it would reverse the zones as well.

`comparing(Parcel::zone)` alone throws `NullPointerException` when a zone is `null`. The second argument says how to compare the zones, and `nullsFirst` makes that null-safe.

`list.sort` and `Collections.sort` are stable: elements that the comparator calls equal keep their previous order. In the first line of the output, `P-2` stays before `P-4`; both weigh 10.

```sh
javac --release 21 -Xlint:all -Werror Comparators.java
java Comparators
```

Expected output:

```text
by weight:            P-2 P-4 P-3 P-1
by id, reversed:      P-4 P-3 P-2 P-1
by zone, then weight: P-4 P-3 P-1 P-2
by weight, then id:   P-2 P-4 P-3 P-1
[kb, ab, MS, Cb] [ab, Cb, kb, MS] [Cb, MS, ab, kb]
[kb, MS, Cb] MS
```

## Sorted-Set Duplicate Rules

**Rule: a `TreeSet` never calls `equals`; two elements for which its ordering returns 0 are the same element to it, and the second one is not added.**

`SortedSetDuplicates.java` puts `AA`, `BB`, `C` and `aa` into four sets:

```java
Set<String> byLength = new TreeSet<>(Comparator.comparing(String::length));
byLength.addAll(codes);
Set<String> ignoringCase = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
ignoringCase.addAll(codes);
```

| Set | Content | Why |
| --- | --- | --- |
| `HashSet` | four elements | Four different strings. |
| `TreeSet`, natural order | `[AA, BB, C, aa]` | Four different ranks. |
| `TreeSet` by length | `[C, AA]` | `BB` and `aa` have the length of `AA`, which was first. |
| `TreeSet` ignoring case | `[AA, BB, C]` | `aa` ranks with `AA`. |

The element that was there first stays; the later one is dropped, and `add` returns `false`.

`contains` and `remove` use the ordering too:

```java
System.out.println(byLength.add("ZZ") + " " + byLength.contains("ZZ") + " " + byLength.contains("zz") + " "
        + byLength.remove("QQ") + " " + byLength);
```

`ZZ` is not added, since a string of length 2 is present. The set claims to contain `ZZ` and `zz`, which it never saw. And `remove("QQ")` removes `AA`.

The same holds for the keys of a `TreeMap` and for a natural order: a `compareTo` that looks at one field makes a `TreeSet` drop every object that agrees in that field.

```sh
javac --release 21 -Xlint:all -Werror SortedSetDuplicates.java
java SortedSetDuplicates
```

Expected output:

```text
4 [AA, BB, C, aa] [C, AA] [AA, BB, C]
false true true true [C]
```

## Inconsistent Comparators

**Rule: an ordering should return 0 exactly for the pairs that `equals` calls equal; one that does not is legal, and makes sorted collections disagree with all others.**

`InconsistentComparators.java`:

```java
Set<String> byLength = new TreeSet<>(Comparator.comparing(String::length));
byLength.addAll(List.of("AA", "BB", "C"));
Set<String> plain = Set.of("BB", "C");
System.out.println(byLength + " " + byLength.contains("BB") + " " + plain.contains("AA") + " "
        + byLength.equals(plain) + " " + plain.equals(byLength));
```

`byLength` holds `C` and `AA`. It says it contains `BB`. Asked whether it equals the set of `BB` and `C`, it checks the size and then asks itself whether it contains each of those elements: `true`. The other set, asked the same question in the other direction, looks for `AA` by `equals`: `false`. So `a.equals(b)` and `b.equals(a)` differ, which `equals` promises never to do. Nothing throws.

To make an ordering consistent, end the chain with a property that tells unequal objects apart: `Comparator.comparing(String::length).thenComparing(Comparator.naturalOrder())`.

The second mistake in the file is arithmetic:

```java
Comparator<Integer> bySubtraction = (first, second) -> first - second;
```

Subtraction gives the right sign as long as it does not overflow. `Integer.MAX_VALUE - (-2)` overflows to a negative number, so this comparator places the largest `int` before -2. Use `Integer.compare`, which the second comparator in the file refers to as `Integer::compare`.

```sh
javac --release 21 -Xlint:all -Werror InconsistentComparators.java
java InconsistentComparators
```

Expected output:

```text
[C, AA] true false true false
[2147483647, -2, 1]
[-2, 1, 2147483647]
-2147483647 1
```

## Queues

**Rule: a `Queue` has two methods for each of its three operations: one throws when the operation cannot be done, the other returns a special value.**

| Operation | Throws | Returns a special value |
| --- | --- | --- |
| add at the tail | `add(e)`: `IllegalStateException` if the queue is full | `offer(e)`: `false` if the queue is full |
| take the head | `remove()`: `NoSuchElementException` if empty | `poll()`: `null` if empty |
| look at the head | `element()`: `NoSuchElementException` if empty | `peek()`: `null` if empty |

An `ArrayDeque` is never full, so `add` and `offer` behave alike there. The difference that questions use is on the empty queue: `poll()` and `peek()` return `null`; `remove()` and `element()` throw.

`QueueMethods.java`:

```java
Queue<String> orders = new ArrayDeque<>();
System.out.println(orders.offer("O-1") + " " + orders.add("O-2") + " " + orders.offer("O-3") + " " + orders);
System.out.println(orders.peek() + " " + orders.element() + " " + orders.size());
System.out.println(orders.poll() + " " + orders.remove() + " " + orders);
```

`peek` and `element` leave the queue as it is. `poll` and `remove` shorten it. Because `null` means "empty", a queue does not accept `null` as an element.

`Queue` also inherits `remove(Object)` from `Collection`, which removes a given element wherever it stands. With an argument it is a different method.

```sh
javac --release 21 -Xlint:all -Werror QueueMethods.java
java QueueMethods
```

Expected output:

```text
true true true [O-1, O-2, O-3]
O-1 O-1 3
O-1 O-2 [O-3]
O-3 null null true
remove() on an empty queue throws
element() on an empty queue throws
```

## Double-Ended Queues

**Rule: a `Deque` has every queue method twice, once for each end; `push`, `pop` and `peek` work at the front, which makes a deque a stack.**

| | Front | Back |
| --- | --- | --- |
| add, throwing | `addFirst(e)`, `push(e)` | `addLast(e)`, `add(e)` |
| add, special value | `offerFirst(e)` | `offerLast(e)`, `offer(e)` |
| take, throwing | `removeFirst()`, `remove()`, `pop()` | `removeLast()` |
| take, special value | `pollFirst()`, `poll()` | `pollLast()` |
| look, throwing | `getFirst()`, `element()` | `getLast()` |
| look, special value | `peekFirst()`, `peek()` | `peekLast()` |

The methods inherited from `Queue` add at the back and take from the front: that is a queue. The stack methods add and take at the front. `DequeEnds.java`:

```java
Deque<String> stack = new ArrayDeque<>();
stack.push("first");
stack.push("second");
stack.push("third");
System.out.println(stack + " " + stack.peek() + " " + stack.pop() + " " + stack.pop() + " " + stack);
```

A deque prints from front to back, so the element pushed last stands first: `[third, second, first]`.

Mixing the two styles is legal and is what questions do:

```java
queue.offer("first");
queue.offer("second");
queue.push("urgent");
```

`push` puts `urgent` in front of the two that were offered, and the next `poll()` returns it. Draw the deque after every call. Unit 25 returns to `Deque` with the full set of methods.

```sh
javac --release 21 -Xlint:all -Werror DequeEnds.java
java DequeEnds
```

Expected output:

```text
[1, 2, 3, 4] 1 4
1 4 [2, 3]
[third, second, first] third third second [first]
[urgent, first, second] urgent second
```

## Priority Queues

**Rule: the head of a `PriorityQueue` is its smallest element by natural order or by its comparator; only `peek` and `poll` follow that order, iteration and printing do not.**

`PriorityQueues.java`:

```java
Queue<Integer> natural = new PriorityQueue<>(List.of(30, 10, 40, 20));
System.out.print(natural.peek() + " " + natural.size() + ":");
while (!natural.isEmpty()) {
    System.out.print(" " + natural.poll());
}
```

The elements come out as 10, 20, 30, 40, whatever the order of insertion. To get the largest first, give a reversed comparator.

A priority queue is not a set and keeps duplicates. It needs comparable elements or a comparator, like a `TreeSet`, and rejects `null`. Inside, it keeps its elements in an order that is only partly sorted. `System.out.println(queue)` and an enhanced `for` loop show that inner order, which is not the order of `poll`. The only element whose position you can rely on is the head.

```sh
javac --release 21 -Xlint:all -Werror PriorityQueues.java
java PriorityQueues
```

Expected output:

```text
10 4: 10 20 30 40
monitor dock kb null
4 1 1 true
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a `TreeSet` of elements that cannot be compared.**

```java
Set<Label> labels = new TreeSet<>();
labels.add(new Label("fragile"));
```

Compiles, and throws `ClassCastException` at `add`. Fix: give the set a comparator, or let `Label` implement `Comparable<Label>`.

**Trap 2: a sorted set whose comparator looks at one field.**

```java
Set<Parcel> parcels = new TreeSet<>(Comparator.comparingInt(Parcel::weight));
parcels.addAll(List.of(new Parcel("P-1", 10), new Parcel("P-2", 10), new Parcel("P-3", 20)));
System.out.println(parcels.size());
```

Prints `2`: `P-2` weighs as much as `P-1` and is taken for a duplicate. Fix: `.thenComparing(Parcel::id)`.

**Trap 3: printing a `PriorityQueue`.**

```java
Queue<Integer> weights = new PriorityQueue<>();
weights.offer(30);
weights.offer(10);
weights.offer(40);
weights.offer(20);
System.out.println(weights);
```

Prints `[10, 20, 40, 30]`: the head is right, the rest is the inner order. Fix: take the elements out with `poll()`.

**Trap 4: `remove()` on an empty queue.**

```java
orders.offer("O-1");
System.out.println(orders.remove());
System.out.println(orders.remove());
```

Prints `O-1`, then throws `NoSuchElementException`. Fix: `poll()`, which returns `null`.

**Trap 5: `push` where `offer` was meant.**

```java
orders.push("O-1");
orders.push("O-2");
orders.push("O-3");
System.out.println(orders.poll() + " " + orders);
```

Prints `O-3 [O-2, O-1]`: the last order is served first. Fix: `offer`.

**Trap 6: `comparing` on a property that can be `null`.**

```java
parcels.sort(Comparator.comparing(Parcel::zone));
```

Throws `NullPointerException` for a parcel without a zone. Fix: `Comparator.comparing(Parcel::zone, Comparator.nullsLast(Comparator.naturalOrder()))`.

**Trap 7: `reversed()` at the end of a chain.**

```java
parcels.sort(Comparator.comparing(Parcel::weight).thenComparing(Parcel::id).reversed());
```

Reverses both criteria: heaviest first, and among equal weights the highest id first, `P-3 P-2 P-1`. Fix, if only the weight is to be reversed: `comparing(Parcel::weight).reversed().thenComparing(Parcel::id)`.

**Trap 8: a lambda in `comparing`, followed by a call.**

```java
Comparator<Parcel> heaviestFirst = Comparator.comparing(parcel -> parcel.weight()).reversed();
```

```text
error: cannot find symbol
  symbol:   method weight()
  location: variable parcel of type Object
```

Without `.reversed()` the line compiles: the compiler learns the type of `parcel` from the variable on the left. With a further call in the chain, that information does not reach the lambda, and `parcel` is taken to be an `Object`. Fix: the method reference `Parcel::weight`, or a typed parameter, `(Parcel parcel) -> parcel.weight()`.

**Trap 9: `Collections.sort` on a list of elements without a natural order.**

```java
List<Label> labels = new ArrayList<>(List.of(new Label("b"), new Label("a")));
Collections.sort(labels);
```

```text
error: no suitable method found for sort(List<Label>)
```

Unlike Trap 1, this is caught by the compiler. Fix: `labels.sort(Comparator.comparing(Label::text))`.

## Worked Trace

The three tasks of the main example:

| Variable | Order id | Priority | Zone |
| --- | --- | --- | --- |
| `standard` | `O-100` | 2 | `B` |
| `nullZone` | `O-101` | 5 | `null` |
| `priority` | `O-102` | 5 | `A` |

`DispatchTask` compares by order id; that is its natural order. `DispatchScheduler` defines a second order:

```java
public static final Comparator<DispatchTask> DISPATCH_ORDER = Comparator
        .comparingInt(DispatchTask::priority)
        .reversed()
        .thenComparing(DispatchTask::zone,
                Comparator.nullsLast(Comparator.naturalOrder()))
        .thenComparing(DispatchTask::orderId);
```

Highest priority first; among equal priorities by zone, with a missing zone last; then by order id, which makes the order consistent with `equals`.

The application prints lists of ids with `stream().map(DispatchTask::orderId).toList()`. Read that as "the order ids of these tasks, in iteration order, as a list"; streams are the subject of Unit 28.

| Line of output | Why |
| --- | --- |
| `Unique/insertion: 3/[O-100, O-101, O-102]` | The `LinkedHashSet` is given `standard` twice. A record has `equals` and `hashCode`, so the second is a duplicate. Insertion order is kept. |
| `Natural IDs: [O-100, O-101, O-102]` | A `TreeSet` without a comparator uses `compareTo`, by order id. |
| `Dispatch ranking: [O-102, O-101, O-100]` | Priority 5 before 2. Between the two tasks of priority 5, zone `A` comes before the missing zone. |
| `Priority-only distinct: 2` | A `TreeSet` that compares the priority alone takes `O-102` for a duplicate of `O-101`. |
| `FIFO next: O-100` | The `ArrayDeque` hands out the first arrival. |
| `Priority order: [O-102, O-101, O-100]` | `priorityOrder()` copies the priority queue and empties the copy with `remove()`, because iterating would not give this order. |
| `Priority next: O-102` | The head of the `PriorityQueue` is the smallest task by `DISPATCH_ORDER`. |
| `Empty peek/poll: null/null` | The special-value methods on an empty deque. |
| `Empty remove rejected` | The throwing method on an empty deque: `NoSuchElementException`. |

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.List;
import java.util.TreeSet;

public class Q01 {
    public static void main(String[] args) {
        TreeSet<Integer> set = new TreeSet<>(List.of(50, 10, 30));
        System.out.println(set.floor(30) + " " + set.lower(30) + " " + set.ceiling(31) + " " + set.higher(50)
                + " " + set.floor(5) + " " + set.first() + " " + set.pollLast() + " " + set.last());
    }
}
```

- [ ] A. `30 10 50 null null 10 50 30`
- [ ] B. `10 10 50 null null 10 50 30`
- [ ] C. `30 10 50 50 10 10 50 30`
- [ ] D. `30 10 50 null null 10 50 50`
- [ ] E. `30 30 31 null null 10 50 30`

<details><summary>Show answer</summary>

A. `floor(30)` includes 30. `lower(30)` excludes it: 10. `ceiling(31)` is the least element from 31 up: 50. Nothing is higher than 50, and nothing is at or below 5: both `null`. `pollLast()` removes 50, and the last element is then 30. B excludes the value in `floor`. C returns an end of the set where there is no answer. D forgets that `pollLast` removes. E includes the value in `lower` and invents an element.

[Read more](#navigating-a-treeset)
</details>

<br>

2. What is the result? (Objective: Working with Arrays and Collections)

```java
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

public class Q02 {
    public static void main(String[] args) {
        TreeSet<Integer> all = new TreeSet<>(List.of(1, 3, 5, 7, 9));
        SortedSet<Integer> head = all.headSet(5);
        SortedSet<Integer> tail = all.tailSet(5);
        SortedSet<Integer> middle = all.subSet(3, 7);
        all.add(4);
        tail.remove(9);
        System.out.println(head + " " + tail + " " + middle + " " + all.size());
        head.add(6);
        System.out.println(all);
    }
}
```

- [ ] A. `[1, 3, 4] [5, 7] [3, 4, 5] 5`, then an `IllegalArgumentException`
- [ ] B. `[1, 3] [5, 7, 9] [3, 5] 6`, then `[1, 3, 4, 5, 6, 7, 9]`
- [ ] C. `[1, 3, 4] [5, 7] [3, 4, 5] 5`, then `[1, 3, 4, 5, 6, 7]`
- [ ] D. `[1, 3, 4, 5] [7] [3, 4, 5, 7] 5`, then an `IllegalArgumentException`
- [ ] E. `[1, 3, 4] [5, 7] [3, 4, 5] 5`, then an `UnsupportedOperationException`

<details><summary>Show answer</summary>

A. The three results are views. The 4 that is added to the set shows in `head`, which is everything below 5, and in `middle`, which is 3 up to but not including 7. Removing 9 through `tail` removes it from the set, which then has five elements. `head.add(6)` is outside the range of `head`. B treats the views as copies. C lets the view accept any element. D includes the end of a range and excludes its start. E names the wrong exception; the views can be changed.

[Read more](#navigating-a-treeset)
</details>

<br>

3. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

public class Q03 {
    record Item(String name, int price) implements Comparable<Item> {
        @Override
        public int compareTo(Item other) {
            return other.price - price;
        }
    }

    public static void main(String[] args) {
        List<Item> items = new ArrayList<>(List.of(new Item("pen", 2), new Item("desk", 90), new Item("ink", 2),
                new Item("lamp", 30)));
        Collections.sort(items);
        TreeSet<Item> set = new TreeSet<>(items);
        System.out.println(items.get(0).name() + " " + items.get(3).name() + " " + set.size() + " "
                + set.last().name() + " " + set.contains(new Item("cup", 30)));
    }
}
```

- [ ] A. `desk ink 3 pen true`
- [ ] B. `pen desk 3 desk true`
- [ ] C. `desk ink 4 ink false`
- [ ] D. `desk pen 3 pen true`
- [ ] E. `desk ink 3 pen false`

<details><summary>Show answer</summary>

A. `other.price - price` is negative when this item is the more expensive one, so the order is from high price to low: `desk`, `lamp`, then the two items for 2. The sort is stable, so `pen` stays before `ink`, and index 3 is `ink`. The `TreeSet` takes `ink` for a duplicate of `pen`, since `compareTo` gives 0: three elements, the last being `pen`. `contains` uses `compareTo` too, and an item for 30 is present. B sorts from low to high. C and E let the set use `equals`. D ignores the stability of the sort.

[Read more](#sorted-set-duplicate-rules)
</details>

<br>

4. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Q04 {
    record Task(String id, int priority, String zone) {
    }

    public static void main(String[] args) {
        List<Task> tasks = new ArrayList<>(List.of(new Task("T1", 2, "B"), new Task("T2", 5, null),
                new Task("T3", 5, "A"), new Task("T4", 2, "A")));
        tasks.sort(Comparator.comparingInt(Task::priority).reversed()
                .thenComparing(Task::zone, Comparator.nullsLast(Comparator.naturalOrder())));
        StringBuilder order = new StringBuilder();
        for (Task task : tasks) {
            order.append(task.id()).append(' ');
        }
        System.out.println(order.toString().strip());
    }
}
```

- [ ] A. `T3 T2 T4 T1`
- [ ] B. `T2 T3 T1 T4`
- [ ] C. `T4 T1 T3 T2`
- [ ] D. `T2 T3 T4 T1`
- [ ] E. A `NullPointerException`

<details><summary>Show answer</summary>

A. `reversed()` applies to the priority comparison before it: 5 before 2. `thenComparing` is added after the reversal, so the zones are in natural order, `A` before `B`, with `null` last. Priority 5: `T3` (zone `A`), then `T2` (no zone). Priority 2: `T4` (`A`), then `T1` (`B`). B keeps the original order within a priority. C sorts the priority upwards. D puts `null` first. E is wrong because `nullsLast` handles the `null`.

[Read more](#comparator)
</details>

<br>

5. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q05 {
    public static void main(String[] args) {
        Set<String> set = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        set.addAll(List.of("kb", "MS", "KB", "ms", "Cb"));
        System.out.println(set + " " + set.contains("CB") + " " + set.add("Kb") + " " + set.remove("mS") + " "
                + set.size());
    }
}
```

- [ ] A. `[Cb, kb, MS] true false true 2`
- [ ] B. `[Cb, KB, MS, kb, ms] false true false 6`
- [ ] C. `[Cb, KB, ms] true false true 2`
- [ ] D. `[Cb, kb, MS] true true true 2`
- [ ] E. `[Cb, kb, MS] false false false 3`

<details><summary>Show answer</summary>

A. Without regard to case, `KB` ranks with `kb` and `ms` with `MS`; the first of each pair stays. The set contains `CB` by its own ordering. `Kb` is a duplicate, so `add` returns `false` and the stored `kb` is not replaced. `remove("mS")` removes `MS`, and two elements are left. B uses `equals`. C keeps the later element of each pair. D lets `add` succeed. E lets `contains` and `remove` use `equals`.

[Read more](#sorted-set-duplicate-rules)
</details>

<br>

6. What is the result? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.Queue;

public class Q06 {
    public static void main(String[] args) {
        Queue<String> queue = new ArrayDeque<>();
        queue.offer("a");
        queue.add("b");
        System.out.println(queue.peek() + queue.poll() + queue.element() + queue.remove() + queue.poll()
                + queue.peek());
        System.out.println(queue.element());
    }
}
```

- [ ] A. `aabbnullnull`, then a `NoSuchElementException`
- [ ] B. `aabbnullnull`, then `null`
- [ ] C. `abbnullnull`, then a `NoSuchElementException`
- [ ] D. `aabb`, then a `NoSuchElementException`
- [ ] E. `aabbnullnull`, then a `NullPointerException`

<details><summary>Show answer</summary>

A. `peek` shows `a`, `poll` takes `a`, `element` shows `b`, `remove` takes `b`. The queue is empty now: `poll` and `peek` return `null`, which is printed as text. `element()` on the empty queue throws. B gives `element` the behaviour of `peek`. C lets `peek` remove. D lets `poll` throw on an empty queue. E names the wrong exception.

[Read more](#queues)
</details>

<br>

7. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayDeque;
import java.util.Deque;

public class Q07 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>();
        deque.offer(1);
        deque.push(2);
        deque.offerLast(3);
        deque.addFirst(4);
        System.out.println(deque + " " + deque.pop() + deque.poll() + deque.pollLast() + deque.peek()
                + deque.peekLast());
    }
}
```

- [ ] A. `[4, 2, 1, 3] 42311`
- [ ] B. `[1, 2, 3, 4] 12433`
- [ ] C. `[4, 2, 1, 3] 43211`
- [ ] D. `[2, 1, 3, 4] 21433`
- [ ] E. `[4, 2, 1, 3] 42313`

<details><summary>Show answer</summary>

A. `offer(1)` adds at the back: `[1]`. `push(2)` adds at the front: `[2, 1]`. `offerLast(3)`: `[2, 1, 3]`. `addFirst(4)`: `[4, 2, 1, 3]`. `pop` takes 4 from the front, `poll` takes 2 from the front, `pollLast` takes 3 from the back. One element is left, 1, which is both first and last. B adds everything at the back. C lets `poll` take from the back. D adds 4 at the back. E forgets that 3 was removed.

[Read more](#double-ended-queues)
</details>

<br>

8. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

public class Q08 {
    public static void main(String[] args) {
        Queue<String> queue = new PriorityQueue<>(Comparator.comparing(String::length)
                .thenComparing(Comparator.reverseOrder()));
        for (String word : new String[] {"bb", "a", "ccc", "aa", "c"}) {
            queue.offer(word);
        }
        System.out.println(queue.peek() + " " + queue.poll() + " " + queue.poll() + " " + queue.poll() + " "
                + queue.size());
    }
}
```

- [ ] A. `c c a bb 2`
- [ ] B. `a a c aa 2`
- [ ] C. `ccc ccc bb aa 2`
- [ ] D. `c c a bb 3`
- [ ] E. `bb bb a ccc 2`

<details><summary>Show answer</summary>

A. The order is by length, shortest first, and for equal length by reverse natural order. Of the two strings of length 1, `c` comes before `a`. `peek` shows `c` without removing it; the three `poll` calls give `c`, `a`, and then the first of length 2 in reverse order, `bb`. `aa` and `ccc` remain. B uses natural order for the second criterion. C thinks the largest element is the head. D counts as if `peek` had not shared an element with the first `poll`. E hands out in insertion order.

[Read more](#priority-queues)
</details>

<br>

9. Choose three. Which lines do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

public class Q09 {
    record Label(String text) {
    }

    public static void main(String[] args) {
        List<Label> labels = new ArrayList<>(List.of(new Label("b"), new Label("a")));
        TreeSet<Label> a = new TreeSet<>();
        Collections.sort(labels);
        labels.sort(null);
        Comparator<Label> d = Comparator.comparing(label -> label.text()).reversed();
        Comparator<Label> e = Comparator.comparing(Label::text).reversed();
        Label f = Collections.max(labels);
        Label g = Collections.max(labels, e);
        System.out.println("" + a + d + f + g);
    }
}
```

- [ ] A. `TreeSet<Label> a = new TreeSet<>();`
- [ ] B. `Collections.sort(labels);`
- [ ] C. `labels.sort(null);`
- [ ] D. `Comparator<Label> d = Comparator.comparing(label -> label.text()).reversed();`
- [ ] E. `Label f = Collections.max(labels);`
- [ ] F. `Label g = Collections.max(labels, e);`

<details><summary>Show answer</summary>

B, D and E. `Collections.sort` and `Collections.max` with one argument demand elements with a natural order, and `Label` has none. In D, the call to `reversed()` keeps the compiler from learning the type of the lambda's parameter, which is then an `Object` without a `text()` method. A compiles: a `TreeSet` checks its elements only when the program runs. C compiles too, and would throw `ClassCastException` when run. F compiles: a comparator is supplied.

[Read more](#comparable)
</details>

<br>

10. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Q10 {
    public static void main(String[] args) {
        Set<Integer> a = new LinkedHashSet<>(List.of(4, 1, 3, 2));
        Set<Integer> b = new TreeSet<>(List.of(3, 4, 5));
        Set<Integer> both = new LinkedHashSet<>(a);
        both.retainAll(b);
        Set<Integer> onlyA = new TreeSet<>(a);
        onlyA.removeAll(b);
        b.addAll(a);
        System.out.println(both + " " + onlyA + " " + b + " " + a.containsAll(both) + " "
                + new HashSet<>(both).equals(Set.of(3, 4)));
    }
}
```

- [ ] A. `[4, 3] [1, 2] [1, 2, 3, 4, 5] true true`
- [ ] B. `[3, 4] [1, 2] [1, 2, 3, 4, 5] true true`
- [ ] C. `[4, 3] [1, 2] [3, 4, 5, 4, 1, 3, 2] true true`
- [ ] D. `[4, 3] [1, 2] [1, 2, 3, 4, 5] true false`
- [ ] E. `[4, 3] [2, 1] [1, 2, 3, 4, 5] true true`

<details><summary>Show answer</summary>

A. `both` is a `LinkedHashSet` copy of `a`, in the order 4, 1, 3, 2; `retainAll` keeps 4 and 3 in that order. `onlyA` is a `TreeSet`, so what remains after `removeAll` is sorted: 1, 2. `b.addAll(a)` adds 1 and 2 to a sorted set. `a` contains both elements of `both`. Sets are equal by content, whatever their order or class. B sorts a `LinkedHashSet`. C keeps duplicates in a set. D lets the order matter for equality. E keeps insertion order in a `TreeSet`.

[Read more](#hash-linked-and-sorted-sets)
</details>

## Practice Lab

Write `DispatchDesk.java` in a folder of your own: one class with a `main` method and a nested record.

1. The record `Task` has an order id, a priority and a zone, and a natural order by order id.
2. Declare a constant comparator `URGENT_FIRST`: highest priority first; then by zone, a missing zone last; then by natural order.
3. Write `static String ids(Iterable<Task> tasks)`, which returns the order ids in iteration order, in the form `[O-1, O-2]`.
4. In `main`, create the arrivals with `List.of`: `O-3` (priority 2, zone `B`), `O-1` (5, no zone), `O-4` (5, `A`), `O-2` (2, `A`), and `O-3` (2, `B`) a second time.
5. Put the arrivals into a `TreeSet` without a comparator. Print its ids, the id of its first element, and the id of the element higher than a task with the id `O-2`.
6. Put them into a `TreeSet` with `URGENT_FIRST` and print the ids.
7. Put them into a `TreeSet` that compares the priority alone. Print its size and its ids.
8. Create an `ArrayDeque` from the arrivals and a `PriorityQueue` with `URGENT_FIRST`. Print the id that each hands out first, and the two sizes afterwards.
9. Empty the priority queue with `poll()` and `push` each id onto a deque of strings. Print the deque, the result of `pop()`, and the result of `peekLast()`. Then print `peek()` and `poll()` of the empty priority queue.
10. Write down the six lines you expect before you run it with `java DispatchDesk.java`. Then remove the last `thenComparing` from `URGENT_FIRST` and explain which lines change.

Try it before you open the model solution in [`solution/DispatchDesk.java`](solution/DispatchDesk.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 24](../24-maps-and-generics/unit-24.md) covers `Map` in full, and how to write classes and methods with type parameters of your own.
