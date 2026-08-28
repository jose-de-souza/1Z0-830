[Index](../README.md)

# Decisions and Switch Expressions

## Goal

Decisions select which statements execute and which value a branching expression produces. This unit develops `if`, `else`, traditional switch statements, and switch expressions through storefront shipping policies.

## First Mental Model

A decision inspects one value or condition and selects a path. An `if` handles arbitrary Boolean conditions. A `switch` compares one selector against structured alternatives. Trace only the selected path, while accounting for traditional fall-through when a matching statement case has no terminating transfer.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| condition | A `boolean` expression used to select a path. |
| branch | One possible path through a decision. |
| selector | The value examined by a `switch`. |
| case label | A value or pattern that identifies a switch alternative. |
| fall-through | Continued execution into a following traditional case. |
| exhaustive | Covering every possible selector value or supplying `default`. |
| switch statement | A switch that controls statement execution. |
| switch expression | A switch that produces a value. |
| arrow rule | A `case ... ->` alternative that does not fall through. |
| `yield` | Supplies a value from a block in a switch expression. |

## Run This Unit Independently

Open this directory and compile the shipping decision feature:

```sh
javac CustomerTier.java DestinationZone.java ShippingRequest.java ShippingDecisionService.java FulfillmentApplication.java
java FulfillmentApplication
```

Expected output:

```text
Decision: APPROVED
Service: TRACKED_AIR
Fee: 2499 cents
Required checks: 3
Premium domestic fee: 449 cents
Empty order: EMPTY_ORDER
Unverified address: ADDRESS_REVIEW
Missing zone: UNASSIGNED
```

`ShippingRequest` carries order facts, the two enums define closed policy choices, `ShippingDecisionService` owns branch rules, and `FulfillmentApplication` displays one scenario.

## Reading the Example

Trace the feature method by method:

1. The application creates an international request with two items, a verified address, and `PLUS` customer tier.
2. `decision` tests `itemCount <= 0`. It is false, so the first return is skipped. The `else if` tests the negated address flag; that is also false. Execution reaches `APPROVED`.
3. `serviceLevel` switches on `INTERNATIONAL`. Exactly one arrow rule produces `TRACKED_AIR`; arrow rules do not fall through.
4. `shippingFeeInCents` selects the international rule and produces `2_499`. The domestic block and its `yield` do not execute.
5. `requiredChecks` uses a traditional switch. `INTERNATIONAL` increments once and deliberately falls through `DOMESTIC` and `LOCAL`, producing three cumulative checks before `break`.
6. The premium domestic request enters the block rule. It halves `899` with integer division and yields `449` cents.
7. The zero-item request returns `EMPTY_ORDER` from the first `if`; the unverified request skips that branch and returns `ADDRESS_REVIEW` from `else if`.
8. `serviceLevel(null)` selects the explicit `case null` rule and returns `UNASSIGNED` instead of throwing.

`@SuppressWarnings("fallthrough")` documents the deliberate traditional fall-through at the narrowest scope while strict compiler warnings remain enabled. An accidental missing `break` should be repaired, not suppressed.

## If, Else, and Switch Mechanics

An `if` condition must be `boolean`; Java does not treat `0`, a nonempty string, or an object reference as true. An `if` without braces controls exactly one following statement. The nearest unmatched `if` owns an `else`, so braces are the reliable way to document intention.

Traditional `switch` statements select a label and may fall through until `break`, `return`, `throw`, or the switch ends. A `switch` expression produces a value and must always be exhaustive. Arrow rules (`case value -> result`) do not fall through. A block rule uses `yield value` to provide its result. A `default` rule usually supplies exhaustiveness, but it can be omitted when the compiler can prove that all possible values are covered, such as all constants of an enum or all permitted subtypes of a sealed hierarchy. Exhaustive type coverage does not include `null`; add `case null` when null should produce a value.

An `if` condition must be `boolean`; Java does not convert numbers, strings, or references into truth values. In an `if`/`else if`/`else` chain, Java tests conditions from top to bottom and executes only the first matching branch. Braces avoid the dangling-`else` rule, under which an `else` belongs to the nearest unmatched `if`.

Traditional colon-style switch cases can fall through. `break`, `return`, or `throw` stops that path. Arrow-style statement rules do not fall through. A switch expression must produce a value on every possible path: an expression follows an arrow directly, while a block uses `yield` or completes abruptly by throwing.

A switch selector can use integral types through `int`, their wrappers, `char`, `String`, enums, and supported reference-type patterns. It cannot use `long`, `float`, `double`, or `boolean` as an ordinary selector. Case constants must be compile-time constants, compatible with the selector, and unique.

An exhaustive enum switch expression can list every enum constant without `default`. `null` is not an enum constant. Java 21 permits an explicit `case null`; otherwise switching on a null reference throws `NullPointerException` before `default` is considered.

## Compare Decision Forms

