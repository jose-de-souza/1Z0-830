[Index](../README.md)

# Object Lifecycle, Nested Types, Enums, and Object Contracts

## Goal

Trace object creation and reachability, choose the right nested-type form, give enum constants state-specific behavior, and implement `equals`, `hashCode`, and `toString` as one coherent domain contract.

## Vocabulary and Purpose

An **object** is a class or array instance. `new` creates an object, runs initialization, and produces a reference to that object.

A **reference** is a value that can identify an object or be `null`. Assignment copies a reference; it does not copy the object. Multiple references to one object are **aliases**.

An object is **reachable** when a live root can reach it through references. Roots include active thread stacks and static fields. An unreachable object is **eligible for garbage collection**, but eligibility gives no collection-time guarantee.

A **nested type** is declared inside another type. A static nested type needs no enclosing instance. A member inner class, local class, or anonymous class can carry enclosing context.

An **enum** declares a fixed set of instances. Constants can store fields, implement abstract behavior, and have constant-specific class bodies.

An **object contract** defines what logical equality, hashing, and diagnostic text mean for a domain type. This unit defines an order's logical identity by stable `orderId`, not by customer or mutable status.

The runnable order model separates responsibilities:

| Type | Responsibility |
| --- | --- |
| `Order` | Aggregate with stable identity, customer, lines, and mutable status. |
| `Order.Line` | Static nested record representing one immutable line. |
| `Order.Summary` | Member inner class tied to one enclosing order. |
| `OrderStatus` | Stateful enum with constant-specific cancellation behavior. |
| `OrderLabeler` | Interface implemented by an anonymous class. |
| `OrderObjectModelApplication` | Reference, nesting, enum, and reachability trace. |

## Run This Unit Independently

Open this directory and run:

```sh
javac --release 21 -Xlint:all -Werror *.java
java OrderObjectModelApplication
```

Expected output:

```text
References: alias=true distinct=false
Contracts: equals=true hash=true
Nested: line=2800 summary=O-1001:P:2800
Enum: P cancel=true/false
Local: CHECKOUT-O-1001
Anonymous: O-1001@PAID
Reachable after alias cleared: Order[id=O-1001, customer=Ada, status=PAID]
Reachable through inner object: O-1001:P:2800
```

Inspect the compiled nested types. The dollar sign needs quoting in PowerShell and POSIX-compatible shells, but not in Command Prompt.

**PowerShell or a POSIX-compatible shell such as bash/zsh:**

```text
javap -public Order 'Order$Line' 'Order$Summary'
```

**Command Prompt:**

```text
javap -public Order Order$Line Order$Summary
```

The compiled `Order$Summary` constructor receives an `Order`, revealing the enclosing-instance relationship. Remove generated `.class` files after validation.

## Minimal Runnable Example

Assignment creates an alias, while another constructor call creates a distinct object:

```java
Order first = new Order("O-1001", "Ada", lines);
Order alias = first;
Order sameIdentity = new Order("O-1001", "Grace", lines);

first == alias;         // true: same object
first == sameIdentity;  // false: distinct objects
first.equals(sameIdentity); // true: same logical order ID
```

A static nested record needs no outer object:

```java
Order.Line line = new Order.Line("KB-21", 2, 1_400);
```

A member inner object requires one:

```java
Order.Summary summary = first.new Summary();
```

The inner object can read its enclosing order's fields and methods.

## Reading the Example

Read the feature from stable values toward enclosing context.

1. `Order.Line` is nested for naming and cohesion. Because records nested in classes are implicitly static, each line has no hidden `Order` reference.
2. `OrderStatus` creates exactly three enum constants. Each constant implements `canCancel` in its own class body.
3. `Order` stores immutable identity and line references plus mutable status. Its equality and hash code use only `orderId`.
4. `Order.Summary` is non-static and reads `orderId`, `status`, and `totalCents` from its enclosing `Order`.
5. `localLabel` declares a local class that captures effectively final method parameters.
6. `OrderObjectModelApplication` creates an anonymous `OrderLabeler` implementation for one local strategy.
7. The final lines clear aliases. The `Summary` still keeps its enclosing `Order` reachable.

## Step-by-Step Execution Trace

