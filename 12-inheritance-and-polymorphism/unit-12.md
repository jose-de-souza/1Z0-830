# Inheritance and Interfaces

## Goal

Inheritance models an is-a relationship; interfaces model capabilities.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac InheritanceExample.java
java InheritanceExample
```

## Inheritance and Overriding

Every class except `Object` has one direct superclass. A subclass constructor must invoke a superclass constructor, directly with `super(...)` as its first statement or implicitly with `super()`. The example gives `Animal` ownership of the common name and lets `Dog` supply the behavior that varies. An abstract method has no body and obligates a concrete subclass to implement it.

An overriding instance method uses the same signature and a compatible covariant return type. It cannot reduce access, throw broader checked exceptions, or override a `final`, `private`, or static method. Dynamic dispatch selects the overriding method from an object's runtime type: the declared `Animal` reference still invokes `Dog.speak()`. In contrast, field access and static method selection use the reference's compile-time type.

## Interfaces and Casts

An interface may declare abstract methods, default methods, static methods, and private helper methods. A class can implement many interfaces but extend only one class. Default-method conflicts require a class override when two unrelated interfaces provide the same default. Casting narrows a reference at compile time and, unless the type is provably incompatible, is checked at runtime. `instanceof` safely tests compatibility and can bind a pattern variable.

## Reading the Example

The variable is declared as `Animal`, but it refers at runtime to a `Dog` named `Mika`. Dynamic dispatch selects `Dog.speak()`, so `animal.speak()` returns and prints `Mika says woof`.

## First Mental Model

Inheritance lets a specialized object reuse a general shape. Polymorphism means a general reference can call behavior chosen by the actual object at runtime.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| inheritance | Deriving a class from another class. |
| override | A subclass implementation replacing inherited instance behavior. |
| polymorphism | Using one declared type for values with different runtime behavior. |
| dynamic dispatch | Selecting an overridden method from an object runtime type. |

## Exam Traps

- Constructors are not inherited or overridden.
- `private` methods are not overridden; a same-named subclass method is independent.
- `super.method()` invokes the immediate superclass implementation.
- An abstract class may have constructors and concrete methods.

## Quiz

1. A reference is declared `Animal` but refers to `new Dog()`. Which `speak` runs? 

   - [ ] A. Animal 
   - [ ] B. Dog 
   - [ ] C. both 
   - [ ] D. compile error

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. A class can 

   - [ ] A. extend two classes, 
   - [ ] B. implement two interfaces, 
   - [ ] C. be abstract without abstract methods, 
   - [ ] D. override a final method

<details>
<summary>Show answer</summary>


B and C.

</details>

<br>

3. Can an overriding method change `public` to `protected`? 

   - [ ] A. yes 
   - [ ] B. no

<details>
<summary>Show answer</summary>

B. It would reduce accessibility.

</details>

## Debugging

For surprising polymorphic behavior, separate the reference declared type from the object runtime type. Compiler errors depend on the declared type; overridden instance-method selection depends on the runtime type.

## Practice Lab

**Challenge:** Add a second Animal subtype and call speak through Animal references. **Verify:** explain dynamic dispatch.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
