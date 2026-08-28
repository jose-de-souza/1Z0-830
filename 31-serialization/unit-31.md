[Index](../README.md)

# Object Serialization

## Goal

Serialize a trusted order object graph to bytes, reconstruct its identities and values, distinguish serialized state from transient, static, and superclass state, control stream handles and validation, and reject unexpected graphs before they consume excessive resources.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
java OrderSnapshotApplication
```

Expected output:

```text
Restored: O-600/O-601
Shared customer: true
Transient token: RESTORED
Static environment: TEST
Superclass: DEFAULT constructors=2
Versions: READY/READY/SHIPPED
Handles: true/false
Rejected graph: NotSerializableException
```

## Vocabulary and Purpose

**Serialization** converts an eligible Java object graph into a byte stream. **Deserialization** reconstructs objects from that stream.

`Serializable` is a marker interface. It declares no methods; implementing it marks instances as eligible for standard Java object serialization.

An **object graph** contains a root object and every object reachable through serialized instance fields. Eligibility of the root alone is insufficient. Every reachable, non-transient object must also be serializable.

`ObjectOutputStream` writes graph data and type metadata. `ObjectInputStream` reads that representation and reconstructs objects.

A **stream handle** identifies an object already written to one `ObjectOutputStream`. Repeated references can be encoded as back-references, preserving sharing and cycles while avoiding duplicate graph data.

`serialVersionUID` identifies a declared serialization version for a class. During deserialization, an incompatible stream/class UID produces `InvalidClassException`.

Serialization is a Java-specific representation, not a safe general-purpose data exchange format. Deserializing hostile bytes can instantiate unexpected classes and invoke serialization callbacks. Prefer constrained schemas for untrusted boundaries.

## Minimal Runnable Example

Write and read one serializable value:

```java
byte[] bytes;
try (var target = new ByteArrayOutputStream();
        var output = new ObjectOutputStream(target)) {
    output.writeObject(snapshot);
    bytes = target.toByteArray();
}

try (var input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
    OrderSnapshot restored = (OrderSnapshot) input.readObject();
}
```

`writeObject` can throw `NotSerializableException` if any reached object is ineligible. `readObject` returns `Object`, so a cast or pattern check is required. It can throw both `IOException` and `ClassNotFoundException`.

The bytes must be read with `ObjectInputStream`, not interpreted as ordinary text.

## Reading the Example

`CustomerProfile` is a serializable record shared by two orders. `SnapshotBatch` is the serializable root and defensively copies its array.

`OrderSnapshot` implements `Serializable` and declares `serialVersionUID`. Its state demonstrates several rules:

- `orderId`, `totalCents`, `customer`, and `status` are serialized instance state.
- `sessionToken` is transient and is not written by default.
- static `environment` belongs to the class and is not serialized.
- private `readObject` calls `defaultReadObject`, validates restored state, and reconstructs the transient token.
- `WarehouseContext` is not serializable, so its field is initialized by its no-argument constructor during deserialization.

`SnapshotSerializationService` owns object-stream operations. It installs an `ObjectInputFilter` with graph limits before reading a batch. `roundTripVersions` demonstrates the output stream's handle table and `reset()`.

`OrderSnapshotApplication` verifies graph identity, state categories, constructor behavior, handle reuse, and failure caused by a reachable `LiveConnection` that is not serializable.

## Step-by-Step Execution Trace

Trace the batch round trip:

1. `SnapshotBatch` is written as the root.
2. Its array leads to two `OrderSnapshot` objects.
3. Both snapshots refer to the same `CustomerProfile` instance.
4. The customer is written once; the second reference uses a stream handle.
5. Static `environment` is not part of either object.
6. Transient session tokens are skipped by default serialization.
7. During each snapshot read, the first nonserializable superclass constructor runs.
8. `OrderSnapshot.readObject` restores default fields, validates them, and assigns `RESTORED` to the token.
9. Both restored snapshots point to the same restored customer object, so identity comparison is true.

Trace `roundTripVersions`:

| Write | In-memory status | Stream action | Read result |
| --- | --- | --- | --- |
| first | `READY` | full object written | `READY` |
| second | `SHIPPED` | back-reference to existing handle | same first object, still `READY` |
| third | `SHIPPED` | after `reset`, full object written | distinct object, `SHIPPED` |

`ObjectOutputStream` does not automatically notice later mutations to an object already in its handle table. Use `reset()` or `writeUnshared()` when a new representation is required, while understanding their identity implications.

## Language and API Mechanics

### Serializable Graphs

A class opts in with:

```java
public final class Example implements Serializable {
    private static final long serialVersionUID = 1L;
}
```

Arrays of serializable component values are serializable. Standard collections are often serializable, but their elements must also be eligible. Interface declarations such as `List` do not guarantee that every implementation is serializable.

If a reachable field is not serializable, writing fails at runtime with `NotSerializableException`. Marking that field `transient` excludes it, but only when omission matches the domain rule.

### Default Serialized State

Default serialization includes non-static, non-transient instance fields declared by serializable classes in the hierarchy.

It excludes:

- static fields, because they belong to the loaded class;
- transient fields, because the declaration requests exclusion;
- instance fields declared by nonserializable superclasses.

A transient field restores to its Java default value unless a callback reconstructs it: `null`, `0`, or `false` as appropriate.

Final fields can be restored by deserialization machinery even though constructors do not assign them during ordinary deserialization.

### serialVersionUID

Declare it explicitly:

```java
private static final long serialVersionUID = 1L;
```

Without an explicit declaration, Java computes one from class details. Small source changes can alter the computed value unexpectedly.

Matching UIDs are necessary but not sufficient for semantic compatibility. Removing required state, changing invariants, or changing field meanings can still break behavior even when the UID is unchanged.

Changing the UID deliberately rejects old serialized forms with `InvalidClassException`.

### Constructors and Inheritance

Constructors of serializable classes do not normally run during deserialization. Their fields are restored from stream data.

For a serializable subclass whose superclass is not serializable:

1. The first nonserializable superclass must have an accessible no-argument constructor.
2. That constructor runs during deserialization.
3. Its instance fields receive constructor/default initialization, not serialized values.
4. Serializable subclass fields are restored from the stream.

If the first nonserializable superclass lacks an accessible no-argument constructor, deserialization fails with `InvalidClassException`.

### Custom writeObject and readObject

A serializable class can define private callbacks with exact signatures:

```java
private void writeObject(ObjectOutputStream output) throws IOException
private void readObject(ObjectInputStream input)
        throws IOException, ClassNotFoundException
