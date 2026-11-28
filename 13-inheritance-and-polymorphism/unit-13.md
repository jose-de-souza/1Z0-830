[Index](../README.md) | Previous: [12 Access Control and Encapsulation](../12-access-control-and-encapsulation/unit-12.md) | Next: [14 Abstract Classes and Interfaces](../14-abstract-classes-and-interfaces/unit-14.md)

# Inheritance and Polymorphism

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: implement inheritance, including overriding methods; utilize polymorphism, and differentiate between object type and reference type. |
| Prerequisites | [Unit 09](../09-methods-and-parameter-passing/unit-09.md) (overloading), [Unit 10](../10-static-members-and-initialization/unit-10.md) (order of initialisation), [Unit 11](../11-classes-and-constructors/unit-11.md) (constructors, `this(...)`) and [Unit 12](../12-access-control-and-encapsulation/unit-12.md) (access levels). |
| Study time | About 5 hours: 2 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can say what a subclass has from its superclass and what it does not. You can write down the order in which an object of a subclass is built, and you can tell when a subclass constructor does not compile. You can check a method against the rules for overriding. Above all, for any call written in the code, you can say which method runs, by keeping two things apart: the type of the variable, which the compiler uses, and the class of the object, which decides at run time.

## First Mental Model

Every variable that refers to an object has two types at once.

The **type of the variable** is what is written in the declaration. It is a remote control: it has a fixed set of buttons, and the compiler lets you press only the buttons it has.

The **class of the object** is what was written after `new`. It is the device the remote control is pointed at. When you press a button, the device decides what happens.

`Method delivery = new Delivery();` is a remote control for any `Method`, pointed at a `Delivery`. You may press `route()`, because every `Method` has it, and what runs is the `Delivery` version. You may not press `tracking()`, because the remote control has no such button, even though this particular device could do it.

Almost every question in this unit is answered by asking two things in order. First: does the remote control have this button? That decides whether the code compiles. Second: what does the device do? That decides the output. Only instance methods are answered by the device. Fields and static methods are wired into the remote control.

## Vocabulary

| Term | Meaning |
| --- | --- |
| superclass | The class named after `extends`. Also called parent class. |
| subclass | The class that extends another. Also called child class. |
| inherit | To have a member because the superclass declares it. |
| `super` | Inside a subclass: the way to the superclass's constructor, `super(...)`, or to its version of a member, `super.route()`. |
| override | To declare, in a subclass, an instance method with the same signature as an inherited one, replacing it for objects of the subclass. |
| hide | To declare, in a subclass, a field or a static method with the same name as one in the superclass. Nothing is replaced; which one is used depends on the type of the variable. |
| reference type | The declared type of a variable. Decides what compiles. |
| object type | The class of the object itself. Decides which overriding method runs. |
| polymorphism | One call in the source, such as `method.route()`, running different methods for different objects. |
| covariant return type | An overriding method returning a subtype of what the overridden method returns. |

## Run This Unit

Open a terminal in this folder. The main example delivers orders in two ways: `FulfillmentMethod` is the superclass, `StandardDelivery` and `LockerPickup` extend it, and `FulfillmentPolymorphismApplication` handles both through variables of the superclass type.

```sh
javac --release 21 -Xlint:all -Werror FulfillmentMethod.java StandardDelivery.java LockerPickup.java FulfillmentPolymorphismApplication.java
java FulfillmentPolymorphismApplication
```

Expected output:

```text
ORD-120 | distribution center -> doorstep | fee 799 cents
FulfillmentMethod -> StandardDelivery
ORD-121 | distribution center -> locker L-17 | fee 0 cents
FulfillmentMethod -> LockerPickup
Tracking: TRK-8842
Channels: general fulfillment / carrier network
Rejected cast: pickup is not a StandardDelivery
```