1. Creating `keyboard` allocates one `Order.Line` record with three component values.
2. Creating `first` allocates one `Order`, copies the supplied line list, and initializes status to `NEW`.
3. `alias = first` copies the reference. No second `Order` is created.
4. Creating `sameIdentity` allocates a distinct order with the same ID but another customer.
5. `first == alias` is true because both references identify one object.
6. `first == sameIdentity` is false because constructor calls created two objects.
7. `first.equals(sameIdentity)` is true because both IDs are `O-1001`.
8. Equal IDs produce equal hash codes as required by the contract.
9. `markPaid()` mutates the first order's status. `alias`, while still non-null, would observe the same mutation.
10. `first.new Summary()` creates an inner object associated with `first`.
11. `summary.text()` reads the enclosing order and produces `O-1001:P:2800`.
12. `OrderStatus.valueOf("PAID")` returns the existing `PAID` singleton; it creates no new enum constant.
13. The local class captures `prefix` and `order`, both effectively final inside `localLabel`.
14. The anonymous class creates one unnamed implementation object and formats the order.
15. Setting `alias = null` removes one graph edge, but `first` still reaches the order.
16. Setting `first = null` removes the direct local edge. The local variable `summary` still reaches its enclosing order through a hidden reference.
17. `sameIdentity` remains independently reachable until its scope and uses end.

## References, Identity, and Aliasing

Variables of class, array, interface, record, enum, and String types hold references. Consider:

```java
Order first = new Order(...);
Order second = first;
```

Both variables point to one object. Mutation through either reference affects that object:

```java
second.markPaid();
System.out.println(first.status()); // PAID
```

Reassigning a variable changes one edge, not the object or other variables:

```java
second = null;
```

`first` is unchanged. Java passes all arguments by value; when an argument is a reference, the method receives a copy of that reference. A method can mutate the shared object but cannot reassign the caller's variable.

`==` and `!=` compare reference identity. `equals` is a virtual method that may define logical equality. For enums, identity comparison with `==` is appropriate because each constant is one singleton.

Null has no object behind it. Calling an instance method through null throws `NullPointerException`, while comparing a reference to null is legal.

## Reachability and Garbage Collection

Think of the heap as a directed graph:

```text
summary -> enclosing Order -> copied line list -> Order.Line
sameIdentity -> another Order -> copied line list -> Order.Line
```

The same immutable `Order.Line` can be reachable from both copied lists because `List.copyOf` copies the list structure, not necessarily each element object.

An object becomes eligible when no path from a live root reaches it. Eligibility is not deterministic destruction:

- The JVM may collect it later.
- The JVM may finish without collecting it.
- `System.gc()` is only a request.
- Setting a reference to null does not matter when another path remains.
- A cycle is collectible when the entire cycle is unreachable from roots.

Do not use garbage collection for resource lifecycle. Files, sockets, executors, and database connections need explicit ownership, normally try-with-resources or a documented close protocol.

Finalization is deprecated for removal and is not a reliable cleanup mechanism. A finalizer can delay collection, resurrect objects, and run unpredictably. Prefer explicit cleanup and safer lifecycle facilities where needed.

## Object Initialization Boundary

For an ordinary class construction, reason broadly in this order:

1. Memory is allocated and instance fields receive default values.
2. The superclass portion is initialized before subclass instance initialization.
3. Instance field initializers and instance initializer blocks run in textual order for that class.
4. The constructor body runs after its explicit or implicit constructor invocation completes.
5. The completed reference returns from `new` unless construction throws.

Static initialization occurs when a class or interface is initialized under language rules, not once per object. Static fields and static initializer blocks run in textual order. An enum initializes its constants during enum class initialization.

Avoid publishing `this` from a constructor. Another thread or callback could observe partially initialized state before construction completes.

If a constructor throws, the expression does not produce a usable reference to the partially initialized object. Side effects already performed elsewhere can remain, which is another reason constructors should avoid external work.

## Static Nested Types

A static nested class belongs to its enclosing type's namespace but has no implicit enclosing instance:

```java
public final class Order {
    public static final class Validator {
    }
}

Order.Validator validator = new Order.Validator();
```

A record declared as a member is implicitly static, so this unit can construct:

```java
new Order.Line("KB-21", 2, 1_400)
```

A static nested type can directly access private static members of its enclosing class. It cannot directly access an outer instance field because no outer object is implied. It may access one through an explicit `Order` reference.

Use static nesting when a helper concept belongs to the enclosing namespace but does not need one particular enclosing object. This avoids an unnecessary hidden reference and permits independent construction.

