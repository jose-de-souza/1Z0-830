[Index](../README.md) | Previous: [23 Sets, Queues, and Ordering](../23-sets-queues-and-ordering/unit-23.md) | Next: [25 Deques and Wildcard Generics](../25-deques-and-wildcard-generics/unit-25.md)

# Maps and Generics

| | |
| --- | --- |
| Exam objective | Working with Arrays and Collections: create arrays, `List`, `Set`, `Map` and `Deque` collections, and add, remove, update, retrieve and sort their elements. This unit covers `Map`. It also covers writing generic classes and methods, which the exam expects although the objective does not name it; wildcards follow in Unit 25. |
| Prerequisites | [Unit 22](../22-collections-overview/unit-22.md) (the collection families, `equals` and `hashCode`) and [Unit 23](../23-sets-queues-and-ordering/unit-23.md) (`Comparable`, sorted collections). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can follow any sequence of calls on a map and give the return value of each call and the content of the map afterwards. That includes the conditional methods, the three `compute` methods and `merge`, and the cases in which they remove an entry. You can change a map through its key, value and entry views. You can write a class and a method with type parameters of your own, and you can say what the compiler does with those parameters and which uses of them it therefore rejects.

## First Mental Model

A map is a table with two columns. The left column holds keys, and no key occurs twice. The right column holds one value for each key. You look things up by key, and the map finds the row quickly.

Two facts explain most of what follows.

First, the methods that read a map answer "no such key" with `null`. A key whose value is `null` gives the same answer. Several methods exist only to tell these two cases apart, or to treat them alike on purpose.

Second, updating a value often depends on the old value: add to it, replace it if it is what you expect, create it if it is missing. Each of these could be written with `get`, a test and `put`. The map has one method for each instead, and the exam asks what those methods return and when they add or remove a row.

A generic type is a type with a blank in it. `Map<K, V>` leaves blank what its keys and values are; `Map<String, Integer>` fills the blanks. The blanks exist for the compiler only. It checks them, inserts casts where needed, and then removes them from the program.

## Vocabulary

| Term | Meaning |
| --- | --- |
| entry | One row of a map: a key and its value, as a `Map.Entry<K, V>`. |
| mapping | The same thing seen from the key: "the key `KB-21` is mapped to 10". |
| view | A collection that shows the keys, values or entries of a map without copying them. |
| remapping function | A lambda that computes a new value from a key and its old value. |
| type parameter | The name of a blank in a declaration: `T` in `class Box<T>`. |
| type argument | What fills the blank in a use: `String` in `Box<String>`. |
| bounded type parameter | A type parameter with a condition: `<T extends Comparable<T>>`. |
| generic method | A method that declares type parameters of its own, before its return type. |
| raw type | A generic type used without type arguments: `List` instead of `List<String>`. |
| type erasure | The removal of type parameters by the compiler; at run time a `List<String>` is a `List`. |

## Run This Unit

Open a terminal in this folder. The main example keeps stock quantities in a map: `InventoryLedger` has one method for each way of updating, `MapLookup` has one generic method, and `InventoryMapApplication` prints what each call returns.

```sh
javac --release 21 -Xlint:all -Werror InventoryLedger.java MapLookup.java InventoryMapApplication.java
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

The [Worked Trace](#worked-trace) follows the sixteen lines.

## Lookup and Update

**Rule: `put` stores a value under a key and returns the value that was there before, or `null`; `get` returns the value for a key, or `null`.**

`MapBasics.java`:

```java
Map<String, Integer> stock = new LinkedHashMap<>();
System.out.println(stock.put("KB-21", 10) + " " + stock.put("MS-10", 4) + " " + stock.put("KB-21", 12)
        + " " + stock);
```

The third `put` uses a key that exists. It replaces the value, returns the old one, 10, and leaves the key at its position.

| Method | Returns |
| --- | --- |
| `put(key, value)` | the previous value, or `null` |
| `get(key)` | the value, or `null` |
| `getOrDefault(key, other)` | the value, or `other` if the key is absent |
| `containsKey(key)`, `containsValue(value)` | `boolean` |
| `remove(key)` | the removed value, or `null` |
| `size()`, `isEmpty()`, `clear()` | |
| `putAll(otherMap)` | nothing; existing keys get the new values |

A map has no `add` and no `contains`.

A `null` from `get` has two possible meanings:

```java
stock.put("CB-7", null);
System.out.println(stock.get("CB-7") + " " + stock.containsKey("CB-7") + " "
        + stock.getOrDefault("CB-7", 0) + " " + stock.size());
