[Index](../README.md)

# Sets, Queues, and Ordering

## Goal

Use sets to enforce uniqueness, queues to model work awaiting processing, and ordering contracts to control how values are presented or selected. You will distinguish hash, insertion, natural, and priority order; use queue operation pairs; implement `Comparable`; compose `Comparator` policies; and diagnose equality and ordering failures.

The dispatch feature tracks unique tasks, preserves arrival order, ranks urgent work, and demonstrates how an incomplete comparator can collapse distinct tasks in a sorted set. Unit 22 develops maps and generic map operations.

## First Mental Model

A set answers a membership question without equal duplicates. A queue answers which element should be processed next. Ordering is a separate policy:

| Need | Typical choice |
| --- | --- |
| Uniqueness with no promised order | `HashSet` |
| Uniqueness with insertion order | `LinkedHashSet` |
| Uniqueness with sorted order | `TreeSet` |
| FIFO processing | `ArrayDeque` as `Queue` |
| Priority processing | `PriorityQueue` |

Do not assume that iteration order, insertion order, sorted order, and processing order are the same.

## Glossary

| Term | Meaning |
| --- | --- |
| `Set<E>` | A collection containing no equal duplicate elements. |
| `Queue<E>` | A collection designed to hold elements before processing. |
| head | The queue element selected by examination or removal. |
| FIFO | First in, first out processing. |
| natural order | The ordering a type defines through `Comparable`. |
| comparator | An external object that defines an ordering policy. |
| total order | An ordering that can consistently compare every pair in its domain. |
| tie-breaker | A later comparison used when an earlier comparison returns zero. |
| stable sort | A sort that preserves encounter order among comparison ties. |
| heap | A structure used by `PriorityQueue` to expose its highest-priority head. |
| consistent with equals | The property that comparison returns zero exactly when values are equal. |

## Run This Unit Independently

From this directory, compile with Java 21 and run the application:

```text
javac --release 21 -Xlint:all -Werror *.java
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

`DispatchTask` defines natural order by stable order ID. `DispatchScheduler` owns FIFO and priority queues plus the external dispatch comparator. `DispatchOrderingApplication` demonstrates set and queue contracts.

## Reading the Example

Three tasks enter the workflow:

```java
var standard = new DispatchTask("O-100", 2, "B");
var nullZone = new DispatchTask("O-101", 5, null);
var priority = new DispatchTask("O-102", 5, "A");
```

A `LinkedHashSet` receives those three tasks and `standard` again. Record equality considers all three record components, so the repeated `standard` is equal and does not create a fourth element. The linked set retains insertion encounter order: `[O-100, O-101, O-102]`.

A `TreeSet` without an explicit comparator calls `DispatchTask.compareTo`. Natural order compares `orderId`, producing `[O-100, O-101, O-102]`.

Dispatch rank uses this comparator chain:

```java
Comparator.comparingInt(DispatchTask::priority)
        .reversed()
        .thenComparing(DispatchTask::zone,
                Comparator.nullsLast(Comparator.naturalOrder()))
        .thenComparing(DispatchTask::orderId)
