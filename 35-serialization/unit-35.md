[Index](../README.md) | Previous: [34 Byte and Character I/O](../34-byte-and-character-io/unit-34.md) | Next: [36 Threads and Virtual Threads](../36-threads-and-virtual-threads/unit-36.md)

# Object Serialization

| | |
| --- | --- |
| Exam objective | Using Java I/O API: serialize and de-serialize Java objects. |
| Prerequisites | [Unit 34](../34-byte-and-character-io/unit-34.md) (byte streams, wrapping), [Unit 13](../13-inheritance-and-polymorphism/unit-13.md) (constructors in a class hierarchy) and [Unit 17](../17-records-sealed-and-patterns/unit-17.md) (records). |
| Study time | About 4 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1 hour for the lab. |

## Goal

After this unit you can write an object to a stream and read it back. You can say which classes can be written and what happens with one that cannot. For every field of an object that is read back you can say what value it has: the value that was written, a default, or the result of a constructor. You can say which constructors run during reading. And you can follow what happens when the same object is written to a stream more than once.

## First Mental Model

To serialize an object is to turn it into a row of bytes: the name of its class and the values of its fields. The bytes can go into a file or over a network. To deserialize is to build an object from such bytes again, at another time or in another program.

Three things about this process explain nearly every question.

**Reading builds the object from the bytes, not with the constructor.** The fields of the new object are filled in directly with the values from the stream. For a class that is serializable, no constructor runs and no field initialiser runs. A field that was not in the stream is left at the default of its type: 0, `false` or `null`.

**Writing follows references.** An object's fields refer to other objects, and those have to be in the stream too, or the object could not be rebuilt. So one call writes a whole web of objects. Each of them must be of a class that allows it. An object that is reached twice is written once.

**The class has to agree.** A class allows serialization by implementing the marker interface `Serializable`. It can keep single fields out with the word `transient`.

## Vocabulary

| Term | Meaning |
| --- | --- |
| to serialize | To write an object as bytes. |
| to deserialize | To build an object from such bytes. |
| `Serializable` | An interface without methods, in `java.io`; a class that implements it may be serialized. |
| object graph | An object together with everything reachable from it through references. |
| `transient` | A field modifier: this field is not written. |
| `serialVersionUID` | A `long` constant that identifies the version of a serializable class. |
| `ObjectOutputStream`, `ObjectInputStream` | The high-level streams that write and read objects. |
| `NotSerializableException` | Thrown when writing reaches an object whose class is not serializable. |
| back reference | A short entry in the stream that says "the same object as before", written when an object is met again. |

## Run This Unit

Open a terminal in this folder. The main example saves snapshots of orders. `CustomerProfile` and `SnapshotBatch` are serializable records, `OrderSnapshot` is a serializable class with a superclass, `WarehouseContext`, that is not serializable, `SnapshotSerializationService` writes and reads, and `OrderSnapshotApplication` shows what comes back. It works in memory and creates no file.

```sh
javac --release 21 -Xlint:all -Werror CustomerProfile.java WarehouseContext.java OrderSnapshot.java SnapshotBatch.java SnapshotSerializationService.java OrderSnapshotApplication.java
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

The [Worked Trace](#worked-trace) follows the eight lines.

## Writing and Reading Objects

**Rule: `ObjectOutputStream.writeObject(object)` writes an object of a `Serializable` class; `ObjectInputStream.readObject()` returns the next object as an `Object`, which has to be cast.**

The examples of this unit use two small helper methods, which stand in every file:

```java
static byte[] write(Object... values) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
        for (Object value : values) {
            output.writeObject(value);
        }
    }
    return bytes.toByteArray();
}