The last three lines use `instanceof` and a cast, which Unit 16 teaches. The [Worked Trace](#worked-trace) explains the first four.

## What a Subclass Inherits

**Rule: a class extends exactly one other class and has all the fields and methods of that class; it can use those that are not private.**

`InheritanceBasics.java`:

```java
static class Shipment {
    private final String orderId;
    protected int parcels = 1;

    Shipment(String orderId) {
        this.orderId = orderId;
        System.out.println("Shipment constructor");
    }

    String orderId() {
        return orderId;
    }

    String describe() {
        return orderId + " with " + parcels + " parcels";
    }
}
```

```java
static class ExpressShipment extends Shipment {
    private final int hours;

    ExpressShipment(String orderId, int hours) {
        super(orderId);
        this.hours = hours;
        parcels = 2;
        System.out.println("ExpressShipment constructor");
    }
```

An `ExpressShipment` object has three fields: `orderId`, `parcels` and `hours`. It can call `orderId()` and `describe()` as if they were its own. The private field `orderId` is in the object, but code in `ExpressShipment` cannot name it; it goes through the method.

- A class that names no superclass extends `Object`. Every class therefore has `toString`, `equals` and `hashCode`; Unit 15 covers them.
- A class has one superclass, never two.
- A `final` class cannot be extended.
- Constructors are not inherited.

An object of the subclass is also an object of the superclass. It can be assigned to a variable of the superclass type without a cast:

```java
Shipment asShipment = express;
Object asObject = express;
```

Three variables, one object.

## Building an Object of a Subclass

**Rule: every constructor begins by calling another constructor: `this(...)`, or `super(...)`; if you write neither, the compiler inserts `super()` without arguments.**

The superclass part of an object is always set up first, by a superclass constructor. `super(orderId)` chooses which one and passes it its arguments. Like `this(...)`, it must be the first statement.

The inserted `super()` is the source of a well-known error. `Shipment` has only a constructor with a parameter. A subclass constructor that does not say `super(...)` gets `super()` inserted, and there is no such constructor. The same happens to a subclass with no constructor at all, because its default constructor consists of nothing but `super()`.

```sh
javac --release 21 -Xlint:all -Werror InheritanceBasics.java
java InheritanceBasics
```

Expected output:

```text
Shipment constructor
ExpressShipment constructor
ORD-1 24
ORD-1 with 2 parcels
true true
```

**Rule: an object is built from the top of its family down: for each class in turn, first its field initialisers and instance blocks, then the body of its constructor.**

`ConstructionOrder.java` numbers the steps:

```java
static class Base {
    int baseValue = log("1 Base field");

    Base() {
        log("2 Base constructor, describe() says " + describe());
    }

    String describe() {
        return "base";
    }
}

static class Item extends Base {
    String name = "item";
    int itemValue = log("3 Item field");

    Item() {
        log("4 Item constructor, describe() says " + describe());
    }

    @Override
    String describe() {
        return "name " + name;
    }
}
```

```sh
javac --release 21 -Xlint:all -Werror ConstructionOrder.java
java ConstructionOrder
```

Expected output:

```text
1 Base field
2 Base constructor, describe() says name null
3 Item field
4 Item constructor, describe() says name item
```

Line 2 is worth a long look. The `Base` constructor calls `describe()`. The object being built is an `Item`, so the `Item` version runs, at a moment when the fields of `Item` have not been initialised yet: `name` is still `null`. A constructor should not call a method that a subclass can override.

Static initialisation follows the same direction: the superclass is initialised before the subclass.

## Overriding

**Rule: an instance method in a subclass with the same name and parameter types as an inherited method replaces it for all objects of the subclass.**

`Overriding.java`:

```java
static class Delivery extends Method {
    @Override
    String route() {
        return super.route() + " -> doorstep";
    }

    @Override
    long feeCents() {
        return 799;
    }

    @Override
    Delivery copy() {
        return new Delivery();
    }
}
```

`super.route()` calls the version of the superclass, so that the new method can build on it. `@Override` changes nothing in the behaviour. It asks the compiler to confirm that the method really overrides something, which turns a misspelt name or a wrong parameter type into an error instead of a silent new method.

An overriding method must satisfy five conditions:

| The overriding method... | Otherwise |
| --- | --- |
| has the same name and the same parameter types. | It is an overload, a separate method. |
| returns the same type, or for object types a subtype. A primitive return type must be identical. | Error: return type is not compatible. |
| is at least as accessible. | Error: attempting to assign weaker access privileges. |
| overrides a method that is not `final`. | Error: overridden method is final. |
| is an instance method overriding an instance method. | Error: static and instance cannot replace each other. |

A sixth condition, about the exceptions a method declares, follows in Unit 18.

`copy()` uses the second row: the superclass returns a `Method`, the subclass a `Delivery`.

A private method is not inherited in any usable way, so it cannot be overridden. A method of the same name in the subclass is simply a new method.

## The Object Decides Which Method Runs

**Rule: a call of an instance method runs the version of the object's own class, whatever the type of the variable.**

```java
Method plain = new Method();
Method delivery = new Delivery();

System.out.println(plain.summary());
System.out.println(delivery.summary());
```

`summary()` exists only in `Method`:

```java
String summary() {
    return route() + ", fee " + feeCents();
}
```

The two calls inside it are calls on `this`. For the `Delivery` object they run the `Delivery` versions, although the code that calls them was written in the superclass, perhaps years before `Delivery` existed. This is what polymorphism is for.

```sh
javac --release 21 -Xlint:all -Werror Overriding.java
java Overriding
```

Expected output:

```text
warehouse, fee 0
warehouse -> doorstep, fee 799
warehouse -> doorstep
```

## The Variable Decides Everything Else

**Rule: which members may be used, which field is read, which static method is called and which overload is chosen are all decided by the declared type of the variable, at compile time.**

`HidingVersusOverriding.java` declares the same three names in a parent and a child class: a field `name`, a static method `kind()` and an instance method `who()`.

```java
Child child = new Child();
Parent sameObject = child;

System.out.println(child.name + " / " + sameObject.name);
System.out.println(child.kind() + " / " + sameObject.kind());
System.out.println(child.who() + " / " + sameObject.who());
```

```sh
javac --release 21 -Xlint:all -Werror HidingVersusOverriding.java
java HidingVersusOverriding
```

Expected output:

```text
child / parent
Child.kind / Parent.kind
Child.who sees child and parent / Child.who sees child and parent
```

One object, two variables. The field and the static method follow the variable; only the instance method follows the object. A `Child` object contains both `name` fields; `super.name` reaches the hidden one.

| Kind of member | Chosen by | Called |
| --- | --- | --- |
| Instance method | The class of the object, at run time | overriding |
| Static method | The type of the variable, at compile time | hiding |
| Field | The type of the variable, at compile time | hiding |
| Overloaded method: which parameter list | The types of the variable and of the arguments, at compile time | overloading |

The last row combines with the first. The compiler picks a signature from the methods that the variable's type has. At run time, the object supplies its version of that signature, if it has overridden it.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: the inserted `super()` finds no constructor.**

```java
static class Vehicle {
    Vehicle(String id) {
```

```java
static class Truck extends Vehicle {
    Truck(int load) {
        this.load = load;
    }
```

```text
error: constructor Vehicle in class Vehicle cannot be applied to given types;
  required: String
  found:    no arguments
```

Fix: `super("TRUCK");` as the first statement.

**Trap 2: an override with less access.**

```java
public String route() {
```

```java
@Override
String route() {
```

```text
error: route() in Delivery cannot override route() in Method
  attempting to assign weaker access privileges; was public
```

Fix: `public` in the subclass too. More access is allowed, less is not.

**Trap 3: an override with a different primitive return type.**

```java
int feeCents() {
```

```java
@Override
long feeCents() {
```

```text
error: feeCents() in Delivery cannot override feeCents() in Method
  return type long is not compatible with int
```

Fix: the same type in both. Only object types may narrow to a subtype.

**Trap 4: overriding a `final` method.**

```text
error: orderId() in Delivery cannot override orderId() in Method
  overridden method is final
```

Fix: a method with another name that uses the inherited one.

**Trap 5: a static method is not overridden.**

```java
static class Method {
    static String channel() {
        return "general";
    }
}

static class Delivery extends Method {
    static String channel() {
        return "carrier";
    }
}
```

```java
Method method = new Delivery();
System.out.println(method.channel());
```

Prints `general`. Fix: instance methods, and then it prints `carrier`.

**Trap 6: a field is not overridden either.**

```java
Method method = new Delivery();
System.out.println(method.label);
```

With a field `label` in both classes, this prints the one of `Method`. Fix: a method `label()` that the subclass overrides.

**Trap 7: an overload that was meant as an override.**

```java
String describe(Object detail) {
```

```java
@Override
String describe(String detail) {
```

```text
error: method does not override or implement a method from a supertype
```

Without `@Override` this would compile, as two separate methods. Fix: the same parameter type.

**Trap 8: an overridable method called from a constructor.**

```java
Method() {
    System.out.println("created: " + label());
}
```

```java
@Override
String label() {
    return "delivery to " + zone;
}
```

`new Delivery("EU")` prints `created: delivery to null`. The superclass constructor runs before `zone` is assigned. Fix: call the method after construction.

**Trap 9: a method of the subclass through a variable of the superclass.**

```java
Method method = new Delivery();
System.out.println(method.tracking());
```

```text
error: cannot find symbol
  symbol:   method tracking()
  location: variable method of type Method
```

Fix: declare the variable as `Delivery`, or cast, as Unit 16 shows.

## Worked Trace

`FulfillmentPolymorphismApplication.java`:

```java
FulfillmentMethod delivery = new StandardDelivery("ORD-120", "TRK-8842");
FulfillmentMethod pickup = new LockerPickup("ORD-121", "L-17");

System.out.println(delivery.summary());
System.out.println(delivery.constructionTrace());
System.out.println(pickup.summary());
System.out.println(pickup.constructionTrace());
```

The constructor of the subclass, and the method the first line of output comes from:

```java
public StandardDelivery(String orderId, String trackingCode) {
    super(orderId);
    this.trackingCode = trackingCode;
    recordConstruction("StandardDelivery");
}
```

```java
public String summary() {
    return orderId + " | " + route() + " | fee " + feeCents() + " cents";
}
```

| Step | What runs | Result |
| ---: | --- | --- |
| 1 | `new StandardDelivery(...)` calls `super(orderId)` first. | The field initialisers of `FulfillmentMethod` run: the trace starts as `FulfillmentMethod`. Its constructor checks and stores the order id. |
| 2 | Back in `StandardDelivery`: its field is assigned, and the inherited method `recordConstruction` is called. | The trace is `FulfillmentMethod -> StandardDelivery`. |
| 3 | The object is assigned to a variable of type `FulfillmentMethod`. | No cast needed. |
| 4 | `delivery.summary()` | The variable's type has `summary()`, so it compiles. The object has no version of its own, so the inherited one runs. |
| 5 | Inside `summary()`: `route()` | The object is a `StandardDelivery`: its `route()` runs, which calls `super.route()` and adds ` -> doorstep`. |
| 6 | Inside `summary()`: `feeCents()` | The `StandardDelivery` version: 799. |
| 7 | `pickup.summary()` | The same code. `LockerPickup` overrides `route()` but not `feeCents()`, so the fee is the inherited 0. |

`summary()` was written once and gives a different result for each kind of object, without an `if` anywhere.

The sixth line of the output shows the other side. `FulfillmentMethod.channel()` and `StandardDelivery.channel()` are two static methods of the same name. Nothing is overridden; each call names its class and gets that class's method.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    static class Base {
        int a = log("Bf ");

        {
            log("Bi ");
        }

        Base() {
            this(1);
            log("B0 ");
        }

        Base(int x) {
            log("B1 ");
        }
    }

    static class Sub extends Base {
        int b = log("Sf ");

        Sub() {
            log("S0 ");
        }

        {
            log("Si ");
        }
    }

    static int log(String text) {
        System.out.print(text);
        return 0;
    }

    public static void main(String[] args) {
        new Sub();
        System.out.println();
    }
}
```

- [ ] A. `Sf Si S0 Bf Bi B1 B0`
- [ ] B. `Bf Bi B1 B0 Sf Si S0`
- [ ] C. `Bf Bi B0 B1 Sf Si S0`
- [ ] D. `Bf Sf Bi Si B1 B0 S0`
- [ ] E. `Bf Bi B1 B0 Sf S0 Si`

<details><summary>Show answer</summary>

B. `Sub()` starts with an inserted `super()`, so everything of `Base` comes first: its field, its block, then its constructors. `Base()` calls `this(1)`, whose body prints before the rest of `Base()`. Only then does `Sub` run its field, its block and its constructor body. A has the classes the wrong way round. C forgets that `this(1)` finishes first. D mixes the initialisers of two classes. E is wrong because the block of `Sub` runs before the body of its constructor, wherever it stands in the file.

[Read more](#building-an-object-of-a-subclass)
</details>

<br>

2. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    static class A {
        String label = "a";

        String name() {
            return "A";
        }

        String show() {
            return name() + label;
        }
    }

    static class B extends A {
        String label = "b";

        @Override
        String name() {
            return "B";
        }
    }

    public static void main(String[] args) {
        A first = new A();
        A second = new B();
        B third = new B();
        System.out.println(first.show() + " " + second.show() + " " + second.label + " " + third.label);
    }
}
```

