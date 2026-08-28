[Index](../README.md)

# Deques and Wildcard Generics

## Goal

Use both ends of a deque deliberately and design generic APIs whose type parameters, wildcard bounds, erasure behavior, and varargs promises match how data actually flows.

## Vocabulary and Purpose

A **deque**, pronounced "deck," is a double-ended queue. It supports insertion, inspection, and removal at both the front and the back.

A **type parameter** names one type that a generic class or method must preserve across declarations. A **wildcard** describes a family of compatible parameterized types when the exact type is unknown or need not be named.

An **upper-bounded wildcard** such as `? extends FulfillmentJob` describes producers whose elements can be read as `FulfillmentJob`. A **lower-bounded wildcard** such as `? super FulfillmentJob` describes consumers that can accept fulfillment jobs.

**Erasure** removes most generic type arguments from runtime class representations. **Heap pollution** occurs when a variable of a parameterized type refers to a value that violates its expected type argument.

This unit has two deque roles and one generic utility boundary:

| Type | Responsibility |
| --- | --- |
| `FulfillmentWorkQueue` | Adds standard jobs at the back and urgent jobs at the front. |
| `FulfillmentHistory` | Uses the front as a last-in, first-out undo stack. |
| `FulfillmentJob` | Immutable job with a recursive `Comparable` contract. |
| `GenericTransfers` | Copies, totals, compares, and safely combines typed lists. |
| `FulfillmentGenericsApplication` | Runs deterministic deque and variance scenarios. |

The queue and history both use `ArrayDeque`, but their method vocabulary communicates different intent.

## Run This Unit Independently

Open this directory and run:

```sh
javac --release 21 -Xlint:all -Werror *.java
java FulfillmentGenericsApplication
```

Expected output:

```text
Queue: next=O-1100 tail=O-1102 remaining=[FulfillmentJob[orderId=O-1101, priority=1], FulfillmentJob[orderId=O-1102, priority=2]]
History: undo=LABELED latest=PACKED
Generics: combined=3 audit=3 greatest=O-1100
Numbers: total=1751.5
Empty: poll=FulfillmentJob[orderId=O-1101, priority=1]/FulfillmentJob[orderId=O-1102, priority=2] peek=null
```

Inspect the generic signatures and compiler-generated bridge:

```sh
javap -public FulfillmentJob GenericTransfers
```

Remove generated `.class` files after validation.

## Minimal Runnable Example

A fulfillment deque puts normal work at the back and expedited work at the front:

```java
Deque<FulfillmentJob> jobs = new ArrayDeque<>();
jobs.addLast(standardOne);
jobs.addLast(standardTwo);
jobs.offerFirst(urgent);

FulfillmentJob next = jobs.pollFirst();
FulfillmentJob tail = jobs.peekLast();
```

A generic transfer preserves one inferred element type while allowing variance at each side:

```java
public static <T> void copy(
        List<? extends T> source,
        List<? super T> destination) {
    destination.addAll(source);
}
```

The source produces `T`; the destination consumes `T`. This is PECS: producer extends, consumer super.

## Reading the Example

Read the feature in this order:

1. `FulfillmentJob` defines natural order by priority, then order ID. Its bound is consumed by `greatest`.
2. `FulfillmentWorkQueue` uses explicit front/last names. Standard jobs enter at the back; urgent jobs enter at the front; work leaves from the front.
3. `FulfillmentHistory` uses `push`, `pop`, and `peek`, all at the front, to communicate stack intent.
4. `GenericTransfers.copy` connects a producer list to a consumer list through one named `T`.
5. `total` reads heterogeneous Number subtypes through `? extends Number`.
6. `greatest` uses a recursive bound so each accepted type can compare itself or a supertype.
7. `combine` accepts generic varargs but only reads each source and copies elements into a fresh list.
8. The application drains the final two jobs, then observes `peekLast()` returning null on emptiness.

## Step-by-Step Execution Trace

### Work Queue

1. `O-1101` is added at the back: `[O-1101]`.
2. `O-1102` is added at the back: `[O-1101, O-1102]`.
3. Urgent `O-1100` is offered at the front: `[O-1100, O-1101, O-1102]`.
4. `pollFirst` removes `O-1100` without throwing.
5. `peekLast` observes `O-1102` without removing it.
6. `snapshot` copies the remaining encounter order into an immutable list.

