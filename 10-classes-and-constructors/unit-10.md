[Index](../README.md)

# Classes and Constructors

## Goal

Classes define object state and behavior. Constructors establish each object's initial state. This unit develops class declarations, fields, object creation, overloaded constructors, constructor delegation, `this`, references, identity, and garbage-collection eligibility through a catalog feature.

## First Mental Model

A class is a type definition; an object is one runtime instance of that type. `new CatalogProduct(...)` allocates a distinct object, runs a constructor, and produces a reference to that object. A variable stores the reference, not the object itself.

Several variables can hold copies of the same reference. Mutating the shared object through one variable is then visible through the others. Two separately constructed objects remain distinct even when all their field values match.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| class | A reference type declaring fields, constructors, methods, and other members. |
| object | A runtime instance of a class. |
| instance | Another name for an object considered as a member of its class. |
| field | A variable stored as part of a class or object. |
| constructor | Special code that initializes a new object and has the class name with no return type. |
| default constructor | A no-argument constructor supplied only when the class declares no constructors. |
| no-argument constructor | Any constructor with no parameters, whether compiler-supplied or explicitly declared. |
| constructor delegation | One constructor invoking another with `this(...)`. |
| reference | A value that can identify an object or be `null`. |
| alias | A second reference to the same object. |
| identity | The property of being the same object, tested for references with `==`. |
| garbage-collection eligibility | A state in which no live path from a garbage-collection root reaches an object. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac CatalogProduct.java CatalogSession.java CatalogConstructionApplication.java
java CatalogConstructionApplication
```

Expected output:

```text
KB-21 | Mechanical Keyboard | 12999 cents | stock 4
MS-10 | Wireless Mouse | 4999 cents | stock 8
Featured aliases keyboard: true
Keyboard is mouse: false
Session: selected=KB-21, viewed=1
```

`CatalogProduct` models a constructed product, `CatalogSession` demonstrates compiler-provided construction and field defaults, and `CatalogConstructionApplication` creates and connects the objects.

## Reading the Example

Trace construction and references in order:

1. The four-argument `new CatalogProduct(...)` expression allocates the keyboard object and invokes the constructor matching `String, String, long, int`.
2. Validation completes before assignments. `this.sku = sku` distinguishes the object's field from the same-named parameter. All four fields receive the supplied starting values.
3. The three-argument construction of `mouse` selects that overload. Its first statement delegates with `this(sku, name, unitPriceCents, 0)`, so the four-argument constructor performs validation and starts stock at zero.
4. `featuredProduct = keyboard` copies a reference; it does not copy the product. Both variables identify the same object, so their `==` comparison is `true`.
5. `new CatalogSession()` invokes the compiler-provided no-argument constructor because the class declares no constructor. Before its empty body, `selectedSku` has default `null` and `viewedProducts` has default `0`.
6. `mouse.receiveStock(8)` changes that mouse object's stock. `session.select("KB-21")` changes the session's two fields.
7. `keyboard == mouse` is `false` because two `new` expressions created distinct objects.

## Class and Object Mechanics

A top-level class declaration can contain fields, initializer blocks, constructors, methods, nested types, and static members. Unit 09 developed static and instance initialization order. This unit concentrates on constructing and referring to objects.

Every object receives its own copy of each instance field. `keyboard.stockQuantity` and `mouse.stockQuantity` are independent. A `final` instance field such as `sku` must be assigned exactly once during initialization; a mutable field such as `stockQuantity` can change later.

An instance method runs with an implicit receiver. Inside `receiveStock`, the unqualified `stockQuantity` means the field of the object used before the dot at the call site. Inside a constructor or instance method, `this` is a reference to that current object.

`new` first allocates storage and assigns default field values, then object initialization and the selected constructor complete. A constructor cannot return a replacement object. Once construction succeeds, the `new` expression yields the new reference. If a constructor throws, the expression does not produce a usable reference to the caller.

Java references can hold an object reference or `null`. Calling an instance method or reading an instance field through `null` throws `NullPointerException`. The declared reference type determines which members the compiler allows; later inheritance units develop runtime method dispatch.

## Constructor Rules

A constructor's name exactly matches its class, and it has no return type, not even `void`. A declaration such as `void CatalogProduct()` is a method and does not construct an object.

Constructors can be overloaded by parameter lists. The normal method-overload selection rules choose the applicable constructor at compile time. Constructors are not inherited and cannot be `static`, `final`, `abstract`, or `synchronized`.

The compiler supplies a default constructor only when a class declares no constructors. `CatalogSession` receives one. Because `CatalogProduct` declares constructors, `new CatalogProduct()` does not compile.

A constructor may invoke another constructor in the same class with `this(...)`. That invocation must be the first statement. A constructor cannot directly invoke both `this(...)` and `super(...)`, and constructor delegation cannot form a cycle. The chain eventually reaches a constructor that invokes a superclass constructor, explicitly or implicitly. Unit 12 develops superclass construction.

Constructor parameters are local variables. In `this.sku = sku`, the left side selects the field and the right side selects the shadowing parameter. Omitting `this` on the left would assign the parameter to itself and leave the field unchanged.

## Compare Construction Concepts

| Concept | Who provides it? | Parameters | When available? |
| --- | --- | ---: | --- |
| Default constructor | Compiler | None | Only when no constructor is declared |
| Explicit no-argument constructor | Programmer | None | When written in the class |
| Overloaded constructor | Programmer | Varies | When its parameter list is applicable |
| Delegating constructor | Programmer | Varies | When its first statement is `this(...)` |

| Expression | Result | Allocates a product? | Identity consequence |
| --- | --- | --- | --- |
| `var a = new CatalogProduct(...);` | New reference | Yes | `a` identifies a new object |
| `var b = a;` | Copied reference | No | `a == b` is true |
| `var c = new CatalogProduct(...);` | Another new reference | Yes | `a == c` is false unless both are null, which they are not here |
| `a = null;` | Null reference in `a` | No | Does not modify the former object |

## Boundary and Failure Cases

Constructor validation can reject invalid starting data by throwing an exception. In `CatalogProduct`, blank text and negative numeric values cause `IllegalArgumentException`. Zero price and zero stock are accepted because free products and temporarily empty inventory are possible in this teaching model.

Constructor delegation centralizes validation. If the three-argument overload assigned fields independently, future rule changes could leave the two construction paths inconsistent. A short convenience constructor should normally delegate to the constructor owning the complete rules.

Blank final fields must be definitely assigned exactly once on every constructor path. Assigning one twice, or allowing one path to finish without assignment, is a compile-time error. A failed constructor assignment is not repaired by assigning the field from an ordinary method later.

The default constructor is not guaranteed to be public. It receives the same accessibility as its class when the class is top-level. Unit 11 examines accessibility in detail.

`==` compares reference identity, not field contents. Two products built with identical arguments are still different objects. Calling `equals()` can express logical equality only when the class supplies an appropriate implementation; Unit 36 develops object contracts.

An object becomes eligible for garbage collection when no live path from a garbage-collection root reaches it. Setting one alias to `null` does not make the object eligible while another alias still reaches it. Eligibility does not promise immediate collection, and Java provides no reliable time for object destruction.

The current application prints booleans and descriptions but does not catch invalid-product exceptions. That keeps the successful construction path visible; the lab adds controlled failure cases.

## Exam-Level Combinations

Analyze a construction expression in five passes:

1. Record the argument compile-time types and select an applicable constructor overload.
2. Follow `this(...)` delegation until reaching the constructor that initializes the full state.
3. Confirm every `this(...)` or `super(...)` call is first and no cycle exists.
4. Trace default values, field assignments, and mutations on the one allocated object.
5. Copy the resulting reference into its destination variable and track later aliases separately.

Given `Product(int quantity)` and `Product(long quantity)`, `new Product(3)` selects `int`; `new Product(3L)` selects `long`. Constructor overloading uses compile-time argument types just like method overloading.

Given `Item() { this(1); }` and `Item(int value) { this(); }`, compilation fails because recursive constructor invocation forms a cycle. Moving statements does not fix the cycle; one constructor must perform or reach superclass construction.

Given `var first = new Item(); var second = first; first = null;`, the object remains reachable through `second`. Given `second = new Item();` afterward, the original object can become eligible if no other live references reach it.

Given `class Item { void Item() {} }`, the class declares a method, not a constructor. Because no constructor is declared, the compiler can still supply a default constructor.

## Practical Design Tradeoffs

Constructors should establish small, understandable invariants. Requiring a SKU, name, price, and stock produces a usable product immediately. Excessive constructor parameters make call sites difficult to read; factories or staged builders become useful when creation has many optional or named choices.

Overloads are effective when defaults are unambiguous. Starting omitted stock at zero is clear. A chain of similar `String` parameters is more error-prone because swapping arguments still compiles; domain value types can make roles explicit in later designs.

Mutable stock makes receiving inventory direct but lets one object combine catalog identity with changing inventory state. A larger system may separate immutable product information from warehouse inventory. That decision depends on transaction and ownership boundaries developed in later units.

Validation in constructors prevents an invalid object from escaping. Validation that needs databases, networks, or mutable business policy is usually better placed in an application service before construction so object creation remains deterministic.

## Exam Traps

- A constructor has the exact class name and no return type.
- A method with the class name and `void` is not a constructor.
- The compiler supplies a default constructor only when no constructor is declared.
- A default constructor and an explicit no-argument constructor are not the same concept.
- `this(...)` must be the constructor's first statement and cannot participate in a cycle.
- Constructors are overloaded but not inherited or overridden.
- `this.field = field` distinguishes a field from its shadowing parameter.
- `new` creates an object; assigning a reference creates an alias, not another object.
- Reference `==` compares identity, not field contents.
- Garbage-collection eligibility does not guarantee when or whether collection immediately occurs.

## Quiz

1. Which declaration is a constructor for class `Product`?

   - [ ] A. `void Product() {}`
   - [ ] B. `Product() {}`
   - [ ] C. `product() {}`
   - [ ] D. `new Product() {}`

<details>
<summary>Show answer</summary>

B. A constructor exactly matches the class name and declares no return type.

[Read more](#constructor-rules)

</details>

<br>

2. When does the compiler supply a default constructor?

   - [ ] A. Whenever no no-argument constructor exists
   - [ ] B. Only when the class declares no constructors
   - [ ] C. Whenever all fields have defaults
   - [ ] D. Only for final classes

<details>
<summary>Show answer</summary>

B. Declaring any constructor prevents compiler generation of the default constructor.

[Read more](#constructor-rules)

</details>

<br>

3. What must be true of `this(...)` in a constructor?

   - [ ] A. It must be the final statement.
   - [ ] B. It can appear inside an `if`.
   - [ ] C. It must be the first statement.
   - [ ] D. It must invoke the same constructor.

<details>
<summary>Show answer</summary>

C. Constructor delegation must occur first so initialization follows one valid chain.

[Read more](#constructor-rules)

</details>

<br>

4. What does `this.name = name;` normally mean inside a constructor?

   - [ ] A. Assign the field to the shadowing parameter's value.
   - [ ] B. Assign the parameter to itself.
   - [ ] C. Create a static field.
   - [ ] D. Invoke another constructor.

<details>
<summary>Show answer</summary>

A. `this.name` is the current object's field; unqualified `name` resolves to the parameter.

[Read more](#constructor-rules)

</details>

<br>

5. Given `var featured = keyboard;`, how many objects does that statement allocate?

   - [ ] A. Zero
   - [ ] B. One
   - [ ] C. Two
   - [ ] D. It depends on the fields

<details>
<summary>Show answer</summary>

A. It copies a reference and creates an alias; only `new` created the product.

[Read more](#compare-construction-concepts)

</details>

<br>

6. Two separately constructed products contain identical field values. What does `first == second` normally return?

   - [ ] A. `true`, because fields match
   - [ ] B. `false`, because identity differs
   - [ ] C. `null`
   - [ ] D. It does not compile

<details>
<summary>Show answer</summary>

B. Reference `==` tests whether both references identify the same object.

[Read more](#boundary-and-failure-cases)

</details>

<br>

7. Choose two. A blank final instance field may be assigned:

   - [ ] A. Once on every constructor path
   - [ ] B. Repeatedly by an ordinary method
   - [ ] C. By an instance field initializer
   - [ ] D. By a subclass after construction

<details>
<summary>Show answer</summary>

A and C. It must receive exactly one assignment during initialization of each object.

[Read more](#boundary-and-failure-cases)

</details>

<br>

8. What happens when a constructor throws before completing?

   - [ ] A. The caller receives a partially initialized reference.
   - [ ] B. The caller receives `null` automatically.
   - [ ] C. The `new` expression completes with the exception, not a usable reference.
   - [ ] D. Java retries the constructor.

<details>
<summary>Show answer</summary>

C. Abrupt constructor completion prevents the creation expression from yielding a reference to the caller.

[Read more](#class-and-object-mechanics)

</details>

<br>

9. Which constructor pair fails because of cyclic delegation?

   - [ ] A. `Item() { this(1); }` and `Item(int n) {}`
   - [ ] B. `Item() {}` and `Item(int n) { this(); }`
   - [ ] C. `Item() { this(1); }` and `Item(int n) { this(); }`
   - [ ] D. `Item() {}` only

<details>
<summary>Show answer</summary>

C. Each constructor invokes the other, so no chain can reach superclass construction.

[Read more](#exam-level-combinations)

</details>

<br>

10. When can an object become eligible for garbage collection?

   - [ ] A. Immediately after any one alias becomes `null`
   - [ ] B. When no live path from a garbage-collection root reaches it
   - [ ] C. As soon as its constructor ends
   - [ ] D. Only when the program exits

<details>
<summary>Show answer</summary>

B. Remaining aliases keep an object reachable even if another variable is cleared.

[Read more](#boundary-and-failure-cases)

</details>

## Debugging

For constructor errors, list every declared constructor and follow each `this(...)` call. Verify that delegation is first, no chain cycles, and every blank final field receives one assignment on every path. Check carefully for methods that resemble constructors but declare a return type.

For unexpected object state, draw variables separately from objects. Add an arrow from each reference variable to its object, copy arrows on assignment, and move only the arrow when a variable is reassigned. Apply mutations to the object, not to the variable box.

For `NullPointerException`, identify the expression immediately before the dot and trace where that reference could become null. For eligibility questions, remove one reference at a time and check every remaining path rather than assuming a scope exit immediately collects anything.

## Practice Lab

**Challenge:** Add `CatalogProductFactory.java` to create products from trusted catalog input while keeping construction rules in `CatalogProduct`.

1. Add a static factory method accepting SKU, name, price text, and optional stock text.
2. Convert numeric text with wrapper parsing and invoke the appropriate constructor overload.
3. Create one product with explicit stock and one using the zero-stock constructor path.
4. Attempt one blank SKU and one negative stock, catching and printing the constructor validation messages in the application.
5. Create two equal-looking products and demonstrate that `==` still reports distinct identity.
6. Add an alias, mutate stock through it, and prove the original variable observes the same object state.
7. Draw the final reference graph and identify which reassignment would make each temporary product eligible for garbage collection.

**Deliverable:** The catalog construction feature plus `CatalogProductFactory.java`, with successful construction, controlled failures, identity checks, and an alias mutation.

**Requirements:** Keep parsing in the factory and invariants in `CatalogProduct`. Write expected output first, compile all Unit 10 files after each change, and explain which constructor each successful call reaches.