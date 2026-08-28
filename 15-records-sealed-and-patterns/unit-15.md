[Index](../README.md)

# Records, Sealed Types, and Patterns

## Goal

Java 21 records model transparent data, sealed types control direct inheritance, and pattern matching deconstructs known data shapes. This unit develops record contracts and constructors, sealed and non-sealed hierarchies, record patterns, guarded cases, dominance, exhaustiveness, and null handling through checkout outcomes.

## First Mental Model

A record states, "these components are this value's data." Java derives storage, accessors, construction, equality, hashing, and text representation from that declaration.

A sealed type states, "these are my permitted direct alternatives." A pattern `switch` can use that closed knowledge to require every alternative. Record patterns then test and extract component values in one operation.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| record | A final class with a declared component state description and derived members. |
| record component | A name and type in a record header that participates in its state. |
| canonical constructor | A constructor whose parameter list matches the record header. |
| compact constructor | A canonical constructor form omitting parameter list and explicit field assignments. |
| sealed type | A class or interface restricting its direct subtypes. |
| permitted subtype | A direct subtype authorized by a sealed declaration. |
| non-sealed class | A permitted subtype reopening its branch to unrestricted subclassing. |
| type pattern | A pattern testing a type and binding the matched value. |
| record pattern | A pattern deconstructing a record through its component structure. |
| nested pattern | A record pattern containing another pattern. |
| guard | A `when` condition further restricting a matching case. |
| dominance | A compile-time relationship where an earlier case makes a later case unreachable. |
| exhaustive switch | A switch covering every possible selector value except null unless null is handled. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac --release 21 -Xlint:all *.java
java ModernCheckoutApplication
```

Expected output:

```text
No checkout outcome
ORD-150 | accepted STANDARD customer CUS-4 | 4500 USD
ORD-151 | priority GOLD customer CUS-7 | 18900 EUR
CART-88 | rejected STOCK | keyboard unavailable
CART-89 | review queue FRAUD
Equal money: true
```

`CheckoutOutcome` seals the direct alternatives. Records model accepted and rejected values. `CheckoutReview` deliberately opens one branch, and `CheckoutOutcomeFormatter` exhaustively deconstructs the hierarchy.

## Reading the Example

Trace construction and matching in order:

1. `Money(4_500, "usd")` invokes its compact constructor. The parameters are validated, `currency` is reassigned to uppercase, and the compiler then assigns normalized parameters to private final component fields.
2. `CustomerRef` normalizes tier similarly. `CheckoutAccepted` validates nested records and implements the sealed interface as a permitted final record.
3. `CheckoutRejected` carries a nested `RejectionReason` record. `CheckoutReview` is a permitted non-sealed class, so `FraudReview` may extend it without appearing in `CheckoutOutcome`'s `permits` clause.
4. Switching on null selects explicit `case null`. Exhaustiveness over non-null sealed subtypes does not implicitly handle null.
5. The standard accepted outcome does not satisfy `cents >= 10_000`; it reaches the following unconditional accepted record pattern.
6. The priority outcome satisfies the guarded case. Nested patterns extract order ID, customer ID, tier, cents, and currency directly.
7. The rejected outcome deconstructs both `CheckoutRejected` and its nested reason.
8. The fraud review matches `case CheckoutReview review`. That one permitted-type case covers `CheckoutReview` and all subclasses in its open branch.
9. Two separately constructed normalized `Money` values compare equal because record equality is component-based.

## Record Mechanics

A record header declares components. For each component, Java provides a private final field and a public accessor with the component name, such as `currency()`, not automatically `getCurrency()`. It also provides a canonical constructor and final component-based `equals`, `hashCode`, and `toString` implementations.

A record implicitly extends `java.lang.Record` and is final, so it cannot extend another class or be extended. It can implement interfaces, declare static members, instance methods, nested types, and constructors. It cannot declare additional instance fields or instance initializer blocks.

The canonical constructor must initialize exactly the component state. An explicit canonical constructor has the same parameter list as the header and must assign every component field. Its access cannot be more restrictive than the record.

A compact constructor writes only the body. Component parameters are in scope, and Java assigns them to fields after the body. Direct assignment such as `this.currency = ...` is not allowed there; normalize by reassigning the parameter as `currency = currency.toUpperCase()`.

A non-canonical record constructor must delegate to another constructor with `this(...)` as its first statement. Record component references are final, but a component can refer to a mutable object whose contents still change. Make defensive copies when value semantics require them.

Record equality requires the same record class and equal corresponding component values. Records do not automatically perform deep copies or deep array equality; an array component still uses array reference equality through its `equals` behavior.

## Sealed-Type Mechanics

A sealed class or interface lists, explicitly or implicitly, the classes and interfaces allowed to extend or implement it directly. Explicit syntax uses `permits`. When permitted types are declared in the same compilation unit, the list can be inferred.

Direct permitted subtypes must be accessible to the sealed type and belong to the same named module, or to the same package when code is in the unnamed module. Each direct subtype must declare exactly one direction: `final`, `sealed`, or `non-sealed`.

`final` closes a branch. `sealed` continues restrictions with another permitted set. `non-sealed` reopens a branch to ordinary subclassing. Only a direct permitted subtype needs authorization; `FraudReview` extends non-sealed `CheckoutReview`, not `CheckoutOutcome` directly.

Sealing controls inheritance, not construction or mutability. A sealed class can be concrete or abstract. A sealed interface's permitted implementations can be records, enums, final classes, sealed types, or non-sealed classes as allowed by their forms.

The compiler uses the sealed hierarchy for exhaustive type coverage. A case for a non-sealed permitted subtype covers that entire open branch; unknown future subclasses do not require separate cases.

## Pattern-Switch Mechanics

A type pattern tests compatibility and binds the selected value. A record pattern additionally invokes the record's deconstruction structure and recursively matches component patterns. Nested record patterns can extract several levels without accessor boilerplate.

Patterns do not call a record's `equals`; they test type and components structurally. `var` may infer component pattern types, while explicit types document and verify the expected shape.

A guard follows a case pattern with `when`. The guard runs only after the pattern matches and can use bound variables. The compiler generally cannot reason about arbitrary guard truth, except constant-true guards; order guarded subsets before unguarded cases of the same type.

Case labels are tested in source order subject to dominance rules. An unconditional `CheckoutAccepted` pattern before the high-value guarded pattern would dominate it and fail compilation. A broad superclass type pattern can similarly dominate a later subtype pattern.

A switch expression must be exhaustive. Sealed coverage can avoid `default`, which lets the compiler report a newly added permitted subtype as a missing case. A `default` may hide that useful evolution signal.

Null is outside ordinary type and record patterns. Without `case null`, switching on a null selector throws `NullPointerException`, even when all sealed subtypes are covered. A nested record pattern fails to match if a nested component required for deconstruction is null; a later compatible case may then match.

## Compare Modern Type Tools

| Tool | Primary purpose | Inheritance effect | Generated or checked behavior |
| --- | --- | --- | --- |
| Record | Transparent data carrier | Final; extends `Record` | Accessors, canonical construction, equality, hash, text |
| Sealed type | Control direct subtypes | Requires permitted directions | Enables known-alternative reasoning |
| `final` subtype | Close one branch | No subclasses | Completes a sealed direction |
| `sealed` subtype | Continue restrictions | Own permitted set | Preserves closure recursively |
| `non-sealed` subtype | Reopen one branch | Ordinary subclasses allowed | Exhaustive parent switch covers branch by base case |
| Record pattern | Test and deconstruct data | None | Binds component values on successful match |

| Accepted-outcome case | Values covered | Ordering requirement |
| --- | --- | --- |
| Guarded record pattern with `cents >= 10_000` | High-value accepted outcomes | Before unconditional accepted case |
| Unconditional accepted record pattern | All accepted values whose nested pattern matches | Dominates later same-shape cases |
| `CheckoutReview review` | Review and every review subclass | Covers the non-sealed branch |
| `case null` | Null selector only | Independent of subtype exhaustiveness |

## Boundary and Failure Cases

A compact constructor that throws prevents record construction. This unit uses unchecked argument validation but leaves exception taxonomy and handling to Unit 16.

Normalization changes the stored record value and therefore equality. Both lowercase and uppercase USD produce the same normalized components. Normalization should be deterministic and preserve the record's documented value meaning.

A mutable component weakens value stability. If a record stores a mutable list and the list changes after insertion into a hash-based collection, the record's hash code can change. Defensive copying protects the snapshot but may have performance cost.

Adding a direct subtype to a sealed hierarchy makes exhaustive switches without `default` fail to compile until updated. This is valuable when every alternative needs explicit business behavior.

Changing a permitted subtype from final to non-sealed widens future extension but does not make existing exhaustive switches non-exhaustive when they already match that permitted base type. Subtype-specific behavior inside that open branch may still require polymorphism or further checks.

Record-pattern nesting is null-sensitive. `CheckoutAccepted` rejects null nested records, so its formatter patterns are total for valid instances. Without that invariant, a nested pattern could fail and require a broader accepted case to preserve exhaustiveness.

Generic parameterizations remain erased. A type pattern cannot test `List<String>`, though `List<?>` is reifiable. Record patterns can deconstruct generic records under applicable type rules but do not recover erased element arguments.

An enum can implement a sealed interface and provides a closed set of instances. A record can implement it and provides unbounded values of one permitted shape. Choose according to whether alternatives are fixed singleton constants or data-bearing values.

## Exam-Level Combinations

Analyze modern-type questions in six passes:

1. Expand record-derived members and verify constructor form and assignments.
2. List every direct permitted subtype and its required final, sealed, or non-sealed direction.
3. For a switch, account for each permitted branch and any open branch through its permitted base type.
4. Read cases top to bottom for dominance before evaluating runtime data.
5. Deconstruct nested records left to right, then evaluate a guard using bound values.
6. Handle null selectors and null nested components separately.

Given `record Price(long cents)`, the compiler supplies `cents()`, not `getCents()`. Two prices with equal cents compare equal, while `new long[]{1}` components in two records would not become deeply equal automatically.

Given permitted `FinalA`, `SealedB`, and `NonSealedC`, an exhaustive switch must cover `FinalA`, every closed branch under `SealedB`, and `NonSealedC` as a type pattern. It need not predict every future subclass of `NonSealedC`.

Given a guarded `CheckoutAccepted` case after an unconditional case of the same record shape, compilation fails for dominance. Reversing them lets the subset match first and the general case handle the remainder.

Given a switch exhaustive for every non-null subtype but lacking `case null`, passing null throws `NullPointerException`. Exhaustiveness and null handling are separate questions.

## Practical Design Tradeoffs

Records fit immutable, transparent values such as money, customer references, and rejection reasons. They are less suitable when identity, hidden mutable representation, or extensive subclassing is central.

Sealed outcomes make business alternatives explicit and support compiler-checked handling. They work best when one module owns the hierarchy. Plugin ecosystems need open extension points, often interfaces with registration rather than a closed permits list.

The non-sealed review branch balances both needs: checkout has three known top-level outcomes, while review categories can expand. That flexibility means code matching individual review subtypes cannot assume a closed list.

Pattern switches keep data-oriented transformations concise. Behavior-rich operations may belong as polymorphic methods instead. Avoid central switches that must change for every operation when each subtype can own stable behavior.

Compact constructors centralize small value invariants. Validation requiring databases, networks, or mutable policy belongs outside value construction so records remain deterministic.

## Exam Traps

- Record accessors use component names, not automatic `get` prefixes.
- Records are final classes extending `Record` and cannot add instance fields.
- Compact constructors assign component fields implicitly after their body.
- A mutable record component does not become deeply immutable.
- Every direct permitted subtype must be final, sealed, or non-sealed.
- Permits rules apply to direct subtypes, not descendants of a non-sealed branch.
- Guarded subsets must precede unconditional patterns that dominate them.
- Sealed exhaustiveness does not handle a null selector automatically.
- Nested record patterns can fail when a nested component is null.
- Exhaustive switches without `default` reveal newly added permitted alternatives at compile time.

## Quiz

1. Which accessor does `record Money(long cents)` receive?

   - [ ] A. `getCents()` only
   - [ ] B. `cents()`
   - [ ] C. `amount()`
   - [ ] D. A public `cents` field

<details>
<summary>Show answer</summary>

B. A record accessor has the same name and return type as its component.

[Read more](#record-mechanics)

</details>

<br>

2. What happens to component assignments in a compact constructor?

   - [ ] A. Components keep default values.
   - [ ] B. The compiler assigns final component fields after the body.
   - [ ] C. Every field must be assigned with `this` in the body.
   - [ ] D. Components become static.

<details>
<summary>Show answer</summary>

B. The body validates or normalizes parameters, then implicit field assignments occur.

[Read more](#record-mechanics)

</details>

<br>

3. Choose two. A record may:

   - [ ] A. Implement interfaces
   - [ ] B. Declare static fields
   - [ ] C. Extend an application class
   - [ ] D. Declare extra instance fields

<details>
<summary>Show answer</summary>

A and B. Records already extend `Record`, are final, and may not add instance state beyond components.

[Read more](#record-mechanics)

</details>

<br>

4. Which modifier must a direct permitted class subtype declare?

   - [ ] A. Exactly one of final, sealed, or non-sealed
   - [ ] B. Only public
   - [ ] C. Always abstract
   - [ ] D. Always static

<details>
<summary>Show answer</summary>

A. Each direct permitted subtype declares whether its branch closes, remains restricted, or reopens.

[Read more](#sealed-type-mechanics)

</details>

<br>

5. Why does `FraudReview` not appear in `CheckoutOutcome`'s permits list?

   - [ ] A. It is private.
   - [ ] B. It is not a direct subtype; it extends non-sealed `CheckoutReview`.
   - [ ] C. Records cannot permit classes.
   - [ ] D. Its constructor is public.

<details>
<summary>Show answer</summary>

B. A sealed declaration controls direct subtypes; the non-sealed branch allows later descendants.

[Read more](#sealed-type-mechanics)

</details>

<br>

6. Which accepted-case order is legal?

   - [ ] A. Unconditional record pattern, then its guarded subset
   - [ ] B. Guarded subset, then unconditional record pattern
   - [ ] C. Either order
   - [ ] D. A guard cannot use record components

<details>
<summary>Show answer</summary>

B. The general case would dominate the subset if placed first.

[Read more](#pattern-switch-mechanics)

</details>

<br>

7. What does an exhaustive sealed switch do when passed null without `case null`?

   - [ ] A. Selects the first subtype case
   - [ ] B. Selects `default` implicitly
   - [ ] C. Throws `NullPointerException`
   - [ ] D. Returns null

<details>
<summary>Show answer</summary>

C. Non-null subtype exhaustiveness does not include null handling.

[Read more](#pattern-switch-mechanics)

</details>

<br>

8. What can cause a nested record pattern not to match an object of the outer record type?

   - [ ] A. A nested component needed for deconstruction is null
   - [ ] B. The record generated `equals`
   - [ ] C. The accessor is public
   - [ ] D. The record is final

<details>
<summary>Show answer</summary>

A. A nested record pattern requiring deconstruction does not match a null nested value.

[Read more](#pattern-switch-mechanics)

</details>

<br>

9. Why can omitting `default` be useful in a sealed switch?

   - [ ] A. It makes null match automatically.
   - [ ] B. A new permitted subtype causes a compile-time exhaustiveness failure.
   - [ ] C. It permits dominated cases.
   - [ ] D. It disables record validation.

<details>
<summary>Show answer</summary>

B. The compiler forces the switch to address hierarchy evolution explicitly.

[Read more](#pattern-switch-mechanics)

</details>

<br>

10. Two `Money` records normalize `usd` and `USD` to identical components. What does `equals` return?

   - [ ] A. `false`, because separate objects were constructed
   - [ ] B. `true`, because record equality compares corresponding components
   - [ ] C. It throws `ClassCastException`.
   - [ ] D. Records do not have `equals`.

<details>
<summary>Show answer</summary>

B. Same record type and equal normalized component values produce equality.

[Read more](#record-mechanics)

</details>

## Debugging

For record construction errors, identify whether the constructor is canonical, compact, or delegating. In a compact constructor, normalize parameters rather than assigning final component fields directly. Check mutable components for missing defensive copies.

For sealed errors, draw only direct subtype arrows first. Verify each direct subtype is permitted, colocated as required by module or package rules, and declares final, sealed, or non-sealed. Then expand sealed child branches recursively.

For pattern-switch errors, establish exhaustiveness, read cases top to bottom for dominance, and separate selector null from nested-component null. Move guarded subsets before general patterns and avoid adding `default` merely to hide an unhandled permitted subtype.

## Practice Lab

**Challenge:** Add a delayed checkout outcome while preserving explicit hierarchy and pattern guarantees.

1. Add `CheckoutDelayed` as a permitted record carrying cart ID, `DelayReason`, and retry minutes.
2. Add a compact constructor that validates positive retry minutes and non-null nested data.
3. Add `DelayReason` as a normalized record with code and message components.
4. Compile before adding a switch case and record the exhaustiveness error.
5. Add a guarded nested record pattern for delays of at least 60 minutes, followed by an unconditional delayed pattern.
6. Reverse those cases temporarily, record the dominance error, then restore legal order.
7. Compare two separately constructed normalized delay reasons to demonstrate record equality.
8. Pass null and prove explicit null handling remains independent of the new permitted subtype.

**Deliverable:** The checkout outcome feature plus delayed outcome records, with validation, nested deconstruction, two guard paths, equality, and compiler-enforced switch updates.

**Requirements:** Keep the main design focused on records, sealed hierarchies, and pattern matching rather than exception-handling workflows. Write exact output first, compile all Unit 15 files after every hierarchy or switch change, and explain direct versus indirect permitted subtypes.