## Member Inner Classes

A non-static nested class is a member inner class. Every instance is associated with an enclosing instance:

```java
Order.Summary summary = order.new Summary();
```

Inside `Summary`, unqualified `orderId` refers to the enclosing order's field. The explicit form is:

```java
Order.this.orderId
```

If inner and outer scopes declare the same name, qualify deliberately:

```java
this.value       // inner object's field
Order.this.value // enclosing Order's field
```

An inner object can outlive the local variable originally naming its outer object. Its hidden enclosing reference keeps the outer reachable, as the final runnable line demonstrates.

A member inner class cannot declare arbitrary static members under older Java rules, but modern Java permits static members in inner classes. The defining property remains the enclosing-instance association, not a blanket absence of static declarations.

Use a member inner class only when the object genuinely belongs to one enclosing instance. Otherwise prefer a static nested or top-level type to avoid hidden retention.

## Local Classes

A local class is declared inside a block and is visible only there:

```java
private static String localLabel(Order order, String prefix) {
    class LocalFormatter {
        String format() {
            return prefix + "-" + order.orderId();
        }
    }
    return new LocalFormatter().format();
}
```

The local class captures `order` and `prefix`. Captured local variables and parameters must be final or effectively final. Effectively final means assigned once and never reassigned after initialization.

This fails because the captured variable changes:

```java
String prefix = "ORDER";
class Formatter {
    String format() {
        return prefix;
    }
}
prefix = "CHECKOUT";
```

The restriction gives the local object stable captured values even after the method invocation returns.

Local classes can have constructors and multiple methods. They cannot use access modifiers because they are local declarations, not members exposed through an enclosing API.

## Anonymous Classes

An anonymous class declares and instantiates an unnamed class in one expression:

```java
OrderLabeler labeler = new OrderLabeler() {
    @Override
    public String label(Order order) {
        return order.orderId() + "@" + order.status();
    }
};
```

It either extends one class or implements one interface. The braces are a class body, not a lambda body. The resulting object has its anonymous runtime class.

Anonymous classes can declare fields, methods, and initializer blocks, but they cannot declare a normal named constructor. They can capture effectively final locals and enclosing instances.

A lambda is often preferable for a functional interface when only behavior matters. An anonymous class remains useful when you need extra members, a distinct `this`, class inheritance, or behavior beyond one functional method.

Inside a lambda, `this` refers to the enclosing instance. Inside an anonymous class, `this` refers to the anonymous object. This difference can affect method and field resolution.

## Enum Construction and Identity

An enum declaration creates a fixed set of singleton instances:

```java
public enum OrderStatus {
    NEW("N"), PAID("P"), SHIPPED("S");

    private final String code;

    OrderStatus(String code) {
        this.code = code;
    }
}
```

Enum constructors are implicitly private. Writing `public` or `protected` on one does not compile. Client code cannot call `new OrderStatus(...)`.

Every enum extends `java.lang.Enum`, so it cannot extend another class. It may implement interfaces. Enum constants can be used in switch expressions without qualification in case labels.

Useful inherited and generated behavior includes:

| Operation | Contract |
| --- | --- |
| `OrderStatus.values()` | New array of constants in declaration order. |
| `OrderStatus.valueOf("PAID")` | Exact-name lookup or `IllegalArgumentException`. |
| `status.name()` | Declared constant name. |
| `status.ordinal()` | Zero-based declaration position. |
| `status == OrderStatus.PAID` | Safe singleton identity comparison. |

Do not persist `ordinal()` as business data; reordering or inserting constants changes it. A stable explicit code such as `P` is safer when a persistent representation is required.

`valueOf` is case-sensitive and uses the constant name, not `toString` or custom `code`:

```java
OrderStatus.valueOf("PAID") // succeeds
OrderStatus.valueOf("P")    // throws
OrderStatus.valueOf("paid") // throws
```

## Constant-Specific Enum Behavior

An enum may declare an abstract method and implement it per constant:

```java
NEW("N") {
    @Override
    public boolean canCancel() {
        return true;
    }
},
SHIPPED("S") {
    @Override
    public boolean canCancel() {
        return false;
    }
};

public abstract boolean canCancel();
```

Each constant with a body is an instance of a constant-specific anonymous subclass of the enum. Client code still sees the declared enum type.

Constant-specific behavior keeps state policy beside each state and can avoid switches spread across services. A switch may still be clearer when behavior belongs to the caller or combines several dimensions.

