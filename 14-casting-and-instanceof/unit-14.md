[Index](../README.md)

# Casting and `instanceof`

## Goal

Reference conversions change the type through which code views an object; they do not change the object. This unit develops widening and narrowing reference conversions, compile-time cast legality, runtime checks, `instanceof`, type patterns, flow-sensitive scope, null behavior, and generic type-test limits through order-event intake.

## First Mental Model

Keep three facts separate: a variable has a declared compile-time type, a non-null object has a runtime class, and a cast requests another reference view of that same object. The compiler first decides whether a conversion could be legal. For narrowing conversions, the JVM then checks whether the actual object fits.

Use `instanceof` when mismatch is an expected branch. A successful type pattern both proves compatibility and creates a variable with the narrower type.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| reference type | A class, interface, array, type variable, or null type used for object references. |
| widening reference conversion | Treating a subtype reference as a supertype without an explicit cast. |
| narrowing reference conversion | Requesting a more specific reference type, usually with an explicit cast. |
| cast | Syntax such as `(OrderEvent) value` requesting a conversion. |
| runtime type check | JVM verification that an object is compatible with a narrowing target. |
| `ClassCastException` | Runtime failure caused by an incompatible narrowing cast. |
| `instanceof` | An operator testing whether a non-null value is compatible with a reifiable type. |
| type pattern | An `instanceof` test that also declares a pattern variable. |
| pattern variable | A variable available where the compiler proves its pattern matched. |
| flow scoping | Determining pattern-variable scope from possible control-flow paths. |
| reifiable type | A type whose runtime representation retains enough information for a type test. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac OrderEvent.java ShipmentCreated.java PaymentCaptured.java OrderEventInspector.java OrderEventCastingApplication.java
java OrderEventCastingApplication
```

Expected output:

```text
ORD-140 | shipment created | TRK-1400
ORD-141 | payment captured | 7500 cents
Ignored: String
Ignored: null
Safe cast: shipment created
Rejected cast: shipment is not a PaymentCaptured
```

`OrderEvent` supplies common event behavior, its concrete subclasses provide subtype details, `OrderEventInspector` performs safe narrowing, and the application contrasts successful and failing explicit casts.

## Reading the Example

Trace compile-time and runtime decisions separately:

1. Each concrete event is assigned to `Object`. This implicit widening conversion is safe and does not alter the runtime object.
2. `inspect(Object candidate)` first evaluates `candidate instanceof OrderEvent event`. For a shipment or payment, the test succeeds and binds `event`.
3. The condition is negated. If it is true, the method returns immediately. Reaching the next statement therefore proves the pattern matched, so `event` remains in scope after the `if`.
4. `event instanceof ShipmentCreated shipment && ...` binds `shipment` on the right side of `&&` because that operand runs only after a successful left match.
5. A payment fails the shipment pattern and reaches the payment pattern, where `amountCents()` becomes available through the new variable.
6. A `String` and null fail the first pattern. `instanceof` returns false for null rather than throwing.
7. `(OrderEvent) shipment` succeeds because the runtime object is a `ShipmentCreated`, which extends `OrderEvent`.
8. Casting that same object to sibling class `PaymentCaptured` compiles from the intermediate `OrderEvent` type but fails the runtime check with `ClassCastException`.

## Reference Conversion Mechanics

A widening reference conversion moves from a subtype to a supertype, implemented interface, or compatible array type. It is normally implicit because every subtype value satisfies the supertype contract. Information visible through the expression narrows, but the object retains all subtype state.

A narrowing conversion moves toward a subtype or a more specific interface combination. It normally requires a cast. The compiler rejects provably impossible conversions, such as casting directly between unrelated final classes. It allows conversions that could succeed for some runtime value, then inserts a runtime check.

Casting does not invoke constructors, copy fields, or convert one object into another. A successful cast yields another reference to the same object, so reference identity remains unchanged.

The cast operator has high precedence around its operand. Primitive and reference casts use similar syntax but different conversion rules. This unit concerns references; Unit 04 develops numeric casts.

Assignment, method invocation, return, conditional expressions, and casts can each provide conversion contexts with distinct permitted conversions. A widening reference conversion is common in assignment and invocation. Narrowing generally needs explicit cast syntax.

## `instanceof` and Pattern Mechanics

Classic `value instanceof OrderEvent` returns a boolean. Code can then cast separately, but repeating the type introduces noise and opportunities to cast the wrong variable. `value instanceof OrderEvent event` combines the test and declaration.

The left operand may have any reference type compatible enough for the test. The right side must be a reifiable reference type. Primitive types are not permitted. A test against a type the compiler proves impossible is rejected.

Pattern variables use flow-sensitive scope, not merely brace scope. They are available only on paths where the match is definitely true and no assignment invalidates the analysis.

For `&&`, a pattern introduced on the left is available on the right because the right operand runs only when the left is true. It is not generally available on the right of `||`, because that operand runs when the left may be false.

Negated patterns combine well with early exit:

```java
if (!(candidate instanceof OrderEvent event)) {
    return "ignored";
}
return event.orderId();
```

After the `if`, continuing execution proves the negated failure path was not taken. Pattern variables can also be available after conditions involving abrupt completion such as `return` or `throw`.

## Compare Conversion Outcomes

| Expression | Compile-time result | Runtime result |
| --- | --- | --- |
| `Object value = new ShipmentCreated(...);` | Implicit widening allowed | Same shipment object |
| `OrderEvent event = (OrderEvent) value;` | Explicit narrowing allowed | Succeeds for this object |
| `PaymentCaptured payment = (PaymentCaptured) event;` | Could be valid for some event | Throws for a shipment object |
| `ShipmentCreated shipment = (ShipmentCreated) null;` | Narrowing allowed | Produces null |
| `"text" instanceof OrderEvent` | Provably incompatible final classes | Does not compile |

| Condition form | Pattern variable availability |
| --- | --- |
| `value instanceof OrderEvent event` | In the true branch |
| `value instanceof OrderEvent event && event.isValid()` | On the right of `&&` and true path |
| `value instanceof OrderEvent event || event.isValid()` | Not on the right of `||` |
| `!(value instanceof OrderEvent event)` | In the false path of the negation |
| Negative test followed by `return` | After the `if` on the continuing path |

## Boundary and Failure Cases

`null instanceof AnyReferenceType` is false. Casting null to a reference type succeeds and yields null. Dereferencing the result later throws `NullPointerException`, so a successful cast does not prove non-null unless a preceding pattern did.

The compiler can reject impossible casts. Two unrelated final classes cannot have a common subclass, so direct conversion between them is impossible. If one source type is a non-final superclass or interface, overlap may be possible and runtime checking decides.

Interfaces make compile-time legality broader. A non-final class could have a subclass implementing an interface, so some class-to-interface casts compile even when the current object fails at runtime. Finality can let the compiler prove impossibility.

Parameterized types are usually erased. `value instanceof List<String>` is illegal because the JVM cannot test the element argument. `value instanceof List<?>` is legal because the wildcard form is reifiable, but each element still needs validation before treating it as a `String`.

Array runtime component types are retained. Casting `Object` to `String[]` can be checked at runtime. Arrays of parameterized component types have additional creation restrictions because generic arguments are erased.

An `instanceof` check should lead to meaningful subtype behavior, not replace ordinary polymorphism. If every event branch asks only for common behavior, call the base method instead. Subtype patterns fit boundaries that genuinely need subtype-specific fields.

Pattern variables cannot be redeclared where their flow scopes overlap. Reassignment and complex boolean expressions can affect definite-match analysis; simplify conditions when scope becomes difficult to prove.

## Exam-Level Combinations

Solve a cast or pattern problem in five passes:

1. Write the source expression's compile-time type and the target type.
2. Decide whether the compiler permits widening, requires narrowing, or proves the conversion impossible.
3. For a permitted narrowing conversion, compare the actual runtime object with the target.
4. Handle null separately: patterns are false; casts can succeed with null.
5. For a pattern, trace only control-flow paths where the match is definitely true.

Given `Object value = new PaymentCaptured(...)`, `(OrderEvent) value` and `(PaymentCaptured) value` both succeed. `(ShipmentCreated) value` compiles from `Object` but throws at runtime.

Given `if (value instanceof OrderEvent event && event.orderId().startsWith("ORD"))`, `event` is legal in the second operand and true branch. Replacing `&&` with `||` makes its use in the second operand illegal.

Given `if (!(value instanceof OrderEvent event)) throw new IllegalArgumentException();`, `event` is available afterward because every continuing path matched. Without abrupt completion in the true branch, that conclusion would not hold.

Given `Object values = new java.util.ArrayList<String>()`, `values instanceof java.util.List<?> list` is legal. The pattern proves only that `list` is some list; it does not prove its elements are strings.

## Practical Design Tradeoffs

Broad `Object` input is appropriate at reflection, deserialization, plugin, or heterogeneous integration boundaries, but it discards compile-time guarantees. Inside an application, prefer the narrowest useful parameter type.

Pattern matching makes boundary validation concise. Keep subtype branches close to ingestion, then convert data into a stable domain API so casts do not spread through business logic.

Failed casts are usually programming errors when type compatibility should already be known. Do not use caught `ClassCastException` as normal branching; the application includes one only to make runtime failure observable. Use `instanceof` for expected variation.

A growing sequence of subtype checks may indicate that behavior belongs on the hierarchy through overriding. Conversely, forcing subtype-only data into a broad base API can also weaken design. Choose according to what all subtypes can honestly promise.

Generic wildcard tests verify container shape, not element contracts. Validate elements or use typed parsing before exposing a `List<String>` to trusted code.

## Exam Traps

- Widening reference conversion is usually implicit; narrowing usually needs a cast.
- A cast changes the reference view, not the object or its identity.
- Compile-time cast acceptance does not guarantee runtime success.
- Incompatible narrowing throws `ClassCastException`, not `NullPointerException`.
- `instanceof` returns false for null; a reference cast of null succeeds.
- Pattern variables exist only where control flow proves a successful match.
- A left-side pattern is available on the right of `&&`, not generally `||`.
- An abrupt false path can make a pattern variable available after an `if`.
- Unrelated final classes can make a cast or `instanceof` test fail at compile time.
- `List<String>` is not reifiable for `instanceof`; `List<?>` is.

## Quiz

1. What does a successful reference cast change?

   - [ ] A. The object's runtime class
   - [ ] B. The fields stored in the object
   - [ ] C. The reference type view used by the expression
   - [ ] D. The constructor that originally ran

<details>
<summary>Show answer</summary>

C. A cast produces another typed view of the same object and does not transform it.

[Read more](#reference-conversion-mechanics)

</details>

<br>

2. Which conversion is normally implicit?

   - [ ] A. `Object` to `ShipmentCreated`
   - [ ] B. `OrderEvent` to `PaymentCaptured`
   - [ ] C. `ShipmentCreated` to `OrderEvent`
   - [ ] D. `String` to `OrderEvent`

<details>
<summary>Show answer</summary>

C. Moving from a subtype to its superclass is a widening reference conversion.

[Read more](#reference-conversion-mechanics)

</details>

<br>

3. What exception does an incompatible runtime narrowing cast throw?

   - [ ] A. `IllegalArgumentException`
   - [ ] B. `ClassCastException`
   - [ ] C. `ArrayStoreException`
   - [ ] D. `NullPointerException`

<details>
<summary>Show answer</summary>

B. The runtime object does not satisfy the requested target reference type.

[Read more](#reference-conversion-mechanics)

</details>

<br>

4. What is the result of `null instanceof OrderEvent`?

   - [ ] A. `true`
   - [ ] B. `false`
   - [ ] C. `null`
   - [ ] D. `NullPointerException`

<details>
<summary>Show answer</summary>

B. `instanceof` safely returns false for null.

[Read more](#boundary-and-failure-cases)

</details>

<br>

5. What happens when `(ShipmentCreated) null` is evaluated?

   - [ ] A. It throws `ClassCastException`.
   - [ ] B. It throws `NullPointerException`.
   - [ ] C. It produces a null `ShipmentCreated` reference.
   - [ ] D. It constructs an empty shipment.

<details>
<summary>Show answer</summary>

C. Casting null to a reference type succeeds; dereferencing it later can fail.

[Read more](#boundary-and-failure-cases)

</details>

<br>

6. Where is `event` available in `value instanceof OrderEvent event && event.orderId() != null`?

   - [ ] A. Nowhere
   - [ ] B. On the right side of `&&` and the true path
   - [ ] C. Only before the `instanceof`
   - [ ] D. On every path after the expression

<details>
<summary>Show answer</summary>

B. The right operand runs only after the left pattern succeeds.

[Read more](#instanceof-and-pattern-mechanics)

</details>

<br>

7. Why is a pattern variable not generally available on the right of `||`?

   - [ ] A. `||` accepts only primitive variables.
   - [ ] B. The right operand runs when the left pattern may have failed.
   - [ ] C. Pattern variables are always final.
   - [ ] D. `instanceof` cannot appear with `||`.

<details>
<summary>Show answer</summary>

B. Execution of the right operand does not prove the left-side match succeeded.

[Read more](#instanceof-and-pattern-mechanics)

</details>

<br>

8. Which generic type test is legal?

   - [ ] A. `value instanceof List<String>`
   - [ ] B. `value instanceof List<Integer>`
   - [ ] C. `value instanceof List<?>`
   - [ ] D. `value instanceof List<int>`

<details>
<summary>Show answer</summary>

C. `List<?>` is reifiable; concrete generic arguments are erased and cannot be tested.

[Read more](#boundary-and-failure-cases)

</details>

<br>

9. When can a pattern variable remain in scope after a negated `if` test?

   - [ ] A. When the matching path returns or throws
   - [ ] B. Whenever the variable name is short
   - [ ] C. Only in a static method
   - [ ] D. Never

<details>
<summary>Show answer</summary>

A. If the nonmatching path completes abruptly, every continuing path has matched.

[Read more](#instanceof-and-pattern-mechanics)

</details>

<br>

10. Why can a cast between unrelated final classes be rejected at compile time?

   - [ ] A. Final objects cannot be referenced.
   - [ ] B. Neither class can have a common subclass value satisfying both types.
   - [ ] C. All casts require interfaces.
   - [ ] D. Final classes erase runtime type data.

<details>
<summary>Show answer</summary>

B. Finality can let the compiler prove that no runtime object could make the conversion succeed.

[Read more](#boundary-and-failure-cases)

</details>

## Debugging

For a failed cast, write the expression's declared type, target type, and runtime class separately. First explain why compilation allowed the conversion, then explain why this object failed. Inspect the earliest assignment that widened the reference and lost subtype visibility.

For pattern-variable scope errors, draw true and false paths through each `&&`, `||`, negation, return, and throw. Mark the variable only on paths where the match is definitely true. Simplify nested boolean expressions into early returns when the proof is hard to read.

For generic test errors, ask whether the target retains its type information at runtime. Replace a non-reifiable parameterization with a legal shape test such as `List<?>`, then validate each element before narrowing its use.

## Practice Lab

**Challenge:** Add `ReturnRequested.java` and extend event intake with safe subtype handling and generic boundary validation.

1. Create the new concrete `OrderEvent` subtype with a nonblank reason.
2. Add a pattern branch in `OrderEventInspector` that prints its subtype-specific reason.
3. Add a helper receiving `Object` that accepts `List<?>`, rejects non-lists, and inspects every element as an event.
4. Attempt `instanceof List<OrderEvent>` in your notes, record the compiler error, and replace it with the reifiable wildcard test.
5. Demonstrate a successful explicit cast from `Object` to `ReturnRequested`.
6. Demonstrate that casting null succeeds but dereferencing the result fails; catch and label the `NullPointerException` separately from `ClassCastException`.
7. Write one impossible direct test between unrelated final classes, record the compiler error, and remove it.
8. Use a negated pattern plus early return so the event variable remains available afterward.

**Deliverable:** The existing order-event intake plus return-event and list-boundary behavior, with successful patterns, rejected inputs, a safe cast, null handling, and one documented compile-time impossibility.

**Requirements:** Use ordinary classes, reference casts, and `instanceof` type patterns; do not introduce records, sealed types, record patterns, or pattern `switch`. Write exact output first, compile all Unit 14 files after each change, and label each conversion as widening, compile-time rejection, or runtime-checked narrowing.