static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
    try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
        return input.readObject();
    }
}
```

Both object streams are wrappers around a byte stream. Here that is an array in memory; with `new FileOutputStream("orders.ser")` inside, the bytes go to a file.

`readObject()` declares two checked exceptions: `IOException`, and `ClassNotFoundException` for the case that the class named in the stream is not available to the reading program.

`RoundTrip.java`:

```java
Order original = new Order("O-600", 1200, new ArrayList<>(List.of("KB-21", "MS-10")));
byte[] bytes = write(original);
Object restored = read(bytes);
Order order = (Order) restored;
```

The restored object has the same field values and is a different object: `order == original` is `false`. Whether `equals` says they are equal depends on the class; this `Order` does not override it.

A stream can hold several objects, and primitive values between them, written with `writeInt`, `writeUTF` and their relatives. They must be read in the order and with the methods that match the writing. `null` can be written and read. Reading past the last value throws `EOFException`; there is no return value that means "end".

```sh
javac --release 21 -Xlint:all -Werror RoundTrip.java
java RoundTrip
```

Expected output:

```text
O-600 1200 [KB-21, MS-10] | false false Order true
first 42 O-600 null last
the end of the stream is an EOFException
```

## Serializable Graphs

**Rule: writing an object writes every object reachable from it through fields that are neither `static` nor `transient`; if one of them is of a class that is not serializable, `writeObject` throws `NotSerializableException`.**

`ObjectGraphs.java` has an `Order` with a `Customer`, a list and an array. Strings, the wrapper classes, arrays, records that say so, enums and the standard collections such as `ArrayList` and `HashMap` are serializable, provided their elements are.

```java
@SuppressWarnings("serial")
static class Session implements Serializable {
    private static final long serialVersionUID = 1L;
    final String user = "ana";
    final Connection connection = new Connection();
}
```

`Session` is serializable, and `Connection` is not. The class compiles; the compiler only warns, and the annotation silences the warning so that the file passes `-Werror`. Writing a `Session` fails when the program runs, with a `NotSerializableException` whose message names `Connection`.

What decides is the object, not the declared type of the field. A field of type `Object` or `List` is fine as long as what it refers to is serializable, and a field that is `null` causes no trouble whatever its type.

**Rule: within one stream, an object that is reached more than once is written once; after reading, the references lead to one object again.**

```java
Order[] restored = (Order[]) read(write((Object) new Order[] {first, second}));
System.out.println((restored[0].customer == restored[1].customer) + " "
        + (restored[0].customer == customer));
```

Both orders had the same customer object, and both restored orders share one customer object, which is a new one. The shape of the graph is kept; the identity with the originals is not. Two orders that are written to two different streams come back with a customer each.

```sh
javac --release 21 -Xlint:all -Werror ObjectGraphs.java
java ObjectGraphs
```

Expected output:

```text
O-600 [KB-21] 2 Lisbon
true false
Porto Lisbon
false
not serializable: ObjectGraphs$Connection
not serializable: ObjectGraphs$Connection
```

## transient and static Fields

**Rule: a `transient` field is not written, and after reading it has the default value of its type, whatever its initialiser says; a `static` field is not part of any object and is not written either.**

`TransientAndStatic.java`:

```java
static String environment = "PRODUCTION";
static final int LIMIT = 3;

