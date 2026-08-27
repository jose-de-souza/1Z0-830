# Deques and Wildcard Generics

## Goal

Use both ends of a `Deque` and design generic APIs with type parameters, bounded wildcards, and safe varargs contracts.

## Run This Unit Independently

```sh
javac DequeGenericsExample.java
java DequeGenericsExample
```

## Deque Operations

`Deque<E>` is a double-ended queue. At the front, `addFirst`/`removeFirst`/`getFirst` throw on capacity or absence, while `offerFirst`/`pollFirst`/`peekFirst` use a Boolean or null sentinel. The corresponding `Last` methods operate at the other end. `push`, `pop`, and `peek` provide stack vocabulary at the front.

`ArrayDeque` is a resizable implementation that rejects null elements. It is usually preferable to legacy `Stack`. A queue processes one end after adding at the other; a stack pushes and pops at the same end. Choose method families consistently so empty-container behavior remains obvious.

## Type Parameters and Wildcards

A declaration such as `<T> T first(List<T> values)` introduces a method type parameter. Bounds such as `<T extends Comparable<? super T>>` constrain legal type arguments. Generic classes are invariant: `List<Integer>` is not a subtype of `List<Number>` even though Integer extends Number.

`? extends Number` accepts lists whose element type is Number or a subtype. It is useful as a producer: reads are safely viewed as Number, but adding a non-null value is prohibited because the exact element type is unknown. `? super Integer` accepts Integer, Number, or Object lists. It is useful as a consumer: Integer values can be added, while reads have only the safe static type Object. This is summarized as producer extends, consumer super.

An unbounded `List<?>` can represent a list of any element type. It is not equivalent to `List<Object>`: the latter specifically permits Object elements, while the former preserves an unknown exact type.

## Erasure, Heap Pollution, and SafeVarargs

Most generic type arguments are erased from runtime class objects. You cannot use primitive type arguments, create `new T()`, or directly create `new List<String>[10]`. Varargs arrays combined with generic element types can permit heap pollution, where a variable refers to a value inconsistent with its declared parameterized type.

`@SafeVarargs` suppresses warnings only when the author guarantees that a final, static, private, or constructor varargs method does not perform unsafe operations on its generic varargs array. The annotation is a promise, not a runtime check. `@SuppressWarnings` should use the narrowest scope and documented warning key.

## Reading the Example

Trace which end each Deque operation uses. Then view `numbers` twice: as a consumer accepting Integers and as a producer yielding Numbers. The `combine` method reads its varargs lists without exposing or corrupting the underlying array.

## First Mental Model

A Deque has two independently named ends. A wildcard describes a family of compatible generic types: `extends` protects reading from producers, while `super` protects writing to consumers.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| Deque | A collection supporting insertion and removal at both ends. |
| bound | A restriction on a type parameter or wildcard. |
| erasure | Runtime removal of most generic type-argument information. |
| heap pollution | A parameterized variable referring to an incompatible value. |

## Exam Traps

- `ArrayDeque` rejects null.
- `remove`/`get` methods throw on emptiness; `poll`/`peek` return null.
- `List<? extends Number>` cannot safely accept an Integer.
- `List<? super Integer>` reads values as Object without a cast.
- `@SafeVarargs` does not make an unsafe implementation safe.

## Quiz

1. What does `pollFirst()` return for an empty `ArrayDeque<String>`?

   - [ ] A. `null`
   - [ ] B. An empty String
   - [ ] C. It throws `NoSuchElementException`.
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

A. The poll family uses null to report absence.

</details>

<br>

2. Choose two. For `List<? extends Number> values`, which operations are type-safe?

   - [ ] A. Read an element as Number.
   - [ ] B. Add an Integer.
   - [ ] C. Add a Double.
   - [ ] D. Read an element as Object.

<details>
<summary>Show answer</summary>

A and D. The exact producer element type is unknown, so non-null additions are unsafe.

</details>

<br>

3. Which declaration can accept `List<Integer>`, `List<Number>`, and `List<Object>` and add an Integer?

   - [ ] A. `List<? super Integer>`
   - [ ] B. `List<? extends Integer>`
   - [ ] C. `List<Integer>`
   - [ ] D. `List<?>`

<details>
<summary>Show answer</summary>

A. The lower-bounded wildcard describes consumers of Integer values.

</details>

## Debugging

For a Deque bug, annotate every operation with FRONT or LAST and THROWING or SENTINEL. For a generic compile error, identify whether the method needs to read, write, or preserve one exact type across parameters and returns; choose a wildcard or named type parameter accordingly.

## Practice Lab

Implement a bounded undo history with `ArrayDeque`. Add a generic `copy` method equivalent to `Collections.copy`'s producer/consumer relationship, and write one legal and one illegal call for each wildcard direction.

**Deliverable:** Runnable code plus a table explaining every accepted and rejected generic operation.