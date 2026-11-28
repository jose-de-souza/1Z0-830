[Index](../README.md) | Previous: [13 Inheritance and Polymorphism](../13-inheritance-and-polymorphism/unit-13.md) | Next: [15 Object Lifecycle, Nested Types, and Enums](../15-object-lifecycle-nested-types-and-enums/unit-15.md)

# Abstract Classes and Interfaces

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: implement inheritance, including abstract types; create and use interfaces, and utilize private, static and default interface methods. |
| Prerequisites | [Unit 12](../12-access-control-and-encapsulation/unit-12.md) (access levels) and [Unit 13](../13-inheritance-and-polymorphism/unit-13.md) (overriding, reference type and object type). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can read and write an abstract class, and you can tell which of its subclasses compile. You know every kind of member an interface can have, the modifiers each one carries without your writing them, and which are inherited by a class that implements the interface. You can decide which method runs when a default method competes with another default method or with a method from a superclass. And you can choose between an abstract class and an interface for a design, and say why.

## First Mental Model

An abstract class is a form with some boxes already filled in and some marked "to be completed". Nobody can file the form as it is. A subclass completes the open boxes, and then objects of the subclass can be created. The filled-in boxes are shared by all the subclasses.

An interface is a job description. It lists what someone holding the job must be able to do, and says nothing about who they are or what they keep in their pockets. A class takes the job by writing `implements` and providing the listed methods. One class can hold several jobs at once, while it can only ever have one superclass.

Both give you a type for variables. A variable of an abstract class type or of an interface type is the remote control of Unit 13: it can point at any object whose class extends the one or implements the other.

## Vocabulary

| Term | Meaning |
| --- | --- |
| abstract method | A method declared without a body. A subclass must provide the body. |
| abstract class | A class declared with `abstract`. No object of it can be created directly. |
| concrete class | A class that is not abstract. It has a body for every method. |
| interface | A type that declares what a class must be able to do. |
| implement | To provide the methods of an interface, in a class that says `implements`. |
| default method | A method in an interface that has a body, marked `default`. Implementing classes inherit it. |
| static interface method | A static method in an interface. It belongs to the interface and is called through its name. |
| private interface method | A helper method inside an interface, visible only to the other methods of that interface. |
| constant | A field of an interface. It is always `public static final`. |
| superinterface | An interface that a class implements, or that another interface extends. |

## Run This Unit

Open a terminal in this folder. The main example takes payments: `Payable` and `Auditable` are interfaces, `PaymentTransaction` is an abstract class that implements both, `CardPayment` and `GiftCardPayment` complete it, and `PaymentAbstractionApplication` uses them through all three types.

```sh
javac --release 21 -Xlint:all -Werror Payable.java Auditable.java PaymentTransaction.java CardPayment.java GiftCardPayment.java PaymentAbstractionApplication.java
java PaymentAbstractionApplication
```

Expected output:

```text
pay-130 | card **** 4242 | 15999 cents
pay-131 | gift card GIFT-7A | 3500 cents
PAY-130 paid 15999 cents
PAYMENT:pay-130
```

