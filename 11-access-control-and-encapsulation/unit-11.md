[Index](../README.md)

# Access Control and Encapsulation

## Goal

Access control determines which code may name or invoke a Java declaration. Encapsulation uses those boundaries to protect object invariants and hide implementation decisions. This unit develops both ideas through inventory operations split between an inventory package and a storefront package.

## First Mental Model

Ask two separate questions. First, may the current code access this type or member? Java answers from the declaration's modifier, package location, subclass relationship, and sometimes the receiver expression. Second, should callers be allowed to perform this operation? Encapsulation answers by exposing only operations that preserve meaningful state.

An `InventoryItem` does not expose its quantity field. A caller requests `reserve`, and the object either performs a valid transition or rejects it without changing stock.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| access control | Compile-time rules governing where declarations can be used. |
| access modifier | `public`, `protected`, or `private`; omission gives package-private access. |
| package-private | Access available only within the same package, declared with no modifier. |
| encapsulation | Hiding representation and exposing deliberate operations. |
| invariant | A condition valid object state must preserve. |
| API | The types and members intentionally available to callers. |
| implementation detail | A declaration callers should not depend on directly. |
| receiver | The expression identifying the object before `.` in an instance-member access. |
| top-level type | A class, interface, enum, or record declared directly in a compilation unit. |
| nested type | A type declared inside another type. |

## Run This Unit Independently

Open this directory and compile into a clean output directory:

```sh
mkdir out
javac --release 21 -d out commerce/inventory/*.java commerce/storefront/*.java
java -cp out commerce.storefront.InventoryAccessApplication
```

Expected output:

```text
KB-21 available: 8
Reserved: 6
KB-21 available: 2
Rejected: insufficient stock for KB-21
KB-21 available: 2
```

`InventoryItem` owns stock, `InventoryRestockService` uses a package-level receiving operation, `InventoryOperations` translates expected rejection into application output, and the storefront application sees only the public boundary.

## Reading the Example

Trace package access and state together:

1. The storefront package imports three `public` inventory types. It cannot import package-private `InventoryAudit`.
2. `new InventoryItem("KB-21", 5)` validates its starting state. The constructor assigns the private fields from inside their declaring class.
3. `restockService.restock(keyboard, 3)` crosses the public package boundary. The service is in `commerce.inventory`, so it may invoke package-private `item.receive(3)`.
4. `receive` validates and changes private `availableQuantity` from inside `InventoryItem`. Package access permits the call; `private` still prevents the service from assigning the field directly.
5. Reserving six succeeds and reduces stock from eight to two.
6. Reserving four fails validation before subtraction. `InventoryOperations` catches the exception and asks package-private `InventoryAudit` to format the message.
7. The final summary proves the failed operation left the invariant unchanged at two.

## Access-Control Mechanics

Java checks member access from the member modifier and the accessibility of its declaring type. A public method inside an inaccessible top-level type does not make that method generally reachable.

`private` grants access within the declaring top-level type's nest, including its nested classes. It does not mean one object only: code inside `InventoryItem` may access private fields of another `InventoryItem` object.

Package-private access is written by omitting a modifier. Every type in the same package can use it, regardless of source file or subdirectory grouping. Packages do not nest for access: `commerce.inventory.internal` is different from `commerce.inventory`.

`protected` grants same-package access plus qualified subclass access outside the package. In another package, subclass code may use an inherited protected instance member through `this`, `super`, or a receiver whose compile-time type is that subclass or its subclass. It may not use an arbitrary superclass reference merely because the accessing code is in a subclass. Unit 12 develops inheritance; this receiver rule is important for exam questions.

`public` is the broadest Java language access, but the declaring type must also be accessible. Modules can further restrict exported packages in modular applications.

A top-level type can be `public` or package-private, not `private` or `protected`. A member type can use all four access levels. At most one public top-level type appears in a source file, and its name must match the file name.

## Encapsulation Mechanics

Encapsulation is not merely adding getters and setters. It places decisions with the object that owns the state. `reserve` expresses a stock transition and prevents negative availability. A public `setAvailableQuantity(int)` would expose storage rather than business intent.

Keep fields private unless a stronger reason exists. Return immutable values or defensive copies when exposing internal mutable objects. Otherwise, a caller can mutate state without passing through validation even though the field itself is private.

Validation should occur before mutation when rejection must leave state unchanged. `reserve` checks both conditions before subtracting. For operations involving several fields, calculate and validate the complete next state before assigning it.

Constructors protect initial invariants; methods protect later transitions. Package-private collaborators can coordinate implementation details without publishing them to unrelated packages. This makes the package a useful encapsulation boundary as well as a naming boundary.

## Compare Access Levels

| Modifier | Same class or nest | Same package | Subclass in another package | Unrelated code in another package |
| --- | --- | --- | --- | --- |
| `private` | Yes | No | No | No |
| package-private | Yes | Yes | No | No |
| `protected` | Yes | Yes | Yes, with receiver restrictions | No |
| `public` | Yes | Yes | Yes | Yes, if declaring type is accessible |

