[Index](../README.md)

# Inheritance and Polymorphism

## Goal

Class inheritance lets a specialized class reuse and refine a superclass. Polymorphism lets one superclass reference invoke behavior selected from the object's runtime class. This unit develops concrete inheritance, constructor chaining, overriding, dynamic dispatch, hiding, upcasting, downcasting, and pattern matching through order fulfillment.

## First Mental Model

Every reference expression has a compile-time type, and every non-null object has a runtime class. The compiler uses the reference type to decide which members are available. At runtime, Java selects an overridden instance method from the object's actual class.

`FulfillmentMethod delivery = new StandardDelivery(...)` therefore exposes the `FulfillmentMethod` API while retaining a `StandardDelivery` object. Calling `delivery.summary()` enters inherited code, but calls from that method to `route()` and `feeCents()` dispatch to `StandardDelivery` overrides.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| superclass | The class directly or indirectly extended by another class. |
| subclass | A class that extends another class. |
| inheritance | Acquiring accessible members and type compatibility from a superclass. |
| is-a relationship | A valid substitutability statement, such as a standard delivery is a fulfillment method. |
| override | A subclass instance method replacing inherited runtime behavior. |
| dynamic dispatch | Runtime selection of the most specific overriding instance method. |
| polymorphism | Using a general reference type for objects with specialized behavior. |
| upcast | A widening reference conversion from subtype to supertype. |
| downcast | An explicit narrowing conversion from supertype reference to subtype reference. |
| hiding | Compile-time selection of a same-named static method or field rather than overriding. |
| covariant return | An overriding return type that is a subtype of the original reference return type. |
| pattern variable | A variable introduced by a successful pattern-matching `instanceof`. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac FulfillmentMethod.java StandardDelivery.java LockerPickup.java FulfillmentPolymorphismApplication.java
java FulfillmentPolymorphismApplication
```

Expected output:

```text
ORD-120 | distribution center -> doorstep | fee 799 cents
FulfillmentMethod -> StandardDelivery
ORD-121 | distribution center -> locker L-17 | fee 0 cents
FulfillmentMethod -> LockerPickup
Tracking: TRK-8842
Channels: general fulfillment / carrier network
Rejected cast: pickup is not a StandardDelivery
```

`FulfillmentMethod` supplies common state and behavior. `StandardDelivery` and `LockerPickup` specialize routes, fees, and data. The application stores both objects through superclass references.

## Reading the Example

Trace construction, compilation, and runtime selection separately:

1. `new StandardDelivery(...)` allocates one subclass object. Its constructor must invoke `super(orderId)` first, so the superclass validates and initializes the inherited portion before subclass assignments run.
2. The superclass field initializer starts the trace with `FulfillmentMethod`. After returning from `super`, the subclass constructor assigns `trackingCode` and appends `StandardDelivery`.
3. The resulting reference is widened to `FulfillmentMethod`. This safe upcast is implicit because every `StandardDelivery` is a `FulfillmentMethod`.
4. `delivery.summary()` is inherited. Inside it, calls to `route()` and `feeCents()` use dynamic dispatch, producing the delivery overrides despite the variable's superclass type.
5. `LockerPickup` repeats the superclass-first construction chain. It overrides only `route()`, so `feeCents()` inherits the superclass result `0`.
6. The pattern `delivery instanceof StandardDelivery standardDelivery` succeeds, creates a scoped subtype variable, and permits `trackingCode()` without a separate cast.
7. Static `channel()` methods are hidden, not overridden. Calling them through explicit class names shows compile-time selection.
8. Casting the locker object to `StandardDelivery` compiles because sibling runtime values could reach the superclass reference, but this actual object is incompatible, so the JVM throws `ClassCastException`.

## Inheritance Mechanics

Every class except `Object` has one direct superclass. A class uses `extends` for one class only. If no superclass is written, `Object` is the direct superclass. Java does not support multiple class inheritance.

A subclass object contains superclass state as part of the same object; construction does not create a separate superclass object. Superclass initialization and constructor work complete before subclass instance initialization and constructor work. A constructor invokes `this(...)` or `super(...)` first, explicitly or implicitly. Constructors are not inherited or overridden.

Accessible superclass instance members are inherited. Private members are not directly accessible in subclass source, though superclass methods still operate on private superclass state. Package-private members are inherited only where package access permits them. Unit 11's access matrix still applies.

`super.member` selects an accessible member from the immediate superclass view. `StandardDelivery.route()` calls `super.route()` to reuse the general route before appending its specialization. `super` cannot be used from a static context and is not a standalone object reference that can be assigned to a variable.

A class declared `final` cannot be extended. A method declared `final` can be inherited but not overridden. This example makes concrete leaf classes final while leaving `FulfillmentMethod` extensible.

## Overriding and Dispatch

An overriding method has the same name and parameter types as an inherited instance method. `@Override` asks the compiler to verify that relationship and catches misspellings or wrong parameter lists.

An override must return the same type, a compatible primitive type exactly, or a covariant subtype for reference returns. It cannot reduce access. It cannot declare broader checked exceptions than the inherited method, although it may declare narrower checked exceptions or unchecked exceptions.

Private methods are not overridden because they are not inherited. A same-named subclass method is independent. Static methods are hidden, not overridden. A static method cannot hide an instance method with the same signature, nor can an instance method override a static one.

Dynamic dispatch applies to overridden instance methods. It does not apply to fields, static methods, constructors, private methods, or overload selection. Overloading is chosen at compile time from argument and reference types; overriding is chosen at runtime after a signature has been selected.

Inside a superclass method, calling an overridable method still dispatches to the subclass. That makes `summary()` reusable, but calling overridable methods from constructors is dangerous because subclass fields may not yet be initialized.

## References, Casts, and Patterns

Upcasting is implicit and does not change the object. It narrows the operations visible through the variable to those known by the superclass type. A cast does not transform an object either; it asks the compiler and JVM to treat the same reference as another compatible type.

Downcasting usually requires explicit syntax. The compiler rejects casts between provably unrelated final classes. For casts that could succeed, the JVM checks the runtime object and throws `ClassCastException` on incompatibility. Casting `null` succeeds and produces `null`; dereferencing it later still throws `NullPointerException`.

`instanceof` returns false for `null` and can guard a cast. Pattern matching combines the test, cast, and local variable. The pattern variable exists only where the compiler proves the pattern matched, such as the true branch of the example's `if`.

## Compare Selection Rules

| Operation | Selection time | Main type used | Polymorphic? |
| --- | --- | --- | --- |
| Overridden instance method | Runtime | Object runtime class | Yes |
| Overloaded method signature | Compile time | Reference and argument types | No |
| Static method | Compile time | Qualifying reference or class type | No |
| Field | Compile time | Qualifying reference type | No |
| Constructor | Compile time, then chained at runtime | Argument types and class named after `new` | No |

| Conversion | Syntax | Runtime check | Example |
| --- | --- | --- | --- |
| Upcast | Usually implicit | No | `FulfillmentMethod method = new LockerPickup(...);` |
| Guarded downcast | Pattern or explicit cast | Yes | `method instanceof LockerPickup pickup` |
| Unguarded downcast | Explicit cast | Yes | `(StandardDelivery) method` |
| Cast of `null` | Explicit when narrowing | Succeeds | `(StandardDelivery) null` |

## Boundary and Failure Cases

Inheritance should model substitutability, not merely code reuse. If subclass objects cannot honor superclass expectations, polymorphic callers become fragile. Prefer composition when one object only uses another service or when behavior must vary independently.

Field hiding can place two same-named fields in one object. Selection follows the reference's compile-time type, making results differ from method dispatch. Keep fields private and expose polymorphic methods instead of relying on hidden fields.

Static hiding is similarly non-polymorphic. `FulfillmentMethod.channel()` and `StandardDelivery.channel()` are intentionally qualified by class names. Calling static methods through variables is legal but obscures compile-time selection and may produce warnings.

An override cannot weaken `public` to `protected` or package-private. A subclass may widen access. Cross-package package-private methods are not inherited for overriding purposes, so a same-signature method there can be unrelated.

Returning a narrower reference type can be covariant, such as overriding `FulfillmentMethod copy()` with `StandardDelivery copy()`. Primitive returns must match exactly; `int` cannot become `long` in an override.

Constructor dispatch deserves care. The JVM initializes superclass state first, but an overridable method called from a superclass constructor can run subclass code before subclass fields receive explicit values. Avoid such calls in constructors.

Arrays are covariant: a `StandardDelivery[]` can be assigned to `FulfillmentMethod[]`. Storing a `LockerPickup` through that widened array reference compiles but throws `ArrayStoreException` at runtime. Generic collections later avoid this particular runtime hole through invariant type arguments.

## Exam-Level Combinations

Solve polymorphism questions in this order:

1. Use declared reference and argument types to verify access and select a field, static member, or overloaded signature.
2. If the selected member is an overridable instance method, use the runtime object class to choose the implementation.
3. On `super.method()`, select the immediate superclass implementation instead of redispatching that call.
4. For a cast, decide whether it compiles, then whether the actual runtime value passes the check.
5. Track pattern-variable scope only along paths where the match is proven.

Given `FulfillmentMethod method = new StandardDelivery(...)`, `method.route()` calls the override, while `method.channel()` is selected from `FulfillmentMethod` at compile time. Prefer `FulfillmentMethod.channel()` to make that explicit.

Given overloaded `print(FulfillmentMethod)` and `print(StandardDelivery)`, passing a variable declared `FulfillmentMethod` chooses `print(FulfillmentMethod)` even when its runtime object is a delivery. Overload resolution does not use runtime class.

Given `if (method instanceof StandardDelivery delivery)`, `delivery` is available in the true branch. With `if (!(method instanceof StandardDelivery delivery)) return;`, it is available after the `if` because reaching that point proves the pattern succeeded.

Given `FulfillmentMethod[] methods = new StandardDelivery[1]`, assigning a locker compiles from the variable type but fails at runtime because the actual array only accepts `StandardDelivery` values.

## Practical Design Tradeoffs

The hierarchy works because each subtype can provide a route, fee, summary, and construction trace through the superclass contract. Shared summary logic demonstrates the value of polymorphic hooks without duplicating formatting.

The superclass has concrete defaults, including zero fee. Defaults are useful only when they are valid for every subtype that inherits them. If a general fulfillment method cannot meaningfully choose a route or fee, Unit 13's abstract classes can require those decisions.

Inheritance couples subclasses to protected APIs and superclass construction. Keep protected surface area small. `orderId()` and `recordConstruction()` expose focused behavior rather than protected fields, preserving superclass control of representation.

Subtype checks can be appropriate at system boundaries where subtype-specific data is needed, such as obtaining a tracking code. A growing chain of `instanceof` branches usually signals missing polymorphic behavior or a separate visitor-style operation.

Static method hiding is shown for language mechanics, not recommended for varying business behavior. Use overridden instance methods when behavior should follow runtime type.

## Exam Traps

- A class extends one class; every class ultimately extends `Object`.
- Constructors chain but are not inherited or overridden.
- `super(...)` or `this(...)` must be the first constructor statement.
- Private methods are not overridden; static methods are hidden.
- Overridden instance methods use runtime class; fields and static methods use compile-time type.
- An override cannot reduce access or broaden checked exceptions.
- Reference returns may be covariant; primitive returns must match exactly.
- Upcasting is safe and usually implicit; downcasting can throw `ClassCastException`.
- `instanceof` is false for `null`; casting `null` can succeed.
- Calling overridable methods from constructors can observe incomplete subclass state.

## Quiz

1. A variable declared `FulfillmentMethod` refers to a `StandardDelivery`. Which `route()` runs?

   - [ ] A. Only `FulfillmentMethod.route()`
   - [ ] B. `StandardDelivery.route()`
   - [ ] C. Both independently
   - [ ] D. Compilation fails

<details>
<summary>Show answer</summary>

B. Dynamic dispatch selects the most specific override from the runtime class.

[Read more](#overriding-and-dispatch)

</details>

<br>

2. What is true about subclass construction?

   - [ ] A. Subclass fields initialize before superclass construction.
   - [ ] B. A separate superclass object is allocated.
   - [ ] C. Superclass construction completes before subclass initialization.
   - [ ] D. Constructors are inherited.

<details>
<summary>Show answer</summary>

C. The superclass portion of the one subclass object is initialized first.

[Read more](#inheritance-mechanics)

</details>

<br>

3. Choose two. A valid overriding method may:

   - [ ] A. Widen access from protected to public
   - [ ] B. Return a covariant reference type
   - [ ] C. Broaden a checked exception
   - [ ] D. Override a final method

<details>
<summary>Show answer</summary>

A and B. An override may widen access and narrow a reference return type, but cannot broaden checked exceptions or override final behavior.

[Read more](#overriding-and-dispatch)

</details>

<br>

4. How is a same-signature static method in a subclass related to the superclass static method?

   - [ ] A. It overrides it.
   - [ ] B. It overloads it.
   - [ ] C. It hides it.
   - [ ] D. It makes both abstract.

<details>
<summary>Show answer</summary>

C. Static methods are selected by compile-time type and can be hidden, not overridden.

[Read more](#overriding-and-dispatch)

</details>

<br>

5. What does an upcast do to the underlying object?

   - [ ] A. Converts it into a superclass object
   - [ ] B. Removes subclass fields
   - [ ] C. Leaves it unchanged while narrowing visible operations
   - [ ] D. Clones it

<details>
<summary>Show answer</summary>

C. Only the reference view changes; the runtime object remains the subtype.

[Read more](#references-casts-and-patterns)

</details>

<br>

6. What happens when `(StandardDelivery) pickup` is evaluated while `pickup` refers to a `LockerPickup`?

   - [ ] A. It returns null.
   - [ ] B. It creates a delivery.
   - [ ] C. It throws `ClassCastException`.
   - [ ] D. It invokes both constructors.

<details>
<summary>Show answer</summary>

C. The cast is runtime-checked and the locker object is not a delivery.

[Read more](#references-casts-and-patterns)

</details>

<br>

7. What does `value instanceof StandardDelivery delivery` do when `value` is null?

   - [ ] A. Matches and binds null
   - [ ] B. Returns false and does not enter the matching path
   - [ ] C. Throws `NullPointerException`
   - [ ] D. Fails to compile

<details>
<summary>Show answer</summary>

B. Type-test `instanceof` returns false for null.

[Read more](#references-casts-and-patterns)

</details>

<br>

8. An inherited method calls another overridable instance method on `this`. Which implementation is selected?

   - [ ] A. Always the method in the same source file
   - [ ] B. The runtime object's most specific override
   - [ ] C. Always `Object`'s method
   - [ ] D. The static method with that name

<details>
<summary>Show answer</summary>

B. Dynamic dispatch still applies inside inherited instance behavior.

[Read more](#overriding-and-dispatch)

</details>

<br>

9. Why is calling overridable methods from a superclass constructor risky?

   - [ ] A. Methods cannot run during construction.
   - [ ] B. Dispatch may enter subclass code before subclass fields initialize.
   - [ ] C. It creates a second object.
   - [ ] D. It always causes recursive construction.

<details>
<summary>Show answer</summary>

B. Runtime dispatch can reach an override while subclass state still has default values.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. A `StandardDelivery[]` is assigned to `FulfillmentMethod[]`. What happens when a locker is stored through the widened reference?

   - [ ] A. It succeeds because both share a superclass.
   - [ ] B. Compilation fails at the assignment to the array variable.
   - [ ] C. The store compiles but throws `ArrayStoreException`.
   - [ ] D. The locker becomes a delivery.

<details>
<summary>Show answer</summary>

C. Arrays are covariant, but the JVM protects the actual component type at each store.

[Read more](#boundary-and-failure-cases)

</details>

## Debugging

For surprising member selection, write the reference's declared type above the variable and the object's runtime class beside the object. Use declared types for access, overloads, fields, and static methods. Use runtime class only for an already selected overridable instance method.

For constructor failures, trace `this(...)` and `super(...)` first, then superclass fields and constructor body, followed by subclass fields and body. Look for overridable calls that reach subclass state too early.

For casts, answer two questions separately: can these types overlap according to the compiler, and does this actual object satisfy the target type at runtime? Replace speculative casts with a pattern-matching `instanceof` when absence of the subtype is expected.

## Practice Lab

**Challenge:** Add `ExpressDelivery.java` as another concrete fulfillment subtype and demonstrate polymorphic batch processing.

1. Extend `FulfillmentMethod`, call `super(orderId)`, and record the subclass construction step.
2. Override `route()` and `feeCents()`; use `super.route()` as part of the route.
3. Add one express-specific deadline query without exposing fields.
4. Store standard delivery, locker pickup, and express delivery in a `FulfillmentMethod[]`.
5. Loop over the array and call only superclass methods to prove dynamic dispatch.
6. Use one pattern match to print the express-specific deadline.
7. Add an overloaded helper receiving both `FulfillmentMethod` and `ExpressDelivery`; predict selection from a superclass-typed variable before running.
8. Attempt one incompatible downcast, catch `ClassCastException`, and explain why compilation still allowed the cast.

**Deliverable:** The existing fulfillment hierarchy plus `ExpressDelivery.java`, with constructor traces, polymorphic summaries, subtype-specific pattern access, overload selection, and rejected casting.

**Requirements:** Keep all classes concrete and solve the exercise with inheritance and overriding. Write expected output first, compile all Unit 12 files after each change, and label every selected method as compile-time or runtime selection.