String user = "ana";
int attempts = 2;
transient String token = "SECRET";
transient int retries = 5;
transient boolean verified = true;
transient List<String> cache = new ArrayList<>();
```

| Field | Before writing | After reading | Why |
| --- | --- | --- | --- |
| `user` | `bo` | `bo` | Written and read. |
| `attempts` | 2 | 2 | Written and read. |
| `token`, transient | `CHANGED` | `null` | Not in the stream; the initialiser `"SECRET"` does not run. |
| `retries`, transient | 5 | 0 | The default of `int`. |
| `verified`, transient | `true` | `false` | The default of `boolean`. |
| `cache`, transient | an empty list | `null` | No `new ArrayList<>()` either. |
| `environment`, static | `PRODUCTION` | `TEST` | The program set it to `TEST` after writing; the class has one value, and reading does not touch it. |

The static field shows whatever the class holds at the moment you look. If the reading program is a fresh one, that is the value from the class's own initialiser.

`transient` is used for what must not or cannot be saved: passwords, values that can be computed again, and objects of classes that are not serializable. Marking such a field `transient` is the usual cure for a `NotSerializableException`.

```sh
javac --release 21 -Xlint:all -Werror TransientAndStatic.java
java TransientAndStatic
```

Expected output:

```text
bo 2 CHANGED 5 true [] PRODUCTION 3
bo 2 null 0 false null TEST 3
ana 2 SECRET 5 true [] TEST 3
```

## Constructors and Inheritance

**Rule: when an object is read, no constructor and no initialiser of a serializable class runs; the constructor without parameters of the nearest superclass that is not serializable does run, and that superclass's fields get the values it gives them.**

`ConstructorsAndInheritance.java` has three classes in a line: `Warehouse`, which is not serializable; `Order`, which extends it and implements `Serializable`; and `ExpressOrder`, which extends `Order`. Each constructor prints when it runs.

Creating an `ExpressOrder` prints all three. Reading one back prints `Warehouse() runs` alone.

| Field | In class | Before writing | After reading | Why |
| --- | --- | --- | --- | --- |
| `zone` | `Warehouse`, not serializable | `changed zone` | `zone from the constructor` | Not written. The initialiser and the constructor of `Warehouse` run. |
| `status` | `Order` | `changed status` | `changed status` | From the stream. |
| `checks` | `Order` | 7 | 7 | From the stream. |
| `courier` | `ExpressOrder` | `van` | `van` | From the stream. |

Three more facts follow from the picture of a class line with a border in it:

- `Serializable` is inherited. `ExpressOrder` does not name the interface and is serializable because `Order` is.
- The fields of the classes above the border are not saved. What they held is lost.
- The class just above the border must have a constructor without parameters that the subclass can reach. If it has none, writing succeeds and reading throws `InvalidClassException` with the text `no valid constructor`. `Object` has such a constructor, which is why a serializable class that extends nothing has no problem.

```sh
javac --release 21 -Xlint:all -Werror ConstructorsAndInheritance.java
java ConstructorsAndInheritance
```

Expected output:

```text
creating:
  Warehouse() runs
  Order() runs
  ExpressOrder() runs
reading:
  Warehouse() runs
zone from the constructor | changed status | 7 | van
  Warehouse() runs
true false
InvalidClassException: ConstructorsAndInheritance$DepotOrder; no valid constructor
```

## Records, Versions and Custom Reading

**Rule: a record is read by calling its canonical constructor with the component values from the stream, so the checks in that constructor apply; an ordinary class is filled in without any constructor.**

`RecordsAndVersions.java` counts constructor calls:

```java
record Line(String sku, int quantity) implements Serializable {
    Line {
        constructorCalls++;
        if (quantity < 0) {
            throw new IllegalArgumentException("negative quantity");
        }
    }
}
```

Reading the record raises the counter; reading the ordinary class `Parcel` does not. A record that is serializable needs no further care: `transient` has no place in it, since components cannot be transient, and its `serialVersionUID` is 0 unless declared.

**Rule: `serialVersionUID` is the version number that is written with every object; if the class that reads has another number than the class that wrote, reading throws `InvalidClassException`.**

```java
private static final long serialVersionUID = 42L;
```

The declaration must be exactly this: `static`, `final`, of type `long`, with this name. If a class declares none, Java computes one from the details of the class, and any change to the class, such as a new method, changes it; old data then no longer reads. Declaring the number yourself keeps old data readable across such changes. A field added to the class later is simply left at its default when old data is read.

**Rule: a class can take part in its own writing and reading by declaring the private methods `writeObject(ObjectOutputStream)` and `readObject(ObjectInputStream)`.**

```java
private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
    input.defaultReadObject();
    uses = input.readInt();
    if (value == null || value.isBlank()) {
        throw new InvalidObjectException("a token needs a value");
    }
}
```

`defaultReadObject()` does the normal reading of the fields. Before and after it the method can read extra values, restore transient fields, and reject bad data, which is the task a constructor would have had. The methods are private, are found by their exact headers, and are called by the streams.

```sh
javac --release 21 -Xlint:all -Werror RecordsAndVersions.java
java RecordsAndVersions
```

Expected output:

```text
constructor calls while writing: 2
after reading the record: 3 Line[sku=KB-21, quantity=2]
after reading the class: 3 500
42 0
T-1 105
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: writing an object of a class that is not `Serializable`.**