The [Worked Trace](#worked-trace) follows the four lines.

## Abstract Classes

**Rule: an abstract class cannot be instantiated; it may declare abstract methods, and the first concrete class below it must implement all of them.**

`AbstractClasses.java`:

```java
abstract static class Fee {
    private final String label;

    Fee(String label) {
        this.label = label;
    }

    abstract long cents();

    String describe() {
        return label + ": " + cents() + " cents";
    }
}
```

`cents()` ends with a semicolon instead of a body. `describe()` is an ordinary method that calls it. The call works by the rule of Unit 13: at run time the object is always of a concrete subclass, and that subclass has the body.

```java
static class FlatFee extends Fee {
    FlatFee() {
        super("flat");
    }

    @Override
    long cents() {
        return 499;
    }
}
```

An abstract class is a class in every other respect:

- It has constructors. They cannot be used with `new`, but every subclass constructor calls one with `super(...)`.
- It may have fields, concrete methods, static members and initialisers.
- It may have no abstract method at all; `abstract` on the class is then only a ban on creating objects.
- A subclass that does not implement every abstract method must be declared `abstract` itself, and passes the duty on.
- A variable may have the abstract type: `Fee flat = new FlatFee();`.

An abstract method exists to be overridden, so it cannot carry a modifier that forbids overriding:

| Combination | Why it is illegal |
| --- | --- |
| `abstract final` | A final method cannot be overridden. The same goes for an `abstract final` class. |
| `abstract private` | A private method is invisible to subclasses. |
| `abstract static` | A static method is not overridden. |

An abstract method may only be declared in an abstract class or in an interface.

```sh
javac --release 21 -Xlint:all -Werror AbstractClasses.java
java AbstractClasses
```

Expected output:

```text
flat: 499 cents
by weight: 600 cents
```

## Interfaces and Their Members

**Rule: an interface may contain constants, abstract methods, default methods, static methods and private methods, and nothing else: no instance fields and no constructors.**

`InterfaceMembers.java`:

```java
interface Shippable {
    int MAX_PARCELS = 10;

    int parcels();

    default String label() {
        return parcels() + " of at most " + MAX_PARCELS + ", " + size();
    }

    static boolean valid(int parcels) {
        return parcels > 0 && parcels <= MAX_PARCELS;
    }

    private String size() {
        return parcels() > 5 ? "large" : "small";
    }
}
```

Most of the modifiers are added by the compiler. What the interface above really declares:

| As written | As the compiler reads it | Since |
| --- | --- | --- |
| `int MAX_PARCELS = 10;` | `public static final int MAX_PARCELS = 10;` | |
| `int parcels();` | `public abstract int parcels();` | |
| `default String label() { ... }` | `public default String label() { ... }` | Java 8 |
| `static boolean valid(...) { ... }` | `public static boolean valid(...) { ... }` | Java 8 |
| `private String size() { ... }` | as written; `private static` is also allowed | Java 9 |

Two consequences are tested again and again. A field of an interface is a constant: it must be given a value, and it cannot be assigned again. And every method of an interface that is not private is public, so `protected` and package access do not exist there, and neither does `final`.

A method without a body and without `default` is abstract. A method with a body must say `default`, `static` or `private`.

## Implementing an Interface

**Rule: a class implements any number of interfaces; a concrete class must provide every abstract method of all of them, and each such method must be public.**

```java
static class Order implements TrackedShippable {
    @Override
    public int parcels() {
        return 7;
    }

    @Override
    public String trackingCode() {
        return "TRK-1";
    }
}
```

The word `public` is not optional here. The interface method is public, and an implementing method may not have less access; leaving it out gives the "weaker access" error of Unit 13.

An interface extends other interfaces with `extends`, and unlike a class it may extend several:

```java
interface TrackedShippable extends Shippable, Tracked {
}
```

| Declaration | Allowed |
| --- | --- |
| `class A extends B` | One superclass. |
| `class A implements X, Y` | Any number of interfaces. |
| `class A extends B implements X, Y` | Both, in this order. |
| `interface X extends Y, Z` | Any number of superinterfaces. |
| `interface X implements Y` | Never. An interface does not implement. |
| `class A extends X`, where `X` is an interface | Never. |

**Rule: an implementing class inherits the constants and the default methods of an interface, but not its static methods.**

```java
System.out.println(Shippable.valid(order.parcels()) + " " + Shippable.valid(11) + " " + Shippable.MAX_PARCELS);
```

A static method of an interface is called through the interface's name and in no other way. `Order.valid(3)` and `order.valid(3)` do not compile. A static method of a class, by contrast, is inherited by its subclasses.

```sh
javac --release 21 -Xlint:all -Werror InterfaceMembers.java
java InterfaceMembers
```

Expected output:

```text
7 of at most 10, large
TRK-1
true false 10
```

## When Two Methods Compete

**Rule: a method from a class always wins over a default method; among default methods the most specific interface wins; and if neither settles it, the class must override the method itself.**

`DefaultConflicts.java` has two interfaces that each give a default `label()`:

```java
static class Parcel implements Tracked, Insured {
    @Override
    public String label() {
        return Tracked.super.label() + " and " + Insured.super.label();
    }
}
```

Without the override, `Parcel` does not compile: the compiler will not choose between two unrelated defaults. Inside the override, `Tracked.super.label()` calls the default of one particular interface. That form is only allowed for an interface that the class names directly in its own `implements` clause.

The other case surprises more people:

```java
static class Crate {
    public String label() {
        return "crate";
    }
}

static class TrackedCrate extends Crate implements Tracked {
}
```

`TrackedCrate` inherits a `label()` from its superclass and a default `label()` from the interface. No conflict is reported: the class method wins, silently.

The three rules, in the order in which the compiler applies them:

1. A method that the class declares or inherits from a superclass beats any default method.
2. Otherwise, if one interface extends the other, the default of the more specific interface, the one that extends, wins.
3. Otherwise the class must override the method, or it does not compile.

```sh
javac --release 21 -Xlint:all -Werror DefaultConflicts.java
java DefaultConflicts
```

Expected output:

```text
tracked and insured
crate
```

## Abstract Class or Interface

**Rule: choose an abstract class to share state and code among closely related classes; choose an interface to describe an ability that unrelated classes can have.**

| | Abstract class | Interface |
| --- | --- | --- |
| Instance fields | Yes | No, only constants |
| Constructors | Yes | No |
| Methods with a body | Yes, with any access | `default`, `static` and `private` ones |
| Access of abstract methods | Any except private | Always public |
| How many per class | One superclass | Any number |
| Can be instantiated | No | No |

The main example uses both in their proper roles. `Payable` and `Auditable` are abilities; an invoice or a refund could have them without being a payment. `PaymentTransaction` is an abstract class because all payments share two fields, the checks on them, and the method `summary()`.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `new` on an abstract class.**

```java
Fee fee = new Fee();
```

```text
error: Fee is abstract; cannot be instantiated
```

Fix: create an object of a concrete subclass; the variable may keep the type `Fee`.

**Trap 2: a concrete subclass that leaves an abstract method open.**

```java
static class Courier extends Fee {
    long kilometres = 10;
}
```

```text
error: Courier is not abstract and does not override abstract method cents() in Fee
```

Fix: implement `cents()`, or declare `Courier` abstract.

**Trap 3: implementing an interface method without `public`.**

```java
static class Invoice implements Payable {
    long cents() {
        return 1_500;
    }
}
```

```text
error: cents() in Invoice cannot implement cents() in Payable
  attempting to assign weaker access privileges; was public
```

Fix: `public long cents()`.

**Trap 4: two unrelated defaults.**

```java
static class Parcel implements Tracked, Insured {
}
```

```text
error: types Tracked and Insured are incompatible;
  class Parcel inherits unrelated defaults for label() from types Tracked and Insured
```

Fix: override `label()` in `Parcel`.

**Trap 5: a static interface method through the implementing class.**

```java
static class Shelf implements Limits {
}
```

```java
Shelf.max()
```

```text
error: cannot find symbol
  symbol:   method max()
  location: class Shelf
```

Fix: `Limits.max()`.

**Trap 6: assigning to an interface field.**

```java
interface Limits {
    int MAX = 10;
}
```

```java
Limits.MAX = 20;
```

```text
error: cannot assign a value to static final variable MAX
```

Fix: there is none; it is a constant.

**Trap 7: `abstract` together with `final`.**

```java
abstract final long cents();
```

```text
error: illegal combination of modifiers: abstract and final
```

Fix: one or the other.

**Trap 8: a body without `default`.**

```java
interface Payable {
    long cents() {
        return 0;
    }
}
```

```text
error: interface abstract methods cannot have body
```

Fix: `default long cents()`.

**Trap 9: a superclass method beats a default method.**

```java
static class TrackedCrate extends Crate implements Tracked {
}
```

```java
Tracked tracked = new TrackedCrate();
System.out.println(tracked.label());
```

Prints `crate`, although the variable has the interface type and the interface has a default. Fix, if the default is wanted: override `label()` and call `Tracked.super.label()`.

## Worked Trace

`PaymentAbstractionApplication.java`:

```java
PaymentTransaction card = new CardPayment("pay-130", 15_999, "**** 4242");
PaymentTransaction giftCard = new GiftCardPayment("pay-131", 3_500, "GIFT-7A");

System.out.println(card.summary());
System.out.println(giftCard.summary());

Payable payable = card;
Auditable auditable = card;
System.out.println(payable.receiptLine());
System.out.println(auditable.auditEntry());
```

The abstract class and one of the two interfaces:

```java
public abstract class PaymentTransaction implements Payable, Auditable {
```

```java
    public abstract String paymentMethod();

    public final String summary() {
        return reference + " | " + paymentMethod() + " | " + amountCents + " cents";
    }
```

```java
default String receiptLine() {
    return normalizedReference() + " paid " + formatCents(amountCents());
}
```

| Step | What runs | Result |
| ---: | --- | --- |
| 1 | `new CardPayment(...)` calls `super(reference, amountCents)`. | The constructor of the abstract class checks the reference and calls the static interface method `Payable.requirePositiveAmount`, by the interface's name. |
| 2 | `card.summary()` | A final method of the abstract class. Its call of `paymentMethod()` runs the `CardPayment` version: `card **** 4242`. |
| 3 | `giftCard.summary()` | The same code with the `GiftCardPayment` version. |
| 4 | `Payable payable = card;` | Allowed without a cast: a `PaymentTransaction` is a `Payable`. |
| 5 | `payable.receiptLine()` | No class overrides it, so the default method runs. It calls the private interface method `normalizedReference()`, which calls `reference()`, implemented in the abstract class, and turns `pay-130` into `PAY-130`. |
| 6 | `auditable.auditEntry()` | The default method of `Auditable` joins `auditCategory()` and `reference()`, both implemented in the abstract class. |

One object, `card`, is used through three variables of three types. Each variable offers a different set of methods: `summary()` through `PaymentTransaction`, `receiptLine()` through `Payable`, `auditEntry()` through `Auditable`. Both interfaces declare `reference()`; the class implements it once, and that one method serves both.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    abstract static class Payment {
        final String reference;

        Payment(String reference) {
            this.reference = reference;
            System.out.print("P ");
        }

        abstract String method();

        String summary() {
            return reference + ":" + method();
        }
    }

    static class Card extends Payment {
        Card() {
            super("c1");
            System.out.print("C ");
        }

        @Override
        String method() {
            return "card";
        }
    }

    public static void main(String[] args) {
        Payment payment = new Card();
        System.out.println(payment.summary());
    }
}
```

- [ ] A. `C P c1:card`
- [ ] B. `P C c1:card`
- [ ] C. `C c1:card`
- [ ] D. It does not compile, because an abstract class cannot have a constructor.
- [ ] E. It does not compile, because `summary()` calls a method without a body.

<details><summary>Show answer</summary>

B. The constructor of the abstract class runs first, through `super("c1")`, then the rest of the `Card` constructor. `summary()` calls `method()` on an object that is a `Card`, which has the body. A has the constructors in the wrong order. C forgets that the superclass constructor runs. D is wrong because abstract classes have constructors for their subclasses to call. E is wrong because at run time there is always a concrete object.

[Read more](#abstract-classes)
</details>

<br>

2. Choose three. Which declarations in the interface do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    interface Shippable {
        int MAX = 10;
        private int count = 0;
        void ship();
        default void pack() { }
        static void info() { }
        private void helper() { }
        protected void audit();
        final void lock();
    }

    public static void main(String[] args) {
        System.out.println(Shippable.MAX);
    }
}
```