- [ ] A. `Aa Bb b b`
- [ ] B. `Aa Ba a b`
- [ ] C. `Aa Aa a b`
- [ ] D. `Aa Bb a b`
- [ ] E. `Aa Ba b b`

<details><summary>Show answer</summary>

B. `show()` is code of class `A`. The call `name()` in it is answered by the object: `B` for a `B` object. The field `label` in it is the field that the code of `A` sees, `a`, because fields are not overridden. `second.label` is read through a variable of type `A`: `a`. `third.label` is read through a variable of type `B`: `b`. A and D treat the field like a method. C treats the method like a field. E reads `second.label` by the object's class.

[Read more](#the-variable-decides-everything-else)
</details>

<br>

3. Choose three. Which methods of `Sub` do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    static class Base {
        public Number total() {
            return 1;
        }

        protected void log() {
        }

        void reset() {
        }

        final void lock() {
        }

        static void info() {
        }

        private void secret() {
        }
    }

    static class Sub extends Base {
        public Integer total() {
            return 2;
        }

        void log() {
        }

        public void reset() {
        }

        void lock() {
        }

        void info() {
        }

        void secret() {
        }
    }

    public static void main(String[] args) {
        System.out.println(new Sub().total());
    }
}
```

- [ ] A. `public Integer total()`
- [ ] B. `void log()`
- [ ] C. `public void reset()`
- [ ] D. `void lock()`
- [ ] E. `void info()`
- [ ] F. `void secret()`

<details><summary>Show answer</summary>

B, D and E. `log()` in `Sub` has package access, which is less than `protected`. `lock()` is final in `Base`. `info()` is static in `Base`, and an instance method cannot replace a static one. A compiles: `Integer` is a subtype of `Number`, a covariant return type. C compiles: more access is allowed. F compiles: the private method of `Base` is not inherited, so this is simply a new method.

[Read more](#overriding)
</details>

<br>

4. Choose two. Which classes do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    static class Vehicle {
        Vehicle(String id) {
        }
    }

    static class Truck extends Vehicle {
        int load;

        Truck(int load) {
            this.load = load;
        }
    }

    static class Van extends Vehicle {
    }

    static class Bike extends Vehicle {
        Bike() {
            super("bike");
        }
    }

    static class Car extends Vehicle {
        Car(String id) {
            super(id);
        }

        Car() {
            this("car");
        }
    }

    public static void main(String[] args) {
        System.out.println(new Bike() != null);
    }
}
```