```java
static class Order {
    final String id = "O-600";
}
```

Compiles, since `writeObject` takes any `Object`, and throws `NotSerializableException` when it runs. Fix: `implements Serializable`.

**Trap 2: a field whose class is not serializable.**

```java
static class Order implements Serializable {
    final String id = "O-600";
    final Printer printer = new Printer();
}
```

Throws `NotSerializableException` naming `Printer`. Fix: make the field `transient`; it is `null` after reading.

**Trap 3: relying on the initialiser of a transient field.**

```java
transient String token = "fresh-token";
```

```java
System.out.println(restored.user + " " + restored.token.length());
```

Throws `NullPointerException`: after reading, `token` is `null`. Fix: set the field in a `readObject` method.

**Trap 4: expecting a static field to come back.**

```java
byte[] bytes = write(new Counter());
Counter.created = 0;
Counter restored = (Counter) read(bytes);
System.out.println(restored.number + " " + Counter.created);
```

Prints `2 0`: the instance field was saved, the static counter was not. Fix: keep what must survive in an instance field.

**Trap 5: expecting the constructor to run on reading.**

```java
Order() {
    status = "NEW";
    System.out.println("constructor runs");
}
```

`constructor runs` is printed once, when the object is created with `new`. Reading prints nothing and keeps the saved status. Fix: put code that must run at reading into `readObject`.

**Trap 6: a non-serializable superclass without a constructor without parameters.**

```java
static class Depot {
    final String name;

    Depot(String name) {
        this.name = name;
    }
}

static class Order extends Depot implements Serializable {
```

Prints `written`, then throws `InvalidClassException`: writing works, reading does not. Fix: give `Depot` a constructor without parameters, or make it serializable.

**Trap 7: `readObject` without a cast.**

```java
Order restored = read(write(new Order()));
```

```text
error: incompatible types: Object cannot be converted to Order
```

Fix: `(Order) read(...)`.

**Trap 8: writing an object again after changing it.**

```java
output.writeObject(order);
order.status = "SHIPPED";
output.writeObject(order);
```

Reading gives `NEW NEW true`: the second write found an object that the stream already knows and wrote only a back reference. The change is not in the stream, and both reads return the same object. Fix: `output.reset()` before the second write, which makes the stream forget what it has written.

## Worked Trace

Two `OrderSnapshot` objects share one `CustomerProfile`. They are written as a `SnapshotBatch`, a record that holds them in an array. Before the bytes are read, the program sets the static field `OrderSnapshot.environment` to `TEST` and a counter of constructor calls in `WarehouseContext` to 0.

| Line of output | Why |
| --- | --- |
| `Restored: O-600/O-601` | The order ids are ordinary fields. |
| `Shared customer: true` | One customer object was reached from two snapshots in one stream; it was written once, and the two restored snapshots share one. |
| `Transient token: RESTORED` | `sessionToken` is transient and would be `null`. The class has a `readObject` method that sets it after `defaultReadObject()`. |
| `Static environment: TEST` | Static fields are not in the stream; the value is what the program set. |
| `Superclass: DEFAULT constructors=2` | `WarehouseContext` is not serializable. Its constructor ran once for each snapshot that was read, and its field has the value from its own initialiser. |
| `Versions: READY/READY/SHIPPED` | See below. |
| `Handles: true/false` | See below. |
| `Rejected graph: NotSerializableException` | A serializable record whose component refers to an object of a class that is not serializable. |

`roundTripVersions` writes one snapshot three times to the same stream:

```java
output.writeObject(snapshot);
snapshot.markShipped();
output.writeObject(snapshot);
output.reset();
output.writeObject(snapshot);
```

The first write stores the object with the status `READY`. The second meets a known object and writes a back reference; the new status is not stored. After `reset()` the stream has forgotten the object, and the third write stores it in full, now `SHIPPED`. On reading, the first and second results are the same object, and the third is another.

`readObject` in `OrderSnapshot` also checks the data it has read and throws `InvalidObjectException` for a snapshot without an order id or with a negative total. Reading bytes from a source you do not control is a security risk, because the bytes decide which classes are created; the service limits the depth and size of what it will read with an `ObjectInputFilter`. For the exam it is enough to know that deserialization of untrusted data is dangerous and that such filters exist.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`. Each file starts with the helper methods `write` and `read` shown above; read on from the first nested class or from `main`.

1. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q01 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Item implements Serializable {
        String sku;
        int quantity;

        Item(String sku, int quantity) {
            this.sku = sku;
            this.quantity = quantity;
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Item original = new Item("KB-21", 2);
        byte[] bytes = write(original);
        original.quantity = 9;
        Item restored = (Item) read(bytes);
        Item again = (Item) read(bytes);
        System.out.println(restored.sku + " " + restored.quantity + " " + (restored == original) + " "
                + (restored == again) + " " + restored.sku.equals(again.sku));
    }
}
```

- [ ] A. `KB-21 2 false false true`
- [ ] B. `KB-21 9 false false true`
- [ ] C. `KB-21 2 true true true`
- [ ] D. `KB-21 2 false true true`
- [ ] E. `KB-21 9 true true true`

<details><summary>Show answer</summary>

A. The bytes were made when the quantity was 2; changing the original afterwards does not change them. Each `read` builds a new object, different from the original and from the result of any other read. Their strings have equal content. B lets the later change reach the bytes. C and E return the original. D makes two reads of the same bytes return one object.

[Read more](#writing-and-reading-objects)
</details>

<br>

2. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q02 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Login implements Serializable {
        static int logins = 1;
        String user = "ana";
        transient String password = "secret";
        transient int failures = 3;
        transient boolean admin = true;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Login login = new Login();
        login.user = "bo";
        byte[] bytes = write(login);
        Login.logins = 5;
        Login restored = (Login) read(bytes);
        System.out.println(restored.user + " " + restored.password + " " + restored.failures + " " + restored.admin
                + " " + Login.logins);
    }
}
```

- [ ] A. `bo null 0 false 5`
- [ ] B. `bo secret 3 true 5`
- [ ] C. `ana null 0 false 1`
- [ ] D. `bo null 0 false 1`
- [ ] E. `bo null 3 true 5`

<details><summary>Show answer</summary>

A. `user` is written and read. The three transient fields are not in the stream and get the defaults of their types; their initialisers do not run. The static field is not in the stream either and shows the value the program gave it last. B runs the initialisers. C runs the initialiser of `user` as well and restores the static field. D restores the static field. E gives defaults to reference types only.

[Read more](#transient-and-static-fields)
</details>

<br>

3. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q03 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Base {
        Base() {
            System.out.print("Base ");
        }
    }

    static class Middle extends Base implements Serializable {
        Middle() {
            System.out.print("Middle ");
        }
    }

    static class Leaf extends Middle {
        Leaf() {
            System.out.print("Leaf ");
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Leaf leaf = new Leaf();
        System.out.print("| ");
        byte[] bytes = write(leaf);
        System.out.print("| ");
        read(bytes);
        System.out.println("| done");
    }
}
```

- [ ] A. `Base Middle Leaf | | Base | done`
- [ ] B. `Base Middle Leaf | | Base Middle Leaf | done`
- [ ] C. `Base Middle Leaf | | | done`
- [ ] D. `Base Middle Leaf | Base | Base | done`
- [ ] E. `Base Middle Leaf | | Base Middle | done`

