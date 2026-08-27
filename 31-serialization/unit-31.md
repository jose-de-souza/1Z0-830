# Serialization

## Goal

Serialization writes an eligible object graph to bytes and later reconstructs it.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac SerializationExample.java
java SerializationExample
```

## Mechanics and Example

A serializable class implements `Serializable`. `ObjectOutputStream` writes objects and `ObjectInputStream` reads them. Serialization follows references from the root, so every reachable object that is not excluded must also be serializable. Otherwise writing fails with `NotSerializableException`; the example catches that specific failure.

`transient` instance fields are skipped and restore to their default value unless custom logic reconstructs them. Static fields belong to the class, not an individual object, so object streams do not preserve them. Declare an explicit `serialVersionUID` to state the compatible serialized form deliberately; a mismatch during reading causes `InvalidClassException`.

Private `writeObject(ObjectOutputStream)` and `readObject(ObjectInputStream)` methods can customize a serializable class. They commonly call `defaultWriteObject` or `defaultReadObject` and then handle derived, validated, encrypted, or transient state. These hooks must preserve class invariants, and `readObject` must treat incoming data as hostile.

Serialization includes serializable superclass state. If a superclass is not serializable, its fields are not restored from the stream; its accessible no-argument constructor runs during deserialization. The first nonserializable superclass therefore needs an accessible no-argument constructor. Constructors of serializable classes themselves do not run during ordinary deserialization.

## Project: File-Backed Order Tracker

Build an order tracker using collections, streams, dates, and NIO.2 files.

- Model an order with ID, customer name, amount, status, and creation date.
- Load and save one order per line in a UTF-8 text file.
- Filter paid orders and calculate their total using streams.
- Sort by creation date and print a compact report.
- Use try-with-resources for every reader or writer.

Test the tracker by restarting it, filtering one status, and checking the calculated paid total.

## Reading the Example

A `User` root refers to a serializable `Address`, proving that the graph is restored. Its transient token resets and static organization is not restored. `User` extends a nonserializable base; the constructor counter proves that the first nonserializable superclass constructor runs during deserialization while the serializable subclass constructor does not. A second write catches `NotSerializableException`.

## First Mental Model

Serialization turns an object graph into bytes; deserialization rebuilds objects from bytes. Treat those bytes as data that must come from a trusted source.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| serialization | Converting eligible Java objects into bytes. |
| deserialization | Reconstructing Java objects from serialized bytes. |
| transient | A field modifier that excludes an instance field from serialization. |
| object graph | One object and the other objects reachable through its references. |

## Exam Traps

- Deserializing untrusted bytes can execute unexpected object-graph behavior; prefer safer data formats and filtering at trust boundaries.
- A serializable root is insufficient when a reachable, non-transient field refers to a nonserializable object.
- Transient fields restore to default values, and static fields retain current class state.
- An incompatible `serialVersionUID` causes `InvalidClassException`; matching IDs do not make arbitrary structural changes safe.
- The first nonserializable superclass constructor runs during deserialization, not constructors of serializable classes.

## Quiz

1. Which marker interface makes an object eligible for standard Java serialization?

	- [ ] A. `Serializable`
	- [ ] B. `Closeable`
	- [ ] C. `Runnable`
	- [ ] D. `Comparable`

<details>
<summary>Show answer</summary>

A. Serializable marks a type as eligible for object-stream serialization.

</details>

<br>

2. Choose two. Which statements about `transient` are true?

	- [ ] A. Transient instance fields are serialized normally.
	- [ ] B. Transient instance fields are skipped.
	- [ ] C. Static fields are class state rather than serialized object state.
	- [ ] D. Transient alone makes deserialization safe for untrusted bytes.

<details>
<summary>Show answer</summary>


B and C. Transient controls a field's serialized state; it is not a complete security boundary.

</details>

<br>

3. What happens when a serializable root reaches a nonserializable object through a non-transient field?

	- [ ] A. Writing can throw `NotSerializableException`.
	- [ ] B. The field is always skipped automatically.
	- [ ] C. The object becomes transient automatically.
	- [ ] D. Only the static fields are written.

<details>
<summary>Show answer</summary>

A. Serialization traverses the reachable graph unless a field is excluded, so each reached object must be eligible.

</details>

## Debugging

For `NotSerializableException`, inspect the class named by the exception and trace the field path from the root. Decide whether that state should implement `Serializable`, become transient, or be represented differently. For failed reads, compare `serialVersionUID`, inheritance changes, and custom `readObject` invariants. Never diagnose untrusted bytes by deserializing them without controls.

## Practice Lab

**Challenge:** Add serializable preferences with ordinary and transient state, preserve an invariant with custom write/read hooks, and extend a nonserializable superclass whose no-argument constructor records calls. Prove which constructors and fields participate, then catch a reachable nonserializable failure.

**Verify:** predict all restored instance, transient, and static values before running. Explain each explicit `serialVersionUID`, and describe where `readObject` would validate restored preferences if custom logic were required.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