```

The key is present, with the value `null`. `get` returns `null`, as it would for an absent key; only `containsKey` tells the difference. `getOrDefault` returns its second argument for an absent key only. Here the key is present, so it returns the stored `null`.

Assigning the result of `get` to an `int` unboxes it, and unboxing `null` throws `NullPointerException`.

```sh
javac --release 21 -Xlint:all -Werror MapBasics.java
java MapBasics
```

Expected output:

```text
null null 10 {KB-21=12, MS-10=4}
12 null 0 2
true true false
4 null {KB-21=12} false
null true null 2
{KB-21=99, CB-7=null, HD-5=1}
```

## Conditional Updates

**Rule: `putIfAbsent` stores only if the key is absent or mapped to `null`; `replace` stores only if the key is present; the forms with an expected value act only if the current value equals it.**

| Method | Acts when | Returns |
| --- | --- | --- |
| `putIfAbsent(key, value)` | the key is absent, or mapped to `null` | the current value if there was one; `null` if it stored |
| `replace(key, value)` | the key is present | the previous value, or `null` if the key is absent |
| `replace(key, expected, value)` | the key is mapped to `expected` | `boolean` |
| `remove(key, expected)` | the key is mapped to `expected` | `boolean` |

`ConditionalUpdates.java` starts with `KB-21` mapped to 10 and `CB-7` mapped to `null`:

```java
System.out.println(stock.putIfAbsent("KB-21", 99) + " " + stock.putIfAbsent("MS-10", 4) + " "
        + stock.putIfAbsent("CB-7", 7) + " " + stock);
```

The first call changes nothing and returns 10. The second stores and returns `null`. The third also stores: a key mapped to `null` counts as absent for this method.

Note what `putIfAbsent` returns when it stores: `null`, not the new value. Code that uses the return value at once, as in `map.putIfAbsent(key, new ArrayList<>()).add(x)`, fails on exactly the first call.

`replace` never adds a key. `stock.replace("HD-5", 1)` on a map without `HD-5` returns `null` and leaves the map as it was.

```sh
javac --release 21 -Xlint:all -Werror ConditionalUpdates.java
java ConditionalUpdates
```

Expected output:

```text
10 null null {KB-21=10, CB-7=7, MS-10=4}
10 null {KB-21=11, CB-7=7, MS-10=4}
false true {KB-21=50, CB-7=7, MS-10=4}
false true {KB-21=50, CB-7=7}
```

## Compute Methods

**Rule: the three `compute` methods call a function to obtain the new value and return that value; a function that returns `null` removes the entry, or leaves the key absent.**

| Method | The function is called when | Function receives | Result `null` means |
| --- | --- | --- | --- |
| `computeIfAbsent(key, f)` | the key is absent or mapped to `null` | the key | nothing is stored |
| `computeIfPresent(key, f)` | the key is present with a value that is not `null` | the key and the old value | the entry is removed |
| `compute(key, f)` | always | the key and the old value, which is `null` for an absent key | the entry is removed, or nothing is stored |

When the function is not called, `computeIfAbsent` returns the existing value and `computeIfPresent` returns `null`.

`ComputeMethods.java`:

```java
System.out.println(stock.computeIfAbsent("KB-21", key -> 99) + " "
        + stock.computeIfAbsent("MS-10", key -> key.length()) + " "
        + stock.computeIfAbsent("none", key -> null) + " " + stock);
```

`key -> key.length()` is a lambda (Unit 26) with one parameter; `(key, value) -> value - 3` has two. For `KB-21` the function is not called and 10 is returned. For `MS-10` it is called and 5 is stored. For `none` it returns `null`, and the key stays absent.

`compute` must cope with `null` itself, since it is called for absent keys too:

```java
stock.compute("CB-7", (key, value) -> value == null ? 1 : value + 1)
```

Without the test, `value + 1` unboxes `null` and throws.

Compare the return values with the previous section: `computeIfAbsent` returns the value that is in the map after the call, whether it was there or has just been computed. That makes this line safe on the first call and on every later one:

```java
ordersByZone.computeIfAbsent("A", zone -> new ArrayList<>()).add("O-1");
```

```sh
javac --release 21 -Xlint:all -Werror ComputeMethods.java
java ComputeMethods
```

Expected output:

```text
10 5 null {KB-21=10, MS-10=5}
7 null null {KB-21=7}
8 1 null {CB-7=1}
{A=[O-1, O-3], B=[O-2]}
```

## Merge

**Rule: `merge(key, value, f)` stores `value` if the key is absent or mapped to `null`; otherwise it stores `f(oldValue, value)`, and removes the entry if that result is `null`.**

`MergeMethod.java`:

```java
System.out.println(stock.merge("KB-21", 5, (old, added) -> old + added) + " "
        + stock.merge("KB-21", 5, (old, added) -> old + added) + " "
        + stock.merge("KB-21", 2, Integer::sum) + " " + stock);