```

Trace it left to right:

1. Higher numeric priority comes first because only the priority comparator is reversed.
2. Equal priorities compare zone alphabetically, with null after non-null.
3. Equal priority and zone compare order ID as a final tie-breaker.

`O-102` and `O-101` both have priority five. Zone `A` precedes null, so `O-102` ranks first. `O-100` has priority two and ranks last.

The priority-only `TreeSet` compares just the integer priority. `O-101` and `O-102` compare as zero even though the records are not equal. A sorted set treats comparator zero as duplicate membership, so only two tasks remain. This is a warning, not a recommended domain comparator.

The scheduler stores every task in two queues. The `ArrayDeque` is FIFO, so its first poll returns `O-100`. The `PriorityQueue` uses dispatch rank, so its first poll returns `O-102`. Iterating a priority queue would not guarantee sorted output, so `priorityOrder()` copies it and repeatedly removes its head.

On an empty queue, `peek` and `poll` return null. `remove` belongs to the exception-throwing operation family and throws `NoSuchElementException`.

## Set Mechanics

### Equality-Based Uniqueness

`HashSet` and `LinkedHashSet` use `hashCode` to locate candidates and `equals` to confirm equality. Equal values must produce equal hash codes. Records derive compatible equality and hashing from their components.

Mutating an ordinary object's equality fields after insertion can make membership tests and removal fail. Prefer immutable set elements or fields that remain stable while stored.

`add` reports whether membership changed:

```java
boolean first = set.add(value); // usually true
boolean again = set.add(value); // false for equal value
```

### Hash, Linked, and Sorted Sets

| Implementation | Uniqueness basis | Encounter order |
| --- | --- | --- |
| `HashSet` | `equals` and `hashCode` | Unspecified |
| `LinkedHashSet` | `equals` and `hashCode` | Insertion order |
| `TreeSet` | Natural order or comparator | Sorted order |

Unspecified does not mean random. It means client code must not rely on the observed order, even if repeated runs happen to match.

A `TreeSet` is also a `NavigableSet`. It supports range and neighbor operations such as `lower`, `floor`, `ceiling`, `higher`, `headSet`, `tailSet`, and `subSet`. Range overloads define inclusive and exclusive boundaries explicitly.

### Sorted-Set Duplicate Rules

A `TreeSet` treats two elements as the same set position when comparison returns zero. For predictable `Set` behavior, ordering should be consistent with equality:

$$
\operatorname{compare}(a,b)=0 \iff a.equals(b)
$$

Java permits an inconsistent comparator, but then a sorted set can reject an element that `equals` considers distinct. Add tie-breakers for fields that establish domain identity.

## Queue Mechanics

### Two Operation Families

Queue methods come in exception-throwing and special-value pairs:

| Action | Throws on failure | Returns special value |
| --- | --- | --- |
| Insert | `add(element)` | `offer(element)` |
| Examine head | `element()` | `peek()` |
| Remove head | `remove()` | `poll()` |

For an empty queue, `element` and `remove` throw `NoSuchElementException`; `peek` and `poll` return null. `offer` matters for capacity-restricted queues because it can return `false` instead of throwing when insertion is unavailable.

Most queue implementations reject null so null can remain an unambiguous sentinel.

### FIFO with `ArrayDeque`

```java
Queue<DispatchTask> queue = new ArrayDeque<>();
queue.offer(first);
queue.offer(second);
DispatchTask next = queue.poll();
```

Used through `Queue`, `ArrayDeque` processes from the head in FIFO order. It is generally preferred over legacy `Stack` and often over `LinkedList` for queue or stack behavior.

### Double-Ended Queues

`Deque<E>` extends `Queue<E>` and supports both ends. It offers pairs such as `addFirst`/`offerFirst`, `removeFirst`/`pollFirst`, and corresponding last operations. Stack-style `push`, `pop`, and `peek` operate at the front.

Use `Queue` as the variable type when only head-processing behavior is required. Use `Deque` when the domain needs both ends or stack behavior.

### Priority Queues

A `PriorityQueue` selects its head by natural order or comparator. It does not promise FIFO order among comparison ties unless the comparator adds a sequence tie-breaker.

Only the head is guaranteed to be the least element according to the queue comparator. With a comparator that ranks higher business priority first, that highest-priority task becomes the comparator's least element and therefore the head.

Do not infer sorted traversal from `toString`, iteration, streams, or `toArray`. Repeatedly `poll` a copy or sort a separate snapshot when complete rank order is needed.

## Ordering Mechanics

### `Comparable` Natural Order

A class or record implements `Comparable<T>` to define one natural order:

```java
public record DispatchTask(String orderId, int priority, String zone)
        implements Comparable<DispatchTask> {
    @Override
    public int compareTo(DispatchTask other) {
        return orderId.compareTo(other.orderId);
    }
}
```

`compareTo` returns a negative integer, zero, or a positive integer. Code must test the sign, not require `-1` or `1`.

The contract requires antisymmetry, transitivity, and consistent results across repeated comparisons when relevant state is unchanged. Natural order should usually align with equality.

### External `Comparator` Policies

A comparator defines an order outside the element type. This supports multiple valid views, such as order ID, customer name, urgency, or dispatch zone.

Useful factories include:

```java
Comparator.naturalOrder()
Comparator.reverseOrder()
Comparator.comparing(keyExtractor)
Comparator.comparingInt(keyExtractor)
Comparator.nullsFirst(comparator)
Comparator.nullsLast(comparator)
```

Primitive-specialized factories avoid boxing for integer, long, or double keys.

### Chaining and Reversal

`thenComparing` runs only when the preceding comparator returns zero. Read a chain from left to right as primary key, secondary key, then later tie-breakers.

Placement of `reversed()` matters:

```java
Comparator.comparingInt(Task::priority)
        .reversed()
        .thenComparing(Task::orderId)