<details><summary>Show answer</summary>

A. `new Leaf()` runs all three constructors, from the top. Writing runs none. Reading runs the constructor of the nearest superclass that is not serializable, `Base`, and none below it: `Middle` is serializable, and so is `Leaf`, which inherits that. B runs every constructor on reading. C runs none. D runs a constructor on writing. E stops one class too late.

[Read more](#constructors-and-inheritance)
</details>

<br>

4. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Q04 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Plain {
    }

    static class Holder implements Serializable {
        Plain plain = new Plain();
    }

    static class SafeHolder implements Serializable {
        transient Plain plain = new Plain();
    }

    static class Child extends SafeHolder {
    }

    record Point(int x, int y) implements Serializable {
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        List<Plain> plains = new ArrayList<>(List.of(new Plain()));
        Object[] candidates = {new Plain(), new Holder(), new SafeHolder(), new Child(), new Point(1, 2),
            new Point[] {new Point(3, 4)}, plains, new ArrayList<String>(List.of("x"))};
        StringBuilder result = new StringBuilder();
        for (Object candidate : candidates) {
            try {
                write(candidate);
                result.append("ok ");
            } catch (NotSerializableException problem) {
                result.append("no ");
            }
        }
        System.out.println(result.toString().strip());
    }
}
```

- [ ] A. `no no ok ok ok ok no ok`
- [ ] B. `no ok ok ok ok ok ok ok`
- [ ] C. `no no ok no ok ok no ok`
- [ ] D. `no no no ok ok ok no ok`
- [ ] E. `no no ok ok no no no ok`

<details><summary>Show answer</summary>

A. `Plain` is not serializable. `Holder` is, but its field refers to a `Plain`. `SafeHolder` keeps that field out with `transient`. `Child` inherits `Serializable`. A record that implements the interface is serializable, and so is an array of such records. An `ArrayList` is serializable, but this one contains a `Plain`; the one with a string is fine. B checks only the outer object. C does not inherit the interface. D lets a transient field count. E rejects records and arrays.

[Read more](#serializable-graphs)
</details>

<br>

5. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q05 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Address implements Serializable {
        String city = "Lisbon";
    }

    static class Customer implements Serializable {
        Address billing;
        Address shipping;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Customer customer = new Customer();
        customer.billing = new Address();
        customer.shipping = customer.billing;
        Customer restored = (Customer) read(write(customer));
        restored.billing.city = "Porto";

        byte[] twoObjects = write(customer, customer.billing);
        Object first;
        Object second;
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(twoObjects))) {
            first = input.readObject();
            second = input.readObject();
        }
        System.out.println(restored.shipping.city + " " + (restored.billing == restored.shipping) + " "
                + customer.billing.city + " " + (((Customer) first).billing == second) + " "
                + (restored.billing == second));
    }
}
```

- [ ] A. `Porto true Lisbon true false`
- [ ] B. `Lisbon false Lisbon true false`
- [ ] C. `Porto true Porto true false`
- [ ] D. `Porto true Lisbon false false`
- [ ] E. `Porto true Lisbon true true`

<details><summary>Show answer</summary>

A. `billing` and `shipping` were one object and are one object after reading, so the change to `Porto` shows through both. It is a new object: the original still says `Lisbon`. In the second stream, the customer and its address are written by two `writeObject` calls; the address was already written as part of the customer, so the second call writes a back reference, and the two reads give the customer and the very address it holds. Objects from different streams are different. B gives each field an address of its own. C changes the original. D loses the sharing across two `writeObject` calls. E shares across streams.

