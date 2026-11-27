[Index](../README.md)

# Maps and Generics

## Goal

Use maps to associate unique keys with values, and use generics to preserve key and value types throughout a program. You will trace map return values, distinguish absence from mapped null, apply conditional and computed updates, iterate entries, and reason about generic invariance, inference, erasure, and safe API design.

The inventory ledger maps each SKU to its current quantity. Unit 23 explains lambda syntax and functional interfaces in depth; this unit focuses on the map contracts that invoke mapping and remapping behavior.

## First Mental Model

A map stores entries. Each entry contains one key and one value:

```text
KB-21 -> 15
MS-10 -> 0
HD-5  -> 2
```

Keys are unique according to the map's equality or ordering policy. Installing a value for an existing key replaces the association rather than adding a duplicate key.

Generic parameters describe allowed types. In `Map<String, Integer>`, keys are strings and values are integers. The compiler carries those types through lookup, update, iteration, and generic helper calls.

## Glossary

| Term | Meaning |
| --- | --- |
| `Map<K,V>` | A type associating unique keys of type `K` with values of type `V`. |
| entry | One key-value association. |
| key | The unique lookup value in an entry. |
| value | Data associated with a key. |
| mapping function | Behavior that computes a value from a key. |
| remapping function | Behavior that computes a new value from a key and/or old value. |
| generic type | A type declaration parameterized with reference types. |
| type parameter | A placeholder such as `K`, `V`, or `T`. |
| type argument | A supplied type such as `String` or `Integer`. |
| invariance | The rule that `List<Integer>` is not a subtype of `List<Number>`. |
| inference | Compiler deduction of omitted type arguments. |
| erasure | Runtime translation that removes most generic type-argument information. |

## Run This Unit Independently

From this directory, compile with Java 21 and run the application:

```text
javac --release 21 -Xlint:all -Werror *.java
java InventoryMapApplication
```

Expected output:

```text
Record KB previous: null
Record KB previous: 10
Missing default: 0
Put-if-absent KB: 12
Put-if-absent MS: null
Replace MS previous: 4
Conditional replace: true
Initialize CB: 3
Reserve KB: 10
Adjust new HD: 2
Receive KB: 15
Remove CB result: null
Entries: KB-21=15, MS-10=0, HD-5=2
Generic read KB: 15
Mapped null: null/true
Absent: UNKNOWN/false
```

`InventoryLedger` owns typed quantity transitions. `MapLookup` demonstrates a generic static method. `InventoryMapApplication` traces return values and null states.

## Reading the Example

The ledger begins empty. Trace every operation and separate the method's return value from the map's resulting state.

```java
ledger.record("KB-21", 10);
ledger.record("KB-21", 12);
```

The first `put` returns null because no previous mapping existed. The second returns old value `10` and changes the current value to `12`.

`getOrDefault("MS-10", 0)` returns `0` because the key is absent. It does not insert `MS-10`.

`recordIfMissing` delegates to `putIfAbsent`. Existing non-null `KB-21` remains `12`, and the method returns `12`. Missing `MS-10` is inserted with `4`, and the method returns null.

Two replacement forms follow. `replace("MS-10", 5)` returns old value `4`. The three-argument replacement succeeds because the current value is `5`, returns `true`, and installs `6`.

Computed transitions then run:

1. `computeIfAbsent` initializes missing `CB-7` to `3` and returns `3`.
2. `computeIfPresent` reserves two from `KB-21`, changing `12` to `10` and returning `10`.
3. `compute` sees missing `HD-5`, installs delta `2`, and returns `2`.
4. `merge` combines current `KB-21` value `10` with incoming `5`, returning and storing `15`.
5. `computeIfPresent` returns null for `CB-7`, removing the entry. The map operation itself also returns null.

The application adjusts `MS-10` below zero, then `replaceAll` applies `Math.max(quantity, 0)` to every entry. Final insertion encounter order is `KB-21`, `MS-10`, `HD-5`; removing `CB-7` removes its position.

`MapLookup.read(ledger.snapshot(), "KB-21")` infers `K` as `String` and `V` as `Integer`. No cast is needed.

Finally, a separate map explicitly associates `KB-21` with null. `getOrDefault` returns null because the key exists; it uses `UNKNOWN` only for absent `MS-10`. `containsKey` distinguishes the two states.

## Map Mechanics

### Core Lookup and Update Methods