- [ ] A. `private int count = 0;`
- [ ] B. `default void pack() { }`
- [ ] C. `static void info() { }`
- [ ] D. `private void helper() { }`
- [ ] E. `protected void audit();`
- [ ] F. `final void lock();`

<details><summary>Show answer</summary>

A, E and F. A field of an interface is always public, static and final; it cannot be private. A method of an interface is public unless it is private; `protected` does not exist there. `final` is not allowed on an interface method, since its methods are there to be implemented or overridden. B, C and D are the three kinds of method with a body that an interface may have.

[Read more](#interfaces-and-their-members)
</details>

<br>

3. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    interface Tracked {
        default String label() {
            return "tracked";
        }
    }

    interface Insured {
        default String label() {
            return "insured";
        }
    }

    static class Parcel implements Tracked, Insured {
        public String label() {
            return Tracked.super.label() + "+" + Insured.super.label();
        }
    }

    static class Base {
        public String label() {
            return "base";
        }
    }

    static class Crate extends Base implements Tracked {
    }

    public static void main(String[] args) {
        Tracked tracked = new Crate();
        System.out.println(new Parcel().label() + " " + new Crate().label() + " " + tracked.label());
    }
}
```

- [ ] A. `tracked+insured base base`
- [ ] B. `tracked+insured base tracked`
- [ ] C. `tracked+insured tracked tracked`
- [ ] D. It does not compile, because `Parcel` inherits two defaults.
- [ ] E. It does not compile, because `Crate` inherits `label()` twice.

<details><summary>Show answer</summary>

A. `Parcel` overrides `label()` and calls both defaults by name. In `Crate`, the method inherited from the superclass beats the default. The type of the variable makes no difference: the object is a `Crate`, and its `label()` is the one from `Base`. B lets the variable's type choose. C lets the default win over the class. D is wrong because `Parcel` resolves the conflict by overriding. E is wrong because a class method and a default method do not conflict.

[Read more](#when-two-methods-compete)
</details>

<br>

4. Choose two. Which classes do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    abstract static class Fee {
        abstract long cents();

        long doubled() {
            return cents() * 2;
        }
    }

    static class Flat extends Fee {
        long cents() {
            return 5;
        }
    }

    static class Broken extends Fee {
    }

    abstract static class Partial extends Fee {
    }

    static class Deep extends Partial {
        long cents() {
            return 1;
        }
    }

    static class Wrong extends Fee {
        long cents(int extra) {
            return 1;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Flat().doubled() + new Deep().doubled());
    }
}
```