```

The first call finds no key, stores 5 and does not call the function. The second adds 5 to 5. The third does the same with `Integer::sum`, a method reference (Unit 27) for "add the two numbers".

Because the function is never called with a missing old value, it needs no test for `null`. Counting things is the standard use:

```java
for (String word : "to be or not to be".split(" ")) {
    counts.merge(word, 1, Integer::sum);
}
```

The value argument itself may not be `null`; that throws `NullPointerException`.

`merge`, like the `compute` methods, returns the new value, or `null` if the entry was removed.

```sh
javac --release 21 -Xlint:all -Werror MergeMethod.java
java MergeMethod
```

Expected output:

```text
5 10 12 {KB-21=12}
null {}
{to=2, be=2, or=1, not=1}
fragile fragile, heavy
```

## Views and Iteration

**Rule: `keySet()`, `values()` and `entrySet()` return views; removing from a view removes the entry from the map, and `entry.setValue` changes the value in the map. Nothing can be added through a view.**

A map is not `Iterable`. You loop over one of its views. `MapViews.java`:

```java
for (Map.Entry<String, Integer> entry : stock.entrySet()) {
    if (entry.getValue() > 0) {
        entry.setValue(entry.getValue() * 2);
    }
}
```

| View | Type | Removing an element |
| --- | --- | --- |
| `keySet()` | `Set<K>` | removes that key's entry |
| `values()` | `Collection<V>`; duplicates are possible | `remove(value)` removes the first entry with that value |
| `entrySet()` | `Set<Map.Entry<K, V>>` | removes that entry |

`setValue` is allowed during the loop, because it does not change the set of keys. Adding or removing a key through the map itself while a loop over any view is running leads to `ConcurrentModificationException`, as with lists. The safe ways are the same: the iterator's `remove`, or `removeIf` on a view:

```java
stock.values().removeIf(value -> value < 10);
```

Two methods of the map itself take a lambda with key and value: `forEach` does something with every entry, and `replaceAll` replaces every value by the result of the function.

```sh
javac --release 21 -Xlint:all -Werror MapViews.java
java MapViews
```

Expected output:

```text
[KB-21, MS-10, CB-7, HD-5] [10, 0, 3, 0]
{KB-21=20, MS-10=0, CB-7=6, HD-5=0}
{KB-21=20, HD-5=0} 2
a key cannot be added without a value
KB-21:25 HD-5:4
{KB-21=25}
```

## Map Implementations

**Rule: `HashMap` has no order you may rely on, `LinkedHashMap` keeps the order in which the keys were first inserted, `TreeMap` keeps its keys sorted.**

What Unit 22 and Unit 23 said about the three set classes holds for the keys of the three map classes: `HashMap` and `LinkedHashMap` find keys with `hashCode` and `equals`; `TreeMap` uses the natural order of the keys or a comparator, treats keys that compare as 0 as the same key, and rejects a `null` key. Two maps are equal when they have equal entries, whatever their classes.

`MapKinds.java` puts `MS-10` in twice. In the `LinkedHashMap` it keeps its first position with the second value.

`TreeMap` has the navigation methods of `TreeSet`, for keys and for entries:

| Keys | Entries | Ranges, as views |
| --- | --- | --- |
| `firstKey()`, `lastKey()` | `firstEntry()`, `lastEntry()` | `headMap(to)`: keys below `to` |
| `lowerKey`, `floorKey`, `ceilingKey`, `higherKey` | `lowerEntry`, `floorEntry`, `ceilingEntry`, `higherEntry` | `tailMap(from)`: keys from `from` on |
| | `pollFirstEntry()`, `pollLastEntry()` | `subMap(from, to)`, `descendingMap()` |

The methods that look for one key return `null` when there is none; `firstKey()` and `lastKey()` throw `NoSuchElementException` on an empty map.

Unmodifiable maps come from `Map.of(k1, v1, k2, v2, ...)`, for up to ten pairs, from `Map.ofEntries(Map.entry(k, v), ...)` for any number, and from `Map.copyOf(map)`. They reject `null` keys and values, and `Map.of` rejects duplicate keys with `IllegalArgumentException`.

```sh
javac --release 21 -Xlint:all -Werror MapKinds.java
java MapKinds
```

Expected output:

```text
{MS-10=5, KB-21=10, CB-7=3} {CB-7=3, KB-21=10, MS-10=5} true 3
CB-7 MS-10 CB-7=3 CB-7 KB-21 null
{CB-7=3} {KB-21=10, MS-10=5} {MS-10=5, KB-21=10, CB-7=3}
CB-7=3 {KB-21=10, MS-10=5}
true 3 5
Map.of cannot be changed
```

## Generic Classes

**Rule: a class declares its type parameters in angle brackets after its name; inside the class the parameter is used like a type, and each use of the class supplies the type argument.**

`GenericTypes.java`:

```java
static class Box<T> {
    private T content;

    Box(T content) {
        this.content = content;
    }

