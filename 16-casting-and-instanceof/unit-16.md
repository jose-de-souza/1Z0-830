[Index](../README.md) | Previous: [15 Object Lifecycle, Nested Types, and Enums](../15-object-lifecycle-nested-types-and-enums/unit-15.md) | Next: [17 Records, Sealed Types, and Patterns](../17-records-sealed-and-patterns/unit-17.md)

# Casting and instanceof

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: utilize polymorphism and type casting to call methods, and differentiate between object type and reference type; use pattern matching with `instanceof`. |
| Prerequisites | [Unit 13](../13-inheritance-and-polymorphism/unit-13.md) (reference type and object type) and [Unit 14](../14-abstract-classes-and-interfaces/unit-14.md) (interfaces). |
| Study time | About 3 hours: 1 hour of reading, 1 hour for the quiz, 1 hour for the lab. |

## Goal

After this unit you can say of any cast between reference types whether it compiles, and of one that compiles whether it succeeds when the program runs. You can predict the answer of `instanceof` for any object and type, including `null`. You can use the pattern form of `instanceof` and say where its variable exists. And you know what a cast changes, namely what the compiler chooses, and what it never changes, namely the object.

## First Mental Model

Unit 13 described a variable as a remote control and the object as the device it points at. A cast swaps the remote control. The device stays what it is.

Swapping to a remote control with fewer buttons is always safe, so Java does it without being asked: any `Shipment` can be handled as an `Event`. Swapping to one with more buttons is a claim: "this device really is a `Shipment`". The compiler cannot check the claim, since it only sees the old remote control, so it lets you make it and writes a check into the program. If the claim turns out false when the program runs, the check throws `ClassCastException`.

`instanceof` is the way to ask before claiming.

## Vocabulary

| Term | Meaning |
| --- | --- |
| upcast | Treating an object as one of its supertypes. Needs no cast and cannot fail. |
| downcast | Treating an object as a more specific type. Needs a cast and is checked at run time. |
| cast | A type in parentheses in front of an expression: `(Shipment) event`. |
| `ClassCastException` | The exception thrown when a downcast claims a type the object does not have. |
| `instanceof` | An operator that tests whether an object has a given type. |
| type pattern | A type followed by a variable name after `instanceof`: `event instanceof Shipment shipment`. |
| pattern variable | The variable a type pattern declares. It exists only where the test has succeeded. |
| inconvertible types | The compiler's reason for rejecting a cast or a test that could never succeed. |

## Run This Unit

Open a terminal in this folder. The main example inspects events that arrive as plain `Object` values: `OrderEvent` is the superclass, `ShipmentCreated` and `PaymentCaptured` extend it, `OrderEventInspector` finds out what it was given, and `OrderEventCastingApplication` runs it.

```sh
javac --release 21 -Xlint:all -Werror OrderEvent.java ShipmentCreated.java PaymentCaptured.java OrderEventInspector.java OrderEventCastingApplication.java
java OrderEventCastingApplication
```

Expected output:

```text
ORD-140 | shipment created | TRK-1400
ORD-141 | payment captured | 7500 cents
Ignored: String
Ignored: null
Safe cast: shipment created
Rejected cast: shipment is not a PaymentCaptured
```