```

This reverses priority only. By contrast:

```java
Comparator.comparingInt(Task::priority)
        .thenComparing(Task::orderId)
        .reversed()
```

This reverses the entire composed comparator, including the order-ID tie-breaker.

### Null Placement

Natural comparison of null usually fails. Wrap the comparator for the nullable value itself:

```java
Comparator.comparing(
        DispatchTask::zone,
        Comparator.nullsLast(Comparator.naturalOrder()))
```

`nullsLast` places null after non-null in the comparator's current direction. Reversing the entire null-aware comparator also reverses null placement.

### Stable Sorting

Object-array and ordered-stream sorts are stable: elements that compare as zero retain their original encounter order. `List.sort` also specifies stability. A `TreeSet` does not retain multiple comparison ties, and `PriorityQueue` does not promise stable tie order. Do not transfer stability guarantees between APIs.

## Compare Sets, Queues, and Orders

| Structure | Primary purpose | Duplicate handling | Order guarantee |
| --- | --- | --- | --- |
| `HashSet` | Membership | Reject equal values | Unspecified |
| `LinkedHashSet` | Membership plus encounter order | Reject equal values | Insertion |
| `TreeSet` | Membership plus sorting | Reject comparison-zero values | Sorted |
| `ArrayDeque` as `Queue` | FIFO processing | Allows duplicates | Head by insertion sequence |
| `PriorityQueue` | Ranked processing | Allows duplicates | Only head follows comparator priority |

| Concept | Defined by | Can have several policies? |
| --- | --- | --- |
| Equality | `equals` | Usually one per type |
| Hash placement | `hashCode` | Must agree with equality |
| Natural order | `Comparable.compareTo` | One natural order per type |
| External order | `Comparator.compare` | Yes |

| Empty queue action | Exception form | Sentinel form |
| --- | --- | --- |
| Examine | `element()` throws | `peek()` returns null |
| Remove | `remove()` throws | `poll()` returns null |

## Boundary and Failure Cases

### Noncomparable Tree Elements

A `TreeSet` without a comparator requires mutually comparable non-null elements. Adding objects without compatible natural ordering causes `ClassCastException` at runtime.

### Null Elements

`HashSet` commonly permits one null. `TreeSet` under natural ordering and `ArrayDeque` reject null. A custom sorted comparator may define null handling, but the collection's own contract must also permit null.

### Comparator Overflow

Do not compare integers with subtraction:

```java
// return left.priority() - right.priority();
```

Overflow can reverse the expected sign and violate ordering laws. Use `Integer.compare`, `Comparator.comparingInt`, or equivalent helpers.

### Inconsistent Comparators

A comparator that observes changing fields can corrupt sorted-set assumptions or priority behavior. A comparator returning zero for distinct identity values collapses them in `TreeSet`. Add deterministic tie-breakers.

### Empty Queues

Choose `poll` or `peek` when emptiness is expected. Choose `remove` or `element` when emptiness indicates a violated precondition and an exception is appropriate.

### Priority Mutation

Changing fields used by a priority comparator after enqueueing does not automatically reposition the element. Remove and reinsert it, or use immutable queued tasks.

### Capacity and Insertion Failure

Unbounded queues generally accept `offer`, but bounded queues may return `false`. Check the return when rejection is possible rather than assuming insertion succeeded.

## Exam-Level Combinations

### Comparison Zero Versus Equality

Two tasks with different order IDs but equal priority compare as zero under `comparingInt(DispatchTask::priority)`. A `TreeSet` using that comparator stores one; a `PriorityQueue` can store both.

### Reversal Scope

Given priority ties with IDs `A` and `B`:

```java
comparingInt(Task::priority).reversed().thenComparing(Task::id)
```

keeps IDs ascending within descending priorities. Calling `reversed()` after `thenComparing` reverses both priority and ID order.

### Queue Static Type

```java
Queue<String> queue = new ArrayDeque<>();
```

The reference exposes queue methods but not deque-specific methods such as `addFirst`. The object still uses `ArrayDeque`; compile-time method access follows the declared type.

### PriorityQueue Iteration

After adding `3`, `1`, and `2`, `peek()` must return `1` under natural order. Iteration is not required to produce `1, 2, 3`. Repeated polling does.

### Navigable Boundaries

For sorted values `[10, 20, 30]` and key `20`:

| Method | Result |
| --- | --- |
| `lower(20)` | `10` |
| `floor(20)` | `20` |
| `ceiling(20)` | `20` |
| `higher(20)` | `30` |

Strict methods exclude equality; inclusive methods permit it.

### Comparator Type Inference

A method reference may need target-type information. Starting with a typed factory such as `Comparator.comparingInt(DispatchTask::priority)` usually gives later chained calls enough type context.

### Stable Tie Behavior

Sorting a list with a priority-only comparator preserves original order among equal-priority tasks. Putting the same tasks in a `TreeSet` with that comparator discards comparison ties instead. Putting them in a `PriorityQueue` keeps both but gives no stable tie guarantee.

## Practical Design Tradeoffs

The dispatch domain needs both arrival order and urgency rank, so the scheduler maintains two queues. One structure cannot simultaneously expose two independent heads without additional indexing or recomputation. Real systems must define how cancellation and status changes stay consistent across both queues.

Use `LinkedHashSet` only when insertion encounter order is part of the contract. It costs more memory than `HashSet`. Use `TreeSet` when sorted traversal or neighbor/range queries justify comparison and tree-maintenance costs.

A natural order should be stable, unsurprising, and broadly useful. Business-specific ranking changes more often, so it belongs in named external comparators. Final tie-breakers make output deterministic and prevent accidental collapse in sorted sets.

Prefer immutable elements in hash sets, sorted sets, and priority queues. Mutable ranking or identity fields can make a structure disagree with current object state.

Use sentinel queue methods when normal control flow includes emptiness. Exception methods express a stronger precondition but should not become routine empty checks.

## Exam Traps

- `HashSet` encounter order is unspecified.
- `LinkedHashSet` preserves insertion encounter order.
- `TreeSet` uses comparison zero to identify duplicate positions.
- Natural order comes from `Comparable`; external orders come from `Comparator`.
- Comparison results promise a sign, not exactly `-1`, `0`, or `1` magnitudes.
- Integer subtraction can overflow in a comparator.
- `thenComparing` runs only after an earlier comparison tie.
- `reversed()` reverses the comparator built before that call.
- Null placement must be explicit when compared keys may be null.
- Stable list sorting preserves ties; `TreeSet` removes ties and `PriorityQueue` need not stabilize them.
- `offer`, `peek`, and `poll` use special return values.
- `add`, `element`, and `remove` use exceptions on failure or emptiness.
- `ArrayDeque` rejects null.
- `PriorityQueue` guarantees its head, not sorted iteration.
- Mutating priority fields after insertion does not reheapify the queue.
- `lower` and `higher` are strict; `floor` and `ceiling` are inclusive.

## Quiz

1. Which implementation preserves set uniqueness and insertion encounter order?

    - [ ] A. `HashSet`
    - [ ] B. `LinkedHashSet`
    - [ ] C. `TreeSet`
    - [ ] D. `PriorityQueue`

<details>
<summary>Show answer</summary>

B. `LinkedHashSet` uses equality-based uniqueness while retaining insertion order.

[Read more](#hash-linked-and-sorted-sets)

</details>

2. What determines duplicate positions in a `TreeSet`?

    - [ ] A. Reference identity only
    - [ ] B. Matching hash codes only
    - [ ] C. A comparison result of zero
    - [ ] D. Insertion at the same time

<details>
<summary>Show answer</summary>

C. The sorted set treats comparison-zero elements as occupying the same position.

[Read more](#sorted-set-duplicate-rules)

</details>

3. Which queue method returns null rather than throwing when an empty queue has no head?

    - [ ] A. `element()`
    - [ ] B. `remove()`
    - [ ] C. `peek()`
    - [ ] D. `add()`

<details>
<summary>Show answer</summary>

C. `peek` examines the head and uses null as its empty sentinel.

[Read more](#two-operation-families)

</details>

4. Choose two. Which statements about `PriorityQueue` are true?

    - [ ] A. Its head follows natural order or its comparator.
    - [ ] B. Iteration is guaranteed to be fully sorted.
    - [ ] C. It can retain elements that compare as zero.
    - [ ] D. It always processes in insertion order.

<details>
<summary>Show answer</summary>

A and C. The head follows priority, but traversal is not sorted and comparison ties may coexist.

[Read more](#priority-queues)

</details>

5. What does this comparator do?

```java
Comparator.comparingInt(Task::priority)
        .reversed()
        .thenComparing(Task::id)