- [ ] A. `Truck`
- [ ] B. `Van`
- [ ] C. `Bike`
- [ ] D. `Car`

<details><summary>Show answer</summary>

A and B. `Vehicle` has no constructor without parameters. The constructor of `Truck` names neither `this(...)` nor `super(...)`, so `super()` is inserted, and it fits nothing. `Van` has no constructor; its default constructor is `Van() { super(); }`, with the same problem. `Bike` compiles because it calls `super("bike")`. `Car` compiles: one constructor calls `super(id)`, and the other reaches it through `this("car")`.

[Read more](#building-an-object-of-a-subclass)
</details>

<br>

5. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    static class A {
        String route() {
            return "A";
        }
    }

    static class B extends A {
        @Override
        String route() {
            return super.route() + "B";
        }
    }

    static class C extends B {
        @Override
        String route() {
            return "C" + super.route();
        }
    }

    public static void main(String[] args) {
        A x = new C();
        B y = new B();
        A z = y;
        System.out.println(x.route() + " " + y.route() + " " + z.route());
    }
}
```

- [ ] A. `A AB A`
- [ ] B. `CAB AB A`
- [ ] C. `CAB AB AB`
- [ ] D. `CA AB AB`
- [ ] E. `ABC AB AB`

<details><summary>Show answer</summary>

C. `x` refers to a `C`: its `route()` puts `C` in front of `super.route()`, which is the `B` version, which is the `A` version followed by `B`: `CAB`. `y` and `z` refer to the same `B` object, and the type of the variable does not matter for an instance method: `AB` both times. A and B choose by the variable's type. D is wrong because `super` in `C` means `B`, not `A`. E has the pieces in the wrong order.

[Read more](#the-object-decides-which-method-runs)
</details>

<br>

6. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    static class Printer {
        String print(Object value) {
            return "P-Object";
        }

        String print(String value) {
            return "P-String";
        }
    }

    static class Fancy extends Printer {
        @Override
        String print(Object value) {
            return "F-Object";
        }

        String print(Integer value) {
            return "F-Integer";
        }
    }

    public static void main(String[] args) {
        Printer p = new Fancy();
        Fancy f = new Fancy();
        Object o = "text";
        System.out.println(p.print("text") + " " + p.print(o) + " " + p.print(5)
                + " " + f.print(5) + " " + f.print("text"));
    }
}
```