    T open() {
        return content;
    }
```

`Box<String>` is a box whose `open()` returns a `String`; `Box<Integer>` is one whose `open()` returns an `Integer`. No cast is needed, and putting the wrong thing in is a compile error.

```java
Box<String> label = new Box<>("fragile");
Box<Integer> weight = new Box<>(12);
String text = label.open();
int kilograms = weight.open();
```

A class may have several parameters, and records and interfaces can be generic in the same way:

```java
record Pair<A, B>(A first, B second) {
    Pair<B, A> swapped() {
        return new Pair<>(second, first);
    }
}
```

By convention the names are single capital letters: `T` for a type, `E` for an element, `K` and `V` for key and value.

Inside `Box`, the compiler knows nothing about `T` except that it is some reference type, so only the methods of `Object` can be called on a `T`. A bound tells it more:

```java
static class Ranking<T extends Comparable<T>> {
```

Now only types that can be compared with themselves are accepted as arguments, and inside the class `item.compareTo(best)` compiles. In a bound the word is always `extends`, for interfaces too.

```sh
javac --release 21 -Xlint:all -Werror GenericTypes.java
java GenericTypes
```

Expected output:

```text
fragile heavy 13
Pair[first=KB-21, second=2] 2 5
MS-10 true
```

## Generic Methods

**Rule: a method declares type parameters of its own in angle brackets before its return type; the compiler works out the type arguments from each call.**

`GenericMethods.java`:

```java
static <T> T firstOr(List<T> list, T fallback) {
    return list.isEmpty() ? fallback : list.get(0);
}

static <T extends Comparable<T>> T larger(T first, T second) {
    return first.compareTo(second) >= 0 ? first : second;
}
```

The `<T>` before the return type is the declaration; without it, `T` would be an unknown class name. Any method can be generic, static or not, in a generic class or in an ordinary one. A static method cannot use the type parameter of its class, since that belongs to objects, so a static method that needs one declares its own.

```java
String first = firstOr(List.of("KB-21", "MS-10"), "none");
System.out.println(larger(3, 8) + " " + larger("kb", "MS") + " " + GenericMethods.<Double>larger(2.5, 1.5));
```

In the first calls the compiler infers `T`. The last call states it: an explicit type argument stands after the dot and before the method name. It cannot stand alone before the name; `<Double>larger(2.5, 1.5)` without `GenericMethods.` does not compile.

```sh
javac --release 21 -Xlint:all -Werror GenericMethods.java
java GenericMethods
```

Expected output:

```text
KB-21 -1
8 kb 2.5
10 [x, x] 2
[null, null]
```

## Erasure

**Rule: the compiler checks type arguments and then removes them: a type parameter is replaced by its bound, or by `Object`, and casts are inserted where values come out. At run time no type argument exists.**

`Erasure.java`:

```java
List<String> strings = new ArrayList<>();
List<Integer> numbers = new ArrayList<>();
System.out.println((strings.getClass() == numbers.getClass()) + " " + strings.getClass().getSimpleName()
        + " " + (strings instanceof List<?>) + " " + (strings instanceof ArrayList<String>));
```

Both lists have the same class, `ArrayList`. There is one class for all type arguments.

What the compiler rejects follows from this:

| Code | Why it does not compile |
| --- | --- |
| `new T()` | At run time nobody knows what `T` is. |
| `new T[2]` | The same; declaring a variable of type `T[]` is allowed. |
| `static T shared;` in `class Box<T>` | A static member belongs to the class, and the class is shared by all type arguments. |
| `void add(List<String> x)` next to `void add(List<Integer> x)` | After erasure both are `add(List)`. |
| `List<int>` | A type argument must be a reference type. |
| `object instanceof List<String>`, when `object` is an `Object` | It cannot be checked at run time. `instanceof List<?>` is allowed. |

A raw type is a generic type without arguments. It exists so that code from before Java 5 still compiles, and it switches the checking off:

```java
@SuppressWarnings({"rawtypes", "unchecked"})
static void pollute(List<String> strings) {
    List raw = strings;
    raw.add(42);
}
```

The compiler warns twice, about the raw type and about the unchecked call, and the file passes `-Werror` only because the annotation silences both. The `Integer` is now in a list that the rest of the program takes for a `List<String>`. Nothing fails at that moment. It fails later and elsewhere, at the cast that the compiler inserted where a `String` is taken out:

```java
String text = strings.get(1);
```

This line contains no visible cast and throws `ClassCastException`. Reading the same element into an `Object` variable needs no cast and works.

```sh
javac --release 21 -Xlint:all -Werror Erasure.java
java Erasure
```

Expected output:

```text
true ArrayList true true
[KB-21, 42] 2
Integer
ClassCastException: the cast was added by the compiler
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: unboxing the result of `get`.**

```java
int quantity = stock.get("MS-10");
```

The key is absent, `get` returns `null`, and unboxing throws `NullPointerException`. Fix: `stock.getOrDefault("MS-10", 0)`.

**Trap 2: `getOrDefault` on a key that is mapped to `null`.**

```java
zones.put("KB-21", null);
System.out.println(zones.getOrDefault("KB-21", "UNKNOWN").length());
```

The key is present, so the default is not used; the stored `null` comes back, and `length()` throws `NullPointerException`. Fix: test the result for `null`.

**Trap 3: using the result of `putIfAbsent`.**

```java
ordersByZone.putIfAbsent("A", new ArrayList<>()).add("O-1");
```

`putIfAbsent` returns `null` when it stores: `NullPointerException`. Fix: `computeIfAbsent("A", zone -> new ArrayList<>())`, which returns the list in the map.

**Trap 4: removing from a map inside a loop over its keys.**

```java
for (String sku : stock.keySet()) {
    if (stock.get(sku) == 0) {
        stock.remove(sku);
    }
}
```

Throws `ConcurrentModificationException`. Fix: `stock.values().removeIf(quantity -> quantity == 0)`.

**Trap 5: `compute` on an absent key without a test for `null`.**

```java
stock.compute("KB-21", (sku, quantity) -> quantity + 1);
```

For an absent key the old value is `null`, and `quantity + 1` throws `NullPointerException`. Fix: `stock.merge("KB-21", 1, Integer::sum)`.

**Trap 6: creating an object of a type parameter.**

```java
static class Box<T> {
    private T content = new T();
```

```text
error: unexpected type
  required: class
  found:    type parameter T
```

Fix: let the caller create the object and pass it in.

**Trap 7: a static member of the type of a type parameter.**

```java
static class Box<T> {
    static T shared;
```

```text
error: non-static type variable T cannot be referenced from a static context
```

Fix: an instance field; or, for a static method, a type parameter of its own.

**Trap 8: overloads that differ only in a type argument.**

```java
static int count(List<String> codes) {
```

```java
static int count(List<Integer> quantities) {
```

```text
error: name clash: count(List<Integer>) and count(List<String>) have the same erasure
```

Fix: different method names.

**Trap 9: a raw type lets the wrong object in.**

```java
List<String> codes = new ArrayList<>();
List raw = codes;
raw.add(21);
System.out.println(codes.size());
String first = codes.get(0);
```

Compiles with warnings, prints `1`, and throws `ClassCastException` at the last line. Fix: no raw types.

## Worked Trace

`InventoryLedger` wraps a `LinkedHashMap<String, Integer>`. Each of its methods is one call on the map. The trace gives the call, what it returns and the map afterwards; `KB`, `MS`, `CB` and `HD` stand for the full codes.

| Line of output | Call on the map | Map afterwards |
| --- | --- | --- |
| `Record KB previous: null` | `put("KB-21", 10)` | `KB=10` |
| `Record KB previous: 10` | `put("KB-21", 12)` | `KB=12` |
| `Missing default: 0` | `getOrDefault("MS-10", 0)` on a snapshot | unchanged |
| `Put-if-absent KB: 12` | `putIfAbsent("KB-21", 99)`: present, nothing stored | unchanged |
| `Put-if-absent MS: null` | `putIfAbsent("MS-10", 4)`: stored | `KB=12, MS=4` |
| `Replace MS previous: 4` | `replace("MS-10", 5)` | `KB=12, MS=5` |
| `Conditional replace: true` | `replace("MS-10", 5, 6)`: the value was 5 | `KB=12, MS=6` |
| `Initialize CB: 3` | `computeIfAbsent("CB-7", ...)` | `KB=12, MS=6, CB=3` |
| `Reserve KB: 10` | `computeIfPresent("KB-21", ...)`: 12 is at least 2, so 12 - 2 | `KB=10, MS=6, CB=3` |
| `Adjust new HD: 2` | `compute("HD-5", ...)`: the old value is `null`, so the delta itself | `KB=10, MS=6, CB=3, HD=2` |
| `Receive KB: 15` | `merge("KB-21", 5, Integer::sum)` | `KB=15, MS=6, CB=3, HD=2` |
| `Remove CB result: null` | `computeIfPresent("CB-7", ...)` with a function that returns `null`: the entry is removed | `KB=15, MS=6, HD=2` |

Then `adjust("MS-10", -20)` makes the quantity -14, and `normalizeNonnegative()` calls `replaceAll` with `Math.max(quantity, 0)`, which lifts it to 0. That gives `Entries: KB-21=15, MS-10=0, HD-5=2`, printed by a loop over `entrySet()`.

`Generic read KB: 15` comes from `MapLookup.read`:

```java
public static <K, V> V read(Map<K, V> map, K key) {
    return map.get(key);
}
```

For this call the compiler infers `K` as `String` and `V` as `Integer`.

The last two lines are the two meanings of `null`. With `KB-21` mapped to `null`, `getOrDefault` returns the stored `null` and `containsKey` is `true`. For the absent `MS-10`, `getOrDefault` returns `UNKNOWN` and `containsKey` is `false`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.LinkedHashMap;
import java.util.Map;

public class Q01 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        System.out.println(map.put("a", 1) + " " + map.put("b", 2) + " " + map.put("a", 3) + " " + map.get("c")
                + " " + map.remove("b") + " " + map.remove("b") + " " + map.getOrDefault("b", 9) + " " + map);
    }
}
```

- [ ] A. `null null 1 null 2 null 9 {a=3}`
- [ ] B. `1 2 3 null 2 null 9 {a=3}`
- [ ] C. `null null 1 null 2 null null {a=3}`
- [ ] D. `null null 1 null true false 9 {a=3}`
- [ ] E. `null null 1 null 2 null 9 {a=1, a=3}`

<details><summary>Show answer</summary>

A. `put` returns the previous value: `null` twice for new keys, then 1 when `a` is overwritten. `get("c")` is `null`. The first `remove("b")` returns the value 2, the second finds nothing. `getOrDefault` gives the default for the absent key. B lets `put` return the new value. C ignores the default. D lets `remove(key)` return a `boolean`, which only the two-argument form does. E stores a key twice.

[Read more](#lookup-and-update)
</details>

<br>

2. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.LinkedHashMap;
import java.util.Map;

public class Q02 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", null);
        System.out.println(map.putIfAbsent("a", 5) + " " + map.putIfAbsent("b", 6) + " " + map.putIfAbsent("c", 7)
                + " " + map.replace("d", 8) + " " + map.replace("a", 5, 9) + " " + map.remove("c", 7) + " " + map);
    }
}
```

