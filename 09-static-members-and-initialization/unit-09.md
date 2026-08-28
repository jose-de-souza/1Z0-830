[Index](../README.md)

# Static Members and Initialization

## Goal

Static members represent state and behavior owned by a class, while instance members belong to each object. This unit develops those ownership rules and the JVM initialization sequence through order numbers and purchase orders.

## First Mental Model

A class has one shared static state per class loader. Every object has its own instance state. Two `PurchaseOrder` objects therefore increment one shared count but have separate order numbers, customers, statuses, and traces.

Initialization is ordered work. Fields first receive default values. Static field initializers and static blocks then run once in source order when the class initializes. For every object, instance field initializers and instance blocks run in source order before the constructor body.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| static member | A member associated with a class rather than one object. |
| instance member | A member associated with an object. |
| class initialization | One-time execution of static field initializers and static blocks. |
| default value | A field's initial value, such as `0`, `false`, or `null`. |
| compile-time constant | A `static final` primitive or `String` field initialized by a constant expression. |
| static initializer | A `static { ... }` block run during class initialization. |
| instance initializer | A `{ ... }` block run for every object before its constructor body. |
| active use | An operation requiring class initialization, such as construction or a static method call. |
| forward reference | A source reference to a field declared later. |

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac OrderNumberSequence.java PurchaseOrder.java OrderInitializationApplication.java
java OrderInitializationApplication
```

Expected output:

```text
Channel constant: WEB
Before first order
PurchaseOrder class initialized
OrderNumberSequence class initialized
WEB-4100 for Amina [NEW]
field -> initializer -> constructor
WEB-4101 for Mateo [NEW]
field -> initializer -> constructor
Created orders: 2
Issued numbers: 2
```

`OrderNumberSequence` owns the shared sequence, `PurchaseOrder` owns order state and the class-wide object count, and `OrderInitializationApplication` controls the flow.

## Reading the Example

Trace the output in source order:

1. `PurchaseOrder.CHANNEL_CODE` is a compile-time constant. Its value can be placed at the use site, so reading it does not initialize `PurchaseOrder`.
2. `new PurchaseOrder("Amina")` is active use. The JVM initializes `PurchaseOrder`; `loadDefaultStatus()` prints and returns `NEW`. `createdCount` retains its default `0`.
3. The first object's `orderNumber` initializer calls `OrderNumberSequence.nextOrderNumber`, actively initializing that class.
4. `FIRST_NUMBER` calls `loadFirstNumber()`, which prints and returns `4_100`. The next initializer copies it into `nextNumber`.
5. Back in `PurchaseOrder`, the trace field starts with `field`, and the instance block appends `initializer`.
6. The constructor assigns its blank final fields, increments the shared count, and appends `constructor`.
7. The second construction repeats only per-object work. Neither class initializes again.
8. The final static calls report two objects and two issued numbers.

## Static and Instance Mechanics

A static field has one value associated with its class. Use the class name, as in `PurchaseOrder.createdCount()`, to make ownership clear. Java permits static access through an object expression, but that syntax is misleading.

A static method has no implicit receiver and no `this`. It directly uses static members, parameters, and locals. It reaches instance state only through an explicit object reference. An instance method has a receiver and can directly use both instance and static members.

`static final` does not automatically mean compile-time constant. `CHANNEL_CODE` qualifies because a constant expression initializes its `String`. `DEFAULT_STATUS` does not because a method call supplies its value. Primitive and `String` constants can be inlined into client bytecode, so clients may retain an old value until recompiled.

An object referenced by a `static final` field cannot be replaced after assignment, but the object may remain mutable. Static imports allow unqualified static member names, but excessive use can hide ownership and introduce ambiguity.

## Initialization Order

All static fields first have default values. Static field initializers and static blocks then execute in textual order. `OrderNumberSequence` initializes `FIRST_NUMBER` before `nextNumber = FIRST_NUMBER`.

For a new object, Java completes superclass initialization and construction, then runs this class's instance field initializers and blocks together in textual order, followed by the constructor body. Unit 12 develops the full superclass sequence.

Constructors can assign blank final instance fields such as `customerName`; every constructor path must definitely assign each one exactly once. A static initializer can similarly assign a blank static final field.

An initializer cannot read a later field by simple name:

```java
static int first = second; // Does not compile: illegal forward reference.
static int second = 20;
```

Qualification can compile without changing execution order:

```java
static int first = Example.second; // Reads second's default value, 0.
static int second = 20;
```

Declare dependencies before their consumers instead of relying on default values.

## Compare Member Categories

| Category | Values | Has `this`? | Order-domain use |
| --- | ---: | --- | --- |
| Static field | One per class loader | No | Constant or shared counter |
| Instance field | One per object | Through instance behavior | Order number or customer |
| Static method | One class-level operation | No | Issue a number or report a count |
| Instance method | Invoked on an object | Yes | Format one order |
| Static initializer | Once per class initialization | No | Establish shared state |
| Instance initializer | Once per object | Yes | Shared constructor setup |

| Declaration | Reassignable? | Compile-time constant? | Effect |
| --- | --- | --- | --- |
| `static int count;` | Yes | No | Receives default `0` |
| `static final String CODE = "WEB";` | No | Yes | May be inlined |
| `static final String STATUS = load();` | No | No | Calls a method during initialization |
| `final String id;` | Once per object | No | Each constructor must assign it |
| `static final StringBuilder LOG = new StringBuilder();` | Reference: no; object: yes | No | Creates shared mutable state |

## Boundary and Failure Cases

Loading creates a JVM representation of a class; initialization executes static initialization code. Declaring a variable, creating an array of the type, or reading an inlined constant does not itself require class initialization.

Active uses include constructing an instance, invoking a static method, accessing a non-constant static field, and some reflective operations. Before initializing a class, the JVM initializes required superclasses. An interface is not initialized merely because an implementing class initializes.

Circular static dependencies can expose defaults. If `A` initializes from `B` while `B` initializes from `A`, one side may observe `0`, `false`, or `null`. Prefer explicit construction or one-directional dependencies.

If unchecked code escapes static initialization, the first active use normally fails with `ExceptionInInitializerError`. The class remains erroneous for that class loader, so later active use normally fails with `NoClassDefFoundError` rather than retrying.

`nextNumber++` is a non-atomic read-modify-write operation. Concurrent calls can interfere, and restart loses the value. Unit 32 develops synchronization and atomic variables. Production numbering also needs durable storage.

Instance blocks can hide construction work. Use them only for setup genuinely shared by constructors that is clearer than field initialization or constructor delegation.

## Exam-Level Combinations

Trace initialization in four passes:

1. Decide whether the expression is active use or a compile-time constant read.
2. Identify the class or interface that owns the selected member.
3. Execute required static fields and blocks in textual order.
4. For construction, execute instance fields, blocks, and the constructor body.

If `static final int LIMIT = 10;` and `static final int START = load();` share a class whose static block prints, reading `LIMIT` can avoid initialization. Reading `START` triggers it because a method call is not a constant expression.

Given `static int first = read();`, `static int value = 8;`, and `read()` returning `value`, `first` becomes `0`. The method call is legal but occurs before `value` receives `8`.

Given `static final List<String> SKUS = new ArrayList<>();`, assigning another list to `SKUS` fails, but `SKUS.add("KB-21")` can succeed. `final` restricts the reference, not the object.

## Practical Design Tradeoffs

Class constants fit values universal to the code and changed only by deployment. Runtime configuration and customer rules belong in injected objects or external configuration rather than mutable static fields.

Pure static methods suit stateless calculations. Static methods coupled to mutable fields create hidden dependencies between calls and tests. This sequence exposes mechanics; a production sequence service should be injected and backed by durable storage.

`PurchaseOrder.createdCount()` counts Java objects in one JVM and class loader, not orders committed to a database. Business metrics should record completed domain events rather than infer them from construction.

First-use initialization may add latency or fail on a request. Expensive or failure-prone setup is easier to diagnose when startup performs it explicitly.

## Exam Traps

- A static method has no `this` and cannot directly access instance fields.
- Static initialization occurs once per class loader, not per object.
- Static fields and blocks execute in source order after default values are assigned.
- Instance fields and blocks execute in source order before the constructor body.
- Local variables, unlike fields, do not receive usable default values.
- Reading a compile-time constant need not initialize its declaring class.
- A `static final` field initialized by a method call is not a compile-time constant.
- `final` prevents reassignment but does not make a referenced object immutable.
- Qualification can make a forward reference compile without changing the observed value.
- Failed initialization is not normally retried by the same class loader.

## Quiz

1. Why does reading `PurchaseOrder.CHANNEL_CODE` not print its class initialization message?

   - [ ] A. Public fields initialize after `main`.
   - [ ] B. It is a compile-time constant that can be inlined.
   - [ ] C. Strings never trigger initialization.
   - [ ] D. Only methods trigger initialization.

<details>
<summary>Show answer</summary>

B. A `static final String` initialized by a constant expression can be used without active use of its declaring class.

[Read more](#static-and-instance-mechanics)

</details>

<br>

2. How often does a static initializer execute when five objects are created by one class loader?

   - [ ] A. Zero times
   - [ ] B. Once
   - [ ] C. Five times
   - [ ] D. Six times

<details>
<summary>Show answer</summary>

B. Class initialization runs once; object initialization runs five times.

[Read more](#initialization-order)

</details>

<br>

3. Which member can a static method access directly?

   - [ ] A. An unspecified object's instance field
   - [ ] B. `this`
   - [ ] C. A static field of its class
   - [ ] D. A constructor parameter

<details>
<summary>Show answer</summary>

C. A static method has class context but no implicit object receiver.

[Read more](#static-and-instance-mechanics)

</details>

<br>

4. What is the order after superclass construction completes?

   - [ ] A. Constructor body, fields, blocks
   - [ ] B. Blocks, constructor body, fields
   - [ ] C. Instance fields and blocks in source order, then constructor body
   - [ ] D. Fields, constructor body, blocks

<details>
<summary>Show answer</summary>

C. Instance initializers share textual order and precede the constructor body.

[Read more](#initialization-order)

</details>

<br>

5. What happens here: `static int first = second; static int second = 9;`?

   - [ ] A. `first` becomes `0`.
   - [ ] B. `first` becomes `9`.
   - [ ] C. Compilation fails with an illegal forward reference.
   - [ ] D. Initialization fails at runtime.

<details>
<summary>Show answer</summary>

C. An initializer cannot read the later field using its simple name.

[Read more](#initialization-order)

</details>

<br>

6. Which field is `static final` but not a compile-time constant?

   - [ ] A. `static final int LIMIT = 20;`
   - [ ] B. `static final String CODE = "WEB";`
   - [ ] C. `static final long MASK = 1L << 4;`
   - [ ] D. `static final int START = loadStart();`

<details>
<summary>Show answer</summary>

D. A method invocation is not a constant expression.

[Read more](#static-and-instance-mechanics)

</details>

<br>

7. Choose two. For a `static final StringBuilder` field:

   - [ ] A. Its field can later refer to a new builder.
   - [ ] B. Its builder can be mutated.
   - [ ] C. Its methods become static.
   - [ ] D. Every instance can share the same builder.

<details>
<summary>Show answer</summary>

B and D. `final` prevents replacing the reference, not mutating the shared object.

[Read more](#static-and-instance-mechanics)

</details>

<br>

8. Which operation normally triggers class initialization?

   - [ ] A. Declaring a variable of its type
   - [ ] B. Creating an array of its type
   - [ ] C. Invoking its static method
   - [ ] D. Importing it in source

<details>
<summary>Show answer</summary>

C. Invoking a declared static method is active use.

[Read more](#boundary-and-failure-cases)

</details>

<br>

9. What normally wraps an unchecked exception escaping first-time static initialization?

   - [ ] A. `ClassCastException`
   - [ ] B. `ExceptionInInitializerError`
   - [ ] C. `IllegalAccessError`
   - [ ] D. `StackOverflowError`

<details>
<summary>Show answer</summary>

B. Later use through that class loader normally receives `NoClassDefFoundError`.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. Why is `nextNumber++` unsuitable for production concurrent order numbering?

   - [ ] A. Static integers cannot exceed 1000.
   - [ ] B. Increment runs only during initialization.
   - [ ] C. It is non-atomic and not durable.
   - [ ] D. Instance methods cannot read it.

<details>
<summary>Show answer</summary>

C. Concurrent updates can interfere, and process restart loses in-memory state.

[Read more](#boundary-and-failure-cases)

</details>

## Debugging

For an unexpected value, list fields in source order. Give fields their default values first, then execute every initializer and block one statement at a time. Do not jump directly to the constructor.

For a missing initialization message, classify the expression as constant access or active use. Run in a fresh JVM so earlier use cannot hide the one-time event. For a forward-reference error, move the dependency before its consumer instead of qualifying it merely to compile.

For initialization failure, inspect the original `ExceptionInInitializerError` and its cause. A later `NoClassDefFoundError` may only report that the class is already erroneous.

## Practice Lab

**Challenge:** Add `StoreConfiguration.java` as the order feature's class-wide configuration owner.

1. Declare one compile-time `String` constant and one non-constant `static final` value loaded by a private method.
2. Add a static block after those fields that prints enough state to prove source order.
3. Prevent construction with a private constructor and expose the loaded value through a static method.
4. Read the constant before first active use and predict whether initialization occurs.
5. Use the configuration from the application, then create two orders and prove configuration initializes once.
6. Record one illegal simple-name forward-reference compiler error in your notes, then remove that code.
7. Explain why runtime configuration and durable order sequences should not be mutable global fields.

**Deliverable:** The existing feature plus `StoreConfiguration.java`, with output distinguishing constant access, class initialization, and per-object initialization.

**Requirements:** Keep configuration behavior out of the application class. Write the complete expected trace before compiling in a fresh JVM, and label lines that occur once per class versus once per object.