- [ ] A. `P-String F-Object F-Object F-Integer P-String`
- [ ] B. `P-String P-String F-Integer F-Integer P-String`
- [ ] C. `P-String F-Object F-Integer F-Integer P-String`
- [ ] D. `F-Object F-Object F-Object F-Integer F-Object`
- [ ] E. `P-String P-Object P-Object F-Integer P-String`

<details><summary>Show answer</summary>

A. The compiler chooses a signature from the methods of the variable's type; the object then supplies its version of that signature. Through `p`, a `Printer`, only `print(Object)` and `print(String)` exist. `"text"` picks `print(String)`, which `Fancy` does not override. `o` is declared as `Object` and picks `print(Object)`, which `Fancy` overrides. 5 is boxed and also picks `print(Object)`; `print(Integer)` is not a method of `Printer`. Through `f`, 5 picks `print(Integer)`, and `"text"` picks the inherited `print(String)`. B chooses by the object's content for `o`. C lets `p` see a method of `Fancy`. D and E ignore half of the rule each.

[Read more](#the-variable-decides-everything-else)
</details>

<br>

7. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    static class Base {
        Base() {
            System.out.print(describe() + " ");
        }

        String describe() {
            return "base";
        }
    }

    static class Item extends Base {
        String name = "item";
        int size = 3;

        Item() {
            System.out.print(describe() + " ");
        }

        @Override
        String describe() {
            return name + size;
        }
    }

    public static void main(String[] args) {
        new Item();
        System.out.println();
    }
}
```

- [ ] A. `base item3`
- [ ] B. `item3 item3`
- [ ] C. `null0 item3`
- [ ] D. `null3 item3`
- [ ] E. A `NullPointerException`

<details><summary>Show answer</summary>

C. The constructor of `Base` runs first and calls `describe()`. The object is an `Item`, so the overriding method runs, before the field initialisers of `Item` have run: `name` is `null` and `size` is 0. Afterwards the fields are initialised and the `Item` constructor prints `item3`. A is wrong because the object decides, even inside the superclass constructor. B and D assume fields that are not initialised yet. E is wrong because concatenating `null` is harmless.

[Read more](#building-an-object-of-a-subclass)
</details>

<br>

8. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    static class Parent {
        String name = "parent";

        static String kind() {
            return "P";
        }

        String who() {
            return name;
        }
    }

    static class Child extends Parent {
        String name = "child";

        static String kind() {
            return "C";
        }

        @Override
        String who() {
            return name + "/" + super.name;
        }
    }

    public static void main(String[] args) {
        Child c = new Child();
        Parent p = c;
        System.out.println(p.name + " " + c.name + " " + p.who() + " " + p.kind() + " " + c.kind());
    }
}
```

