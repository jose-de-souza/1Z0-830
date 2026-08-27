# Static Members and Initialization

## Goal

Static members belong to a class, while instance members belong to each object. Initialization order determines which values are available when constructors and methods execute.

## Run This Unit Independently

Open a terminal in this unit's directory:

```text
javac StaticInitializationExample.java
java StaticInitializationExample
```

## Class and Object State

Static fields initialize once when the JVM initializes their class. Instance fields initialize once for each new object, before its constructor body. Static methods have no implicit `this`, so they cannot directly read instance fields. An instance method can access both instance and static members.

## Order of Work

Static field initializers and static blocks run in source order during class initialization. For each object, Java first invokes a superclass constructor chain, initializes instance fields and initializer blocks in source order, then executes the selected constructor body. The example prints from a static initializer method, then creates an object whose field derives from the static value.

## Reading the Example

Before `main` creates an object, the static `BASE` initializer calls `initialize()`, prints `static initialization`, and stores `40`. The new object then initializes its instance field as `BASE + 1`, so the next line prints `41`.

## First Mental Model

Static data belongs to the class as a whole. Instance data belongs to one object. Learn which one is created first before tracing constructors.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| static member | State or behavior belonging to a class rather than one object. |
| instance member | State or behavior belonging to an object. |
| initializer | Code that establishes class or object state. |
| initialization order | The sequence in which Java initializes fields and blocks. |

## Exam Traps

- Class initialization is triggered by active use, not merely by compiling source.
- Static fields are shared by all instances.
- A static method may receive an object reference but has no implicit instance.
- Reading an instance field before its initializer runs can observe a default value.

## Quiz

1. Static state belongs to 

   - [ ] A. object 
   - [ ] B. class

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. Static methods can access 

   - [ ] A. static fields 
   - [ ] B. `this` 
   - [ ] C. instance fields directly 
   - [ ] D. parameters

<details>
<summary>Show answer</summary>


A and D.

</details>

<br>

3. Instance fields initialize 

   - [ ] A. after a constructor body 
   - [ ] B. before it

<details>
<summary>Show answer</summary>

B.

</details>

## Debugging

For initialization-order bugs, write a numbered trace of static fields, static blocks, instance fields, instance blocks, and constructors. Run the program in a fresh JVM when static state from an earlier experiment could mislead you.

## Practice Lab

**Challenge:** Create two instances and add an instance initializer print. **Verify:** show static initialization once and instance initialization twice.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