### History Stack

1. `push("PACKED")` adds at the front: `[PACKED]`.
2. `push("LABELED")` adds at the front: `[LABELED, PACKED]`.
3. `pop()` removes `LABELED`, the most recent event.
4. `peek()` observes `PACKED` without removal.

### Generic Operations

1. `combine(firstWave, secondWave)` infers `T` as `FulfillmentJob`.
2. It reads each `List<? extends T>` and creates an immutable three-job result.
3. `copy(combined, audit)` infers a compatible `T`; `List<FulfillmentJob>` produces values and `List<Object>` consumes them.
4. `greatest(combined)` compares priorities and returns urgent `O-1100`.
5. `total(List.of(1250, 499L, 2.5))` accepts a list whose inferred element type is a common Number-compatible type.
6. Each element is read as `Number` and converted with `doubleValue`, producing `1751.5`.
7. Two `pollFirst` calls drain the ordinary jobs.
8. `peekLast` on the empty deque returns null.

## Deque Method Families

Each end has three operation families:

| Operation | Front, exception | Front, sentinel | Back, exception | Back, sentinel |
| --- | --- | --- | --- | --- |
| Insert | `addFirst` | `offerFirst` | `addLast` | `offerLast` |
| Remove | `removeFirst` | `pollFirst` | `removeLast` | `pollLast` |
| Examine | `getFirst` | `peekFirst` | `getLast` | `peekLast` |

The exception family throws when it cannot satisfy the operation. The sentinel family returns `false` for failed insertion or `null` for absent retrieval.

`ArrayDeque` grows as needed, so `offerFirst` and `offerLast` normally return true unless another contract issue occurs. A capacity-restricted deque implementation can return false.

Use one family consistently when absence policy matters. A null sentinel is unambiguous for `ArrayDeque` because it rejects null elements.

## Queue and Stack Views

A FIFO queue adds at one end and removes from the other:

```java
jobs.addLast(job);
FulfillmentJob next = jobs.removeFirst();
```

A LIFO stack adds and removes at the same end:

```java
history.push(event); // addFirst
String latest = history.pop(); // removeFirst
String visible = history.peek(); // peekFirst
```

The stack methods are aliases:

| Stack method | Deque equivalent |
| --- | --- |
| `push(e)` | `addFirst(e)` |
| `pop()` | `removeFirst()` |
| `peek()` | `peekFirst()` |

`ArrayDeque` is generally preferable to legacy `Stack`. It supplies both queue and stack vocabularies without inheriting old `Vector` design.

The `Queue` interface also maps methods to one logical head and tail. A `Deque` reference exposes both ends explicitly.

## ArrayDeque Mechanics

`ArrayDeque` is a resizable-array implementation. Important contracts include:

- It rejects null elements.
- It is not thread-safe.
- Its iterators are fail-fast on a best-effort basis.
- It supports amortized constant-time operations at both ends.
- It has no indexed `get(int)` operation.

Adding null throws `NullPointerException`. Because null signals absence for `poll` and `peek`, permitting it as data would make results ambiguous.

Do not mutate one `ArrayDeque` concurrently without external synchronization. For concurrent producer-consumer work, choose a concurrent deque or blocking queue according to the required waiting and capacity policy.

`List.copyOf(jobs)` in `snapshot` captures current iteration order and prevents callers from mutating the internal deque through the returned value.

## Generic Invariance

Even though `Integer` extends `Number`, this is illegal:

```java
List<Integer> integers = new ArrayList<>();
List<Number> numbers = integers; // does not compile
```

If it compiled, code could add a `Double` through `numbers`, violating the original `List<Integer>` promise.

Generic classes are invariant unless variance is expressed at a use site with wildcards:

```java
List<? extends Number> producer = integers;
```

The wildcard does not make `List<Integer>` a subtype of `List<Number>`. It creates a different variable type able to reference lists with several exact element types under restricted operations.

Arrays are covariant and reified, which creates a different failure mode:

```java
Number[] values = new Integer[2];
values[0] = 2.5; // ArrayStoreException at runtime
```

Generics prefer compile-time rejection through invariance and erasure rather than this runtime store check.

## Upper-Bounded Wildcards

`List<? extends Number>` means a list of some unknown exact type that is Number or a subtype:

```java
double total(List<? extends Number> values)
```

Safe reads include:

```java
Number value = values.getFirst();
Object same = values.getFirst();
```

Unsafe additions include:

```java
values.add(1);   // not safe if actual list is List<Double>
values.add(2.5); // not safe if actual list is List<Integer>
```

Null is the only value that can be added regardless of the unknown reference type, though many collections may reject null for their own reasons.

An extends wildcard is a producer from the method's perspective. The method consumes the list object as an argument, but elements flow out of that list.

## Lower-Bounded Wildcards

`List<? super Integer>` means a list of some unknown exact type that is Integer or a supertype, such as Number or Object:

```java
void addDefaults(List<? super Integer> target) {
    target.add(10);
    target.add(20);
}
```

Writing Integer values is safe because every possible target element type accepts Integer.

Reading has only the guaranteed type Object:

```java
Object value = target.getFirst();
```

The actual list could contain another Number or arbitrary Object inserted elsewhere. A lower-bounded wildcard is a consumer for the lower-bound type.

## PECS and Copy Contracts

PECS means producer extends, consumer super:

```java
public static <T> void copy(
        List<? extends T> source,
        List<? super T> destination)
```

Valid calls include:

```java
List<FulfillmentJob> jobs = ...;
List<Object> audit = new ArrayList<>();
GenericTransfers.copy(jobs, audit);
```

`T` creates a relationship between both parameters. Two unrelated wildcards would not express that every source element can enter the destination:

```java
void broken(List<?> source, List<?> destination)
```

A wildcard is appropriate when the exact type does not need to be named. A named type parameter is appropriate when multiple positions must share a relationship or when the method returns that type.

Do not apply PECS mechanically to every declaration. If a list both consumes and produces the exact same type, `List<T>` may be the correct invariant contract.

## Unbounded Wildcards and Capture

`List<?>` means a list of one unknown exact element type. It is not `List<Object>`:

```java
void inspect(List<?> values) {
    Object first = values.getFirst();
}
```

The method can inspect size, clear the list, remove elements, and read as Object. It cannot add arbitrary non-null values.

Wildcard capture lets a generic helper name the unknown type:

```java
static void reverseUnknown(List<?> values) {
    reverseCaptured(values);
}

private static <T> void reverseCaptured(List<T> values) {
    // T names the captured element type inside this helper.
}
```

Capture does not reveal that `T` is String or Integer. It lets the compiler preserve one unknown type consistently across helper operations.

## Type Parameters and Bounds

A method type parameter appears before its return type:

```java
public static <T> T identity(T value) {
    return value;
}
```

Bounds use `extends` for classes and interfaces:

```java
<T extends Number & Comparable<T>>
```

If a class bound exists, it must appear first; additional interface bounds follow with `&`. A type parameter cannot use `super` as its declaration bound.

The unit's recursive bound is:

```java
<T extends Comparable<? super T>> T greatest(List<? extends T> values)
```

It accepts a type that can compare itself or a supertype. This is more flexible than `T extends Comparable<T>` for classes inheriting a comparison contract from a parent.

`List<? extends T>` lets the method accept a list of T or a subtype while returning one element as T.

## Bridge Methods

`FulfillmentJob` implements:

```java
Comparable<FulfillmentJob>
```

Source code declares:

```java
int compareTo(FulfillmentJob other)
```

After erasure, the `Comparable` method contract is effectively `compareTo(Object)`. The compiler generates a synthetic bridge that casts and delegates, preserving polymorphism:

```text
public int compareTo(java.lang.Object)
```

`javap -public FulfillmentJob` shows both signatures. Bridge methods are a consequence of erasure, not an overload written in the source file.

## Erasure Mechanics

At runtime, these usually share one raw class object:

```java
List<String> strings = new ArrayList<>();
List<Integer> integers = new ArrayList<>();
strings.getClass() == integers.getClass(); // true
```

Most type arguments are erased. Bounds determine erased parameter types; an unbounded `T` erases to Object, while `<T extends Number>` erases to Number.

Because of erasure, Java generally forbids:

```java
new T()
new T[10]
new List<String>[10]
if (value instanceof List<String>)
```

You can test `value instanceof List<?>` because that does not require runtime knowledge of a specific element argument.

