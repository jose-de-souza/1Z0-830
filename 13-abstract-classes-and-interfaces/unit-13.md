# Abstract Classes and Interfaces

## Goal

Abstract classes share a partial implementation; interfaces model a capability.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac AbstractionExample.java
java AbstractionExample
```

## Mechanics and Example

An abstract class cannot be instantiated but may define constructors, fields, concrete methods, and abstract methods. An interface can be implemented by many unrelated classes; it can have default, static, and private methods, but its abstract instance methods are public. `Invoice` extends `Document` and implements `Payable`, showing that one class may inherit implementation from one class while advertising many capabilities.

## Reading the Example

1. The JVM enters `main`.
2. `new Invoice(15)` creates one Invoice object. Its constructor receives the primitive value `15` and stores it in the object's final `amount` field.
3. The object reference is assigned to a variable declared as `Payable`. That variable can call only methods promised by `Payable`, so the next line can call `amount()` but cannot call `kind()`.
4. Dynamic dispatch invokes `Invoice.amount()`, because the actual object is an Invoice. The method returns `15`.
5. `println` converts that returned number to output text and writes it to the console.

The object itself does not become a different type when assigned to `Payable`; only the operations visible through the variable change. This distinction between an object's runtime type and a variable's declared type is fundamental to polymorphism.

`Invoice` extends an abstract document and implements `Payable`.

## First Mental Model

An abstract class can hold state, constructors, and concrete behavior but cannot be instantiated. Interfaces describe capabilities; a class can implement many interfaces but extend one class. An abstract method must be implemented by a concrete subclass.

An abstract class is an unfinished shared blueprint; an interface is a promise of a capability. A concrete class supplies the missing behavior.

## Glossary

Think of a **class** as a blueprint for creating objects. An **object** is one value created from that blueprint. A **method** is a named action an object or class can perform. A **contract** is a promise about which methods are available, without necessarily specifying every implementation detail.

An **abstract class** is an incomplete blueprint. It is useful when related objects should share some common design, but the base type is too general to create directly. An **interface** is a capability contract: it says, "a value of this type can do this action." `Payable` promises an `amount()` method. It does not say how that amount is stored or calculated.

The keywords have different jobs. `extends` means a class inherits from one parent class. `implements` means a class promises to satisfy an interface. `abstract` means a class or method deliberately leaves work for a subclass. `final` on `Invoice` means no later class may extend it.

## Exam Traps

Constructors are not inherited or overridden. A concrete subclass must implement inherited abstract methods. A class can implement many interfaces but directly extend only one class.

Interfaces can contain default and static methods. Constructors are not inherited.

## Quiz

1. Can a Java class implement two interfaces?

	- [ ] A. Yes
	- [ ] B. No
	- [ ] C. Only if it is abstract
	- [ ] D. Only if both interfaces are empty

<details>
<summary>Show answer</summary>

A. A class may implement many interfaces but may extend only one class.

</details>

<br>

2. Choose two. What may an abstract class declare?

	- [ ] A. Constructors
	- [ ] B. Instance fields
	- [ ] C. Direct instances created with `new`
	- [ ] D. Only abstract methods

<details>
<summary>Show answer</summary>


A and B. Abstract classes can contain state and concrete methods; they simply cannot be instantiated directly.

</details>

<br>

3. What can target an interface with exactly one abstract method?

	- [ ] A. A lambda expression
	- [ ] B. A constructor declaration
	- [ ] C. A field initializer only
	- [ ] D. A package declaration

<details>
<summary>Show answer</summary>

A. Such an interface is functional and can provide the target type for a lambda.

</details>

## Debugging

If a concrete class does not compile, list every inherited abstract method and compare signatures exactly. For default-method conflicts, identify both inherited implementations and override the method deliberately.

## Practice Lab

**Challenge:** Add a Subscription class implementing Payable. Store both objects as Payable. **Verify:** explain interface visibility.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