The [Worked Trace](#worked-trace) follows the six lines.

## Upcasts and Downcasts

**Rule: an object can be assigned to a variable of any of its supertypes without a cast; going back to a more specific type needs a cast, which the JVM checks when the program runs.**

`Casts.java`:

```java
Shipment shipment = new Shipment();
Event event = shipment;
Object object = event;
System.out.println((object == shipment) + " " + event.name());

Shipment back = (Shipment) object;
System.out.println(back.code() + " " + ((Shipment) event).code());
```

There is one object throughout. `event` and `object` are less specific views of it; the cast `(Shipment) object` gives a specific view back. It succeeds because the object really is a `Shipment`.

Note the parentheses in `((Shipment) event).code()`. The dot binds more tightly than the cast. `(Shipment) event.code()` would call `code()` on `event` first, which does not compile, and only then cast the result.

A cast of `null` always succeeds and gives `null`:

```java
Event nothing = null;
Shipment stillNothing = (Shipment) nothing;
```

A cast that claims too much fails when it runs:

```java
Event payment = new Payment();
try {
    Shipment wrong = (Shipment) payment;
```

The compiler accepts this line, because an `Event` variable might hold a `Shipment`. The JVM finds a `Payment` and throws `ClassCastException`. The `try` block belongs to Unit 18.

```sh
javac --release 21 -Xlint:all -Werror Casts.java
java Casts
```

Expected output:

```text
true shipment
TRK-1 TRK-1
null
ClassCastException: a Payment is not a Shipment
```

## Casts the Compiler Rejects

**Rule: the compiler rejects a cast only when it can prove that no object could ever satisfy it.**

It reasons from the two types alone, never from the object:

| From | To | Compiles? | Why |
| --- | --- | --- | --- |
| A class | One of its superclasses or interfaces | Yes | Always true; the cast is not even needed. |
| A class | One of its subclasses | Yes, checked at run time | The object might be of the subclass. |
| A class | An unrelated class | No | A class has one superclass line. A `String` can never be an `Integer`. |
| A class that is not final | An interface it does not implement | Yes, checked at run time | Some subclass might implement the interface. |
| A final class | An interface it does not implement | No | There can be no subclass, so no object could satisfy it. |
| An interface | Any class that is not final, or any other interface | Yes, checked at run time | Some class might be both. |

The fourth row is the one to remember. A cast to an interface compiles in more cases than a cast to a class, and that moves the failure from the compiler to the running program.

The same reasoning applies to `instanceof`: `text instanceof Integer`, with `text` declared as `String`, does not compile.

## instanceof

**Rule: `x instanceof T` is `true` when `x` refers to an object whose class is `T`, extends `T` or implements `T`; it is `false` for `null`.**

`InstanceofChecks.java` has a class `Shipment` that extends `Event` and implements `Trackable`, and a class `Payment` that only extends `Event`:

```java
System.out.println((shipment instanceof Shipment) + " " + (shipment instanceof Event)
        + " " + (shipment instanceof Object) + " " + (shipment instanceof Trackable));
System.out.println((payment instanceof Shipment) + " " + (payment instanceof Trackable)
        + " " + (nothing instanceof Event));
```

The variables are all declared as `Event`; the answers depend on the objects. A `Shipment` object is an instance of four types here. `null` is an instance of nothing, although it may be assigned to a variable of any reference type.

A downcast that is guarded by the same test cannot fail.

## instanceof with a Pattern

*Since Java 16.*

**Rule: `x instanceof T name` tests like `instanceof` and, when the test succeeds, declares `name` as a variable of type `T` that refers to the same object.**

```java
static String describe(Object candidate) {
    if (!(candidate instanceof Event event)) {
        return "not an event";
    }
    if (event instanceof Trackable trackable && !trackable.code().isBlank()) {
        return "tracked " + trackable.code();
    }
    return "plain event";
}
```

The pattern replaces three steps of older code: the test, the declaration of a variable, and the cast.

The pattern variable exists exactly where the compiler can be sure that the test succeeded:

| Place | Is the variable in scope? |
| --- | --- |
| To the right of `&&` in the same condition | Yes. |
| To the right of `\|\|` in the same condition | No: that side runs when the test failed. |
| In the block of the `if` | Yes. |
| In the `else` block | No. |
| After an `if (!(x instanceof T name))` whose block always leaves the method or loop | Yes: the code after it runs only when the test succeeded. |

Both forms are in the method above. After the first `if`, `event` is in scope for the rest of the method, because the block returns. In the second `if`, `trackable` is used to the right of `&&`.

A pattern variable is a local variable. It may not have the name of another local variable that is in scope.

```sh
javac --release 21 -Xlint:all -Werror InstanceofChecks.java
java InstanceofChecks
```

Expected output:

```text
true true true true
false false false
tracked TRK-1, plain event, not an event, not an event
```

Unit 17 extends patterns to records and to `switch`.

## What a Cast Changes

**Rule: a cast changes the type the compiler works with, and so everything the compiler chooses: the field, the static method, the overload; it does not change which overriding method runs.**

`CastEffects.java` has a class `Sub` that extends `Base`, hides its field `id`, and overrides its method `who()`. There are also two overloads, `pick(Base)` and `pick(Sub)`.

```java
Sub sub = new Sub();
Base base = sub;

System.out.println(sub.id + " / " + ((Base) sub).id + " / " + ((Sub) base).id);
System.out.println(pick(sub) + " / " + pick((Base) sub) + " / " + pick((Sub) base));
System.out.println(sub.who() + " / " + ((Base) sub).who());
```

```sh
javac --release 21 -Xlint:all -Werror CastEffects.java
java CastEffects
```

Expected output:

```text
sub field / base field / sub field
pick(Sub) / pick(Base) / pick(Sub)
Sub.who / Sub.who
```

The first two lines follow the type of the expression, as the table in Unit 13 said for fields and overloads. The third line follows the object: there is no cast that makes a `Sub` object run `Base.who()`. From outside, the overridden version is out of reach; only code inside `Sub` can call it, with `super.who()`.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a downcast that the object does not support.**

```java
Event event = new Payment();
Shipment shipment = (Shipment) event;
```

Compiles, and throws `java.lang.ClassCastException`. Fix: `if (event instanceof Shipment shipment)`.

**Trap 2: a cast that applies to the result of the call.**

```java
String code = (Shipment) event.code();
```

```text
error: cannot find symbol
  symbol:   method code()
  location: variable event of type Event
```

Fix: `((Shipment) event).code()`.

**Trap 3: a cast between unrelated classes.**

```java
String text = "5";
Integer number = (Integer) text;
```

```text
error: incompatible types: String cannot be converted to Integer
```

A cast does not convert. Fix: `Integer.valueOf(text)`.

**Trap 4: `instanceof` between unrelated classes.**

```java
String text = "5";
System.out.println(text instanceof Integer);
```

```text
error: incompatible types: String cannot be converted to Integer
```

It is not `false`; it does not compile. Fix: with the variable declared as `Object`, the test compiles and gives `false`.

**Trap 5: a pattern variable in the `else` block.**

```java
if (value instanceof String text) {
    System.out.println(text.length());
} else {
    System.out.println(text);
}
```

```text
error: cannot find symbol
  symbol:   variable text
```

Fix: use `value` there.

**Trap 6: a pattern variable with a name that is taken.**

```java
String text = "none";
if (value instanceof String text) {
```

```text
error: variable text is already defined in method main(String[])
```

Fix: another name.

**Trap 7: a cast to an interface compiles almost always.**

```java
Payment payment = new Payment();
Trackable trackable = (Trackable) payment;
```

`Payment` does not implement `Trackable`, yet this compiles, because `Payment` is not final. It throws `java.lang.ClassCastException` when it runs. Fix: test with `instanceof` first.

**Trap 8: a cast to the superclass does not bring back its method.**

```java
Shipment shipment = new Shipment();
System.out.println(((Event) shipment).name());
```

Prints `shipment`, the overriding version. Fix: there is none from outside; an object of class `Event` would print `event`.

## Worked Trace

`OrderEventInspector.java`:

```java
public String inspect(Object candidate) {
    if (!(candidate instanceof OrderEvent event)) {
        return "Ignored: " + (candidate == null ? "null" : candidate.getClass().getSimpleName());
    }

    if (event instanceof ShipmentCreated shipment && !shipment.trackingCode().isBlank()) {
        return event.orderId() + " | " + event.eventName() + " | " + shipment.trackingCode();
    }

    if (event instanceof PaymentCaptured payment) {
        return event.orderId() + " | " + event.eventName() + " | " + payment.amountCents() + " cents";
    }

    return event.orderId() + " | " + event.eventName();
}
```

| Argument | First test | Second test | Third test | Returned |
| --- | --- | --- | --- | --- |
| a `ShipmentCreated` | It is an `OrderEvent`: the block is skipped and `event` is in scope. | `true`; the tracking code is not blank. | not reached | `ORD-140 \| shipment created \| TRK-1400` |
| a `PaymentCaptured` | It is an `OrderEvent`. | `false`; the right side of `&&` is skipped. | `true` | `ORD-141 \| payment captured \| 7500 cents` |
| the `String` `"catalog refresh"` | Not an `OrderEvent`: the block runs. | not reached | not reached | `Ignored: String` |
| `null` | `instanceof` is `false` for `null`: the block runs. The check for `null` avoids calling `getClass()` on it. | not reached | not reached | `Ignored: null` |

`event.eventName()` is called through a variable of type `OrderEvent` and runs the version of the object's class. `shipment.trackingCode()` needs the pattern variable, because `OrderEvent` has no such method.

The last two lines of the output come from `main`:

```java
OrderEvent event = (OrderEvent) shipment;
System.out.println("Safe cast: " + event.eventName());

try {
    PaymentCaptured invalidPayment = (PaymentCaptured) event;
```

`shipment` is declared as `Object`, so the first cast is a downcast; it succeeds, because the object is a `ShipmentCreated`, which is an `OrderEvent`. The second cast compiles as well, since an `OrderEvent` variable might hold a `PaymentCaptured`. This one holds a `ShipmentCreated`, and the JVM throws.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    static class Event {
        String name() {
            return "event";
        }
    }

    static class Shipment extends Event {
        @Override
        String name() {
            return "shipment";
        }

        String code() {
            return "TRK";
        }
    }

    static class Payment extends Event {
    }

    public static void main(String[] args) {
        Object o = new Shipment();
        Event e = (Event) o;
        System.out.println((o instanceof Event) + " " + (o instanceof Shipment) + " " + (o instanceof Payment)
                + " " + (e instanceof Object) + " " + (null instanceof Event) + " " + e.name()
                + " " + ((Shipment) e).code());
    }
}
```

- [ ] A. `true true false true false shipment TRK`
- [ ] B. `true true false true false event TRK`
- [ ] C. `false true false true false shipment TRK`
- [ ] D. `true true false true true shipment TRK`
- [ ] E. `true true true true false shipment TRK`

<details><summary>Show answer</summary>

A. The object is a `Shipment`. It is an instance of `Shipment`, of its superclass `Event` and of `Object`, but not of the sibling class `Payment`. `null` is an instance of nothing. `e.name()` runs the overriding method. The last cast succeeds. B lets the variable's type choose the method. C reads `instanceof` as "exactly this class". D is wrong about `null`. E treats siblings as related.

[Read more](#instanceof)
</details>

<br>

2. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    static class Event {
        String name() {
            return "event";
        }
    }

    static class Shipment extends Event {
        @Override
        String name() {
            return "shipment";
        }

        String code() {
            return "TRK";
        }
    }

    static class Payment extends Event {
    }

    public static void main(String[] args) {
        Event plain = new Event();
        Event shipped = new Shipment();
        Shipment first = (Shipment) shipped;
        System.out.println(first.code());
        Shipment second = (Shipment) plain;
        System.out.println(second.code());
        System.out.println("done");
    }
}
```