Static members belong to the raw generic class, not separately to each type argument. A generic class cannot use its class type parameter from a static context.

## Raw Types and Unchecked Operations

A raw type omits generic arguments:

```java
List raw = new ArrayList<String>();
raw.add(42);
```

Raw types preserve compatibility with pre-generics code but disable useful compile-time checks. A later retrieval through `List<String>` can throw `ClassCastException`.

Unchecked warnings are evidence that the compiler cannot prove type safety. Do not silence them broadly. Isolate legacy boundaries, validate elements, and return a correctly typed representation.

`@SuppressWarnings("unchecked")` suppresses a compiler warning; it does not add a runtime check or repair unsafe code. Use the narrowest possible declaration and document why the cast is valid.

## Generic Arrays, Varargs, and Heap Pollution

Varargs are arrays at runtime. A parameter:

```java
List<String>... sources
```

is represented by an array whose component type cannot fully enforce `List<String>`. This allows heap pollution through an Object-array alias:

```java
static void corrupt(List<String>... lists) {
    Object[] array = lists;
    array[0] = List.of(42);
    String value = lists[0].getFirst(); // ClassCastException
}
```

The array store succeeds because the runtime sees an array of erased List values. The later compiler-inserted cast fails.

Avoid writing into a generic varargs array, exposing it, or passing it to code that might mutate it incompatibly.

## `@SafeVarargs` Contract

`@SafeVarargs` is a programmer assertion that a generic or parameterized varargs implementation does not perform potentially unsafe operations on its varargs array.

It is allowed on static, final, private methods and constructors, where overriding cannot invalidate the promise.

The unit's method is safe:

```java
@SafeVarargs
public static <T> List<T> combine(List<? extends T>... sources) {
    List<T> result = new ArrayList<>();
    for (List<? extends T> source : sources) {
        result.addAll(source);
    }
    return List.copyOf(result);
}
```

It reads each source, copies elements into a fresh list, and does not expose or corrupt the array.

The annotation suppresses warnings at declaration and call sites. It is not checked by the JVM and cannot make the earlier corrupt implementation safe.

## Comparison Tables

### Deque Direction

| Use | Insert | Inspect | Remove |
| --- | --- | --- | --- |
| FIFO queue | `addLast`/`offerLast` | `getFirst`/`peekFirst` | `removeFirst`/`pollFirst` |
| LIFO stack | `push` (`addFirst`) | `peek` (`peekFirst`) | `pop` (`removeFirst`) |
| Priority at front | `addFirst`/`offerFirst` | `peekFirst` | `pollFirst` |

### Generic Parameter Shapes

| Shape | Reads as | Safe non-null writes |
| --- | --- | --- |
| `List<T>` | `T` | `T` |
| `List<? extends T>` | `T` | None |
| `List<? super T>` | `Object` | `T` and subtypes |
| `List<?>` | `Object` | None |
| `List<Object>` | `Object` | Any Object |

### Arrays and Generics

| Property | Arrays | Generic collections |
| --- | --- | --- |
| Variance | Covariant | Invariant |
| Runtime component/type argument | Reified component | Mostly erased argument |
| Wrong element defense | Possible `ArrayStoreException` | Usually compile-time rejection; casts can fail later |

## Boundary and Failure Cases

### Empty Deque

`removeFirst`, `removeLast`, `getFirst`, `getLast`, and `pop` throw `NoSuchElementException`. `poll` and `peek` variants return null.

### Null Element

`ArrayDeque.add(null)` throws `NullPointerException`. Null is reserved as the sentinel for non-throwing retrieval methods.

### Wrong End

Using `offerFirst` and `pollLast` creates a FIFO direction opposite to `offerLast` and `pollFirst`. Label every operation by end when tracing.

### Unsafe Extends Write

Adding an Integer to `List<? extends Number>` fails at compile time because the actual list might be `List<Double>`.

### Unsafe Super Read

Reading `List<? super Integer>` directly as Integer fails because the actual list may contain other values. Object is the guaranteed read type.

### Empty Greatest Input

There is no result for an empty list. This feature throws `IllegalArgumentException`; another API could return `Optional<T>`, but that changes the contract.

### Raw-Type Pollution

Assigning through a raw type can place an incompatible object into a parameterized collection and move failure to a later cast.

### False Safe-Varargs Promise