- [ ] A. `child child child/parent C C`
- [ ] B. `parent child parent P C`
- [ ] C. `parent child child/parent P C`
- [ ] D. `parent child child/parent C C`
- [ ] E. `parent parent child/parent P C`

<details><summary>Show answer</summary>

C. `p` and `c` refer to one `Child` object. Fields follow the variable: `p.name` is the field of `Parent`, `c.name` the field of `Child`. The instance method follows the object: `p.who()` runs the `Child` version. Static methods follow the variable: `P` through `p`, `C` through `c`. A and D let the object decide for a field or a static method. B lets the variable decide for the instance method. E is wrong about `c.name`.

[Read more](#the-variable-decides-everything-else)
</details>

<br>

9. Choose three. Which lines do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    static class Method {
        String route() {
            return "warehouse";
        }
    }

    static class Delivery extends Method {
        String tracking() {
            return "TRK";
        }
    }

    public static void main(String[] args) {
        Method m = new Delivery();
        Object o = m;
        String a = m.route();
        String b = m.tracking();
        Delivery d = m;
        String c = o.route();
        String e = o.toString();
        System.out.println(a + b + c + d + e);
    }
}
```

- [ ] A. `String a = m.route();`
- [ ] B. `String b = m.tracking();`
- [ ] C. `Delivery d = m;`
- [ ] D. `String c = o.route();`
- [ ] E. `String e = o.toString();`

<details><summary>Show answer</summary>

B, C and D. The compiler looks only at the declared types. `Method` has no `tracking()`. A `Method` is not necessarily a `Delivery`, so the assignment needs a cast. `Object` has no `route()`. It does not help that the object behind all three variables is a `Delivery`. A compiles because `Method` has `route()`. E compiles because every class has `toString()`.

[Read more](#the-variable-decides-everything-else)
</details>

<br>

10. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    static class Fee {
        long cents() {
            return 100;
        }

        long withTax() {
            return cents() * 120 / 100;
        }
    }

    static class Express extends Fee {
        @Override
        long cents() {
            return super.cents() + 400;
        }
    }

    static class Free extends Fee {
        @Override
        long cents() {
            return 0;
        }

        @Override
        long withTax() {
            return -1;
        }
    }

    public static void main(String[] args) {
        Fee[] fees = {new Fee(), new Express(), new Free()};
        long total = 0;
        for (Fee fee : fees) {
            total += fee.withTax();
        }
        System.out.println(total);
    }
}
```