[Read more](#serializable-graphs)
</details>

<br>

6. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q06 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Stock implements Serializable {
        int quantity = 1;
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Stock stock = new Stock();
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(stock);
            stock.quantity = 2;
            output.writeObject(stock);
            output.reset();
            stock.quantity = 3;
            output.writeObject(stock);
            stock.quantity = 4;
        }
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            Stock a = (Stock) input.readObject();
            Stock b = (Stock) input.readObject();
            Stock c = (Stock) input.readObject();
            System.out.println(a.quantity + " " + b.quantity + " " + c.quantity + " " + (a == b) + " " + (b == c));
        }
    }
}
```

- [ ] A. `1 1 3 true false`
- [ ] B. `1 2 3 false false`
- [ ] C. `4 4 4 true true`
- [ ] D. `1 1 1 true true`
- [ ] E. `1 2 3 true false`

<details><summary>Show answer</summary>

A. The first write stores the quantity 1. The second finds a known object and stores a back reference, not the 2. `reset()` makes the stream forget; the third write stores the object anew with 3. The 4 is set after the last write. Reading gives one object for the first two reads and another for the third. B stores the state at each write. C stores a link to the live object. D ignores `reset()`. E is impossible: one object cannot have two quantities.

[Read more](#serializable-graphs)
</details>

<br>

7. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q07 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static int calls = 0;

    record Price(int cents) implements Serializable {
        Price {
            calls++;
            if (cents < 0) {
                cents = 0;
            }
        }
    }

    static class Tag implements Serializable {
        final String text;

        Tag(String text) {
            calls += 10;
            this.text = text;
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        byte[] bytes = write(new Price(-5), new Tag("sale"));
        int afterWriting = calls;
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            Price price = (Price) input.readObject();
            Tag tag = (Tag) input.readObject();
            System.out.println(afterWriting + " " + calls + " " + price.cents() + " " + tag.text);
        }
    }
}
```

- [ ] A. `11 12 0 sale`
- [ ] B. `11 22 0 sale`
- [ ] C. `11 11 -5 sale`
- [ ] D. `11 12 -5 sale`
- [ ] E. `11 21 0 sale`

<details><summary>Show answer</summary>

A. Creating the two objects calls both constructors: 1 for the record and 10 for the class. The record's constructor already turned -5 into 0, and 0 is what was written. Reading the record calls its constructor again, one more; reading the class calls none. B calls both. C calls none and bypasses the record's constructor altogether. D writes the argument instead of the component. E calls the class constructor and not the record's.

