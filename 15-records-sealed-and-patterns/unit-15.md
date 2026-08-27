# Records, Sealed Types, and Patterns

## Goal

Java 21 makes data-oriented models concise while retaining explicit validation, controlled inheritance, and exhaustive pattern matching.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac --release 21 -Xlint:all ModernTypesExample.java
java ModernTypesExample
```

## Records

A record declaration names components in its header. The compiler creates private final fields, public accessor methods named after components, a canonical constructor, and value-oriented `equals`, `hashCode`, and `toString`. A record may validate or normalize values in a compact constructor. It cannot extend another class because it already extends `Record`; it can implement interfaces, declare static members, and add methods. It cannot add ordinary instance fields beyond its components.

## Sealed Hierarchies and Pattern Switch

A sealed class or interface controls its direct subtypes through `permits` or co-located declarations. Each direct permitted subtype must be `final`, `sealed`, or `non-sealed`. The `Shape` interface in this unit permits precisely `Circle` and `Rectangle`, enabling the switch expression to be exhaustive without `default`.

Record patterns deconstruct matching records. `case Circle(Point(int x, int y), int radius)` is nested: it first matches a `Circle`, then deconstructs its `Point`. A guarded label adds a boolean condition with `when`. Cases are tested in source order, so the guarded `Circle` case must precede the unconditional `Circle` case; reversing them makes the guarded case dominated and causes a compilation error. `case null` handles null explicitly. Without it, switching on null throws `NullPointerException` before ordinary patterns match.

Type patterns must be testable at runtime. Because generic type arguments are erased, `case List<String> values` is not allowed: `List<String>` is non-reifiable. A pattern such as `case List<?> values` can test the reifiable raw shape of the value, but its elements still require separate checks. Record patterns may deconstruct a compatible generic record, but they do not make erased element type arguments available for runtime testing.

## Reading the Example

The first call selects `case null`. The small circle skips the `when radius >= 10` guard and reaches the later unconditional `Circle` case. The large circle satisfies the guard. Both circle cases use a nested record pattern to extract the center coordinates. The rectangle reaches the only remaining permitted subtype case, so the sealed switch is exhaustive without `default`.

## First Mental Model

A record is compact data storage. A sealed type limits which kinds of values are possible, so a switch can safely handle each allowed kind.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| record | A compact class for transparent immutable data. |
| component | A value declared in a record header. |
| sealed type | A type that restricts its direct subtypes. |
| guarded pattern | A pattern followed by `when` and a boolean condition. |
| exhaustive switch | A switch that handles every possible input case. |

## Exam Traps

- A record accessor is `componentName()`, not `getComponentName()` unless you add one.
- A record component is final, but a mutable referenced object can still mutate.
- A subclass of a sealed type needs one of the three required modifiers.
- Put a guarded type pattern before an unconditional pattern of the same type or the guarded label is dominated.
- `case null` is not implied by exhaustive coverage of a sealed hierarchy.
- `List<String>` is non-reifiable and cannot be the tested type in a type pattern; `List<?>` can.

## Quiz

Answer each option independently before opening feedback.

1. Which ordering legally distinguishes large circles from all other circles?


   - [ ] A. Unconditional `Circle`, then guarded `Circle when radius >= 10`
   - [ ] B. Guarded `Circle when radius >= 10`, then unconditional `Circle`
   - [ ] C. Either order, because guards are checked first
   - [ ] D. Only a `default` may follow a guarded pattern

<details>
<summary>Show answer</summary>


B. The guarded case handles a subset of circles and must appear before the unconditional case. Otherwise the unconditional pattern dominates it.

</details>

<br>

2. What does `case Circle(Point(int x, int y), int radius)` do?


   - [ ] A. Matches only circles whose center is null
   - [ ] B. Deconstructs the circle and then its nested point
   - [ ] C. Constructs a new circle and point
   - [ ] D. Matches every `Shape`, including null

<details>
<summary>Show answer</summary>


B. This nested record pattern extracts the center coordinates and radius in one case label. It does not match a circle whose `center` is null.

</details>

<br>

3. Choose two. Which statements about the example's switch and generic patterns are true?


   - [ ] A. The sealed permits list lets the compiler prove subtype exhaustiveness.
   - [ ] B. Exhaustiveness makes `case null` unnecessary when null should produce a value.
   - [ ] C. `case List<String> values` is legal because the variable has a generic type.
   - [ ] D. `case List<?> values` can test whether a value is some kind of list.

<details>
<summary>Show answer</summary>


A and D. Sealing provides the complete set of `Shape` subtypes. Null still needs its own case for explicit handling, and erased `String` type arguments make `List<String>` non-reifiable.

</details>

## Debugging

For sealed-hierarchy errors, inspect the `permits` list and each direct subtype modifier. For pattern-switch errors, check exhaustiveness, then read cases top to bottom for dominance. Move guarded subtype cases before their unconditional counterpart. If a nested pattern unexpectedly fails, check whether a nested component is null. For generic pattern errors, replace an erased parameterization such as `List<String>` with a reifiable test such as `List<?>` and validate elements separately.

## Practice Lab

**Challenge:** Extend the shape model with `Triangle(Point origin, int base, int height)` and preserve all switch guarantees.

1. Add `Triangle` to the sealed interface's permits list.
2. Declare the record so it implements `Shape`.
3. Add a guarded nested record pattern for triangles with `height >= 10`, followed by an unconditional nested `Triangle` pattern.
4. Temporarily reverse those two cases and record the dominance error, then restore dominance-safe ordering.
5. Temporarily omit both triangle cases and record the exhaustiveness error, then restore them.
6. Call `describe(null)` and explain why the explicit null result is independent of sealed exhaustiveness.

**Verify:** compile with Java 21, show both triangle paths, and explain nested deconstruction, guard ordering, explicit null handling, and why `List<String>` cannot replace a reifiable type pattern.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