| Method | Main behavior | Return value |
| --- | --- | --- |
| `put(k, v)` | Installs or replaces a mapping. | Previous value or null. |
| `get(k)` | Reads a mapping. | Current value or null. |
| `getOrDefault(k, d)` | Reads, using `d` only if absent. | Current value or default. |
| `containsKey(k)` | Tests key presence. | `boolean`. |
| `containsValue(v)` | Tests whether any value matches. | `boolean`. |
| `remove(k)` | Removes by key. | Previous value or null. |
| `remove(k, v)` | Removes only matching entry. | `boolean`. |
| `putAll(map)` | Copies all mappings into receiver. | `void`. |
| `clear()` | Removes every entry. | `void`. |

For maps permitting null values, a null return from `get`, `put`, or one-argument `remove` can be ambiguous. Use `containsKey` when presence matters independently of value.

### Conditional Updates

`putIfAbsent(key, value)` installs when the key has no non-null associated value. A key mapped to null is treated like absence for this operation.

`replace(key, value)` changes only an existing key and returns its previous value or null. `replace(key, oldValue, newValue)` changes only an exact current mapping and returns a boolean.

`replaceAll((key, value) -> newValue)` computes every replacement and returns `void`. A null result becomes a stored null when the implementation permits null values; unlike compute operations, it does not mean removal.

### Compute Methods

| Method | Function runs when | Function inputs | Null function result |
| --- | --- | --- | --- |
| `computeIfAbsent` | Key absent or mapped to null | Key | No mapping installed. |
| `computeIfPresent` | Key has non-null value | Key, current value | Existing mapping removed. |
| `compute` | Always | Key, current value or null | Existing mapping removed or no insertion. |

All three return the resulting value or null. Mapping functions should not structurally modify the same map during computation; implementations may reject recursive updates or produce difficult behavior.

### Merge

`merge(key, value, remapper)` is convenient for counters and accumulation:

```java
quantities.merge(sku, delivered, Integer::sum);
```

If the key is absent or mapped to null, the supplied non-null value is installed without calling the remapper. Otherwise, the remapper receives old and supplied values. A null remapping result removes the entry. `merge` returns the resulting value or null after removal.

The direct value argument to `merge` must be non-null.

### Views and Entry Iteration

A map exposes backed collection views:

```java
Set<K> keys = map.keySet();
Collection<V> values = map.values();
Set<Map.Entry<K, V>> entries = map.entrySet();
```

Removing through supported view operations removes map entries. Adding directly through these views is generally unsupported because a complete new mapping cannot be supplied.

Use `entrySet` when both key and value are needed:

```java
for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
    System.out.println(entry.getKey() + "=" + entry.getValue());
}
```

This avoids a second lookup and preserves both generic types.

### Implementations and Ordering

| Implementation | Key mechanism | Encounter order | Null policy summary |
| --- | --- | --- | --- |
| `HashMap` | Hashing and equality | Unspecified | One null key and null values permitted. |
| `LinkedHashMap` | Hashing plus links | Usually insertion order | Permits null like `HashMap`. |
| `TreeMap` | Natural order or comparator | Sorted by key | Natural-order null keys rejected. |
| `ConcurrentHashMap` | Concurrent hashing | Unspecified | Null keys and values rejected. |

Updating an existing key in an insertion-order `LinkedHashMap` does not normally move it. Access-order construction is a separate mode often used for caches.

### Map Factories and Copies

`Map.of` and `Map.ofEntries` create unmodifiable maps. They reject null keys, null values, and duplicate keys. `Map.copyOf` creates an unmodifiable map from an existing map and rejects nulls.

```java
Map<String, Integer> fixed = Map.of("KB-21", 10, "MS-10", 4);
Map<String, Integer> snapshot = Map.copyOf(mutable);
```

Copy factories copy key and value references, not mutable objects recursively. Their iteration order should not be assumed from the source unless the resulting contract promises it.

## Generic Mechanics

### Generic Types

`Map<K,V>` has two independent type parameters. A declaration supplies type arguments:

```java
Map<String, Integer> quantities = new LinkedHashMap<>();
```

The diamond operator infers constructor arguments from the target. Generic type arguments must be reference types, so use `Integer`, not `int`.

Generics prevent many invalid operations at compile time:

```java
// quantities.put(10, "wrong");
```

### Generic Methods

A generic method declares parameters before its return type:

```java
public static <K, V> V read(Map<K, V> map, K key) {
    return map.get(key);
}
```

`<K,V>` declares method type parameters. The return type is `V`. At a call, Java usually infers both from arguments and target context:

```java
Integer quantity = MapLookup.read(quantities, "KB-21");
```

An explicit type witness is legal but rarely needed:

```java
Integer quantity = MapLookup.<String, Integer>read(quantities, "KB-21");
```

### Invariance and Wildcards

Generic types are invariant:

```java
List<Integer> integers = new ArrayList<>();
// List<Number> numbers = integers;
```

Allowing that assignment would let `Double` enter a list promised to contain only integers.

Wildcards describe families of parameterized types:

```java
List<? extends Number> producer = integers;
List<? super Integer> consumer = new ArrayList<Number>();
```

An extends-bounded reference safely reads values as the bound but cannot accept ordinary non-null elements. A super-bounded reference safely accepts the lower-bound type but reads as `Object`. Unit 37 develops bounded generic API design further.

### Erasure and Raw Types

Most generic type arguments are erased at runtime. Therefore code cannot use primitive type arguments, create `new T()`, create ordinary generic arrays such as `new List<String>[5]`, or test `value instanceof List<String>`.

Raw types omit type arguments:

```java
Map raw = new HashMap();
```

They disable useful checks and can cause delayed `ClassCastException` through compiler-inserted casts. Avoid raw types except at carefully controlled legacy boundaries.

### Generic Static Context

A class type parameter belongs to instances and cannot be referenced directly from a static context. A static generic method declares its own type parameters. `MapLookup.read` is static and therefore declares `<K,V>` itself.

## Compare Map Update Contracts

| Method | Absent key | Present non-null key | Present null key |
| --- | --- | --- | --- |
| `getOrDefault` | Returns default | Returns value | Returns null |
| `putIfAbsent` | Inserts supplied value | Keeps and returns old | Inserts supplied value |
| `replace(k,v)` | No change; returns null | Replaces and returns old | Replaces; return is null |
| `computeIfAbsent` | Calls function | Keeps old | Calls function |
| `computeIfPresent` | Does not call | Calls function | Does not call |
| `compute` | Calls with null | Calls with old | Calls with null |
| `merge` | Installs supplied value | Calls remapper | Installs supplied value |

| Generic form | Safe operation | Read type |
| --- | --- | --- |
| `List<T>` | Read and write `T` | `T` |
| `List<? extends T>` | Read producer values | `T` |
| `List<? super T>` | Add `T` values | `Object` |
| Raw `List` | Compiles with unchecked hazards | `Object` |

## Boundary and Failure Cases

### Ambiguous Null Returns

`put` returning null may mean absence or a previous null value. `remove` returning null may mean no key or a removed null value. `compute` returning null may mean no insertion or removal. Inspect map state and method contract rather than assigning one universal meaning.

### Duplicate and Null Factory Inputs

`Map.of("A", 1, "A", 2)` throws `IllegalArgumentException`. Factory methods throw `NullPointerException` for null keys or values.

### Mutable Keys

Changing fields used by a hash key's `equals` or `hashCode` after insertion can make lookup fail. Changing fields used by a sorted key's comparison can violate tree order. Prefer immutable keys.

### Recursive Computation

A mapping or remapping function should be short, deterministic, and free from structural updates to the same map. Recursive updates can throw `ConcurrentModificationException`, `IllegalStateException`, or have implementation-dependent consequences.

### Unmodifiable Maps and Views

Factory maps and copy results reject mutation. Key, value, and entry views are backed by their map and permit only supported operations. `Map.Entry.setValue` may be unsupported, particularly for immutable entries.

### Generic Heap Pollution

Heap pollution occurs when a variable of a parameterized type refers to data that violates its promised type, often through raw types, unchecked casts, or unsafe varargs. The eventual read can throw `ClassCastException` far from the cause.

## Exam-Level Combinations

### `getOrDefault` Does Not Replace Null

```java
map.put("A", null);
String value = map.getOrDefault("A", "fallback"); // null
```

The key is present, so the default is not used. `containsKey("A")` is true.

### Compute Null Semantics Differ

`computeIfAbsent` returning null skips insertion. `computeIfPresent` or `compute` returning null removes an existing mapping. `replaceAll` returning null stores null when allowed. Similar-looking lambdas therefore have different map effects.

### Merge Skips the Remapper

For an absent or null-mapped key, `merge` installs its supplied value directly. The remapping function runs only when a non-null old value exists.

### Map View Removal

```java
map.keySet().remove(key);
map.values().remove(value);
map.entrySet().remove(entry);
```