Annotating a method that writes incompatible lists into its varargs array suppresses warnings while preserving the bug.

## Exam-Level Combinations

For deque questions, annotate each call with two facts:

1. FRONT or BACK.
2. THROWING or SENTINEL.

Example:

```java
Deque<Integer> values = new ArrayDeque<>();
values.offerLast(1);  // [1]
values.push(2);       // [2, 1]
values.addLast(3);    // [2, 1, 3]
values.pop();         // returns 2; [1, 3]
values.pollLast();    // returns 3; [1]
```

For generic questions, identify element flow:

- Values flow out: `? extends T`.
- Values flow in: `? super T`.
- One exact relationship spans positions: name `<T>`.
- Only type-independent inspection is needed: `?`.

Consider:

```java
List<Integer> source = List.of(1, 2);
List<Number> target = new ArrayList<>();
copy(source, target);
```

`T` may be inferred compatibly so Integer values produced by source can enter a Number consumer. Inference uses the complete invocation constraints, not merely one argument at a time.

For erasure questions, distinguish source legality from runtime representation. `List<String>` and `List<Integer>` retain compile-time differences even though their runtime class is generally the same.

## Practical Design Tradeoffs

Use explicit deque-end names in domain services. `schedule`, `expedite`, and `next` then hide representation while communicating policy.

Return immutable snapshots instead of exposing a mutable internal deque. This protects ordering invariants and leaves implementation choices open.

Choose throwing methods when absence is exceptional and sentinel methods when absence is ordinary. Do not dereference a nullable poll result without checking it.

Use type parameters to preserve relationships and wildcards to permit variance. Avoid signatures that are flexible but cannot express the required data flow.

Treat raw types and unchecked warnings as migration boundaries, not ordinary implementation tools. Validate and isolate legacy values.

Use generic varargs only when the API benefit justifies the array interaction. Apply `@SafeVarargs` only after inspecting every operation on the generated array and its aliases.

## Quiz

1. What does `pollFirst()` return for an empty `ArrayDeque<FulfillmentJob>`?

   - [ ] A. An empty job
   - [ ] B. `null`
   - [ ] C. `false`
   - [ ] D. It throws `NoSuchElementException`

<details>
<summary>Show answer</summary>

B. The poll family uses null to report absence.

