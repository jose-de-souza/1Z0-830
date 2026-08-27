# Sets, Queues, and Ordering

## Goal

Sets model uniqueness and queues model processing order.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac SetsQueuesExample.java
java SetsQueuesExample
```

## Mechanics and Example

`TreeSet` orders values using natural ordering or a supplied comparator and treats a comparison result of zero as duplicate ordering. `Comparable<T>` defines one natural order inside a type through `compareTo`; `Comparator<T>` defines external, composable policies. `comparing` selects a key, `thenComparing` breaks ties, `reversed` reverses the comparator built so far, and `nullsFirst`/`nullsLast` define null placement. Object-stream sorting is stable, so comparator ties retain encounter order. A Queue supplies and removes elements from its head.

## Reading the Example

The set and queue demonstrate membership and processing order. Next, trace natural sorting by name and comparator sorting by descending score, null-first nickname, and name tie-breaker. Read chained comparators from left to right and note where `reversed()` is applied.

## First Mental Model

A set answers whether a value is present without duplicates. A queue represents a waiting line: values enter at one end and leave from the head.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| Set | A collection containing no duplicate elements. |
| Queue | A collection designed for elements awaiting processing. |
| natural order | Ordering supplied by Comparable values. |
| Comparator | An object that defines an external ordering rule. |

## Exam Traps

Hash-based collection order is unspecified. A `TreeSet` needs mutually comparable values when no comparator is supplied. `remove` throws on an empty queue while `poll` returns null.
`Set` removes duplicates; `Queue` models processing order. `TreeSet` sorts comparable values, while hash-based iteration order is unspecified.
- `reversed()` reverses the comparator constructed before that call, not later tie-breakers.
- Natural-order methods can throw on null; use an explicit null policy when keys may be null.

## Quiz

1. How does a `TreeSet` order values when no Comparator is supplied?

	- [ ] A. In insertion order
	- [ ] B. In natural sorted order
	- [ ] C. In random order
	- [ ] D. By hash code

<details>
<summary>Show answer</summary>

B. A TreeSet uses the elements' natural ordering unless given a Comparator.

</details>

<br>

2. Choose two. Which statements are true?

	- [ ] A. `thenComparing` resolves earlier ties.
	- [ ] B. `nullsLast` defines where null keys sort.
	- [ ] C. `reversed` sorts by hash code.
	- [ ] D. Comparator replaces all generic type checking.

<details>
<summary>Show answer</summary>


A and B. Comparator composition defines key priority and explicit null placement.

</details>

<br>

3. What does `Queue.remove()` return?

	- [ ] A. The head element
	- [ ] B. The tail element
	- [ ] C. The whole queue
	- [ ] D. Always null

<details>
<summary>Show answer</summary>

A. Queue removal follows its head-processing contract.

</details>

## Debugging

For queue failures, distinguish exception-throwing operations such as `remove` from sentinel-returning operations such as `poll`. For TreeSet failures, verify that all elements are mutually comparable under one ordering.

## Practice Lab

**Challenge:** Add duplicates to the set and poll a queue until empty. Sort records by natural order and by a chained comparator with a nullable secondary key. **Verify:** explain comparator priority, null placement, stable ties, and why poll is safe at the end.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
