# Class Design

## Goal

Classes combine state and behavior.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac ClassDesignExample.java
java ClassDesignExample
```

## Construction and State

An object is created with `new`; allocation supplies default field values before its constructor body runs. A constructor has the class name and no return type. It can validate arguments, initialize fields, and invoke another constructor with `this(...)` as its first statement. If no constructor is declared, the compiler provides a no-argument default constructor. Once any constructor is declared, no default constructor is added.

`this` identifies the current instance and resolves a field hidden by a parameter. `final` fields must be definitely assigned by a constructor or initializer and cannot be reassigned. Final references still allow mutation of their referred objects. The example's owner is final, while balance changes only through a validating `deposit` method. That is encapsulation: external code cannot put the account into a negative state by directly assigning a field.

## Initialization Order

For a new object, Java initializes static fields once when the class initializes. For each object it initializes instance fields and instance initializer blocks in source order, then executes the constructor body. A constructor can call another constructor; eventually the chain reaches a constructor that invokes `super()` explicitly or implicitly. Reading a field during initialization may observe its default value when a later initializer has not run yet.

## Project: CLI Contact Book

After completing this unit, build a command-line contact book using `Scanner`, classes, constructors, methods, `ArrayList`, and validation.

- Add a contact with name, email, and phone.
- List contacts with a numbered display.
- Search by a case-insensitive name fragment.
- Reject blank names and duplicate email addresses.
- Keep user interaction in `main`; keep contact rules in a `ContactBook` class.

Suggested commands are `add`, `list`, `find Ada`, and `quit`. Test the program by adding three contacts, finding one, rejecting a duplicate, and explaining which class owns the list.

## Test Your Understanding: Units 01-10

1. Predict `int value = 5 / 2; System.out.println(value);`.
2. Explain why `var value = null;` does not compile.
3. A constructor rejects a negative opening balance. Is that compilation or runtime validation?
4. Trace a `for` loop containing `continue` and state whether its update executes.
5. Write one sentence distinguishing a static field from an instance field.

<details>
<summary>Show answers</summary>


1. `2`; integer division truncates. 2. Java cannot infer one concrete type from null. 3. Runtime validation. 4. Yes, in a `for` loop. 5. Static belongs to the class; instance belongs to one object.

</details>

## Reading the Example

Constructing `Account("Ada", 20)` stores the owner and opening balance after validating that the balance is not negative. `deposit(5)` raises the balance to `25`, so the accessors produce `Ada has 25`.

## First Mental Model

A class is a blueprint and an object is one created instance. A constructor receives starting data and should establish a valid first state.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| object | One value created from a class with `new`. |
| instance | Another name for an object created from a class. |
| constructor | Special code that establishes an object's first valid state. |
| field | A variable stored inside an object. |
| heap | JVM memory where objects and arrays are allocated. |
| stack | Per-thread memory that holds method calls and local variables. |

## Exam Traps

- The constructor name must exactly match the class and has no return type.
- `final` prevents reassignment, not necessarily object mutation.
- A private constructor can prevent external construction but can be used by factory methods inside the class.
- Fields are never polymorphic; methods can be overridden.

## Quiz

1. When an explicit constructor exists, what constructor is automatically supplied? 

   - [ ] A. no-argument 
   - [ ] B. copy 
   - [ ] C. none 
   - [ ] D. private

<details>
<summary>Show answer</summary>

C.

</details>

<br>

2. Choose two. A final field may be assigned 

   - [ ] A. at declaration, 
   - [ ] B. in every constructor path, 
   - [ ] C. repeatedly in a method, 
   - [ ] D. by a subclass after construction

<details>
<summary>Show answer</summary>


A and B.

</details>

<br>

3. Why does `this.balance = balance` commonly appear in a constructor? 

   - [ ] A. it calls another constructor 
   - [ ] B. it distinguishes the field from a shadowing parameter 
   - [ ] C. it creates a static field 
   - [ ] D. it invokes a superclass method

<details>
<summary>Show answer</summary>

B.

</details>

## Debugging

For constructor errors, follow every constructor invocation through `this(...)` or `super(...)` and verify that it is the first statement. Check that each blank final field is assigned exactly once on every constructor path.

## Practice Lab

**Challenge:** Add withdraw to Account. Reject zero, negative, and overdrawn amounts. **Verify:** show one successful and one rejected withdrawal.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