| Form | Input | Produces a value? | Fall-through? | Best fit |
| --- | --- | --- | --- | --- |
| `if` / `else if` | Any Boolean conditions | Not directly | No | Ranges and unrelated conditions. |
| Traditional switch | One selector | No | Yes, with colon labels | Shared or cumulative statement paths. |
| Arrow switch statement | One selector | No | No | Distinct side-effecting actions. |
| Switch expression | One selector | Yes | No | Selecting and assigning one result. |

| Switch-expression rule | Legal completion | Example |
| --- | --- | --- |
| Expression rule | Expression value | `case LOCAL -> 499` |
| Block rule | `yield`, `throw`, or another abrupt completion | `case DOMESTIC -> { yield fee; }` |
| Exhaustive enum | Every constant, optionally `case null` | All three destination zones |
| Open value set | Usually `default` | Arbitrary integer or String selectors |

## Boundary and Failure Cases

An `if` controls one statement when braces are absent. Indentation has no grammatical effect. In nested unbraced decisions, `else` binds to the nearest unmatched `if`, which can produce valid but unintended behavior.

Duplicate switch labels fail compilation even when written differently but representing the same constant value. A nonconstant local variable cannot be a case constant. A switch expression that can complete without a value also fails compilation.

`default` does not handle null for a reference selector. Without `case null`, a null selector throws `NullPointerException`. The shipping service handles null only in `serviceLevel` and `shippingFeeInCents`; `requiredChecks(null)` still throws because its traditional switch has no null case. Each public method must define its own null policy.

Traditional fall-through can be useful for cumulative behavior, as in required shipping checks, but it is fragile when cases are reordered. Strict lint reports possible fall-through. Suppress that warning only where tests and documentation prove the behavior is intentional.

The current request accepts negative subtotals and null customer tiers. The international path does not inspect tier, but the domestic path compares it safely with `==` against an enum constant. Later validation and exception units strengthen these boundaries.

## Exam-Level Combinations

Analyze a decision snippet in this order:

1. Determine whether every condition is Boolean and every case label is legal and unique.
2. For a switch expression, prove exhaustiveness and that every selected block yields or exits abruptly.
3. Identify the selected branch from the input value.
4. For colon labels, continue into later cases until a transfer stops execution.
5. Trace assignments and side effects only on the executed path.

Consider `int fee = switch (zone) { case LOCAL -> 0; case DOMESTIC -> { if (premium) yield 400; yield 800; } case INTERNATIONAL -> 2_000; };`. Both paths through the domestic block yield, and all enum constants are present, so the expression is exhaustive. Only the selected rule runs.

For `int checks = 0; switch (zone) { case INTERNATIONAL: checks++; case DOMESTIC: checks++; default: checks++; }`, an international value produces `3` because neither labeled path contains `break`. A domestic value produces `2`; any other value reaches only `default`.

A `throw` expression path needs no `yield`: `default -> throw new IllegalArgumentException()` completes abruptly and satisfies exhaustiveness without producing a value on that path.

## Practical Design Tradeoffs

Enums express the storefront's closed sets of destination zones and customer tiers. Their exhaustive switches let the compiler identify missing policies when a new constant is added. A `default` on such a switch can hide that signal, so omit it when every constant should receive deliberate treatment.

`if` is clearer for validation conditions such as nonpositive item count and unverified address. Switch expressions are clearer for mapping one domain value to one result. Choosing by shape keeps policy code readable instead of forcing every decision into the same construct.

The cumulative traditional switch demonstrates fall-through, but production policy often benefits from explicit arrow rules because each outcome is independent and safer to reorder. Retain fall-through only when cumulative ordering is itself a stable rule.

Returning strings keeps this early feature runnable, but later object-modeling units can replace status strings with domain types. `ShippingDecisionService` remains free of console output so each branch can be tested independently.

## Exam Traps

- `case` labels cannot duplicate a value, even through equivalent constants.
- A variable declared in one arrow rule is not visible in another rule.
- Every switch expression must be exhaustive; known enum or sealed coverage can remove the need for `default`.
- `default` does not match a null reference selector; use `case null` when null is valid.
- Arrow rules do not fall through; colon-style statement groups can.
- `yield` supplies a switch-expression value; `break` does not.
- `long`, `float`, `double`, and `boolean` are not ordinary switch selector types.

## Quiz

1. What does an `if` condition require?

   - [ ] A. Any nonzero number
   - [ ] B. Any non-null reference
   - [ ] C. A `boolean` expression
   - [ ] D. A `String` containing `true`

<details>
<summary>Show answer</summary>

C. Java does not convert numbers or references to Boolean conditions.

