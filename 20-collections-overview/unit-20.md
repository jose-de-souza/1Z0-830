# Arrays and Collections

## Goal

Arrays and collections represent groups, but their contracts differ.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac CollectionsExample.java
java CollectionsExample
```

## Arrays, Lists, Sets, Maps, and Queues

An array has a fixed length, indexed elements, and a reified runtime component type. Arrays are covariant: a `String[]` can be viewed as `Object[]`, but storing an incompatible object fails at runtime with `ArrayStoreException`. Generic collections avoid that tradeoff through invariant type parameters checked at compile time. `List` preserves positional order and permits duplicates. `Set` rejects duplicates according to `equals` and `hashCode`. `Map` associates unique keys with values. `Queue` models processing order.

`ArrayList` is a growable, indexed list. `List.of` and `Map.of` produce unmodifiable collections and reject nulls; `Arrays.asList` produces a fixed-size list backed by its array. The example creates a mutable `ArrayList` from immutable starting values, then safely adds a name. Its `TreeSet` orders values by their natural ordering, so output order is alphabetical rather than insertion order. `Map.of` is immutable and its `get` returns the mapped value or null when absent.

## Equality, Generics, and Views

Generic type arguments are invariant: `List<String>` is not a `List<Object>`. Use `? extends T` to read producers and `? super T` to write consumers. A sorted collection requires comparable elements or a comparator. Mutating a collection while iterating with a for-each loop commonly causes `ConcurrentModificationException`; use an iterator's `remove` when the implementation supports it.

Java 21's `SequencedCollection`, `SequencedSet`, and `SequencedMap` give ordered collections common endpoint and reversed operations. Collections expose `getFirst`, `getLast`, `addFirst`, and `addLast`; maps expose `firstEntry`, `lastEntry`, and polling variants. `reversed()` returns a live view, not a copy: adding at the reversed front adds at the original back. Encounter order is not necessarily sorted order.

## Reading the Example

The program prints basic list, set, and map operations before growing a sequenced list from both ends. Mutation through the reversed view makes `queues` the last element in the forward view. The linked set and map show deterministic first and last endpoints.

## First Mental Model

Collections are containers. Choose List when position matters, Set when uniqueness matters, Map when a key finds a value, and Queue when processing order matters.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| Collection | The root interface for groups of individual elements. |
| List | An ordered collection that permits duplicates. |
| Set | A collection that rejects duplicate elements. |
| Map | A structure associating keys with values. |

## Exam Traps

- `TreeSet` cannot accept mutually noncomparable elements without a comparator.
- `HashSet` order is unspecified.
- `Map.put` returns the previous value; `get` does not distinguish absent from a present null in nullable maps.
- `List.of` is unmodifiable, not merely fixed-size.
- A reversed sequenced view shares storage with its forward view; it is not a snapshot.

## Quiz

1. What is `new TreeSet<>(List.of("B", "A"))` when printed? 

   - [ ] A. `[B, A]` 
   - [ ] B. `[A, B]` 
   - [ ] C. error 
   - [ ] D. unspecified

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. A `List.of("a")` list 

   - [ ] A. permits `add`, 
   - [ ] B. permits `set`, 
   - [ ] C. rejects null arguments, 
   - [ ] D. is unmodifiable

<details>
<summary>Show answer</summary>


C and D.

</details>

<br>

3. What does `reversed()` return for a sequenced collection?

   - [ ] A. A live opposite-order view
   - [ ] B. A sorted copy
   - [ ] C. An unrelated immutable list
   - [ ] D. The final element only

<details>
<summary>Show answer</summary>

A. Changes through either view are visible through the other.

</details>

## Debugging

When collection behavior differs from expectation, identify the concrete implementation and its equality or ordering contract. Check whether the operation mutates the collection, returns a view, or returns a new value.

## Practice Lab

**Challenge:** Compare duplicates and ordering in list and set implementations, then use sequenced list, linked set, and linked map endpoints. Mutate each through a reversed view. **Verify:** distinguish encounter order, sorted order, live views, and copies.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