- [ ] A. `TRK`, then `TRK`, then `done`
- [ ] B. `TRK`, then a `ClassCastException`
- [ ] C. A `ClassCastException`, and nothing is printed
- [ ] D. It does not compile, because of `(Shipment) plain`.
- [ ] E. `TRK`, then `null`, then `done`

<details><summary>Show answer</summary>

B. Both casts compile, because an `Event` variable might hold a `Shipment`. The first object is one; the second is a plain `Event`, and the check that the compiler wrote into the program throws. A assumes a cast can turn an `Event` into a `Shipment`. C is wrong because the first cast succeeds. D is wrong because the compiler looks only at the types of the variables. E is wrong because a failed cast does not give `null`.

[Read more](#upcasts-and-downcasts)
</details>

<br>

3. Choose three. Which lines do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    interface Trackable {
    }

    static class Event {
    }

    static final class Note {
    }

    static class Shipment extends Event implements Trackable {
    }

    public static void main(String[] args) {
        Event event = new Shipment();
        String text = "x";
        Note note = new Note();
        Integer number = 5;
        Object object = text;

        Trackable a = (Trackable) event;
        Shipment b = (Shipment) event;
        Trackable c = (Trackable) note;
        Integer d = (Integer) text;
        Number e = (Number) number;
        String f = (String) object;
        Event g = (Event) text;
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `Trackable a = (Trackable) event;`
- [ ] B. `Trackable c = (Trackable) note;`
- [ ] C. `Integer d = (Integer) text;`
- [ ] D. `Number e = (Number) number;`
- [ ] E. `String f = (String) object;`
- [ ] F. `Event g = (Event) text;`

<details><summary>Show answer</summary>

B, C and F. `Note` is final and does not implement `Trackable`, so no `Note` object could ever be a `Trackable`. `String` and `Integer` are unrelated classes, and so are `String` and `Event`. A compiles: `Event` is not final, so a subclass might implement the interface, and here one does. D compiles: `Number` is a superclass of `Integer`. E compiles: an `Object` variable might hold a `String`.

[Read more](#casts-the-compiler-rejects)
</details>

<br>

4. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    static String describe(Object value) {
        if (value instanceof String text && text.length() > 3) {
            return "long " + text;
        }
        if (!(value instanceof Integer number)) {
            return "other";
        }
        return "number " + (number + 1);
    }

    public static void main(String[] args) {
        System.out.println(describe("abcd") + ", " + describe("abc") + ", " + describe(41) + ", " + describe(null));
    }
}
```

- [ ] A. `long abcd, long abc, number 42, other`
- [ ] B. `long abcd, other, number 42, other`
- [ ] C. `long abcd, other, number 411, other`
- [ ] D. `long abcd, other, number 42`, then a `NullPointerException`
- [ ] E. It does not compile, because `number` is used after the `if` block.

<details><summary>Show answer</summary>

B. `"abcd"` is a `String` longer than 3. `"abc"` is a `String` but not longer than 3, so the first `if` fails; it is not an `Integer`, so the second returns `other`. 41 is boxed to an `Integer`; after the second `if`, `number` is in scope, and 41 + 1 is 42. `null` fails both tests without any exception. A ignores the length test. C treats `number + 1` as concatenation, but the parentheses make it arithmetic. D is wrong because `instanceof` is `false` for `null`. E is wrong because the block returns, so the code after it runs only when the test succeeded.

[Read more](#instanceof-with-a-pattern)
</details>

<br>

5. Choose three. Which lines do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    static void check(Object value) {
        String text = "x";
        if (value instanceof String first || first.isEmpty()) {
            System.out.println("A");
        }
        if (value instanceof String text) {
            System.out.println("B");
        }
        if (value instanceof String third) {
            System.out.println("C");
        }
        System.out.println(third);
        if (!(value instanceof String fourth)) {
            return;
        }
        System.out.println(fourth + text);
    }

    public static void main(String[] args) {
        check("kb");
    }
}
```

- [ ] A. `if (value instanceof String first || first.isEmpty())`
- [ ] B. `if (value instanceof String text)`
- [ ] C. `if (value instanceof String third)`
- [ ] D. `System.out.println(third);`
- [ ] E. `System.out.println(fourth + text);`

<details><summary>Show answer</summary>

A, B and D. In A, the right side of `||` runs when the test failed, so `first` does not exist there. In B, a local variable named `text` is already in scope. In D, `third` exists only inside the `if` block, because that block does not leave the method. C is a correct pattern. E compiles: the `if` before it returns when the test fails, so `fourth` is in scope afterwards.

[Read more](#instanceof-with-a-pattern)
</details>

<br>

6. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    static class Base {
        String id = "base";

        String who() {
            return "Base";
        }
    }

    static class Sub extends Base {
        String id = "sub";

        @Override
        String who() {
            return "Sub";
        }
    }

    static String pick(Base value) {
        return "pick(Base)";
    }

    static String pick(Sub value) {
        return "pick(Sub)";
    }

    public static void main(String[] args) {
        Sub sub = new Sub();
        Base base = sub;
        System.out.println(((Base) sub).id + " " + ((Sub) base).id + " " + ((Base) sub).who()
                + " " + pick(base) + " " + pick((Sub) base) + " " + pick((Base) sub));
    }
}
```

- [ ] A. `base sub Base pick(Base) pick(Sub) pick(Base)`
- [ ] B. `base sub Sub pick(Base) pick(Sub) pick(Base)`
- [ ] C. `sub sub Sub pick(Sub) pick(Sub) pick(Sub)`
- [ ] D. `base sub Sub pick(Sub) pick(Sub) pick(Sub)`
- [ ] E. `base base Sub pick(Base) pick(Sub) pick(Base)`

<details><summary>Show answer</summary>

B. There is one object, a `Sub`. Fields and overloads are chosen by the type of the expression, so each cast changes the answer: `base` through `(Base)`, `sub` through `(Sub)`; `pick(Base)` for an expression of type `Base`, `pick(Sub)` for one of type `Sub`. The overriding method is chosen by the object, so `((Base) sub).who()` is still `Sub`. A lets the cast change the method. C and D let the object decide fields or overloads. E ignores the cast in `((Sub) base).id`.

[Read more](#what-a-cast-changes)
</details>

<br>

7. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    static class Event {
        String name() {
            return "event";
        }
    }

    static class Shipment extends Event {
        @Override
        String name() {
            return "shipment";
        }

        String code() {
            return "TRK";
        }
    }

    static class Payment extends Event {
    }

    public static void main(String[] args) {
        Event event = new Shipment();
        String first = ((Shipment) event).code();
        String second = (Shipment) event.code();
        System.out.println(first + second);
    }
}
```

- [ ] A. `TRKTRK`
- [ ] B. A `ClassCastException`
- [ ] C. It does not compile, because of the line that declares `first`.
- [ ] D. It does not compile, because of the line that declares `second`.

<details><summary>Show answer</summary>

D. Without the inner parentheses, the call `event.code()` is evaluated before the cast. `event` is declared as `Event`, which has no `code()`. The cast would then also be applied to a `String`. C is wrong because that line casts first, in parentheses, and calls afterwards. A and B are wrong because the code does not compile.

[Read more](#upcasts-and-downcasts)
</details>

<br>

8. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    interface Trackable {
        String code();
    }

    static class Event {
    }

    static class Shipment extends Event implements Trackable {
        public String code() {
            return "TRK";
        }
    }

    static class Refund extends Event {
    }

    public static void main(String[] args) {
        Event[] events = {new Shipment(), new Refund(), null};
        for (Event event : events) {
            if (event instanceof Trackable trackable) {
                System.out.print(trackable.code() + " ");
            } else {
                System.out.print((event == null ? "null" : "plain") + " ");
            }
        }
        System.out.println();
        Trackable forced = (Trackable) events[1];
        System.out.println(forced.code());
    }
}
```

- [ ] A. `TRK plain null`, then a `ClassCastException`
- [ ] B. `TRK plain null`, then `TRK`
- [ ] C. `TRK plain`, then a `NullPointerException`
- [ ] D. It does not compile, because `Event` does not implement `Trackable`.
- [ ] E. It does not compile, because `Refund` does not implement `Trackable`.

<details><summary>Show answer</summary>

A. In the loop, the test is `true` for the `Shipment`, and `false` for the `Refund` and for `null`. The cast after the loop compiles, because `Event` is not final and one of its subclasses might implement the interface; the element is a `Refund`, which does not, so the JVM throws. B assumes the cast converts. C is wrong because `instanceof` handles `null` quietly. D and E are wrong because the compiler only rules out a cast to an interface for a final class.

[Read more](#casts-the-compiler-rejects)
</details>

<br>

9. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    public static void main(String[] args) {
        Object nothing = null;
        String text = (String) nothing;
        System.out.println(text + " " + (nothing instanceof String) + " " + (text instanceof Object));
        Integer boxed = (Integer) nothing;
        int number = boxed;
        System.out.println(number);
    }
}
```

- [ ] A. `null false false`, then a `NullPointerException`
- [ ] B. `null false true`, then a `NullPointerException`
- [ ] C. A `ClassCastException`, and nothing is printed
- [ ] D. `null false false`, then `0`
- [ ] E. `null true true`, then a `NullPointerException`

<details><summary>Show answer</summary>

A. Casting `null` to any reference type succeeds and gives `null`. `instanceof` is `false` for `null`, whatever the type of the variable, even for `Object`. The second cast succeeds as well; the failure comes one line later, when the `null` `Integer` is unboxed. B and E think the declared type of the variable answers `instanceof`. C is wrong because `null` passes every cast. D is wrong because unboxing `null` throws instead of giving 0.

[Read more](#instanceof)
</details>

<br>

10. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    static int score(Object value) {
        if (value instanceof CharSequence characters) {
            return characters.length();
        }
        if (value instanceof Number number && number.intValue() > 10) {
            return 100;
        }
        if (value instanceof Integer whole) {
            return whole;
        }
        return -1;
    }

    public static void main(String[] args) {
        System.out.println(score("abc") + score(new StringBuilder("ab")) + " " + score(50) + " " + score(5)
                + " " + score(5.0) + " " + score(99.9));
    }
}
```

- [ ] A. `32 100 5 -1 100`
- [ ] B. `5 100 5 -1 100`
- [ ] C. `5 50 5 -1 100`
- [ ] D. `5 100 5 5 100`
- [ ] E. `5 100 5 -1 -1`

<details><summary>Show answer</summary>

B. `String` and `StringBuilder` both implement `CharSequence`: 3 and 2, added as numbers because no string stands before them. 50 is a `Number` greater than 10: 100, before the `Integer` test is reached. 5 is a `Number` but not greater than 10, and it is an `Integer`: 5. `5.0` is a `Double`: a `Number` not greater than 10, and not an `Integer`: -1. `99.9` is a `Number` whose `intValue()` is 99: 100. A concatenates the first two results. C skips the `Number` test for 50. D treats a `Double` as an `Integer`. E forgets that a `Double` is a `Number`.

[Read more](#instanceof-with-a-pattern)
</details>

## Practice Lab

Write `EventInbox.java` in a folder of your own: one class with a `main` method, a nested interface and three nested static classes.

1. The interface `Trackable` declares `String code()`.
2. `Event` has a private final order id, a constructor and the method `orderId()`.
3. `Shipment` is a final class that extends `Event`, implements `Trackable`, and stores a tracking code.
4. `Payment` is a final class that extends `Event` and stores an amount in cents, with the method `cents()`.
5. Write `static String describe(Object candidate)`. For anything that is not an `Event` it returns `ignored ` and the simple class name, or `ignored null`. For an event that is `Trackable` it returns the order id, ` shipped as ` and the code. For a payment of 10,000 cents or more, the order id and ` large payment`; for any other payment, the order id, ` paid ` and the amount. For any other event, the order id and ` event`. Use `instanceof` with patterns only: no casts.
6. Write `static long totalCents(Object[] inbox)`, which adds up the amounts of all payments in the array.
7. In `main`, create an `Object[]` with a shipment `O-1` with the code `TRK-9`, a payment `O-2` of 7,500 cents, a payment `O-3` of 25,000 cents, a plain event `O-4`, the string `note` and `null`. Print `describe` for each element, then the total.
8. Finally, cast the first element to `Event`, cast that to `Shipment`, and print its code.
9. Write down the eight lines you expect before you run it with `java EventInbox.java`.
10. Cast the second element to `Shipment` instead, predict the result, and try it. Then cast the string to `Shipment` through a variable of type `String` and read the compiler's message.

Try it before you open the model solution in [`solution/EventInbox.java`](solution/EventInbox.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 17](../17-records-sealed-and-patterns/unit-17.md) takes patterns further: records that can be taken apart, sealed hierarchies, and `switch` over types.