```

    - [ ] A. Priority ascending, then ID descending
    - [ ] B. Priority descending, then ID ascending
    - [ ] C. Both priority and ID descending
    - [ ] D. Both priority and ID ascending

<details>
<summary>Show answer</summary>

B. `reversed` applies to the priority comparator before the ascending ID tie-breaker is appended.

[Read more](#chaining-and-reversal)

</details>

6. Why is `return left - right;` unsafe for comparing arbitrary `int` values?

    - [ ] A. Subtraction always returns zero.
    - [ ] B. Integer overflow can produce the wrong sign.
    - [ ] C. Comparators may compare only strings.
    - [ ] D. Comparator results must be exactly `-1` or `1`.

<details>
<summary>Show answer</summary>

B. Overflow can violate ordering; use `Integer.compare` or a comparator factory.

[Read more](#comparator-overflow)

</details>

7. Which expression places null zone values after non-null zones in ascending natural order?

    - [ ] A. `Comparator.naturalOrder()`
    - [ ] B. `Comparator.nullsLast(Comparator.naturalOrder())`
    - [ ] C. `Comparator.nullsFirst(Comparator.reverseOrder())`
    - [ ] D. `Comparator.comparingInt(String::length)`

<details>
<summary>Show answer</summary>

B. The wrapper defines null placement, while the nested comparator orders non-null values.

[Read more](#null-placement)

</details>

8. A sorted set contains `10`, `20`, and `30`. What are `floor(20)` and `lower(20)`?

    - [ ] A. `20` and `10`
    - [ ] B. `10` and `20`
    - [ ] C. `20` and `20`
    - [ ] D. `30` and `10`

<details>
<summary>Show answer</summary>

A. `floor` permits equality; `lower` requires a strictly smaller value.

[Read more](#navigable-boundaries)

</details>

9. What happens when `remove()` is called on an empty `ArrayDeque` through a `Queue` reference?

    - [ ] A. It returns null.
    - [ ] B. It returns false.
    - [ ] C. It throws `NoSuchElementException`.
    - [ ] D. It blocks until an element arrives.

<details>
<summary>Show answer</summary>

C. `remove` is the exception-form head removal; `poll` is the sentinel form.

[Read more](#two-operation-families)

</details>

10. A stable list sort compares two tasks as zero. What happens to their relative order?

    - [ ] A. Their encounter order is preserved.
    - [ ] B. One task is removed.
    - [ ] C. Their order becomes random.
    - [ ] D. Sorting throws an exception.

<details>
<summary>Show answer</summary>

A. Stable sorting retains encounter order among comparison ties.

[Read more](#stable-sorting)

</details>

## Debugging

For a missing hash-set element, inspect `equals` and `hashCode`, then check whether identity fields changed after insertion. Equal values must have equal hash codes.

For a missing `TreeSet` element, print comparator results in both directions. Check transitivity, null handling, changing fields, and whether distinct values compare as zero.

For wrong priority order, test the comparator pair by pair and identify exactly where `reversed()` occurs. Add deterministic tie-breakers, and remember that queue iteration does not show poll order.

For an empty-queue failure, identify the selected operation family. Replace `remove` with `poll` or `element` with `peek` when emptiness is expected.

For a queued object's changed priority not taking effect, remember that `PriorityQueue` does not monitor mutations. Remove and reinsert the value or enqueue immutable snapshots.

## Practice Lab

Extend dispatch scheduling with carrier pickups.

1. Create an immutable `PickupTask` with carrier, cutoff minute, package count, and optional dock.
2. Define natural order by a stable task ID.
3. Build one external comparator for earliest cutoff, then larger package count, then carrier and task ID.
4. Use `nullsLast` for the optional dock in a second named comparator.
5. Add duplicate values to `HashSet`, `LinkedHashSet`, and `TreeSet`, then explain each resulting order.
6. Deliberately use an incomplete comparator in a separate `TreeSet` and show comparison-zero collapse.
7. Process the same tasks through FIFO `ArrayDeque` and ranked `PriorityQueue` instances.
8. Demonstrate all six queue operation methods and their empty behavior.
9. Prove that priority-queue iteration is not the API for sorted output; poll a copy instead.
10. Add `NavigableSet` checks for `lower`, `floor`, `ceiling`, and `higher` around one cutoff.

Write the expected set membership and queue removal sequence before coding. Compile after each focused change and compare actual output with the prediction.