All constants must implement an abstract enum method unless the enum supplies a concrete default implementation.

## `equals` Contract

A correct `equals` implementation must be:

| Property | Requirement |
| --- | --- |
| Reflexive | `x.equals(x)` is true. |
| Symmetric | `x.equals(y)` and `y.equals(x)` agree. |
| Transitive | If `x` equals `y` and `y` equals `z`, then `x` equals `z`. |
| Consistent | Repeated calls agree while relevant state is unchanged. |
| Null-safe | `x.equals(null)` returns false. |

The order implementation is:

```java
@Override
public boolean equals(Object other) {
    return this == other
            || other instanceof Order order && orderId.equals(order.orderId);
}
```

The identity check is a fast path. Pattern matching rejects null and unrelated types, then binds a typed variable.

Choosing equality fields is a domain decision. This unit treats the stable order ID as identity, so different customers and statuses do not make two representations of `O-1001` unequal.

Inheritance complicates equality. Using `instanceof` in an extensible class can violate symmetry when subclasses add equality state. Making `Order` final removes that inheritance problem. Other valid designs use exact-class checks or carefully specified value hierarchies.

## `hashCode` Contract

The mandatory rule is:

```text
x.equals(y) implies x.hashCode() == y.hashCode()
```

The reverse is not required. Unequal objects may collide.

Every field used by `equals` should contribute consistently to `hashCode`. Since order equality uses only `orderId`, hashing also uses only `orderId`:

```java
@Override
public int hashCode() {
    return orderId.hashCode();
}
```

Mutable equality keys are dangerous in hash-based collections. If an object's hash changes after insertion, lookup can search the wrong bucket. This model keeps `orderId` final and excludes mutable `status`.

A constant hash code can technically satisfy the equality implication but creates severe collision and performance problems. Aim for a stable distribution from equality fields.

## `toString` Contract

`Object.toString()` normally includes a class name and hash-derived text, but domain types should often provide useful diagnostics:

```java
@Override
public String toString() {
    return "Order[id=" + orderId + ", customer=" + customer
            + ", status=" + status + ']';
}
```

There is no equality requirement for `toString`. Its format can change unless explicitly documented as a serialization or integration contract.

Do not expose passwords, tokens, payment details, or unnecessary personal information. Diagnostic usefulness must be balanced with privacy and log safety.

Records generate component-based `equals`, `hashCode`, and `toString`. That default is appropriate for `Order.Line`, whose components define its value. It would not match `Order`, where only the ID defines aggregate identity and status is mutable.

## Comparison Tables

### Nested Type Forms

| Form | Enclosing instance | Captures local variables | Has a declared name |
| --- | --- | --- | --- |
| Static nested class/record | No | No | Yes |
| Member inner class | Yes | Not by declaration site | Yes |
| Local class | If declared in instance context as needed | Final/effectively final | Yes, locally |
| Anonymous class | If context is captured | Final/effectively final | No |

### Identity and Equality

| Expression | Question |
| --- | --- |
| `first == second` | Are these references the same value/object identity? |
| `first.equals(second)` | Does the type define these as logically equal? |
| `first.hashCode() == second.hashCode()` | Do hashes match? This does not prove equality. |
| `status == OrderStatus.PAID` | Is this the singleton enum constant? |

### Lifecycle Responsibilities

| Concern | Correct mechanism |
| --- | --- |
| Heap-memory reclamation | Garbage collector after unreachability. |
| File or connection release | Explicit close/try-with-resources. |
| Executor shutdown | Explicit ownership and close/shutdown. |
| Logical domain transition | Domain methods and state rules. |

## Boundary and Failure Cases

### Alias Still Reaches Object

Setting one reference to null does not make an object eligible while another alias, collection, inner object, or static field still reaches it.

### Inner Object Retains Outer

Keeping `Order.Summary` in a long-lived cache also retains its enclosing `Order`. Use a static nested summary value when the outer relationship is unnecessary.

### Mutable Equality Field

Including `status` in equality and hash code would change an order's hash after `markPaid`, breaking stable use as a hash key.

### Equality Without Hash Override

Overriding `equals` but inheriting identity-based `Object.hashCode` permits logically equal objects to have different hashes, violating the contract.

### Hash Collision

Matching hash codes do not imply equality. Collections call equality checks among candidate keys after selecting by hash.