- [ ] A. `360`
- [ ] B. `719`
- [ ] C. `720`
- [ ] D. `239`
- [ ] E. `600`

<details><summary>Show answer</summary>

B. The loop variable has the type `Fee`, and each call runs the method of the object. `Fee`: 100 × 120 / 100 = 120. `Express`: the inherited `withTax()` calls the overridden `cents()`, 500, and gives 600. `Free`: its own `withTax()` gives -1. 120 + 600 - 1 = 719. A treats all three as plain `Fee` objects. C uses `cents()` of `Free` in the inherited `withTax()`, which `Free` has replaced. D ignores the override in `Express`. E forgets two of the three objects.

[Read more](#the-object-decides-which-method-runs)
</details>

## Practice Lab

Write `ShippingMethods.java` in a folder of your own: one class with a `main` method and four nested static classes.

1. `Method` has a private final `orderId`, a constructor that receives it, and a final method `orderId()`. Its `route()` returns `warehouse`, and its `feeCents()` returns 0. Its final method `summary()` returns the order id, the route and the fee, separated by ` | `.
2. `Courier` extends `Method` and adds a number of kilometres. Its route is the route of the superclass followed by ` -> door`. Its fee is 500 cents plus 20 for each kilometre.
3. `NightCourier` is a final class that extends `Courier`. Its fee is twice the fee of a courier.
4. `Pickup` extends `Method` and adds a locker code. Its route is the route of the superclass followed by ` -> locker ` and the code. It does not override the fee.
5. In `main`, put one object of each class into an array of `Method`: `ORD-1`; `ORD-2` with 10 kilometres; `ORD-3` with 10 kilometres; `ORD-4` with the locker `L-17`.
6. Loop over the array, print each summary, and add up the fees. Print `total ` and the sum.
7. Write down the five lines you expect before you run it with `java ShippingMethods.java`.
8. Remove `super(orderId);` from the constructor of `Pickup` and read the compiler's message. Then put it back.
9. Add `@Override` to a method `String Route()` with a capital R in `Pickup` and read the message.

Try it before you open the model solution in [`solution/ShippingMethods.java`](solution/ShippingMethods.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 14](../14-abstract-classes-and-interfaces/unit-14.md) continues with classes that leave some methods for their subclasses to write, and with interfaces.