- [ ] A. `Flat`
- [ ] B. `Broken`
- [ ] C. `Partial`
- [ ] D. `Deep`
- [ ] E. `Wrong`

<details><summary>Show answer</summary>

B and E. `Broken` is concrete and has no `cents()`. `Wrong` declares `cents(int)`, which has a different parameter list: it is an overload, and the abstract `cents()` is still open. `Flat` implements the method. `Partial` may leave it open because it is abstract itself. `Deep` is the first concrete class below `Partial` and implements it.

[Read more](#abstract-classes)
</details>

<br>

5. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    interface Limits {
        int MAX = 3;

        static int twice() {
            return MAX * 2;
        }

        default int max() {
            return MAX;
        }
    }

    static class Shelf implements Limits {
        int MAX = 5;

        @Override
        public int max() {
            return MAX + Limits.MAX;
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        Limits limits = shelf;
        System.out.println(Limits.MAX + " " + shelf.MAX + " " + limits.MAX + " " + limits.max() + " " + Limits.twice());
    }
}
```

- [ ] A. `3 5 5 8 6`
- [ ] B. `3 5 3 8 6`
- [ ] C. `3 5 3 3 6`
- [ ] D. `3 3 3 6 6`
- [ ] E. `3 5 3 8 10`

<details><summary>Show answer</summary>

B. `Shelf` declares its own field `MAX`, which hides the constant of the interface. Fields follow the type of the variable: `shelf.MAX` is 5, `limits.MAX` is the constant 3. The method follows the object: `limits.max()` runs the `Shelf` version, 5 + 3. `twice()` is code of the interface and uses the interface's constant: 6. A reads a field by the object's class. C runs the default although it was overridden. D ignores the field of `Shelf`. E lets the static method see the field of `Shelf`.

[Read more](#implementing-an-interface)
</details>

<br>

6. Choose three. Which lines of `main` do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    interface Limits {
        int MAX = 3;

        static int twice() {
            return MAX * 2;
        }

        default int max() {
            return MAX;
        }
    }

    static class Shelf implements Limits {
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        int a = Limits.twice();
        int b = Shelf.twice();
        int c = shelf.twice();
        int d = shelf.max();
        int e = Shelf.MAX;
        Limits.MAX = 4;
        System.out.println(a + b + c + d + e);
    }
}
```

- [ ] A. `int a = Limits.twice();`
- [ ] B. `int b = Shelf.twice();`
- [ ] C. `int c = shelf.twice();`
- [ ] D. `int d = shelf.max();`
- [ ] E. `int e = Shelf.MAX;`
- [ ] F. `Limits.MAX = 4;`

<details><summary>Show answer</summary>

B, C and F. A static method of an interface is not inherited by the implementing class, so it can be reached neither through the class name nor through an object. An interface field is final. A compiles: the interface's own name is the one way to call its static method. D compiles: default methods are inherited. E compiles: constants are inherited too.

[Read more](#implementing-an-interface)
</details>

<br>

7. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    interface Greeter {
        String name();

        default String greet() {
            return "Hello " + name() + suffix();
        }

        private String suffix() {
            return name().length() > 3 ? "!" : ".";
        }
    }

    static class Bot implements Greeter {
        public String name() {
            return "Bot";
        }
    }

    static class Loud implements Greeter {
        public String name() {
            return "Loud";
        }

        public String greet() {
            return Greeter.super.greet().toUpperCase();
        }
    }

    public static void main(String[] args) {
        Greeter[] greeters = {new Bot(), new Loud()};
        for (Greeter greeter : greeters) {
            System.out.print(greeter.greet() + " ");
        }
        System.out.println();
    }
}
```

- [ ] A. `Hello Bot. Hello Loud!`
- [ ] B. `Hello Bot. HELLO LOUD!`
- [ ] C. `Hello Bot! HELLO LOUD!`
- [ ] D. `HELLO BOT. HELLO LOUD!`
- [ ] E. It does not compile, because `Loud` cannot call the private method `suffix()`.

<details><summary>Show answer</summary>

B. `Bot` inherits the default: its name has three letters, which is not more than three, so the suffix is a full stop. `Loud` overrides `greet()`, calls the default through `Greeter.super.greet()`, which gives `Hello Loud!`, and converts it to upper case. A forgets the override. C is wrong about `3 > 3`. D applies the override of `Loud` to `Bot`. E is wrong because `Loud` does not call `suffix()`; the default method of the interface does, and that is allowed.

[Read more](#interfaces-and-their-members)
</details>

<br>

8. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    interface A {
        default String who() {
            return "A";
        }
    }

    interface B extends A {
        default String who() {
            return "B" + A.super.who();
        }
    }

    interface C extends A {
    }

    static class X implements B, C {
    }

    static class Y implements C {
        public String who() {
            return "Y" + C.super.who();
        }
    }

    public static void main(String[] args) {
        System.out.println(new X().who() + " " + new Y().who());
    }
}
```

- [ ] A. `BA YA`
- [ ] B. `A YA`
- [ ] C. `BA Y`
- [ ] D. It does not compile, because `X` inherits `who()` from both `B` and `C`.
- [ ] E. It does not compile, because `C` has no `who()` for `C.super.who()` to call.

<details><summary>Show answer</summary>

A. `X` receives `who()` along two paths, but both lead back to the same method of `A`, and `B` overrides it. `B` is more specific than `A`, so its default wins without a conflict. `Y` calls `C.super.who()`; `C` inherits the default of `A`, so that is `A`. B ignores the override in `B`. C forgets the call. D is wrong because the defaults are not unrelated. E is wrong because `C` has the inherited default.

[Read more](#when-two-methods-compete)
</details>

<br>

9. Choose three. Which method declarations do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    abstract static class Task {
        abstract void a();

        abstract final void b();

        private abstract void c();

        abstract static void d();

        protected abstract void e();

        final void f() {
        }
    }

    public static void main(String[] args) {
        System.out.println("tasks");
    }
}
```

- [ ] A. `abstract void a();`
- [ ] B. `abstract final void b();`
- [ ] C. `private abstract void c();`
- [ ] D. `abstract static void d();`
- [ ] E. `protected abstract void e();`
- [ ] F. `final void f() { }`

<details><summary>Show answer</summary>

B, C and D. An abstract method must be overridden by a subclass. `final` forbids overriding, `private` hides the method from subclasses, and a static method is not overridden at all. A and E are ordinary abstract methods with package and protected access. F is a concrete method that subclasses may not override, which is legal in an abstract class.

[Read more](#abstract-classes)
</details>

<br>

10. Choose three. Which lines of `main` do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    interface Payable {
        long cents();
    }

    interface Auditable {
        String reference();
    }

    static class Invoice implements Payable, Auditable {
        public long cents() {
            return 100;
        }

        public String reference() {
            return "INV-1";
        }

        String note() {
            return "net 30";
        }
    }

    public static void main(String[] args) {
        Invoice invoice = new Invoice();
        Payable payable = invoice;
        Auditable auditable = invoice;
        long a = payable.cents();
        String b = payable.reference();
        Auditable c = payable;
        String d = auditable.note();
        Object e = payable;
        System.out.println(a + b + c + d + e);
    }
}
```

- [ ] A. `long a = payable.cents();`
- [ ] B. `String b = payable.reference();`
- [ ] C. `Auditable c = payable;`
- [ ] D. `String d = auditable.note();`
- [ ] E. `Object e = payable;`

<details><summary>Show answer</summary>

B, C and D. A variable of type `Payable` offers only what `Payable` declares; `reference()` belongs to the other interface. `Payable` and `Auditable` are unrelated types, so one cannot be assigned to the other without a cast, even though this object happens to be both. `note()` is a method of `Invoice` and is not offered by a variable of type `Auditable`. A compiles: `cents()` is declared in `Payable`. E compiles: every object is an `Object`.

[Read more](#implementing-an-interface)
</details>

## Practice Lab

Write `PaymentDesk.java` in a folder of your own: one class with a `main` method, and inside it one interface and three classes, all nested and static.

1. The interface `Payable` declares `long cents()` and `String reference()`.
2. Give it a default method `receipt()` that returns the reference in upper case, ` paid `, the cents and ` cents`. Put the conversion to upper case into a private method of the interface.
3. Give it a static method `requirePositive(long cents)` that throws an `IllegalArgumentException` for an amount of 0 or less and returns the amount otherwise.
4. The abstract class `Payment` implements `Payable`. It keeps the reference and the amount in private final fields, checks the amount in its constructor with the static method, and implements `reference()` and `cents()` as final methods.
5. `Payment` declares an abstract method `String method()` and a final method `summary()` that returns the reference, the method and the amount, separated by ` | `.
6. `CardPayment` extends `Payment`, adds a masked card number, and returns `card ` and the number as its method.
7. `CashPayment` extends `Payment`, returns `cash` as its method, and overrides `receipt()` to add `, no change given` to the inherited text.
8. In `main`, put a card payment `pay-1` of 15,999 cents with the card `**** 4242` and a cash payment `pay-2` of 500 cents into an array of `Payment`. For each, print the summary and, through a variable of type `Payable`, the receipt.
9. Write down the four lines you expect before you run it with `java PaymentDesk.java`.
10. In `CashPayment`, try `Payable.super.receipt()` instead of `super.receipt()` and read the compiler's message. Explain it with the rule about directly named interfaces.

Try it before you open the model solution in [`solution/PaymentDesk.java`](solution/PaymentDesk.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 15](../15-object-lifecycle-nested-types-and-enums/unit-15.md) covers what is still missing about objects: the methods every class inherits from `Object`, classes inside classes, and enums.