- [ ] A. `1 null null null false true {a=1, b=6}`
- [ ] B. `1 null null null false true {a=1, b=null}`
- [ ] C. `5 6 7 null false true {a=5, b=6}`
- [ ] D. `1 null null 8 false true {a=1, b=6, d=8}`
- [ ] E. `1 null null null true true {a=9, b=6}`

<details><summary>Show answer</summary>

A. `a` is present: `putIfAbsent` returns 1 and stores nothing. `b` is mapped to `null`, which counts as absent: 6 is stored and `null` returned. `c` is stored, `null` returned. `replace("d", 8)` does not add a key. `replace("a", 5, 9)` fails because the value is 1. `remove("c", 7)` succeeds. B leaves the `null` value in place. C lets `putIfAbsent` return the new value. D lets `replace` add. E ignores the expected value.

[Read more](#conditional-updates)
</details>

<br>

3. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.LinkedHashMap;
import java.util.Map;

public class Q03 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.computeIfAbsent("a", key -> 10);
        map.computeIfAbsent("c", key -> 30);
        map.computeIfAbsent("d", key -> null);
        map.computeIfPresent("b", (key, value) -> null);
        map.computeIfPresent("e", (key, value) -> 50);
        map.compute("a", (key, value) -> value == null ? 100 : value + 100);
        map.compute("f", (key, value) -> value == null ? 100 : value + 100);
        System.out.println(map);
    }
}
```

- [ ] A. `{a=101, c=30, f=100}`
- [ ] B. `{a=110, c=30, d=null, f=100}`
- [ ] C. `{a=101, b=null, c=30, f=100}`
- [ ] D. `{a=101, c=30, e=50, f=100}`
- [ ] E. `{a=101, b=2, c=30, f=100}`

<details><summary>Show answer</summary>

A. `computeIfAbsent("a", ...)` does nothing, since `a` is present. `c` is added. For `d` the function returns `null`, and nothing is stored. `computeIfPresent("b", ...)` returns `null`, which removes `b`. `e` is absent, so `computeIfPresent` does nothing. `compute` adds 100 to the 1 of `a` and stores 100 for the new key `f`. B replaces the value of `a` and stores a `null`. C keeps `b` with a `null` value. D lets `computeIfPresent` add. E keeps `b`.

[Read more](#compute-methods)
</details>

<br>

4. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Map;
import java.util.TreeMap;

public class Q04 {
    public static void main(String[] args) {
        Map<Character, Integer> counts = new TreeMap<>();
        for (char letter : "banana".toCharArray()) {
            counts.merge(letter, 1, Integer::sum);
        }
        counts.merge('n', -2, (old, added) -> old + added == 0 ? null : old + added);
        counts.merge('z', 5, (old, added) -> old * added);
        counts.merge('a', 5, (old, added) -> old * added);
        System.out.println(counts);
    }
}
```

