[Index](../README.md)

# Collections Overview

## Goal

Choose a Java collection by the behavior the domain requires: positional order, uniqueness, processing order, or key-based lookup. You will distinguish interfaces from implementations, trace collection transformations, use factory methods and snapshots, and reason about Java 21 sequenced collections and their live reversed views.

The fulfillment feature represents the same workload four ways. Order lines preserve duplicates, distinct SKUs enforce uniqueness, a packing queue models work awaiting processing, and order states provide lookup by order ID. Unit 21 develops sets, queues, and ordering policies in depth; Unit 22 develops maps and generic relationships.

## First Mental Model

Do not begin with an implementation name. Begin with the question the program must answer:

| Domain question | Contract |
| --- | --- |
| What is at this position? | `List` |
| Have I seen this value? | `Set` |
| What should be processed next? | `Queue` or `Deque` |
| What value belongs to this key? | `Map` |

A collection interface states behavior. A concrete class chooses storage, ordering details, performance characteristics, null policy, and supported operations.

## Glossary

| Term | Meaning |
| --- | --- |
| collection | An object that groups elements and provides operations over them. |
| `Collection<E>` | The root interface for element groups such as lists, sets, and queues. |
| `Map<K,V>` | A key-to-value association type outside the `Collection` hierarchy. |
| encounter order | The order in which a collection presents elements. |
| uniqueness | A rule preventing equal duplicate elements or keys. |
| implementation | A concrete class that supplies an interface's behavior. |
| invariant generic type | A type relationship where `Collection<String>` is not a subtype of `Collection<Object>`. |
| unmodifiable | A contract that rejects mutating operations. |
| snapshot | A separate container representing values at one moment. |
| view | A representation connected to another container. |
| sequenced collection | A Java 21 collection with defined first-to-last encounter order. |
| reversed view | A live opposite-order view sharing the original storage. |

## Run This Unit Independently

From this directory, compile with Java 21 and run the application:

```text
javac --release 21 -Xlint:all -Werror *.java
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

`FulfillmentCollections` owns the four collection representations and fulfillment transitions. `FulfillmentCollectionsApplication` builds one workload and exposes each contract.

## Reading the Example

The first three calls accept three orders:

```java
fulfillment.accept("O-100", "KB-21");
fulfillment.accept("O-101", "MS-10");
fulfillment.accept("O-102", "KB-21");
```

Each call updates four structures:

1. The line `List` appends the SKU. It becomes `[KB-21, MS-10, KB-21]`; the duplicate is retained.
2. The SKU `Set` adds the SKU. It contains only two distinct values because the second `KB-21` is equal to the first.
3. The packing `Queue` offers the order ID. Its head remains `O-100`, the first accepted order.
4. The state `Map` associates the order ID with `ACCEPTED`. Looking up `O-101` returns that state directly.

`packNext()` polls the queue. It removes and returns `O-100`, then replaces that key's map value with `PACKED`. The queue becomes `[O-101, O-102]`. Updating an existing map key changes its value but does not create a second key.

The service returns unmodifiable snapshots for ordinary reads. The final demonstration deliberately accesses mutable sequenced contracts:

```java
SequencedCollection<String> reversedLines = fulfillment.mutableOrderLines().reversed();
reversedLines.addFirst("CB-7");
```

The reversed object is a live view, not a copy. Its first position corresponds to the forward collection's last position. Adding `CB-7` at the reversed front therefore appends it to the forward list.

The linked map preserves insertion encounter order. Updating `O-100` to `PACKED` does not move its entry, so the forward first entry remains `O-100=PACKED`. The reversed map's first entry is the forward last entry, `O-102=ACCEPTED`.

## Collection Mechanics

### The Core Hierarchy

A simplified hierarchy is:

```text
Iterable<E>
  Collection<E>
    SequencedCollection<E>
      List<E>
      Deque<E>
    Set<E>
      SequencedSet<E>
    Queue<E>

Map<K,V>
  SequencedMap<K,V>