| Inventory declaration | Access level | Design purpose |
| --- | --- | --- |
| `InventoryItem.availableQuantity` | `private` | Prevent direct invalid stock changes |
| `InventoryItem.receive` | package-private | Permit inventory-package restocking only |
| `InventoryAudit` | package-private type | Hide formatting implementation from storefront code |
| `InventoryItem.reserve` | `public` | Expose a validated customer-facing transition |
| `InventoryRestockService.restock` | `public` | Expose deliberate restocking across the package boundary |

## Boundary and Failure Cases

Imports do not grant access. They only let source use a simple name for an already accessible type. A wildcard import does not include subpackages and does not bypass package-private visibility.

Changing a member from public to private breaks callers at compile time. Changing private representation while preserving public behavior can leave callers unaffected. That freedom is a central benefit of encapsulation.

Private fields can still leak through returned mutable references. If a class returns its internal `ArrayList`, callers can add or remove elements directly. Use an immutable snapshot, an unmodifiable view with understood semantics, or focused query operations according to the contract.

A getter can also leak an invalid abstraction even when its return value is immutable. Publishing raw stock and a general setter forces every caller to coordinate rules. `reserve` and `restock` name valid transitions and keep enforcement in one place.

Cross-package `protected` access is narrower than many learners expect. Suppose `PremiumItem extends InventoryItem` in another package and inherits a protected field. Code inside `PremiumItem` can access that field through `this` or a `PremiumItem` reference, but not through a variable declared merely as `InventoryItem`.

Exceptions are part of an API boundary. This example uses `IllegalArgumentException` for invalid commands and translates expected reservation failure in `InventoryOperations`. A production API may use result types or domain exceptions so callers can distinguish causes without parsing text.

Package-private access makes every class in the package a potential collaborator. Large packages weaken that boundary. Organize packages around cohesive responsibilities rather than using package access as unrestricted application-wide sharing.

## Exam-Level Combinations

Resolve an access question in this order:

1. Is the declaring top-level type accessible from the current package?
2. Which modifier appears on the selected member?
3. Is the accessing code in the same top-level nest or package?
4. If relying on cross-package `protected`, is the access inside subclass code and is the receiver type permitted?
5. Only after access succeeds, analyze static versus instance selection and runtime behavior.

Given a public method in a package-private class, unrelated code in another package cannot invoke it because it cannot access the declaring type. Public member access does not widen type access.

Given `protected int stock;` in `Item`, a different-package subclass `SpecialItem` may use `this.stock` and `specialItem.stock` where `specialItem` has compile-time type `SpecialItem`. It may not use `item.stock` where `item` has compile-time type `Item`.

Given two instances of one class, a method on the first can access a private field of the second. Privacy belongs to the class declaration, not to each individual object.

Given `private final List<String> skus`, `final` prevents replacing the field reference after assignment. It does not prevent list mutation or make returning that list safe.

## Practical Design Tradeoffs

The smallest useful public API is easier to evolve. The storefront can reserve and summarize inventory without depending on field layout, audit formatting, or low-level receiving. Those details can change within the package.

Package-private methods support cohesive collaborators and focused package tests, but they couple all package members to the same representation. If unrelated features need `receive`, introduce an explicit public use case rather than widening low-level mutation.

Every wrapper method adds little value when it merely mirrors a field. Prefer behavior that enforces rules, combines changes atomically, or speaks the domain language. Queries remain appropriate when callers genuinely need information.

Encapsulation cannot replace transaction or concurrency control. Two validated reservations can still race over shared stock. Later units develop synchronization and persistence boundaries; the object API remains the place to express the invariant those mechanisms must protect.

## Exam Traps

- No keyword means package-private access; `package` is not a modifier.
- Packages with common prefixes are still distinct packages.
- A member cannot be used when its declaring type is inaccessible.
- Top-level types can be public or package-private, not private or protected.
- Private members are accessible throughout the declaring top-level type's nest.
- One instance's method may access private fields of another instance of the same class.
- Cross-package protected instance access depends on subclass context and receiver type.
- Imports do not grant access or include subpackages.
- A private final collection can still leak mutation through a returned reference.
- Encapsulation exposes valid operations, not automatically one setter per field.

## Quiz

1. How is package-private access declared?

   - [ ] A. With `package`
   - [ ] B. With `default`
   - [ ] C. By omitting an access modifier
   - [ ] D. With `internal`

<details>
<summary>Show answer</summary>

C. A declaration with no access modifier has package-private access.