- [ ] A. `{a=15, b=1, z=5}`
- [ ] B. `{a=15, b=1, n=0, z=5}`
- [ ] C. `{a=15, b=1, n=null, z=5}`
- [ ] D. `{a=15, b=1, z=0}`
- [ ] E. `{b=1, a=15, z=5}`

<details><summary>Show answer</summary>

A. The loop counts the letters: `a` 3, `b` 1, `n` 2. Merging -2 into `n` gives 0, for which the function returns `null`, and the entry is removed. `z` is absent, so 5 is stored without calling the function. For `a`, 3 times 5 is stored. A `TreeMap` prints its keys sorted. B stores the 0. C stores a `null`. D calls the function for an absent key. E prints in insertion order.

[Read more](#merge)
</details>

<br>

5. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.LinkedHashMap;
import java.util.Map;

public class Q05 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 2);
        map.put("d", 4);
        map.keySet().remove("a");
        map.values().remove(2);
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            entry.setValue(entry.getValue() * 10);
        }
        System.out.println(map + " " + map.keySet().contains("c") + " " + map.values().contains(4));
    }
}
```

- [ ] A. `{c=20, d=40} true false`
- [ ] B. `{d=40} false false`
- [ ] C. `{a=1, b=2, c=2, d=4} true true`
- [ ] D. `{b=20, d=40} false false`
- [ ] E. `{c=20, d=40} true true`

<details><summary>Show answer</summary>

A. Removing `a` from the key view removes its entry. `values().remove(2)` removes one entry with the value 2, the first: `b`. `setValue` writes through to the map, so the remaining values are 20 and 40, and 4 is no longer among them. B removes every entry with the value 2. C treats the views as copies. D removes the last matching value. E forgets that the values changed.

[Read more](#views-and-iteration)
</details>

<br>

6. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.Map;
import java.util.TreeMap;

public class Q06 {
    public static void main(String[] args) {
        TreeMap<Integer, String> map = new TreeMap<>(Map.of(30, "c", 10, "a", 20, "b", 40, "d"));
        System.out.println(map.firstKey() + " " + map.floorKey(25) + " " + map.higherKey(40) + " "
                + map.headMap(30) + " " + map.tailMap(30, false) + " " + map.pollLastEntry().getValue() + " "
                + map.lastEntry().getKey());
    }
}
```