```

Typical implementations call `defaultWriteObject()` or `defaultReadObject()` and then handle additional state.

`readObject` should validate invariants and throw `InvalidObjectException` for unacceptable state. Constructors did not validate the reconstructed serializable object, so validation must not be assumed.

Other hooks include `readObjectNoData`, `writeReplace`, and `readResolve`. Replacement and resolution hooks can substitute objects and affect identity. Use them sparingly because they make lifecycle behavior less obvious.

### Stream Headers and Ordering

Constructing `ObjectOutputStream` writes a stream header. Constructing `ObjectInputStream` reads a header and can block while waiting for it on connected streams.

Write and read values in the same logical order and compatible types:

```java
output.writeInt(3);
output.writeObject(snapshot);

int count = input.readInt();
OrderSnapshot value = (OrderSnapshot) input.readObject();
```

Reading with the wrong method or order can throw `OptionalDataException`, `StreamCorruptedException`, `EOFException`, or a cast failure.

### Handle Tables, reset, and Unshared Values

Within one output stream, writing the same object again usually writes a back-reference. Mutations after the first write are not captured by a later ordinary `writeObject` call.

`reset()` clears the output stream's remembered handles and writes a reset marker. Later objects are serialized afresh. The matching input stream processes that marker automatically.

`writeUnshared` writes one object as unshared for that call; `readUnshared` requires corresponding semantics. References inside the graph can still have nuanced sharing behavior. Prefer ordinary graph preservation unless a clear protocol requires otherwise.

### Object Input Filters

An `ObjectInputFilter` examines deserialization information before objects are fully accepted. A filter can consider:

- serial class;
- graph depth;
- reference count;
- array length;
- stream byte count.

It returns `ALLOWED`, `REJECTED`, or `UNDECIDED`. Filters can be installed per stream or through broader configuration.

Filters reduce risk and resource abuse but do not turn Java serialization into a safe format for arbitrary hostile input. Use allowlists and narrow limits when deserialization cannot be avoided.

## Comparison Tables

### State Participation

| State | Written by default? | Restored behavior |
| --- | --- | --- |
| ordinary instance field | yes | value from stream |
| transient instance field | no | Java default or custom callback value |
| static field | no | current loaded-class value |
| nonserializable superclass field | no | superclass constructor/default value |
| reachable serializable object | yes | reconstructed with graph identity |
| reachable nonserializable object | no successful write | `NotSerializableException` |

### Lifecycle Methods

| Mechanism | When used | Main purpose |
| --- | --- | --- |
| constructor | ordinary `new` | establish new object |
| `writeObject` | serialization callback | customize written state |
| `readObject` | deserialization callback | restore and validate state |
| `readResolve` | after read | replace restored object |
| `writeReplace` | before write | replace object to serialize |
| nonserializable superclass constructor | deserializing subclass | initialize excluded superclass state |

### Data Format Choices

| Format | Strength | Concern |
| --- | --- | --- |
| Java serialization | preserves Java object graphs and identity | Java-specific, fragile evolution, unsafe for untrusted data |
| JSON | interoperable and inspectable | type/identity mapping is explicit |
| database rows | queryable durable state | schema and mapping required |
| custom binary schema | compact and controlled | tooling and schema evolution required |

## Boundary and Failure Cases

A serializable root can still fail because one deeply nested field is not serializable. The exception names a class, not necessarily the full field path from the root.

Static state can differ after reading because it reflects the current class, not the write-time class state. Transient state can be null even when it was non-null before writing.

Records can implement Serializable, but their deserialization behavior differs from ordinary classes: record canonical construction and component validation rules matter. Do not assume every ordinary-class callback behaves identically for records.

Corrupted data can cause `StreamCorruptedException`, truncated data can cause `EOFException`, missing classes can cause `ClassNotFoundException`, and incompatible UIDs can cause `InvalidClassException`.

Serializing a singleton or enum has special identity considerations. Enum serialization preserves enum constants by name and ignores ordinary serial field customization; enums are generally safer singleton representations than `readResolve` patterns.

The handle table can retain references and consume memory during long-running writes. Periodic `reset()` can release remembered graph references but changes back-reference behavior.

Deserialization callbacks can observe partially reconstructed graphs. Avoid invoking overridable methods or publishing `this` during restoration.

Never deserialize arbitrary bytes merely to inspect them. Apply filtering before `readObject`, constrain source trust, size, classes, and graph complexity, or use a safer format.

## Exam-Level Combinations

Predict excluded state:

```java
class Item implements Serializable {
    static int version = 1;
    transient String token = "A";
    String name = "book";
}
```

After writing an item, changing `version` to `2`, and reading it, `version` remains `2`, `token` is null by default, and `name` is restored as `book`.

Trace graph identity:

```java
Customer customer = new Customer();
Order first = new Order(customer);
Order second = new Order(customer);
```

When both orders are serialized in one graph, their restored customer references normally point to the same restored object.

Predict repeated writes:

```java
output.writeObject(order);
order.status = "SHIPPED";
output.writeObject(order);
```

Reading twice normally returns the same object reference containing the state captured by the first write. The second write is a back-reference.

Understand constructor selection: if serializable `Child` extends nonserializable `Parent`, `Parent()` runs during deserialization but `Child()` does not. Parent fields are initialized by `Parent()`, while child serializable fields come from stream data.

Custom callbacks must use exact private signatures. An overloaded or incorrectly typed method is merely an ordinary method and is not invoked by serialization machinery.

A filter returning `UNDECIDED` does not mean allowed forever. Other configured filters or default behavior may still determine the final status. Returning `REJECTED` causes deserialization failure.

## Practical Design Tradeoffs

Use Java serialization only when Java-specific graph preservation is truly required and both producer and consumer are controlled. It is usually a poor long-term persistence or cross-service contract.

Keep serialized classes small and deliberate. Declare UIDs, document invariants, avoid embedding live resources, and test compatibility with representative old data before deployment.

Do not serialize database connections, threads, file handles, sockets, executors, or dependency-injection infrastructure. Persist stable data needed to reconstruct behavior instead.

Treat `readObject` as an input boundary. Validate ranges, required references, collection sizes, and cross-field invariants before accepting restored state.

Apply allowlist-oriented filters and strict graph limits. Authentication or encryption of bytes does not replace validation, and filtering does not replace source trust.

Prefer schema-based formats for durable business records. Explicit schemas make evolution, interoperability, review, and security boundaries clearer than implicit Java object layout.

## Quiz

1. What does implementing `Serializable` provide directly?

   - [ ] A. A required `serialize()` method
   - [ ] B. Eligibility for standard Java serialization
   - [ ] C. Automatic encryption
   - [ ] D. Cross-language compatibility

<details>
<summary>Show answer</summary>

B. Serializable is a marker interface with no methods.

[Read more](#serializable-graphs)

</details>

<br>

2. What happens when a serialized graph reaches a nonserializable, non-transient object?

   - [ ] A. The object is silently skipped.
   - [ ] B. Writing can throw `NotSerializableException`.
   - [ ] C. Java converts it to text.
   - [ ] D. Only that object's static fields are written.

<details>
<summary>Show answer</summary>

B. Every reachable object included in the graph must be serializable.

[Read more](#serializable-graphs)

</details>

<br>

3. Which field is excluded from default serialization?

   - [ ] A. An ordinary instance field
   - [ ] B. A final serializable field
   - [ ] C. A transient instance field
   - [ ] D. A referenced serializable record

<details>
<summary>Show answer</summary>

C. transient explicitly excludes an instance field from default serialized state.

[Read more](#default-serialized-state)

</details>

<br>

4. What normally happens to a static field during deserialization?

   - [ ] A. Its write-time value is restored.
   - [ ] B. It retains the current loaded-class value.
   - [ ] C. It becomes transient automatically.
   - [ ] D. It causes `NotSerializableException`.

<details>
<summary>Show answer</summary>

B. Static fields belong to the class and are not object state in the stream.

[Read more](#default-serialized-state)

</details>

<br>

5. Which constructor runs when a serializable subclass has a nonserializable superclass?

   - [ ] A. Every constructor in the hierarchy
   - [ ] B. Only the serializable subclass constructor
   - [ ] C. The first nonserializable superclass's accessible no-argument constructor
   - [ ] D. No constructor under any circumstances

<details>
<summary>Show answer</summary>

C. Serializable-class constructors are skipped, while excluded superclass state is initialized normally.

[Read more](#constructors-and-inheritance)

</details>

<br>

6. Why declare `serialVersionUID` explicitly?

   - [ ] A. To encrypt fields
   - [ ] B. To control the declared compatibility identifier
   - [ ] C. To serialize static fields
   - [ ] D. To close object streams

<details>
<summary>Show answer</summary>

B. An explicit UID avoids accidental changes to a compiler-computed identifier.

[Read more](#serialversionuid)

</details>

<br>

7. What does a second `writeObject` of the same object usually write on one stream?

   - [ ] A. A fresh copy reflecting every mutation
   - [ ] B. A back-reference to its existing handle
   - [ ] C. Nothing at all and no marker
   - [ ] D. A class loader

<details>
<summary>Show answer</summary>

B. The stream handle table preserves identity and avoids rewriting the object.

[Read more](#handle-tables-reset-and-unshared-values)

</details>

<br>

8. What is the effect of `ObjectOutputStream.reset()`?

   - [ ] A. It closes the stream.
   - [ ] B. It clears remembered handles so later objects are written afresh.
   - [ ] C. It rewinds the destination bytes.
   - [ ] D. It changes every serialVersionUID.

<details>
<summary>Show answer</summary>

B. Reset changes future back-reference behavior without rewinding prior output.

[Read more](#handle-tables-reset-and-unshared-values)

</details>

<br>

9. What should invalid restored state trigger from `readObject`?

   - [ ] A. Silent acceptance
   - [ ] B. `InvalidObjectException`
   - [ ] C. `InterruptedException`
   - [ ] D. A static field update only

<details>
<summary>Show answer</summary>

B. readObject should reject violated invariants with an object-validation failure.

[Read more](#custom-writeobject-and-readobject)

</details>

<br>

10. What can an `ObjectInputFilter` limit?

   - [ ] A. Only console formatting
   - [ ] B. Classes, depth, references, arrays, and stream size
   - [ ] C. Java package imports
   - [ ] D. Garbage collection pauses

<details>
<summary>Show answer</summary>

B. Filters inspect graph metadata and can reject dangerous or excessive input.

[Read more](#object-input-filters)

</details>

## Debugging

For `NotSerializableException`, start with the named class and trace reachable, non-static, non-transient fields from the root. Decide whether the value is stable data, derived state, or a live resource that should not be serialized.

For missing or unexpected state, classify each field as ordinary instance, transient, static, or declared by a nonserializable superclass. Check custom callback signatures and whether `defaultReadObject` or `defaultWriteObject` was called.

For stale repeated-write state, check whether the same output stream handle was reused. Reproduce with identity comparisons, then decide whether graph sharing, `reset`, or unshared semantics match the protocol.

For read failures, preserve the exact exception, compare UIDs and class availability, verify write/read order, and inspect filter rejection. Do not disable filters or deserialize untrusted data merely to investigate it.

## Practice Lab

Extend the order snapshot feature with compatibility and validation boundaries.

1. Add a serializable shipping address shared by multiple snapshots and prove restored identity.
2. Add ordinary, static, and transient fields; predict each restored value before running.
3. Reconstruct one transient derived value in a correctly signed private `readObject`.
4. Reject an invalid total, missing ID, or oversized collection with `InvalidObjectException`.
5. Extend a nonserializable superclass and prove which constructor and fields participate.
6. Write one mutable snapshot twice before and after `reset`, then compare identity and status.
7. Add a reachable live resource, observe `NotSerializableException`, and replace it with stable reconstructable data.
8. Configure an allowlist-oriented `ObjectInputFilter` with depth, reference, array, and byte limits.
9. Deliberately mismatch primitive/object read order and label the resulting failure.
10. Document a version change, choose whether to retain or change `serialVersionUID`, and test old representative bytes.

Keep object-stream mechanics in a serialization service and keep live infrastructure out of serialized domain graphs. Compile with `javac --release 21 -Xlint:all -Werror *.java`, use bounded in-memory bytes, write exact expected output first, and never deserialize untrusted input as a debugging shortcut.
