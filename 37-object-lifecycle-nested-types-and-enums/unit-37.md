# Object Lifecycle, Nested Types, Enums, and Object Contracts

## Goal

Reason about object creation and reachability, instantiate nested types, build stateful enums, and implement the `Object` method contracts used by collections and diagnostics.

## Run This Unit Independently

```sh
javac ObjectModelExample.java
java ObjectModelExample
```

## References, Reachability, and Garbage Collection

`new` creates an object and returns a reference. Assignment copies that reference, not the object. Two variables can therefore identify the same object; reassigning one variable does not reassign the other. `==` tests whether two references identify the same object, while a well-designed `equals` method can define logical equality between distinct objects.

An object is eligible for garbage collection when it is no longer reachable from any live thread, static field, or other reachable object. Setting one alias to `null` is not enough when another path still reaches the object. Eligibility does not guarantee immediate collection, and neither `System.gc()` nor loss of scope guarantees when collection occurs. Java does not provide deterministic finalization; resources such as files and connections require explicit ownership, normally through try-with-resources.

## Nested Types

A static nested class belongs to its enclosing class and needs no enclosing instance: `new Outer.Nested()`. A non-static member inner class is associated with one enclosing instance: `outer.new Inner()`. It can access instance members of that outer object. A local class is declared inside a block and can capture final or effectively final local variables. An anonymous class declares and creates an unnamed subclass or interface implementation in one expression.

Nested types obey access control. Static nested classes cannot directly use an outer instance member because no outer object is implied. Inner, local, and anonymous classes carry enclosing context, which can extend the lifetime of referenced objects.

## Enums with State and Behavior

An enum defines a fixed set of instances. Each constant is created when the enum class initializes. Enum constructors are implicitly private and run once per constant. Enums may contain fields, methods, implement interfaces, and give individual constants specialized class bodies.

`values()` returns a new array in declaration order. `valueOf(String)` requires the exact constant name and throws `IllegalArgumentException` when no constant matches. Every enum extends `Enum`, so it cannot extend another class. Enum equality should use `==` because each constant is a singleton.

## Object Method Contracts

`toString` should provide useful text but should not expose secrets. `equals` must be reflexive, symmetric, transitive, consistent, and false for `null`. Equal objects must have equal hash codes. Unequal objects may share a hash code. Fields used by `equals` should also be used by `hashCode`, and mutable equality keys are dangerous in hash-based collections.

The example defines account identity by `id`; owners can differ while accounts remain equal. This is a domain decision, not a universal rule. Records generate component-based `equals`, `hashCode`, and `toString` automatically.

## Reading the Example

Trace `first` and `alias` as two names for one object, then compare them with the distinct but logically equal `equal` object. Follow the enum initialization and the member-inner-class construction syntax. At the final assignments, the first account becomes unreachable while `equal` remains reachable.

## First Mental Model

Objects form a graph connected by references. Nested types determine which surrounding context is carried, enums create a fixed set of objects, and equality contracts determine when distinct graph nodes represent the same logical value.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| alias | Another reference to the same object. |
| reachable | Accessible through a chain beginning at a live root. |
| inner class | A non-static nested class associated with an enclosing instance. |
| logical equality | Application-defined equality implemented by `equals`. |

## Exam Traps

- Reassigning a reference does not modify the object or other aliases.
- Garbage-collection eligibility is not a promise of collection time.
- A member inner class requires an enclosing instance.
- `valueOf` uses an enum constant name, not an arbitrary field.
- Equal objects must have equal hash codes, but matching hash codes do not prove equality.

## Quiz

1. An object is referenced only by `a` and `b`. What happens after `a = null`?

   - [ ] A. The object is immediately collected.
   - [ ] B. The object remains reachable through `b`.
   - [ ] C. Both variables become null.
   - [ ] D. The assignment does not compile.

<details>
<summary>Show answer</summary>

B. Assignment changes one reference; the other alias still reaches the object.

</details>

<br>

2. Which expression creates a member inner class `Inner` for an existing `outer`?

   - [ ] A. `new Outer.Inner()`
   - [ ] B. `outer.new Inner()`
   - [ ] C. `Outer.new Inner()`
   - [ ] D. `new outer.Inner()`

<details>
<summary>Show answer</summary>

B. A member inner object is tied to a particular enclosing object.

</details>

<br>

3. Choose two. Which statements follow the `equals`/`hashCode` contract?

   - [ ] A. Equal objects must have equal hash codes.
   - [ ] B. Equal hash codes prove that objects are equal.
   - [ ] C. `x.equals(x)` should be true for a non-null `x`.
   - [ ] D. `x.equals(null)` should throw an exception.

<details>
<summary>Show answer</summary>

A and C. Hash collisions are legal, and equality with null must return false.

</details>

## Debugging

Draw a reference graph when collection or aliasing is unclear. For nested-class errors, identify whether the type is static and whether an enclosing instance exists. For hash-collection failures, compare the exact fields used by `equals` and `hashCode` and check whether those fields changed after insertion.

## Practice Lab

Add an enum constant with a constant-specific method implementation, a static nested validator, and a local class that formats an effectively final prefix. Put logically equal accounts into a `HashSet` and verify that the set contains one logical account.

**Deliverable:** Runnable code plus a reference graph identifying when each created object becomes unreachable.