- [ ] A. `10 20 null {10=a, 20=b} {40=d} d 30`
- [ ] B. `30 20 null {10=a, 20=b} {40=d} d 30`
- [ ] C. `10 30 null {10=a, 20=b, 30=c} {30=c, 40=d} d 40`
- [ ] D. `10 20 40 {10=a, 20=b} {40=d} d 30`
- [ ] E. `10 20 null {10=a, 20=b} {40=d} c 30`

<details><summary>Show answer</summary>

A. The order of `Map.of` does not matter, since the `TreeMap` sorts by key. `floorKey(25)` is the greatest key at or below 25. No key is higher than 40. `headMap(30)` excludes 30; `tailMap(30, false)` excludes it too. `pollLastEntry()` removes the entry for 40, after which the last key is 30. B takes the first key as written. C includes the bounds and forgets the removal. D returns the key itself for `higherKey`. E polls the wrong entry.

[Read more](#map-implementations)
</details>

<br>

7. Choose three. Which lines of `Shelf` do not compile? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q07 {
    static class Shelf<T> {
        T first;
        T second = new T();
        static T shared;
        List<T> items = new ArrayList<>();
        T[] slots;
        T[] made = new T[2];

        T pick(int index) {
            return items.get(index);
        }
    }

    public static void main(String[] args) {
        System.out.println(new Shelf<String>().first);
    }
}
```

- [ ] A. `T first;`
- [ ] B. `T second = new T();`
- [ ] C. `static T shared;`
- [ ] D. `List<T> items = new ArrayList<>();`
- [ ] E. `T[] slots;`
- [ ] F. `T[] made = new T[2];`

<details><summary>Show answer</summary>

B, C and F. An object of a type parameter cannot be created, and neither can an array of one: at run time `T` is not known. A static field cannot have the type of the class's parameter. A compiles: a field of type `T`. D compiles: a list of `T` is created as an `ArrayList`, which needs no knowledge of `T`. E compiles: declaring an array variable creates nothing.

[Read more](#erasure)
</details>

<br>

8. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.List;

public class Q08 {
    static <T extends Comparable<T>> T top(List<T> items) {
        T best = items.get(0);
        for (T item : items) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    static <T> String describe(T value) {
        return value.getClass().getSimpleName();
    }

    public static void main(String[] args) {
        System.out.println(top(List.of(3, 9, 4)) + " " + top(List.of("pear", "Fig", "apple")) + " "
                + describe(7) + " " + describe("7") + " " + Q08.<Object>describe(7L) + " " + describe('7'));
    }
}
```

- [ ] A. `9 pear Integer String Long Character`
- [ ] B. `9 pear Integer String Object Character`
- [ ] C. `9 apple Integer String Long Character`
- [ ] D. `9 Fig int String Long char`
- [ ] E. It does not compile, because `describe(7)` passes a primitive value.

<details><summary>Show answer</summary>

A. `top` returns the greatest element by natural order: 9, and `pear`, since small letters come after capital letters and `p` after `a`. `describe` asks the object for its class: the 7 is boxed to an `Integer`, the `'7'` to a `Character`. An explicit type argument `Object` changes what the compiler takes `T` to be, not the object: `7L` is still a `Long`. B thinks the type argument decides the class. C picks the smallest string. D sorts capitals last and reports primitive types, which no object has. E is wrong: boxing makes the call legal.

[Read more](#generic-methods)
</details>

<br>

9. What is the result? (Objective: Working with Arrays and Collections)

```java
import java.util.ArrayList;
import java.util.List;

public class Q09 {
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>();
        List raw = numbers;
        raw.add("seven");
        raw.add(8);
        System.out.println(numbers.size() + " " + (numbers.getClass() == new ArrayList<String>().getClass()));
        System.out.println(numbers.get(1) + 1);
        System.out.println(numbers.get(0) + 1);
    }
}
```

- [ ] A. `2 true`, then `9`, then a `ClassCastException`
- [ ] B. A `ClassCastException` at `raw.add("seven")`
- [ ] C. `2 false`, then `9`, then a `ClassCastException`
- [ ] D. `2 true`, then `9`, then `seven1`
- [ ] E. It does not compile, because a `String` is added to a list of `Integer`.

<details><summary>Show answer</summary>

A. Through the raw variable anything can be added, and nothing checks it when the program runs, because the list does not know its type argument. All `ArrayList` objects have the same class. `numbers.get(1)` is really an `Integer`, and 8 + 1 is 9. `numbers.get(0)` is cast to `Integer` by code that the compiler inserted, and the object is a `String`. B expects a check at `add`. C thinks type arguments make different classes. D leaves out the inserted cast. E is wrong: a raw type compiles, with warnings.

[Read more](#erasure)
</details>

<br>

10. What does this code print? (Objective: Working with Arrays and Collections)

```java
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class Q10 {
    public static void main(String[] args) {
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("b", 1);
        linked.put("a", 2);
        linked.put("c", 3);
        linked.put("b", 4);
        linked.remove("a");
        linked.put("a", 5);
        Map<String, Integer> sorted = new TreeMap<>(linked);
        Map<String, Integer> hashed = new HashMap<>(sorted);
        hashed.put("d", null);
        System.out.println(linked + " " + sorted + " " + linked.equals(sorted) + " " + hashed.equals(sorted) + " "
                + hashed.containsKey("d") + " " + hashed.get("d"));
    }
}
```

- [ ] A. `{b=4, c=3, a=5} {a=5, b=4, c=3} true false true null`
- [ ] B. `{c=3, b=4, a=5} {a=5, b=4, c=3} true false true null`
- [ ] C. `{b=4, a=5, c=3} {a=5, b=4, c=3} true false true null`
- [ ] D. `{b=4, c=3, a=5} {a=5, b=4, c=3} false false true null`
- [ ] E. `{b=4, c=3, a=5} {a=5, b=4, c=3} true true false null`

<details><summary>Show answer</summary>

A. In the `LinkedHashMap`, `put("b", 4)` replaces the value and leaves `b` in first position. Removing `a` and putting it again makes it a new key, at the end. The `TreeMap` sorts. Maps with equal entries are equal, whatever their order or class. The `HashMap` gets a fourth entry, so it no longer equals the sorted map; a key mapped to `null` is present. B moves `b` when its value is replaced. C puts `a` back in its old place. D lets order count for equality. E does not count an entry with a `null` value.

[Read more](#map-implementations)
</details>

## Practice Lab

Write `StockLedger.java` in a folder of your own: one class with a `main` method, two nested records and one generic method.

1. The record `Movement` has a product code, a zone and a quantity, which may be negative.
2. The record `Pair<A, B>` has the components `first` and `second`.
3. Write the generic method `largest`, which takes a map and returns a `Pair` of the key and the value of the entry with the greatest value, or `null` for an empty map. It must work for any key type and for any value type that has a natural order. Write its header yourself.
4. In `main`, create these movements with `List.of`: `KB-21` in zone `A`, 10; `MS-10` in `B`, 4; `KB-21` in `B`, -3; `CB-7` in `A`, 6; `MS-10` in `B`, -4; `HD-5` in `C`, 2.
5. Build two maps in one loop: the stock per product code, in order of first appearance, with `merge`; and the product codes per zone, sorted by zone, each code once, with `computeIfAbsent`. Print both.
6. Remove every product whose stock is 0, through a view. Print the map, whether it contains `MS-10`, and `getOrDefault` for `MS-10` with the default 0.
7. On one line, print the results of: `putIfAbsent` for `KB-21` with 99; `replace` for `HD-5` from 2 to 20; `computeIfPresent` for `CB-7` that subtracts 6 and removes the entry if the result is 0; and the map.
8. Call `largest` on the stock map and print key and value as `key=value`. Call it on `Map.of("x", "pear", "y", "plum")` and print the key. Call it on an empty `TreeMap<String, Integer>` and print the result. All on one line.
9. Write down the five lines you expect before you run it with `java StockLedger.java`.
10. Change the bound of `largest` so that it reads `<K, V>` only, and read the compiler's message. Then replace `merge` in step 5 by `compute` and make it work.

Try it before you open the model solution in [`solution/StockLedger.java`](solution/StockLedger.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 25](../25-deques-and-wildcard-generics/unit-25.md) finishes the two subjects of this part: the full `Deque` interface, and wildcards, which say how generic types with different type arguments relate to each other.