Supported removal changes the backing map. Removing one value through `values` removes one matching entry, not necessarily all duplicate values.

### Wildcard Capture

A `Map<?, ?>` safely exposes keys and values only as `Object`. It cannot accept an arbitrary key-value pair because the captured key and value types are unknown.

### Erasure Overloads

Methods cannot be overloaded only by generic type arguments:

```java
// void process(List<String> values) { }
// void process(List<Integer> values) { }
```

Both erase to the same parameter type, `List`, causing a name clash.

### `var` and Generic Inference

```java
var quantities = new HashMap<String, Integer>();
```

The static type is `HashMap<String,Integer>`. With `var map = new HashMap<>();`, absent target arguments lead to `HashMap<Object,Object>`, so supply constructor type arguments when needed.

### Entry Comparator Helpers

Maps do not sort themselves through `entrySet().stream().sorted()` unless a comparator is provided. `Map.Entry.comparingByKey()` and `comparingByValue()` preserve generic type information for comparable keys or values.

## Practical Design Tradeoffs

A map fits inventory because each SKU identifies one current quantity. A list of pairs would permit duplicate SKUs and require linear lookup; a map makes uniqueness and lookup explicit.

The ledger uses `LinkedHashMap` only so the teaching output is deterministic by insertion order. Production code should pay that ordering cost only when encounter order is a requirement. Use sorted maps for range queries or sorted traversal, concurrent maps for shared concurrent mutation, and enum maps when keys are one enum type.

Computed methods express atomic intent for supporting implementations and reduce repetitive lookup-update code. Keep remapping functions side-effect-light. In concurrent maps, functions may run under contention according to the implementation contract, so external effects require extra care.

Returning `Map.copyOf` prevents callers from mutating the ledger structure through a returned reference. It is a shallow snapshot: mutable values would still be shared. Domain value immutability remains important.

Generics move type failures toward compilation, but overly broad wildcards can make APIs hard to use. Declare the narrowest type parameters needed, use bounded wildcards at variance boundaries, and avoid raw types.

## Exam Traps

- `Map` has unique keys, not necessarily unique values.
- `put` returns the previous value.
- `getOrDefault` uses its default only for an absent key, not a mapped null.
- `putIfAbsent` treats a null mapping like absence.
- Two-argument `replace` returns the previous value; three-argument `replace` returns boolean.
- `replaceAll` returns `void` and does not use null as a removal signal.
- `computeIfAbsent` skips insertion for a null result.
- `computeIfPresent` does not run for absent or null-mapped keys.
- `compute` always runs and a null result removes an existing entry.
- `merge` requires a non-null supplied value and may remove on a null remapping result.
- `entrySet`, `keySet`, and `values` are backed views.
- `Map.of` rejects duplicate keys and all nulls.
- Generic type arguments must be reference types.
- Generic parameterized types are invariant.
- Static generic methods declare their own type parameters.
- Most generic type information is erased at runtime.
- Raw types can create heap pollution and delayed casts.
- `new HashMap<>()` without target information infers `Object,Object`.

## Quiz

1. What does `map.put("A", 2)` return when `"A"` is currently mapped to `1`?

    - [ ] A. `2`
    - [ ] B. `1`
    - [ ] C. `true`
    - [ ] D. `null`

<details>
<summary>Show answer</summary>

B. `put` returns the previous value while installing the new value.