```

The real hierarchy has additional relationships. The important boundary is that `Map` does not extend `Collection` because a map stores key-value associations rather than individual elements.

All collection interfaces are generic. Primitive values use wrapper types, such as `Collection<Integer>`, because type arguments must be reference types.

### Interface Versus Implementation

Program variables and parameters to the least specific contract that provides the required operations:

```java
List<String> lines = new ArrayList<>();
Set<String> skus = new LinkedHashSet<>();
Queue<String> work = new ArrayDeque<>();
Map<String, String> states = new LinkedHashMap<>();
```

The interface communicates intent. The implementation supplies operational details:

| Implementation | Primary contract | Useful characteristic |
| --- | --- | --- |
| `ArrayList` | `List` | Fast indexed access and append-oriented use. |
| `HashSet` | `Set` | Hash-based uniqueness; no specified encounter order. |
| `LinkedHashSet` | `SequencedSet` | Uniqueness with insertion encounter order. |
| `TreeSet` | `NavigableSet` | Sorted uniqueness. |
| `ArrayDeque` | `Deque` | Efficient queue and stack operations at both ends. |
| `HashMap` | `Map` | Hash-based key lookup; no specified encounter order. |
| `LinkedHashMap` | `SequencedMap` | Key lookup with insertion encounter order. |
| `TreeMap` | `NavigableMap` | Sorted keys. |

Unit 21 examines ordering and queue operation pairs. Here, focus on selecting the right family before tuning the implementation.

### Shared `Collection` Operations

Lists, sets, and queues inherit operations such as:

```java
add(element)
remove(object)
contains(object)
size()
isEmpty()
clear()
removeIf(predicate)
```

Their meaning is shaped by the subtype. A list retains duplicates and positions. A set may report `false` from `add` when an equal value already exists. A queue defines a head for processing.

Bulk operations include `addAll`, `removeAll`, `retainAll`, and `containsAll`. They operate according to equality and may modify the receiver. Their boolean return generally reports whether the receiver changed.

### List, Set, Queue, and Map Contracts

A `List` answers positional questions and permits duplicate values.

A `Set` models uniqueness according to its equality or ordering contract. It does not provide indexed access.

A `Queue` models elements awaiting processing at a head. Queue implementations may use FIFO, priority, or another policy; the interface does not universally promise insertion order.

A `Map` associates unique keys with values. Duplicate values are allowed. `put(key, value)` returns the previous value or `null`; `get(key)` returns the current value or `null` when no mapping is found in ordinary nullable maps.

### Equality and Hashing

Hash-based collections use `hashCode` to select candidates and `equals` to confirm equality. Equal objects must have equal hash codes. Mutating fields used by equality or hashing while an object is stored as a set element or map key can make lookup unreliable.

Lists compare ordered contents. Sets compare membership without encounter-order significance. Maps compare key-value mappings. Two different implementations can be equal when they honor the same interface equality contract and contain equal logical content.

Sorted sets and maps use comparison to determine ordering and uniqueness. Unit 21 explores the requirement that comparison be consistent with the intended equality semantics.

### Generic Invariance

This does not compile:

```java
List<String> strings = new ArrayList<>();
// Collection<Object> objects = strings;
```

Generic types are invariant. If the assignment were legal, `objects.add(Integer.valueOf(7))` could corrupt a string list.

Wildcards express controlled variance:

```java
Collection<? extends CharSequence> readable = strings;
Collection<? super String> writable = new ArrayList<Object>();
```

The first safely produces `CharSequence` values but cannot accept arbitrary strings through that reference. The second can accept `String` but reads as `Object`. Unit 22 and Unit 37 develop these rules further.

### Factories and Defensive Snapshots

Factories such as `List.of`, `Set.of`, and `Map.of` return unmodifiable objects and reject null arguments. `Set.of` additionally rejects duplicate elements, while `Map.of` rejects duplicate keys.

Copy factories create unmodifiable results:

```java
List<String> lines = List.copyOf(sourceLines);
Set<String> skus = Set.copyOf(sourceSkus);
Map<String, String> states = Map.copyOf(sourceStates);
```

They do not promise the source implementation's encounter order unless the destination contract documents one. They copy element or entry references, not mutable domain objects recursively.

### Arrays and Collections

Arrays have fixed length, indexed elements, primitive storage, covariance, and a runtime component type. Collections can change size according to their contract, use generic reference types, and are invariant.

Conversion is explicit:

```java
List<String> list = new ArrayList<>(List.of(array));
String[] arrayCopy = list.toArray(String[]::new);
```

`Arrays.asList(array)` is a fixed-size array-backed list. Unit 19 covers that specialized bridge in detail.

### Java 21 Sequenced Collections

Java 21 introduced common first, last, and reverse-order contracts:

```java
SequencedCollection<E>
SequencedSet<E>
SequencedMap<K,V>
```

`SequencedCollection` supplies `getFirst`, `getLast`, `addFirst`, `addLast`, `removeFirst`, `removeLast`, and `reversed`, subject to implementation support. An unmodifiable sequenced collection still rejects mutators.

`SequencedSet` combines unique elements with encounter order. `SequencedMap` supplies `firstEntry`, `lastEntry`, `pollFirstEntry`, `pollLastEntry`, `putFirst`, `putLast`, `sequencedKeySet`, `sequencedValues`, `sequencedEntrySet`, and `reversed`.

A reversed result is a live view:

```text
forward first <--------------------> forward last
reversed last <--------------------> reversed first
```

Mutation through either side is visible through the other. Reversal changes encounter direction; it does not sort values.

## Compare Collection Families

| Contract | Duplicates | Positional index | Primary question | Typical implementation |
| --- | --- | --- | --- | --- |
| `List<E>` | Yes | Yes | What is at this position? | `ArrayList` |
| `Set<E>` | No equal elements | No | Is this value present? | `HashSet` |
| `Queue<E>` | Usually yes | No general index | What is processed next? | `ArrayDeque` |
| `Map<K,V>` | Unique keys; values may repeat | Key-based | What value belongs to this key? | `HashMap` |

| Ordering phrase | Meaning |
| --- | --- |
| Encounter order | Order exposed by iteration and endpoint operations. |
| Insertion order | Encounter order based on when entries were added. |
| Sorted order | Order determined by natural order or a comparator. |
| Processing order | Policy selecting the next queue element. |
| Unspecified order | No order may be assumed from the contract. |

| Result type | Connected to source? | Mutable through result? |
| --- | --- | --- |
| `new ArrayList<>(source)` | No structural connection | Yes |
| `List.copyOf(source)` | No structural connection | No |
| `subList(...)` | Yes | Usually, within view rules |
| `reversed()` | Yes | Follows original support |

## Boundary and Failure Cases

### Unsupported Operations

An interface reference does not guarantee mutation. Factory-created collections reject mutators with `UnsupportedOperationException`. Views may support only operations compatible with their backing object.

### Null Policies

Factory collections reject null. `ArrayDeque` rejects null because queue methods use `null` as an empty sentinel. `HashMap` commonly permits a null key and null values, while sorted or concurrent implementations may not. Check the concrete contract.

### Duplicate Factory Inputs

`Set.of("A", "A")` throws `IllegalArgumentException`. `Map.of("A", 1, "A", 2)` also throws because keys must be unique. Collection constructors may instead collapse duplicates according to their normal insertion behavior.

### Empty Endpoints

Calling `getFirst` or `getLast` on an empty sequenced collection throws `NoSuchElementException`. Queue methods have exception-throwing and sentinel-returning pairs; Unit 21 compares them directly.

### Absent Versus Null Map Values

For maps that allow null values, `get(key) == null` cannot distinguish an absent key from a key explicitly mapped to null. Use `containsKey` when that distinction matters.

### Live Views

A reversed collection shares storage. It can be invalidated or affected by structural changes according to the implementation's iterator and view rules. Do not treat it as a stable snapshot.

### Mutable Keys and Elements

Changing state used by `equals`, `hashCode`, or comparison while an object is inside a set or used as a map key can prevent successful lookup and removal. Prefer stable value objects for keys.

## Exam-Level Combinations

### `Map` Is Not a `Collection`

This method cannot receive a map:

```java
void printSize(Collection<?> values) { }
Map<String, Integer> map = new HashMap<>();
// printSize(map);
```

Use `map.keySet()`, `map.values()`, or `map.entrySet()` when a collection view is required.

### Return Values Reveal Prior State

```java
Set<String> skus = new HashSet<>();
boolean first = skus.add("A");  // true
boolean again = skus.add("A");  // false