[Read more](#records-versions-and-custom-reading)
</details>

<br>

8. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q08 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Shelf {
        String zone = "A";

        Shelf() {
            zone = zone + "1";
        }
    }

    static class Box extends Shelf implements Serializable {
        String label = "new";

        Box() {
            label = label + "!";
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Box box = new Box();
        box.zone = "Z9";
        box.label = "moved";
        Box restored = (Box) read(write(box));
        System.out.println(box.zone + " " + box.label + " " + restored.zone + " " + restored.label);
    }
}
```

- [ ] A. `Z9 moved A1 moved`
- [ ] B. `Z9 moved Z9 moved`
- [ ] C. `Z9 moved A1 new!`
- [ ] D. `Z9 moved A moved`
- [ ] E. `Z9 moved null moved`

<details><summary>Show answer</summary>

A. `Shelf` is not serializable, so its field is not written. On reading, the initialiser and the constructor of `Shelf` run: `A`, then `A1`. `Box` is serializable: its field comes from the stream, and neither its initialiser nor its constructor runs. B saves the superclass field. C runs the constructor of `Box`. D runs the initialiser of `Shelf` without its constructor. E leaves the superclass field at the default.

[Read more](#constructors-and-inheritance)
</details>

<br>

9. What is the result? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q09 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeInt(7);
            output.writeObject("seven");
            output.writeObject(Integer.valueOf(8));
        }
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            int number = input.readInt();
            String text = (String) input.readObject();
            Object boxed = input.readObject();
            System.out.println(number + " " + text + " " + boxed.getClass().getSimpleName());
            System.out.println(input.readObject());
        }
    }
}
```

- [ ] A. `7 seven Integer`, then an `EOFException`
- [ ] B. `7 seven Integer`, then `null`
- [ ] C. `7 seven int`, then an `EOFException`
- [ ] D. A `ClassCastException` at the first read
- [ ] E. `7 seven Integer`, then a `ClassNotFoundException`

<details><summary>Show answer</summary>

A. The three values are read in the order and with the methods of their writing. The third was written as an `Integer` object. A fourth read finds the end of the stream and throws `EOFException`. B expects `null` at the end. C thinks a boxed value comes back as a primitive. D would happen if the reads were in another order. E names the wrong exception.

[Read more](#writing-and-reading-objects)
</details>

<br>

10. What does this code print? (Objective: Using Java I/O API)

```java
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Q10 {
    static byte[] write(Object... values) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            for (Object value : values) {
                output.writeObject(value);
            }
        }
        return bytes.toByteArray();
    }

    static Object read(byte[] bytes) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return input.readObject();
        }
    }

    static class Cart implements Serializable {
        String owner = "ana";
        transient int itemCount = 2;
        transient String note = "gift";

        private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
            input.defaultReadObject();
            itemCount = owner.length();
        }
    }

    public static void main(String[] args) throws IOException, ClassNotFoundException {
        Cart cart = new Cart();
        cart.owner = "bruno";
        cart.itemCount = 9;
        Cart restored = (Cart) read(write(cart));
        System.out.println(restored.owner + " " + restored.itemCount + " " + restored.note + " " + cart.itemCount);
    }
}
```

- [ ] A. `bruno 5 null 9`
- [ ] B. `bruno 9 gift 9`
- [ ] C. `bruno 0 null 9`
- [ ] D. `bruno 5 gift 9`
- [ ] E. `ana 3 null 9`

<details><summary>Show answer</summary>

A. `owner` comes from the stream. The class's `readObject` method then sets `itemCount` to the length of the owner's name, 5. `note` is transient and nobody restores it: `null`. The original object is untouched and still has 9. B saves the transient fields. C forgets the `readObject` method. D runs the initialiser of `note`. E runs the initialiser of `owner`.

[Read more](#records-versions-and-custom-reading)
</details>

## Practice Lab

Write `CartSnapshot.java` in a folder of your own: one class with a `main` method, the two helper methods `write` and `read` from this unit, and four nested types.

1. The record `Line` has a product code and a quantity, is serializable, and rejects a quantity of zero or less in its constructor.
2. The class `Audit` is not serializable. It has a field `origin` with the initial value `unknown` and a constructor without parameters that sets it to `restored by Audit()`.
3. The class `PriceService` is an empty class that is not serializable.
4. The class `Cart` extends `Audit` and is serializable. It has a `serialVersionUID`, a static counter `cartsCreated`, a final customer name, an `ArrayList` of lines, a transient `PriceService` created in its initialiser, and a transient `unitCount`. Its constructor takes the customer name, sets `origin` to `created by Cart()` and raises the counter. `add(Line)` adds a line and its quantity to `unitCount`.
5. Give `Cart` a `readObject` method. After the default reading it rejects a cart whose customer name is missing or blank with `InvalidObjectException`, creates a new `PriceService`, and computes `unitCount` from the lines.
6. In `main`, create a cart for `ana` and add a keyboard line of 2, a mouse line of 1, and the same keyboard line object again. Write the cart, set `Cart.cartsCreated` to 0, and read it.
7. Before you print anything, write down for each of these what you expect: the unit count; whether the price service is there; `origin` of the restored cart and of the original; the static counter.
8. Print the restored customer, the number of lines, the unit count, whether the price service is there, and whether the restored cart is the original. On a second line print the two `origin` values and the counter.
9. Print whether the first and third restored lines are the same object, whether the first is the original keyboard line, and whether it equals it.
10. Try to write a `PriceService` and print the message. Try to read back a cart with the customer name `" "` and print the message. Then delete the `readObject` method and explain each difference in the output.

Try it before you open the model solution in [`solution/CartSnapshot.java`](solution/CartSnapshot.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 36](../36-threads-and-virtual-threads/unit-36.md) starts the part on concurrency, with threads.