### Invalid Enum Lookup

`OrderStatus.valueOf("P")`, lowercase input, null, or an unknown name fails. Use explicit parsing when accepting external codes.

### Captured Variable Reassigned

A local or anonymous class cannot capture a local variable that is reassigned. Copy the intended stable value or redesign the state holder.

### Static Context and Inner Construction

A static method has no implicit outer instance. It must use an explicit object:

```java
Order.Summary summary = order.new Summary();
```

### Garbage Collection as Cleanup

Waiting for collection to close external resources can exhaust those resources. Reachability and resource ownership are separate lifecycles.

## Exam-Level Combinations

For reference questions, draw objects and arrows. Do not narrate variable names as though they were objects.

```java
Order a = new Order("1", ...);
Order b = a;
Order c = new Order("1", ...);
a = null;
```

After assignment:

- `b` reaches the first object.
- `c` reaches the second object.
- `b == c` is false.
- `b.equals(c)` can be true under ID equality.
- Neither object is eligible merely because `a` is null.

For nested-type questions, ask two questions:

1. Is the nested declaration static?
2. Does the construction site have the required enclosing instance?

```java
Order.Line line = new Order.Line(...); // no Order needed
Order.Summary summary = order.new Summary(); // Order required
```

For enum questions, separate constant name, code, and display text. `valueOf` consumes only the exact name.

For object contracts, test all directions:

```java
x.equals(y)
y.equals(x)
x.hashCode() == y.hashCode()
x.equals(null)
```

A matching hash alone proves nothing, and a useful `toString` does not affect equality.

## Practical Design Tradeoffs

Use a stable domain identifier for entity equality when it remains unique and immutable. Use component equality for value objects such as records. Document the choice because it controls sets, maps, deduplication, and caches.

Prefer static nested types when nesting is organizational. Use member inner classes only when every nested object genuinely needs one outer instance.

Keep captured context small. Local and anonymous objects can extend the lifetime of enclosing variables and objects.

Use enums for a closed set of known instances with shared type safety. Constant-specific behavior is effective when behavior belongs intrinsically to each constant; external transition policies may deserve a separate domain service or state machine.

Treat `toString` as diagnostic text, not a persistence format. Keep secrets and sensitive customer data out of it.

Do not force garbage collection or finalization for correctness. Explicitly own resources and make domain lifecycle independent from heap reclamation.

## Quiz

1. What does `Order alias = first;` create?

   - [ ] A. A deep copy of the order
   - [ ] B. A second reference to the same order
   - [ ] C. A new equal order
   - [ ] D. A null reference

<details>
<summary>Show answer</summary>

B. Assignment copies the reference value; it does not invoke a constructor.

