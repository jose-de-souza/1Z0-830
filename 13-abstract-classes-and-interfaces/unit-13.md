[Index](../README.md)

# Abstract Classes and Interfaces

## Goal

Abstract classes share state and partial implementation among related classes. Interfaces define capabilities that related or unrelated classes can fulfill. This unit develops abstract members, interface members, implementation obligations, multiple interface inheritance, default methods, private helpers, static methods, and conflict resolution through payment processing.

## First Mental Model

An abstract class is an intentionally incomplete class. It may own fields, constructors, and concrete behavior, but direct construction is forbidden. A concrete subclass completes every inherited abstract obligation.

An interface is a type contract. A class extends one class but can implement multiple interfaces, so one `CardPayment` object can be a `PaymentTransaction`, a `Payable`, and an `Auditable` at the same time. Each reference type exposes a different view of the same object.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| abstract class | A class declared `abstract` that cannot be directly instantiated. |
| abstract method | An instance method declaration without a body that concrete subclasses must implement. |
| concrete class | A non-abstract class that supplies all inherited abstract behavior. |
| interface | A reference type defining a capability contract and permitted shared behavior. |
| implementation | A class's fulfillment of an interface contract. |
| default method | An interface instance method with a body, declared with `default`. |
| interface static method | A method belonging to the interface itself and not inherited by implementers. |
| private interface method | Shared implementation usable only inside its interface. |
| functional interface | An interface with exactly one abstract method after inherited methods are considered. |
| conflict resolution | A class override choosing behavior when inherited defaults are incompatible. |
| contract | The callable behavior promised by a type. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac Payable.java Auditable.java PaymentTransaction.java CardPayment.java GiftCardPayment.java PaymentAbstractionApplication.java
java PaymentAbstractionApplication
```

Expected output:

```text
pay-130 | card **** 4242 | 15999 cents
pay-131 | gift card GIFT-7A | 3500 cents
PAY-130 paid 15999 cents
PAYMENT:pay-130
```

`PaymentTransaction` owns shared payment state, `Payable` and `Auditable` define independent capabilities, and the two concrete payment classes complete the required payment-method behavior.

## Reading the Example

Trace obligations and dispatch in order:

1. `PaymentTransaction` is abstract, so the application cannot construct it directly. It can declare variables of that type.
2. Constructing `CardPayment` first invokes the protected abstract-class constructor. That constructor validates the reference and calls `Payable.requirePositiveAmount` through the interface name.
3. `PaymentTransaction` implements the abstract interface methods `reference()` and `amountCents()` and supplies `auditCategory()`. Their `final` modifier prevents concrete payment classes from changing shared identity and amount behavior.
4. `paymentMethod()` remains abstract. `CardPayment` completes it with masked-card behavior, while `GiftCardPayment` completes it with gift-card behavior.
5. Calling inherited `summary()` dynamically invokes each concrete `paymentMethod()`.
6. Assigning the card to `Payable` exposes payment behavior, including inherited default `receiptLine()`. That default calls private interface helpers to normalize the reference and format cents.
7. Assigning the same card to `Auditable` exposes default `auditEntry()`, which calls methods implemented by the abstract class.
8. No cast is needed for these widening assignments. Unit 14 develops narrowing casts and `instanceof` patterns.

## Abstract-Class Mechanics

An abstract class uses the `abstract` modifier. It can declare constructors, fields, initializer blocks, concrete methods, static methods, final methods, and abstract methods. It may have no abstract methods at all when direct construction should still be prohibited.

An abstract method has no body and ends with a semicolon. It cannot be `private`, `static`, or `final`, because a concrete subtype must be able to override it. An abstract method may be `public`, `protected`, or package-private when access permits implementation.

A concrete subclass must implement every accessible inherited abstract method or inherit a concrete implementation. Otherwise, that subclass must also be declared abstract. Signatures, covariant returns, access, and checked-exception rules follow normal overriding rules.

Abstract classes have constructors even though they cannot be directly instantiated. A subclass constructor invokes one to initialize the superclass portion of the subclass object. `PaymentTransaction` uses a protected constructor because construction belongs to subclasses.

An abstract class can implement an interface without completing all its methods. It may leave obligations abstract for concrete subclasses. In this example, the base class completes most interface behavior and deliberately leaves `paymentMethod()` for specialized classes.

## Interface Mechanics

An interface declaration can extend one or more interfaces. A class uses `implements` for one or more interfaces while extending at most one class. Interfaces do not extend classes and are not instantiated directly.

An interface field is implicitly `public static final` and must have an initializer. It belongs to the interface, not each implementing object. Interface constants can create the same inlining concerns as other compile-time constants.

An interface method without a body is implicitly `public abstract`; writing those modifiers is optional. An implementing method must therefore be public. `protected` or package-private implementation would reduce access and fail compilation.

A default method is implicitly public and provides inherited instance behavior. It cannot be `static`, `final`, or `abstract`. Implementing classes inherit it unless a class method or more specific interface method wins, or a conflict requires an override.

A static interface method belongs to the interface and must be called with the interface name, as in `Payable.requirePositiveAmount(...)`. It is not inherited by implementing classes or subinterfaces.

Private interface methods can be instance or static and must have bodies. They let default and static methods share implementation without publishing helpers. They are not inherited and cannot be called by implementing classes. `normalizedReference()` is private instance behavior; `formatCents()` is private static behavior.

## Conflict and Inheritance Rules

When class and interface behavior meet, a concrete class method wins over an interface default. A default from a more specific subinterface wins over an inherited default from its parent interface.

If two unrelated interfaces provide override-equivalent defaults, the implementing class must override the method. It may invoke a chosen default with `InterfaceName.super.method()`. That syntax names a direct superinterface and is permitted only from instance context.

Two interfaces can declare the same abstract method compatibly; one implementation can satisfy both. Incompatible return types can make the combined implementation impossible. Static methods with the same name do not conflict because they are not inherited.

An interface can redeclare an `Object` public instance method such as `toString()` abstractly, but it cannot provide a default method override-equivalent to a public `Object` method. Class behavior remains dominant.

An interface with exactly one abstract method is functional even when it has many default, static, or private methods. Methods matching public `Object` methods do not count toward the single abstract-method total. Lambda expressions are developed in Unit 23.

## Compare Abstraction Tools

| Capability | Abstract class | Interface |
| --- | --- | --- |
| Direct construction | No | No |
| Instance fields | Yes | No; fields are constants |
| Constructors | Yes | No |
| Abstract instance methods | Yes | Yes, implicitly public |
| Concrete instance methods | Yes | Default and private methods |
| Static methods | Yes | Yes, not inherited |
| Number a class can use directly | Extend one | Implement many |

| Interface method form | Implicit access | Inherited by class? | Requires body? |
| --- | --- | --- | --- |
| `long amountCents();` | `public abstract` | Contract is inherited | No |
| `default String receiptLine() { ... }` | `public` | Yes | Yes |
| `static long requirePositiveAmount(...)` | `public` unless private | No | Yes |
| `private String normalizedReference() { ... }` | `private` | No | Yes |

## Boundary and Failure Cases

`new PaymentTransaction(...)` fails because abstract classes cannot be directly instantiated. A reference, parameter, array, or static member may still use an abstract class or interface type.

If `CardPayment.paymentMethod()` is removed, the class must become abstract or compilation fails. Declaring the method with the wrong parameter list creates an overload rather than satisfying the obligation; `@Override` catches that error.

An interface abstract method is public even when no modifier is written. Implementing it with default access is a common compiler error. The inherited contract cannot be weakened.

Interface fields are constants, not per-object mutable state. Storing payment balance or status in an interface field would create shared static state and cannot support instance-specific updates.

Adding a new abstract interface method breaks existing concrete implementers. Adding a default can evolve behavior compatibly, but a default may create a conflict for classes already implementing another interface with the same signature.

Defaults should express behavior valid for every implementer. `receiptLine()` relies only on the `Payable` contract. If formatting needed fields unique to `PaymentTransaction`, it would not belong in the general interface.

An abstract constructor calling an overridable method can dispatch into concrete subclass code before subclass fields initialize. The same construction warning from Unit 12 applies; constructors should establish base state without invoking abstract hooks.

## Exam-Level Combinations

Analyze an abstraction declaration in five passes:

1. Classify it as a class, abstract class, or interface and list allowed member forms.
2. Expand implicit interface modifiers: fields are public static final; bodyless methods are public abstract.
3. Collect every abstract obligation inherited by the candidate concrete class.
4. Apply override compatibility and default-resolution precedence.
5. If defaults remain ambiguous, require an explicit class override.

Given `interface A { default String label() { return "A"; } }` and unrelated `B` with the same default, `class C implements A, B` fails until `C` overrides `label()`. Its body can return `A.super.label()`.

Given `interface Parent` with a default and `interface Child extends Parent` overriding that default, a class implementing both inherits `Child`'s more specific behavior without conflict.

Given an abstract superclass method and an interface default with the same signature, the abstract class declaration takes precedence over the default. A concrete subclass must implement the method; the interface default does not rescue it.

Given two interfaces declaring `Number value()` and `Integer value()`, a class can implement one `Integer value()` because the return is covariant for both contracts. Unrelated return types cannot be reconciled.

## Practical Design Tradeoffs

Use an abstract class when related implementations share identity, state, construction rules, and protected implementation. `PaymentTransaction` centralizes immutable payment data and validation.

Use an interface when consumers need a capability independent of one hierarchy. A future invoice or refund could be `Payable` or `Auditable` without extending `PaymentTransaction`.

Default methods help evolve behavior derived entirely from the contract. Keep them small and avoid hidden mutable state. Complex workflows usually belong in services where dependencies and failures are explicit.

An abstract base class creates stronger coupling than an interface because subclasses inherit construction and implementation decisions. Favor the smallest protected surface and final base operations where variation would violate invariants.

Multiple small interfaces can make roles precise, but excessive capability fragmentation burdens callers and implementers. Split interfaces around real consumer needs, not one method per file as a mechanical rule.

## Exam Traps

- An abstract class may have constructors, fields, concrete methods, or no abstract methods.
- An abstract method cannot be private, static, or final.
- A concrete class must complete every inherited abstract obligation.
- Interface fields are implicitly public static final and require initializers.
- Bodyless interface methods are implicitly public abstract.
- Default methods are public instance methods and are inherited.
- Static and private interface methods have bodies and are not inherited.
- A concrete class method wins over an interface default.
- Unrelated override-equivalent defaults require a class override.
- A class extends one class but can implement multiple interfaces.

## Quiz

1. Which statement about an abstract class is true?

   - [ ] A. It cannot declare constructors.
   - [ ] B. It must declare an abstract method.
   - [ ] C. It cannot be directly instantiated.
   - [ ] D. It can contain only protected members.

<details>
<summary>Show answer</summary>

C. An abstract class cannot be directly constructed, even when it has no abstract methods.

[Read more](#abstract-class-mechanics)

</details>

<br>

2. Choose two. An abstract class may declare:

   - [ ] A. Instance fields
   - [ ] B. Constructors
   - [ ] C. Direct instances created with `new`
   - [ ] D. Private abstract methods

<details>
<summary>Show answer</summary>

A and B. Abstract classes can own state and initialize the superclass portion of subclass objects.

[Read more](#abstract-class-mechanics)

</details>

<br>

3. What modifiers are implicit on `long amountCents();` inside an interface?

   - [ ] A. `private static`
   - [ ] B. `protected final`
   - [ ] C. `public abstract`
   - [ ] D. package-private abstract

<details>
<summary>Show answer</summary>

C. A bodyless interface instance method is public and abstract unless another permitted form is written.

[Read more](#interface-mechanics)

</details>

<br>

4. How must an interface static method normally be invoked from another type?

   - [ ] A. Through any implementing object
   - [ ] B. Through an implementing class name
   - [ ] C. Through the interface name
   - [ ] D. Through `super`

<details>
<summary>Show answer</summary>

C. Static interface methods belong to the interface and are not inherited by implementers.

[Read more](#interface-mechanics)

</details>

<br>

5. Which interface member can a default method call but an implementing class cannot inherit?

   - [ ] A. A private interface helper
   - [ ] B. An abstract method
   - [ ] C. Another default method
   - [ ] D. A public constant

<details>
<summary>Show answer</summary>

A. Private interface methods share internal implementation without joining the public contract.

[Read more](#interface-mechanics)

</details>

<br>

6. Two unrelated interfaces provide the same default method signature. What must a class implementing both normally do?

   - [ ] A. Inherit both in call order.
   - [ ] B. Override the method to resolve the conflict.
   - [ ] C. Become final.
   - [ ] D. Convert both methods to static automatically.

<details>
<summary>Show answer</summary>

B. Neither unrelated default is more specific, so the class must choose behavior explicitly.

[Read more](#conflict-and-inheritance-rules)

</details>

<br>

7. A superclass supplies a concrete method and an interface supplies an override-equivalent default. Which wins?

   - [ ] A. The interface default
   - [ ] B. The concrete class method
   - [ ] C. Whichever source file compiles first
   - [ ] D. Compilation always fails

<details>
<summary>Show answer</summary>

B. Concrete class hierarchy behavior takes precedence over an interface default.

[Read more](#conflict-and-inheritance-rules)

</details>

<br>

8. An interface field `int LIMIT = 10;` implicitly has which modifiers?

   - [ ] A. `private final`
   - [ ] B. `public static final`
   - [ ] C. `protected static`
   - [ ] D. `public volatile`

<details>
<summary>Show answer</summary>

B. Interface fields are public static final constants and must be initialized.

[Read more](#interface-mechanics)

</details>

<br>

9. What happens if a concrete class fails to implement one inherited abstract method?

   - [ ] A. The method returns a default value.
   - [ ] B. The JVM creates the method at runtime.
   - [ ] C. Compilation fails unless the class is abstract.
   - [ ] D. The interface default constructor handles it.

<details>
<summary>Show answer</summary>

C. Only an abstract class may leave an abstract obligation incomplete.

[Read more](#abstract-class-mechanics)

</details>

<br>

10. Which design best fits a capability needed by unrelated classes?

   - [ ] A. One shared concrete superclass solely for that capability
   - [ ] B. An interface expressing the consumer-facing contract
   - [ ] C. A public mutable static field
   - [ ] D. A private constructor in every class

<details>
<summary>Show answer</summary>

B. Interfaces allow unrelated class hierarchies to promise the same capability.

[Read more](#practical-design-tradeoffs)

</details>

## Debugging

For an incomplete concrete class, list abstract methods from its superclass and every interface. Expand implicit public access, compare parameter and return types exactly, and use `@Override` to detect accidental overloads. Check that implementation access is not narrower.

For a default-method conflict, identify concrete superclass methods first, then the most specific interface, then unrelated defaults. Add one explicit override when precedence does not choose a winner, and call `InterfaceName.super.method()` only when a direct superinterface default is needed.

For an inaccessible helper, classify it as inherited instance behavior, interface static behavior, or private interface implementation. Invoke static methods through the interface name and keep private helpers inside default or static interface code.

## Practice Lab

**Challenge:** Add refund processing as an independent capability without duplicating payment state.

1. Add `Refundable.java` with an abstract `refundableCents()` method and a default method formatting a refund policy line.
2. Use a private interface helper in that default and a static method validating refund amounts.
3. Make `CardPayment` implement `Refundable` while `GiftCardPayment` remains only payable and auditable.
4. Add `BankTransferPayment.java` as another concrete `PaymentTransaction` subtype.
5. Add two unrelated interfaces with the same default status method, implement both on the bank transfer, and resolve the conflict explicitly.
6. Call one chosen default with `InterfaceName.super.method()` inside the override.
7. Process all payments through `Payable` references and refundable payments through `Refundable` references without downcasts.
8. Explain why refund capability belongs in an interface while reference and amount state remain in the abstract class.

**Deliverable:** The existing payment feature plus refund and bank-transfer types, demonstrating abstract completion, multiple capabilities, private helpers, static validation, and default conflict resolution.

**Requirements:** Solve the exercise through abstract members, interface contracts, overriding, and dynamic dispatch without casting or `instanceof`. Write expected output first, compile all Unit 13 files after each change, and identify whether each invoked method comes from a class, abstract base, or interface.