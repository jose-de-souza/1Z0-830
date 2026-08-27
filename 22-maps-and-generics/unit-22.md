# Maps and Generics

## Goal

Maps associate unique keys to values, and generics make invalid element-type uses fail at compilation.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac MapsGenericsExample.java
java MapsGenericsExample
```

## Mechanics and Example

`put` associates a key and returns its previous value, or null when there was no previous mapping. `get` returns the mapped value or null when absent in maps that allow nulls. `getOrDefault` returns its fallback only for an absent key; a key explicitly mapped to null still produces null. Use `containsKey` to distinguish those states.

`putIfAbsent` installs a value only when no non-null value is associated and returns the previous value, commonly null after a new insertion. `replace(key, value)` returns the previous value or null when absent. The three-argument `replace` returns a boolean. `replaceAll` replaces every entry's value and returns `void`.

The compute methods return the resulting value. `computeIfAbsent` runs for an absent or null-mapped key and does not install a null result. `computeIfPresent` runs only for an existing non-null value. `compute` runs whether the key is present or absent. A null remapping result from `computeIfPresent` or `compute` removes an existing mapping.

`merge` inserts its supplied value when no non-null value exists; otherwise it combines old and supplied values. It returns the resulting value, and a null remapping result removes the entry. Iterating `entrySet` exposes each typed `Map.Entry<K, V>` without performing a second lookup.

Generic type arguments are invariant: `List<Integer>` is not a `List<Number>`. The generic `read` method has independent `<K, V>` type parameters, and Java infers both from the typed map and key.

## Test Your Understanding: Units 11-22

1. Explain why a `Payable` variable can call `amount()` but not an Invoice-only method.
2. Given `List<Integer>`, explain why it is not a `List<Number>`.
3. Predict the close order of two try-with-resources declarations.
4. Describe the difference between `TreeSet` ordering and `HashSet` ordering.
5. State what `Map.put` returns when a key already exists.

<details>
<summary>Show answers</summary>


1. Its declared interface type exposes only interface methods. 2. Generic classes are invariant. 3. Reverse declaration order. 4. TreeSet sorts; HashSet order is unspecified. 5. The previous value.

</details>

## Reading the Example

`scores` is a `Map<String, Integer>`, so every key, value, lambda parameter, entry, and generic `read` result is type-checked. The first `put` returns null, `getOrDefault` supplies `-1` for an absent key, and the two `putIfAbsent` calls show an existing value versus a new insertion. The example then shows both `replace` return forms and applies `replaceAll` to every value.

`computeIfAbsent` adds `Linus` but does not add `Skipped` because its function returns null. `computeIfPresent` updates `Grace`, `compute` updates `Ada`, and another `compute` removes `Linus` by returning null. `merge` first inserts `Hopper`, then combines Grace's old and supplied scores, and finally removes Hopper with a null merge result. The `entrySet` loop prints the remaining typed entries. A separate null-valued map proves that `getOrDefault` returns null, not the fallback, for a present key mapped to null.

## First Mental Model

A map connects each unique key to one value. Lookup and update methods often return the previous or resulting value, so null can signal absence, a stored null, no insertion, or removal depending on the method's contract. Generics let Java check that the right kind of key and value travel through the map.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| generic | A type declaration with placeholders, such as `Map<K, V>`, checked by the compiler. |
| invariant | A generic type rule that prevents `List<Integer>` from being used as `List<Number>`. |
| key | The unique value used to find a map entry. |
| value | The data associated with one map key. |
| remapping function | A function that computes a replacement value from a key and/or existing value. |
| entry | A typed key-value pair exposed as `Map.Entry<K, V>`. |

## Exam Traps

Generic type arguments are erased at runtime. Use `? extends T` to read producers and `? super T` to write consumers. `Map.of` is unmodifiable and rejects nulls. Generic type arguments cannot be primitive types.

Do not treat every null return alike: it can mean no old mapping for `put`, an absent or null-mapped lookup for `get`, no computed insertion for `computeIfAbsent`, or removal after a remapping function returns null. `getOrDefault` does not replace a value explicitly mapped to null. `replaceAll` returns nothing, and the three-argument `replace` returns boolean rather than a value. Generics are invariant and type-check collection use at compile time.

## Quiz

1. Choose two. Which statements about map update return values are true?

	- [ ] A. `put` returns the previous value.
	- [ ] B. `replaceAll` returns the updated map.
	- [ ] C. Three-argument `replace` returns a boolean.
	- [ ] D. `computeIfAbsent` always inserts a mapping.

<details>
<summary>Show answer</summary>

A and C. `replaceAll` returns `void`, and `computeIfAbsent` does not insert when its mapping function returns null.

</details>

<br>

2. Choose two. Which statements about Java generics are true?

	- [ ] A. Generic types are invariant by default.
	- [ ] B. Most generic type information is erased at runtime.
	- [ ] C. Generic type arguments can be primitive types.
	- [ ] D. Generics are checked only after the program starts.

<details>
<summary>Show answer</summary>


A and B. Generics use reference types and are primarily checked during compilation.

</details>

<br>

3. What does `Map.get` commonly return for an absent key in a map that permits null values?

	- [ ] A. `null`
	- [ ] B. A mandatory exception
	- [ ] C. A new empty value
	- [ ] D. The key itself

<details>
<summary>Show answer</summary>

A. Use `containsKey` when code must distinguish absent from a present null value.

</details>

## Debugging

For a generic type error, write the full type arguments on both sides; generic types are invariant. When a map method returns null, check that method's contract and use `containsKey` if you must distinguish an absent key from a key mapped to null. Put logging or a counter in a compute lambda when debugging whether it ran, and inspect the map afterward because a null remapping result may skip insertion or remove an entry. During iteration, print both `entry.getKey()` and `entry.getValue()` from `entrySet`.

## Practice Lab

**Challenge:** Create a typed map and exercise `getOrDefault`, `putIfAbsent`, both `replace` forms, `replaceAll`, all three compute methods, and `merge`. Include one null mapping, one null computation that skips insertion, one null remapping that removes an entry, and an `entrySet` loop. Reuse the generic `read` helper. **Verify:** record each method's return value and the map afterward, distinguish absent from mapped null with `containsKey`, and show Java infers the helper's key and value types without a cast.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