[Read more](#deque-method-families)

</details>

<br>

2. Which pair implements FIFO using the conventional front-to-back orientation?

   - [ ] A. `addFirst` and `removeFirst`
   - [ ] B. `addLast` and `removeFirst`
   - [ ] C. `addLast` and `removeLast`
   - [ ] D. `push` and `peek`

<details>
<summary>Show answer</summary>

B. Elements enter at the back and leave from the front.

[Read more](#queue-and-stack-views)

</details>

<br>

3. Choose two. Which methods are stack aliases at the deque front?

   - [ ] A. `push`
   - [ ] B. `pop`
   - [ ] C. `removeLast`
   - [ ] D. `peekLast`

<details>
<summary>Show answer</summary>

A and B. They correspond to `addFirst` and `removeFirst`; `peek` corresponds to `peekFirst`.

[Read more](#queue-and-stack-views)

</details>

<br>

4. Why is `List<Integer>` not a subtype of `List<Number>`?

   - [ ] A. Integer is not a Number
   - [ ] B. Generic classes are invariant; otherwise a non-Integer Number could be inserted
   - [ ] C. Lists cannot contain wrappers
   - [ ] D. Number is final

<details>
<summary>Show answer</summary>

B. Invariance prevents writes through a wider alias from violating the original element type.

[Read more](#generic-invariance)

</details>

<br>

5. For `List<? extends Number> values`, which operation is safe?

   - [ ] A. Add an Integer
   - [ ] B. Add a Double
   - [ ] C. Read an element as Number
   - [ ] D. Replace an element with Long

<details>
<summary>Show answer</summary>

C. The unknown exact subtype can be read as its upper bound, but non-null Number values cannot safely be added.

[Read more](#upper-bounded-wildcards)

</details>

<br>

6. For `List<? super Integer> values`, choose two safe operations.

   - [ ] A. Add an Integer
   - [ ] B. Read an element as Object
   - [ ] C. Read an element as Integer without a cast
   - [ ] D. Add an arbitrary Object

<details>
<summary>Show answer</summary>

A and B. Integer is accepted by every possible lower-bounded target, while Object is the guaranteed read type.

[Read more](#lower-bounded-wildcards)

</details>

<br>

7. What does `<T extends Comparable<? super T>>` require?

   - [ ] A. T compares itself or a supertype of T
   - [ ] B. T must be Number
   - [ ] C. T must be an enum
   - [ ] D. T has no runtime erasure

<details>
<summary>Show answer</summary>

A. The recursive bound supports natural comparison declared on T or inherited from a parent contract.

[Read more](#type-parameters-and-bounds)

</details>

<br>

8. Which runtime test is legal?

   - [ ] A. `value instanceof List<String>`
   - [ ] B. `value instanceof T`
   - [ ] C. `value instanceof List<?>`
   - [ ] D. `new T()`

<details>
<summary>Show answer</summary>

C. An unbounded wildcard test does not require a reified element type.

[Read more](#unbounded-wildcards-and-capture)

</details>

<br>

9. How can generic varargs lead to heap pollution?

   - [ ] A. Varargs never create arrays
   - [ ] B. An Object-array alias can store a list with an incompatible erased element argument
   - [ ] C. Type arguments become primitive
   - [ ] D. Every list becomes immutable

<details>
<summary>Show answer</summary>

B. Runtime array checks see erased List components, so an incompatible parameterized list can be stored and fail later.

[Read more](#generic-arrays-varargs-and-heap-pollution)

</details>

<br>

10. What does `@SafeVarargs` guarantee at runtime?

   - [ ] A. The JVM checks every element argument
   - [ ] B. Incompatible writes throw before execution
   - [ ] C. Nothing; it is a programmer promise used for warning suppression
   - [ ] D. The varargs parameter becomes a List

<details>
<summary>Show answer</summary>

C. The annotation does not enforce safety; the implementation must avoid unsafe varargs-array operations.

[Read more](#safevarargs-contract)

</details>

## Debugging

For deque errors, write the current sequence after every operation and label each call FRONT/BACK plus THROWING/SENTINEL. When null appears, identify whether it is an absence sentinel; `ArrayDeque` cannot contain null data.

For generic compile failures, answer these questions:

1. Does the method read elements, write elements, or both?
2. Does one exact type relationship span multiple parameters or a return?
3. Is the source a producer requiring `extends`?
4. Is the destination a consumer requiring `super`?
5. Is wildcard capture needed to preserve one unknown type internally?
6. Did a raw type or unchecked cast erase a useful guarantee?

Compile with `-Xlint:all -Werror` to force unchecked and varargs warnings into explicit design decisions. Use `javap` to inspect erased signatures and bridge methods when runtime dispatch is unclear.

For heap pollution, find every alias to a generic varargs array or raw collection. The eventual `ClassCastException` may occur far from the incompatible write. Repair the write boundary rather than catching the later cast failure.

## Practice Lab

Extend the feature with a bounded retry deque and a generic batch mover.

**Expected behavior:** urgent retries enter at the front, ordinary retries enter at the back, empty behavior is explicit, and batches move from subtype producers into supertype consumers without unchecked warnings.

**Requirements:**

1. Write exact output before changing code.
2. Demonstrate all twelve named front/back insertion, removal, and examination methods.
3. Classify each operation as throwing or sentinel-based.
4. Use `push`, `pop`, and `peek` for an undo history.
5. Verify that `ArrayDeque` rejects null.
6. Add `<T> void moveAll(Deque<? extends T>, Collection<? super T>)` with an explicit drain policy.
7. Add a wildcard-capture helper operating on `List<?>`.
8. Test a recursive bound with a subtype inheriting `Comparable` from a parent.
9. Show one raw-type heap-pollution failure in isolated demonstration code.
10. Show one unsafe generic-varargs implementation, then repair it before final validation.
11. Justify every `@SafeVarargs` annotation from the method body.
12. Compile with strict Java 21 lint settings and no suppressed warnings beyond a narrowly explained demonstration.
13. Remove generated `.class` files after validation.

**Transfer question:** A retry service must support multiple producers and consumers that wait when no work exists. Explain why `ArrayDeque` is insufficient, then select a concurrent or blocking deque based on capacity, waiting, and shutdown requirements without changing the generic transfer contract.