[Read more](#core-lookup-and-update-methods)

</details>

2. A map contains `"A" -> null`. What does `map.getOrDefault("A", "fallback")` return?

    - [ ] A. `"fallback"`
    - [ ] B. `null`
    - [ ] C. It removes `"A"`.
    - [ ] D. It always throws.

<details>
<summary>Show answer</summary>

B. The key is present, so the default is not used even though its value is null.

[Read more](#getordefault-does-not-replace-null)

</details>

3. Choose two. Which statements about `computeIfAbsent` are true?

    - [ ] A. It runs for an absent key.
    - [ ] B. It always runs for a present non-null key.
    - [ ] C. A null function result skips insertion.
    - [ ] D. A null function result inserts a null mapping.

<details>
<summary>Show answer</summary>

A and C. It computes for absent or null-mapped keys and installs only a non-null result.

[Read more](#compute-methods)

</details>

4. What happens when `computeIfPresent` returns null for an existing non-null mapping?

    - [ ] A. The old value remains.
    - [ ] B. A null value is stored.
    - [ ] C. The mapping is removed.
    - [ ] D. The key is duplicated.

<details>
<summary>Show answer</summary>

C. Null is the removal signal for `computeIfPresent`.

[Read more](#compute-null-semantics-differ)

</details>

5. When does `merge(key, value, remapper)` invoke the remapper?

    - [ ] A. Always
    - [ ] B. Only when a non-null old value exists
    - [ ] C. Only when the key is absent
    - [ ] D. Only when `value` is null

<details>
<summary>Show answer</summary>

B. Absence or a null old value causes direct installation of the supplied non-null value.

[Read more](#merge-skips-the-remapper)

</details>

6. Which view is best when iteration needs both typed keys and typed values?

    - [ ] A. `keySet()`
    - [ ] B. `values()`
    - [ ] C. `entrySet()`
    - [ ] D. `size()`

<details>
<summary>Show answer</summary>

C. Each `Map.Entry<K,V>` exposes both values without a second lookup.

[Read more](#views-and-entry-iteration)

</details>

7. Why is `List<Integer>` not assignable to `List<Number>`?

    - [ ] A. `Integer` does not extend `Number`.
    - [ ] B. Generic parameterized types are invariant.
    - [ ] C. Lists may contain only strings.
    - [ ] D. Type arguments are checked only at runtime.

<details>
<summary>Show answer</summary>

B. Otherwise a non-integer `Number` could be added through the broader reference.

[Read more](#invariance-and-wildcards)

</details>

8. Which method declaration correctly introduces two generic method type parameters?

    - [ ] A. `static V <K,V> read(Map<K,V> map, K key)`
    - [ ] B. `static <K,V> V read(Map<K,V> map, K key)`
    - [ ] C. `static V read<K,V>(Map<K,V> map, K key)`
    - [ ] D. `static Map<K,V> read(K key)`

<details>
<summary>Show answer</summary>

B. Method type parameters appear before the return type.

[Read more](#generic-methods)

</details>

9. Which statement is true because of type erasure?

    - [ ] A. `value instanceof List<String>` is allowed.
    - [ ] B. Methods can overload on `List<String>` versus `List<Integer>` alone.
    - [ ] C. Most type arguments are unavailable at runtime.
    - [ ] D. Generic type arguments may be primitive types.

<details>
<summary>Show answer</summary>

C. Erasure removes most runtime type-argument information and causes the other listed restrictions.

[Read more](#erasure-and-raw-types)

</details>

10. What can safely be added through `List<? super Integer>`?

    - [ ] A. Any `Number`
    - [ ] B. Any `Object`
    - [ ] C. An `Integer`
    - [ ] D. Nothing, including null

<details>
<summary>Show answer</summary>

C. The unknown list element type is `Integer` or one of its supertypes, so adding an integer is safe.

[Read more](#invariance-and-wildcards)

</details>

## Debugging

When a map method returns null, name the exact method and inspect `containsKey`. Null can mean absence, a stored null, no previous value, skipped computation, or removal.

For unexpected compute behavior, log whether the function ran and inspect the map afterward. Verify whether the old value was absent, null, or non-null, because each method has a different trigger.

For missing hash-map keys, inspect key equality and hash codes and check whether fields changed after insertion. For sorted maps, test the comparator and key mutation instead.

For `UnsupportedOperationException`, identify whether the map came from `Map.of`, `Map.copyOf`, or a restricted view. For changes appearing through several variables, remember that map views are backed.

For a generic compile error, write complete types on both sides and check invariance. For a runtime `ClassCastException` involving generics, search earlier raw assignments and unchecked casts where heap pollution could have entered.

## Practice Lab

Extend the inventory system with reservations per warehouse.

1. Represent data as `Map<String, Map<String, Integer>>`, keyed first by warehouse and then SKU.
2. Use `computeIfAbsent` to create an inner map only when a warehouse first appears.
3. Use `merge` to receive stock and combine quantities.
4. Use `computeIfPresent` to reserve stock and remove a SKU when its quantity reaches zero.
5. Demonstrate `getOrDefault` for both an absent warehouse and an absent SKU.
6. Include one present key mapped to null in a separate nullable map and distinguish it with `containsKey`.
7. Iterate nested `entrySet` views without raw types or casts.
8. Write a generic helper `<K,V>` that returns an unmodifiable copy of one typed map.
9. Demonstrate why `Map<String,Integer>` is not a `Map<String,Number>`.
10. Record every update method's return value and resulting nested map before running the code.

Compile after each focused change and compare the actual transitions with your predictions.