[Read more](#access-control-mechanics)

</details>

<br>

2. Which modifiers are legal on a top-level class? Choose two.

   - [ ] A. `public`
   - [ ] B. `protected`
   - [ ] C. `private`
   - [ ] D. No access modifier

<details>
<summary>Show answer</summary>

A and D. A top-level class can be public or package-private.

[Read more](#access-control-mechanics)

</details>

<br>

3. Why can `InventoryRestockService` invoke `InventoryItem.receive`?

   - [ ] A. Both are final.
   - [ ] B. Both are in `commerce.inventory`.
   - [ ] C. The service imports the item.
   - [ ] D. Every service can access package-private methods.

<details>
<summary>Show answer</summary>

B. Package-private members are accessible to types in the same package.

[Read more](#access-control-mechanics)

</details>

<br>

4. A public method is declared in a package-private top-level class. Can unrelated code in another package invoke it directly?

   - [ ] A. Yes, because the method is public.
   - [ ] B. Yes, with a wildcard import.
   - [ ] C. No, because the declaring type is inaccessible.
   - [ ] D. No, unless the method is final.

<details>
<summary>Show answer</summary>

C. Member accessibility cannot overcome an inaccessible declaring type.

[Read more](#exam-level-combinations)

</details>

<br>

5. Choose two. Which can be benefits of encapsulation?

   - [ ] A. Centralized invariant enforcement
   - [ ] B. Guaranteed thread safety
   - [ ] C. Freedom to change private representation
   - [ ] D. Automatic database transactions

<details>
<summary>Show answer</summary>

A and C. Encapsulation centralizes valid operations and hides representation; it does not automatically provide concurrency or transaction control.

[Read more](#encapsulation-mechanics)

</details>

<br>

6. A class has `private int quantity`. Which code can directly read that field?

   - [ ] A. Only the particular object containing it
   - [ ] B. Code throughout the declaring top-level type's nest
   - [ ] C. Every class in the same package
   - [ ] D. Every subclass

<details>
<summary>Show answer</summary>

B. Private access belongs to the declaring top-level nest, not an individual object or package.

[Read more](#access-control-mechanics)

</details>

<br>

7. In a different-package subclass, which receiver can normally access an inherited protected instance field?

   - [ ] A. Any expression typed as the superclass
   - [ ] B. Only a null literal
   - [ ] C. `this` or an expression typed as that subclass or its subclass
   - [ ] D. Any object in the JVM

<details>
<summary>Show answer</summary>

C. Cross-package protected access has a receiver restriction in addition to requiring subclass code.

[Read more](#access-control-mechanics)

</details>

<br>

8. What does `import commerce.inventory.*;` import?

   - [ ] A. Accessible types directly in that package
   - [ ] B. Package-private types from that package
   - [ ] C. Types in every subpackage
   - [ ] D. Private members of imported classes

<details>
<summary>Show answer</summary>

A. Wildcards cover accessible types in one package, not subpackages or inaccessible declarations.

[Read more](#boundary-and-failure-cases)

</details>

<br>

9. Why can returning a private mutable list weaken encapsulation?

   - [ ] A. The field automatically becomes public.
   - [ ] B. The caller can mutate the object without the owner's validation.
   - [ ] C. Private fields cannot hold lists.
   - [ ] D. The JVM copies the list on return.

<details>
<summary>Show answer</summary>

B. Private access protects the field name, not a mutable object leaked through its reference.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. Why does `reserve` validate before subtracting stock?

   - [ ] A. To make the method static
   - [ ] B. To preserve existing valid state when the command is rejected
   - [ ] C. To widen package access
   - [ ] D. To avoid constructing the item

<details>
<summary>Show answer</summary>

B. Rejection occurs before mutation, so insufficient stock leaves quantity unchanged.

[Read more](#encapsulation-mechanics)

</details>

## Debugging

For a compiler access error, record the declaring top-level type, member modifier, caller package, subclass relationship, and receiver's compile-time type. Check type accessibility before member accessibility. Do not assume an import grants permission.

For invalid state, locate every path that can mutate the representation. Look for public setters, returned mutable references, package-wide mutation, reflection, and operations that assign before all validation completes. Write the invariant beside each mutating operation and test rejection leaves state unchanged.

For unexpected protected behavior, draw the superclass and subclass packages separately. In cross-package subclass code, label the receiver expression's compile-time type; access through a superclass-typed receiver is the common failure.

## Practice Lab

**Challenge:** Add a shipment boundary in a third package without exposing inventory representation.

1. Add `commerce.shipping.ShipmentRequest` as a public class that contains a SKU and quantity with constructor validation.
2. Add a public method to `InventoryOperations` that accepts the request and reserves stock through `InventoryItem` behavior.
3. Keep `InventoryItem.receive`, `InventoryAudit`, and quantity storage inaccessible to the shipping package.
4. Attempt imports or calls to each inaccessible declaration, record the compiler messages, then remove those failed lines.
5. Add one package-private shipping formatter used by a public shipping service.
6. Return an immutable shipping confirmation value rather than a mutable internal collection.
7. Demonstrate one successful shipment and one rejected shipment whose failure leaves stock unchanged.

**Deliverable:** The existing packaged inventory feature plus the shipping package, with public workflow types and package-private implementation collaborators.

**Requirements:** Keep fields private, expose domain operations rather than general setters, compile into a clean `out` directory, and explain every cross-package access using the access matrix before running.