Map<String, Integer> counts = new HashMap<>();
Integer absent = counts.put("A", 1);   // null
Integer prior = counts.put("A", 2);    // 1
```

A set's `add` reports whether membership changed. A map's `put` returns the previous mapped value.

### Collection Removal Is by Value

At the `Collection<E>` level, `remove(Object)` removes one equal element. The indexed `remove(int)` overload belongs to `List`. Calling through a `Collection<Integer>` reference therefore removes by value, not index.

### Reversed View Endpoint Mapping

If forward order is `[A, B, C]`, reversed order is `[C, B, A]`. Adding `X` at the reversed front produces forward `[A, B, C, X]`. Removing the reversed last removes forward `A`.

### Map View Mutation

`keySet`, `values`, and `entrySet` are backed views. Removing through supported view operations removes map entries. Adding a key directly through `keySet` is unsupported because no value is available for the new mapping.

### Equality Across Implementations

```java
new ArrayList<>(List.of("A", "B"))
        .equals(new LinkedList<>(List.of("A", "B"))) // true
```

List equality depends on ordered contents, not concrete classes. Similarly, set equality ignores encounter order and map equality compares mappings.

### `var` Preserves the Initializer Type

```java
var values = new HashSet<String>();
```

The variable's static type is `HashSet<String>`, not merely `Set<String>`. Use an explicit interface type when the abstraction boundary matters.

## Practical Design Tradeoffs

The fulfillment service keeps four structures because each answers a different operational question. Forcing one structure to answer all four would make intent obscure or operations inefficient.

The same event updates multiple in-memory representations. Real systems must consider consistency: if one update fails midway, views can disagree. Encapsulating updates in one service method narrows that risk; persistent systems need an explicit transactional or event-driven consistency design.

Choose ordered implementations only when order is a requirement. `LinkedHashSet` and `LinkedHashMap` spend additional memory maintaining links. `TreeSet` and `TreeMap` pay comparison costs to maintain sorted order. `HashSet` and `HashMap` are appropriate when no encounter order is promised.

Return snapshots when callers need stable observation and should not mutate internal state. Return live views only when shared mutation is intentional and documented. The service's ordinary accessors use copy factories; its mutable sequenced accessors exist only to demonstrate view behavior and would usually be avoided in a production boundary.

Program to interfaces, but still understand the implementation contract. Performance, null support, encounter order, thread safety, and optional operations come from the concrete object.

## Exam Traps

- `Map` does not extend `Collection`.
- Generic collections use reference types, so primitives require wrappers.
- Generic types are invariant: `List<String>` is not `List<Object>`.
- `List` preserves positions and duplicates.
- `Set.add` returns `false` when equal membership already exists.
- Queue encounter order depends on the implementation and policy.
- Map keys are unique; values may repeat.
- `Map.put` returns the previous value, not the new value.
- `Map.get` alone may not distinguish absent from mapped-to-null.
- Hash-based encounter order is unspecified.
- Insertion order and sorted order are different concepts.
- Factory collections are unmodifiable and reject null.
- `Set.of` rejects duplicate elements; `Map.of` rejects duplicate keys.
- A reversed sequenced result is a live view, not a sorted copy.
- Updating a `LinkedHashMap` value does not normally move its insertion position.
- Empty sequenced endpoints throw `NoSuchElementException`.
- Mutable hash keys can become unreachable by ordinary lookup.

## Quiz

1. Which interface directly models a unique group of SKU values?

    - [ ] A. `List<String>`
    - [ ] B. `Set<String>`
    - [ ] C. `Queue<String>`
    - [ ] D. `Map<String, String>`

<details>
<summary>Show answer</summary>

B. A set rejects equal duplicate elements and models membership.

[Read more](#list-set-queue-and-map-contracts)

</details>

2. Which statement about `Map` is true?

    - [ ] A. It extends `Collection`.
    - [ ] B. It requires every value to be unique.
    - [ ] C. It associates unique keys with values.
    - [ ] D. It always preserves insertion order.

<details>
<summary>Show answer</summary>

C. Map keys are unique; values may repeat, and ordering depends on implementation.

[Read more](#list-set-queue-and-map-contracts)

</details>

3. What does the second call return?

```java
Set<String> skus = new HashSet<>();
skus.add("KB-21");
boolean result = skus.add("KB-21");
```

    - [ ] A. `true`
    - [ ] B. `false`
    - [ ] C. `null`
    - [ ] D. It throws `IllegalArgumentException`.

<details>
<summary>Show answer</summary>

B. Equal membership already exists, so the set does not change.

[Read more](#return-values-reveal-prior-state)

</details>

4. What does `states.put("O-1", "PACKED")` return when `O-1` was mapped to `ACCEPTED`?

    - [ ] A. `PACKED`
    - [ ] B. `ACCEPTED`
    - [ ] C. `true`
    - [ ] D. `null`

<details>
<summary>Show answer</summary>

B. `put` returns the previous value while installing the new value.

[Read more](#return-values-reveal-prior-state)

</details>

5. Choose two. Which factory calls throw for the shown input?

    - [ ] A. `List.of("A", "A")`
    - [ ] B. `Set.of("A", "A")`
    - [ ] C. `List.of("A", null)`
    - [ ] D. `new ArrayList<>(List.of("A"))`

<details>
<summary>Show answer</summary>

B and C. Set factories reject duplicate elements, and all shown immutable factories reject null.

[Read more](#duplicate-factory-inputs)

</details>

6. Why does `Collection<Object> values = new ArrayList<String>();` fail to compile?

    - [ ] A. `ArrayList` cannot implement `Collection`.
    - [ ] B. Generic collection types are invariant.
    - [ ] C. `String` is not an `Object`.
    - [ ] D. Collections cannot contain strings.

<details>
<summary>Show answer</summary>

B. Allowing that assignment would permit non-string values to enter a string list.

[Read more](#generic-invariance)

</details>

7. A sequenced collection has forward order `[A, B, C]`. What is its reversed view?

    - [ ] A. `[A, B, C]`
    - [ ] B. `[C, B, A]`
    - [ ] C. A sorted copy
    - [ ] D. An unmodifiable set

<details>
<summary>Show answer</summary>

B. `reversed()` exposes the same elements in opposite encounter order.

[Read more](#java-21-sequenced-collections)

</details>

8. What happens to forward `[A, B, C]` after `reversed.addFirst("X")` on its mutable reversed view?

    - [ ] A. `[X, A, B, C]`
    - [ ] B. `[A, B, C, X]`
    - [ ] C. `[A, B, C]`
    - [ ] D. `[C, B, A, X]`

<details>
<summary>Show answer</summary>

B. The reversed front corresponds to the forward end, and the view shares storage.

[Read more](#reversed-view-endpoint-mapping)

</details>

9. Which operation distinguishes a missing key from a key explicitly mapped to null in a nullable map?

    - [ ] A. `map.size()`
    - [ ] B. `map.get(key) == null`
    - [ ] C. `map.containsKey(key)`
    - [ ] D. `map.values().isEmpty()`

<details>
<summary>Show answer</summary>

C. `containsKey` reports whether the mapping exists independently of its value.

[Read more](#absent-versus-null-map-values)

</details>

10. Which declaration best communicates FIFO work awaiting processing without requiring implementation-specific methods?

    - [ ] A. `ArrayDeque<String> work = new ArrayDeque<>();`
    - [ ] B. `Queue<String> work = new ArrayDeque<>();`
    - [ ] C. `List<Object> work = new ArrayList<String>();`
    - [ ] D. `Map<String, String> work = new HashMap<>();`

<details>
<summary>Show answer</summary>

B. `Queue` states the processing contract, while `ArrayDeque` supplies an efficient implementation.

[Read more](#interface-versus-implementation)

</details>

## Debugging

When collection behavior surprises you, identify four facts: the interface type, concrete implementation, creation method, and whether the value is an independent object or a view.

For unexpected order, distinguish insertion, sorted, processing, and unspecified order. Never infer a `HashSet` or `HashMap` iteration order from one run.

For missing set elements or map keys, verify `equals` and `hashCode`, then check whether fields used by them changed after insertion. For sorted structures, also verify the comparison policy.

For `UnsupportedOperationException`, inspect whether the object came from `List.of`, `Set.of`, `Map.of`, a copy factory, or a restricted view.

For changes appearing in two variables, check for backed views such as `reversed`, `subList`, `keySet`, `values`, and `entrySet`. Make an explicit copy when a snapshot is required.

For map lookups returning null, call `containsKey` before concluding that no mapping exists when the implementation permits null values.

## Practice Lab

Extend the fulfillment feature with a dispatch dashboard that maintains the same orders in purpose-specific structures.

1. Use a `List<String>` for the complete event history, including duplicate order IDs.
2. Use a `Set<String>` for unique carrier codes.
3. Use a `Queue<String>` for orders waiting to dispatch.
4. Use a `Map<String, String>` for the latest carrier assigned to each order.
5. Print and explain each mutating method's return value for one duplicate set add and one replaced map value.
6. Expose unmodifiable snapshots for ordinary callers.
7. Use a sequenced implementation for one structure and demonstrate first, last, and reversed encounter order.
8. Mutate through the reversed view and predict the forward result before running it.
9. Demonstrate the absent-versus-null map distinction with `containsKey` if your chosen map permits null.
10. Include one rejected factory input involving a duplicate key, duplicate set element, or null.

Write the expected state of all four structures after each dispatch event. Compile after each focused change and compare actual output with the prediction.