[Read more](#references-identity-and-aliasing)

</details>

<br>

2. After `alias = null`, when is the order eligible for collection?

   - [ ] A. Immediately, regardless of other references
   - [ ] B. Only when no live root can reach it through any path
   - [ ] C. Only after `System.gc()`
   - [ ] D. Only when its status is shipped

<details>
<summary>Show answer</summary>

B. Eligibility depends on the entire reachability graph, not one variable.

[Read more](#reachability-and-garbage-collection)

</details>

<br>

3. Which expression constructs the static nested record in this unit?

   - [ ] A. `order.new Line(...)`
   - [ ] B. `new Order.Line(...)`
   - [ ] C. `new order.Line(...)`
   - [ ] D. `Order.new Line(...)`

<details>
<summary>Show answer</summary>

B. A member record is implicitly static and needs no enclosing Order.

[Read more](#static-nested-types)

</details>

<br>

4. Which expression constructs a member inner `Summary` for `order`?

   - [ ] A. `new Order.Summary()`
   - [ ] B. `Order.new Summary()`
   - [ ] C. `order.new Summary()`
   - [ ] D. `new order.Summary()`

<details>
<summary>Show answer</summary>

C. Every Summary is associated with one explicit enclosing Order.

[Read more](#member-inner-classes)

</details>

<br>

5. What must be true of a local variable captured by a local class?

   - [ ] A. It must be public
   - [ ] B. It must be static
   - [ ] C. It must be final or effectively final
   - [ ] D. It must be an enum

<details>
<summary>Show answer</summary>

C. Reassigning a captured local variable prevents capture.

[Read more](#local-classes)

</details>

<br>

6. Which lookup returns `OrderStatus.PAID`?

   - [ ] A. `OrderStatus.valueOf("P")`
   - [ ] B. `OrderStatus.valueOf("paid")`
   - [ ] C. `OrderStatus.valueOf("PAID")`
   - [ ] D. `new OrderStatus("PAID")`

<details>
<summary>Show answer</summary>

C. `valueOf` requires the exact constant name and enum constructors cannot be called by clients.

[Read more](#enum-construction-and-identity)

</details>

<br>

7. Choose two. Which are required by the equality contract?

   - [ ] A. Equality is symmetric
   - [ ] B. Equal objects have equal hash codes
   - [ ] C. Equal hash codes prove equality
   - [ ] D. Equality with null throws

<details>
<summary>Show answer</summary>

A and B. Hash collisions are legal, and a non-null object must compare false to null.

[Read more](#equals-contract)

</details>

<br>

8. Why does this unit exclude mutable status from `hashCode`?

   - [ ] A. Enums cannot be hashed
   - [ ] B. Changing a hash key after insertion can break hash-based lookup
   - [ ] C. Status is always null
   - [ ] D. Hash codes may use only Strings

<details>
<summary>Show answer</summary>

B. Equality and hash fields should remain stable while an object is used as a key.

[Read more](#hashcode-contract)

</details>

<br>

9. What can keep an order reachable after its direct local reference is cleared?

   - [ ] A. Its primitive total
   - [ ] B. A reachable member-inner Summary associated with it
   - [ ] C. Its hash code value
   - [ ] D. Its enum ordinal

<details>
<summary>Show answer</summary>

B. The inner object carries a hidden reference to its enclosing Order.

[Read more](#reachability-and-garbage-collection)

</details>

<br>

10. Which statement about `toString` is correct?

   - [ ] A. Equal objects must produce the same text by language rule
   - [ ] B. Its output is automatically a stable persistence format
   - [ ] C. It should provide useful diagnostics without exposing secrets
   - [ ] D. Overriding it changes reference identity

<details>
<summary>Show answer</summary>

C. `toString` is diagnostic unless an application explicitly gives its format another contract.

[Read more](#tostring-contract)

</details>

## Debugging

When aliasing or collection eligibility is unclear, draw a graph:

1. Draw one node per object, not per variable.
2. Draw roots such as live local and static variables.
3. Draw every field, collection element, and inner-to-outer reference.
4. Apply each assignment by moving or removing one arrow.
5. Mark an object eligible only when no root path remains.

For nested construction errors, classify the declaration as static nested, member inner, local, or anonymous. Then identify whether an enclosing instance or effectively final captured value is required. Inspect compiled nested classes with `javap` when a hidden outer parameter is instructive.

For set or map anomalies, compare the exact fields used by `equals` and `hashCode`, verify symmetry in both call directions, and check whether any participating field changed after insertion. Do not infer equality from a matching hash.

For enum parsing failures, print the external input and compare it with `name()`, explicit code, and case. Use `valueOf` only for exact names; implement a deliberate parser for external codes.

For apparent resource leaks, separate heap reachability from resource ownership. Find the missing `close`, not a call to `System.gc()`.

## Practice Lab

Extend the order model with shipment policy and a hash-based identity check.

**Expected behavior:** logically equal orders collapse to one set entry, a static nested validator needs no outer order, an inner audit view reads one order's current status, and enum constants enforce state-specific shipment behavior.

**Requirements:**

1. Write exact output before changing code.
2. Draw the reference graph before and after every reassignment.
3. Add a static nested `Validator` that receives an explicit Order.
4. Add a member inner `AuditView` and demonstrate its enclosing reference.
5. Add a local class capturing two effectively final values.
6. Add an anonymous implementation with behavior not represented by a lambda.
7. Add an enum abstract method implemented differently by at least two constants.
8. Parse both a valid constant name and an invalid external code.
9. Insert two logically equal orders into a `HashSet` and verify one logical entry.
10. Mutate status and verify hash lookup still succeeds.
11. Test reflexivity, symmetry, transitivity, null, and equal-hash implications.
12. Keep secrets and payment details out of `toString`.
13. Compile with strict Java 21 lint settings.
14. Remove generated `.class` files after validation.

**Transfer question:** A cache retains thousands of member-inner audit objects after orders should be discarded. Explain the hidden reachability path, then redesign the audit representation as a static nested immutable snapshot without losing required data.