[Read more](#if-else-and-switch-mechanics)

</details>

<br>

2. Choose two. Which switch-expression rules compile?

   - [ ] A. `case 1: "one";` 
   - [ ] B. `case 1 -> "one";` 
   - [ ] C. `case 1 -> { yield "one"; }` 
   - [ ] D. `case 1 -> break "one";`

<details>
<summary>Show answer</summary>


B and C. Arrow expressions yield directly; a block uses `yield`.

[Read more](#if-else-and-switch-mechanics)

</details>

<br>

3. What is printed?

```java
int checks = 0;
int zone = 2;
switch (zone) {
    case 2: checks++;
    case 1: checks++;
    default: checks++;
}
System.out.println(checks);
```

   - [ ] A. `1`
   - [ ] B. `2`
   - [ ] C. `3`
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

C. Traditional colon cases fall through until the switch ends or a transfer such as `break` occurs.

[Read more](#exam-level-combinations)

</details>

<br>

4. An enum `Zone` declares `LOCAL`, `DOMESTIC`, and `INTERNATIONAL`. Which switch expression is exhaustive without `default`?

   - [ ] A. One with only `LOCAL` and `DOMESTIC`
   - [ ] B. One with all three enum constants
   - [ ] C. One with only `case null`
   - [ ] D. No enum switch can omit `default`.

<details>
<summary>Show answer</summary>

B. Listing every enum constant covers all non-null enum values known to the compiler.

[Read more](#if-else-and-switch-mechanics)

</details>

<br>

5. What happens when a null enum reference enters a switch containing every enum constant and a `default`, but no `case null`?

   - [ ] A. `default` executes.
   - [ ] B. The first enum case executes.
   - [ ] C. `NullPointerException` is thrown.
   - [ ] D. The code cannot compile.

<details>
<summary>Show answer</summary>

C. A reference selector is checked for null before ordinary constant or `default` matching.

[Read more](#boundary-and-failure-cases)

</details>

<br>

6. Which type cannot be used as an ordinary switch selector?

   - [ ] A. `String`
   - [ ] B. `char`
   - [ ] C. An enum
   - [ ] D. `long`

<details>
<summary>Show answer</summary>

D. Ordinary switch selection does not support `long`, `float`, `double`, or `boolean`.

[Read more](#if-else-and-switch-mechanics)

</details>

<br>

7. Which keyword supplies a value from a block rule in a switch expression?

   - [ ] A. `break`
   - [ ] B. `continue`
   - [ ] C. `yield`
   - [ ] D. `return`

<details>
<summary>Show answer</summary>

C. `yield` completes the selected switch block with its expression value.

[Read more](#if-else-and-switch-mechanics)

</details>

<br>

8. What is the result?

```java
boolean empty = true;
String decision;
if (empty)
    decision = "EMPTY";
else
    decision = "APPROVED";
```

   - [ ] A. `decision` is `EMPTY`.
   - [ ] B. `decision` is `APPROVED`.
   - [ ] C. `decision` is null.
   - [ ] D. The code does not compile.

<details>
<summary>Show answer</summary>

A. The true condition selects the one controlled assignment statement.

[Read more](#if-else-and-switch-mechanics)

</details>

<br>

9. What happens if two case labels in one switch are constant expressions with the same value?

   - [ ] A. The first wins.
   - [ ] B. The second wins.
   - [ ] C. They fall through into each other.
   - [ ] D. Compilation fails.

<details>
<summary>Show answer</summary>

D. Case values must be unique even when their source expressions look different.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. Which statement about `default -> throw new IllegalArgumentException()` in a switch expression is correct?

   - [ ] A. It also requires `yield`.
   - [ ] B. It can satisfy exhaustiveness by completing abruptly.
   - [ ] C. It converts the switch into a statement.
   - [ ] D. Throwing is forbidden in arrow rules.

<details>
<summary>Show answer</summary>

B. A path that always throws cannot complete without a switch value, so no `yield` is needed.

[Read more](#exam-level-combinations)

</details>

## Debugging

For a wrong shipping decision, print or record the request values, then evaluate `if` conditions from top to bottom until one succeeds. For a switch, identify selector type and value before inspecting cases.

When a switch expression does not compile, check selector legality, duplicate labels, exhaustiveness, and whether every block rule yields or throws. When output includes too many traditional cases, mark the matching label and continue line by line until `break`, `return`, `throw`, or the switch end.

For null failures, inspect each public method independently: a null policy in one switch does not apply to another. For deliberate fall-through warnings, first prove cumulative behavior with tests, then annotate only the owning method.

## Practice Lab

**Challenge:** Add a `DeliveryEstimateService.java` that returns delivery-day ranges for each destination zone and customer tier.

1. Use an exhaustive switch expression for destination zone.
2. Use a block rule with `yield` for a tier-dependent domestic estimate.
3. Define an explicit null-zone policy.
4. Use `if`/`else if` to classify invalid item count and unverified address before estimating.
5. Add one traditional switch with deliberate fall-through for cumulative fulfillment checks, then compare it with an arrow-rule version.
6. Add a new enum constant temporarily and observe which exhaustive switches stop compiling.

**Deliverable:** The existing shipping feature plus `DeliveryEstimateService.java`, with scenarios covering every zone, tier-sensitive domestic delivery, null, empty orders, and address review.

**Requirements:** Keep decision rules out of `FulfillmentApplication`. Write expected results first, compile all Unit 05 files after each change, and explain every selected or skipped branch.
