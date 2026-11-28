[Index](../README.md) | Previous: [09 Methods and Parameter Passing](../09-methods-and-parameter-passing/unit-09.md) | Next: [11 Classes and Constructors](../11-classes-and-constructors/unit-11.md)

# Static Members and Initialization

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: define and use instance and static fields and methods, and instance and static initializers. |
| Prerequisites | [Unit 08](../08-scope-and-var/unit-08.md) (fields, default values, `final`, `this`) and [Unit 09](../09-methods-and-parameter-passing/unit-09.md) (methods). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can say for every field and method whether it belongs to the class or to each object, and what follows from that: who shares it, how it is reached, and what it may use. You can write down, line by line, the order in which Java sets up a class the first time it is used and then each object as it is created. You know what triggers that first set-up and what does not. And you know the places where a `final` field may receive its one value.

## First Mental Model

A class is a workshop, and its objects are the items the workshop produces.

Something `static` hangs on the workshop wall: there is one of it, however many items are made, and you can read it without holding any item. Something that is not `static` is built into each item: every item has its own.

A person standing in the workshop without an item in hand can read the wall, but cannot say "my serial number", because no item is "mine". That is a static method: it has no `this`. A person holding an item can read both the item and the wall.

The workshop is set up once, the first moment it is really needed. Each item is then built in a fixed order of steps. Both orders are simply top to bottom through the source file, first for the static parts, later, for each new object, for the non-static parts, and the constructor body comes last.

## Vocabulary

| Term | Meaning |
| --- | --- |
| member | A field or a method of a class. |
| static member | A member declared with `static`. It belongs to the class. |
| instance member | A member without `static`. It belongs to each object. |
| instance | Another word for an object of a class. |
| static initialiser | A block `static { ... }` in a class. It runs once, when the class is initialised. |
| instance initialiser | A block `{ ... }` in a class, outside any method. It runs for every new object. |
| class initialisation | The one-time set-up of a class: its static field initialisers and static blocks, in source order. |
| compile-time constant | A `static final` field of a primitive type or `String` whose value is a constant expression, such as `"WEB"`. |
| blank final | A `final` field declared without a value. It must be given one during initialisation. |
| forward reference | Using a field in an initialiser that stands above the field's own declaration. |

## Run This Unit

Open a terminal in this folder. The main example creates two orders: `OrderNumberSequence` hands out numbers, `PurchaseOrder` records the steps of its own creation, and `OrderInitializationApplication` drives both.

```sh
javac --release 21 -Xlint:all -Werror OrderNumberSequence.java PurchaseOrder.java OrderInitializationApplication.java
java OrderInitializationApplication
```

Expected output:

```text
Channel constant: WEB
Before first order
PurchaseOrder class initialized
OrderNumberSequence class initialized
WEB-4100 for Amina [NEW]
field -> initializer -> constructor
WEB-4101 for Mateo [NEW]
field -> initializer -> constructor
Created orders: 2
Issued numbers: 2
```

The order of these lines is the subject of the [Worked Trace](#worked-trace).

## One per Class, or One per Object

**Rule: a static field exists once and is shared by all objects of the class; an instance field exists once in every object.**

`StaticVsInstance.java`:

```java
static class Parcel {
    static int created;
    final int number;

    Parcel() {
        created++;
        number = created;
    }

    String label() {
        return "parcel " + number + " of " + created;
    }

    static String summary() {
        return created + " parcels";
    }
}
```

Three parcels are created. Each has its own `number`: 1, 2 and 3. All three see the same `created`, which is 3 by the time the labels are printed.

A static member is reached through the class name: `Parcel.created`, `Parcel.summary()`. Inside the class itself the plain name is enough.

**Rule: a static member may also be reached through a variable of the class type, and then only the type of the variable matters, not the object, and not even whether there is one.**

```java
Parcel none = null;
System.out.println(none.created + " " + none.summary());
```

This prints `3 3 parcels`. No `NullPointerException` is thrown, because the compiler has replaced `none.created` by `Parcel.created`; the variable is never followed. `-Xlint:all` warns about this way of writing, and the example switches the warning off with `@SuppressWarnings("static")`. In your own code, use the class name.

```sh
javac --release 21 -Xlint:all -Werror StaticVsInstance.java
java StaticVsInstance
```

Expected output:

```text
parcel 1 of 3, parcel 2 of 3, parcel 3 of 3
3 3 parcels
3 3 parcels
```

## What a Static Method May Use

**Rule: a static method has no `this`, so it cannot use an instance field or call an instance method by its plain name; an instance method can use everything.**

| Code in... | may use static members | may use instance members |
| --- | --- | --- |
| a static method or static initialiser | Yes | Only through an object it has a reference to. |
| an instance method, constructor or instance initialiser | Yes | Yes, its own object's, with or without `this.` |

`main` is a static method. That is why every example in this course that calls a plain method from `main` declares that method `static`, or creates an object first:

```java
static int c() {
    return new Q04().units;
}
```

A static method that is given an object, or creates one, can use that object's instance members like any other code. What it cannot do is say `units` or `this.units`, because there is no object that the bare name could mean.

## The Order of Initialisation

**Rule: when a class is first used, its static field initialisers and static blocks run once, from top to bottom; for every new object, its instance field initialisers and instance blocks run from top to bottom, and then the body of the constructor.**

`InitOrder.java` numbers the steps in the order they are written:

```java
static class Shelf {
    static int shelves = log("1 static field");

    static {
        log("2 static block");
    }

    int level = log("3 instance field");

    {
        log("4 instance block");
    }

    Shelf() {
        log("5 constructor");
    }
```

```sh
javac --release 21 -Xlint:all -Werror InitOrder.java
java InitOrder
```

Expected output:

```text
main starts
1 static field
2 static block
3 instance field
4 instance block
5 constructor
second object
3 instance field
4 instance block
5 constructor
```

Four things to notice:

- The static steps run once. The second object does not repeat them.
- They run when the class is first needed, not when the program starts: `main starts` is printed first.
- Field initialisers and blocks of the same kind are not sorted by kind. They run in the order in which they stand in the file, so a block above a field runs before that field's initialiser.
- The constructor body is always last, wherever the constructor stands in the file.

When one constructor calls another with `this(...)`, the instance initialisers still run only once, before the body of the constructor that was called. Unit 11 covers `this(...)`.

**Rule: a class is initialised by the first creation of an object, the first call of a static method, or the first use of a static field that is not a compile-time constant.**

Not enough to initialise a class: declaring a variable of its type, creating an array of its type, and reading a compile-time constant. The compiler copies such a constant into the code that uses it, so the class that declares it is not even asked.

## Reading a Field Before Its Initialiser Has Run

**Rule: every field has its default value from the start; an initialiser that reads another field too early sees that default.**

The compiler prevents the obvious case. An initialiser may not use, by its plain name, a field that is declared further down:

```java
static int total = base * 2;
static int base = 10;
```

This is an `illegal forward reference` and does not compile. But the check only looks at the initialiser itself. A method called from it may read any field, and then timing decides:

```java
static int total = twiceBase();
static int base = 10;

static int twiceBase() {
    return base * 2;
}
```

This compiles, and `total` is 0: when `twiceBase()` runs, `base` still holds its default value. The fix in both cases is the same, to put `base` first.

## Where a final Field Gets Its Value

**Rule: a `final` field must be assigned exactly once: a static one in its declaration or in a static initialiser, an instance one in its declaration, in an instance initialiser, or in every constructor.**

`FinalFields.java`:

```java
static class Tariff {
    static final int STANDARD_CENTS = 499;
    static final int EXPRESS_CENTS;

    static {
        EXPRESS_CENTS = STANDARD_CENTS * 2 + 301;
    }

    final String zone;
    final int surcharge = 50;
    final int total;

    {
        total = STANDARD_CENTS + surcharge;
    }

    Tariff(String zone) {
        this.zone = zone;
    }
}
```

The compiler checks both directions. A `final` field that some constructor leaves without a value is an error, and so is a second assignment to a field that already has one. A default value does not count as an assignment: a blank final is the one kind of field that must be assigned explicitly.

```sh
javac --release 21 -Xlint:all -Werror FinalFields.java
java FinalFields
```

Expected output:

```text
499 1299
EU 50 549
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: an instance field in a static method.**

```java
int units = 5;

static int doubled() {
    return units * 2;
}
```

```text
error: non-static variable units cannot be referenced from a static context
```

Fix: make the method an instance method and call it on an object, or pass the value in.

**Trap 2: an instance method called from `main`.**

```java
String greeting() {
    return "order received";
}

public static void main(String[] args) {
    System.out.println(greeting());
}
```

```text
error: non-static method greeting() cannot be referenced from a static context
```

Fix: declare the method `static`, or call it on an object.

**Trap 3: a static field through a `null` reference.**

```java
static int created = 3;

public static void main(String[] args) {
    Trap03 none = null;
    System.out.println(none.created);
}
```

Prints `3`. It is no error, only misleading. Fix: write `Trap03.created`.

**Trap 4: a counter that should be per object.**

```java
static class Cart {
    static int items;
```

Two items added to my cart and one to yours print `3 3`. Fix: remove `static`, and the output is `2 1`.

**Trap 5: a constructor that leaves a `final` field empty.**

```java
final String code;

Label(String code) {
    this.code = code;
}

Label() {
}
```

```text
error: variable code might not have been initialized
```

Fix: assign it in the second constructor as well.

**Trap 6: a forward reference.**

```java
static int total = base * 2;
static int base = 10;
```

```text
error: illegal forward reference
```

Fix: declare `base` first.

**Trap 7: a forward reference hidden in a method.**

```java
static int total = twiceBase();
static int base = 10;
```

Compiles, and `total` is 0. Fix: declare `base` first; then it is 20.

**Trap 8: a second value for a `final` field.**

```java
static final int LIMIT = 10;

static {
    LIMIT = 20;
}
```

```text
error: cannot assign a value to static final variable LIMIT
```

Fix: give the value in one place only.

## Worked Trace

`OrderInitializationApplication.java` starts like this:

```java
System.out.println("Channel constant: " + PurchaseOrder.CHANNEL_CODE);
System.out.println("Before first order");

var firstOrder = new PurchaseOrder("Amina");
var secondOrder = new PurchaseOrder("Mateo");
```

The relevant parts of `PurchaseOrder.java`:

```java
public static final String CHANNEL_CODE = "WEB";
private static final String DEFAULT_STATUS = loadDefaultStatus();
private static int createdCount;

private final String orderNumber = OrderNumberSequence.nextOrderNumber(CHANNEL_CODE);
private final StringBuilder initializationTrace = new StringBuilder("field");

{
    initializationTrace.append(" -> initializer");
}
```

```java
public PurchaseOrder(String customerName) {
    this.customerName = customerName;
    status = DEFAULT_STATUS;
    createdCount++;
    initializationTrace.append(" -> constructor");
}
```

| Step | What runs | What is printed or set |
| ---: | --- | --- |
| 1 | `PurchaseOrder.CHANNEL_CODE` is read. | It is a compile-time constant, so the class is not initialised. `Channel constant: WEB` |
| 2 | The second `println`. | `Before first order` |
| 3 | `new PurchaseOrder("Amina")` needs the class: static initialisers, top to bottom. | `loadDefaultStatus()` prints `PurchaseOrder class initialized`. `createdCount` is 0. |
| 4 | The instance field `orderNumber` calls a static method of `OrderNumberSequence`, which is now initialised in turn. | `OrderNumberSequence class initialized`; its `nextNumber` is 4100. |
| 5 | `nextOrderNumber("WEB")` | Returns `WEB-4100`; `nextNumber` becomes 4101. |
| 6 | The second instance field, then the instance block. | The trace is `field -> initializer`. |
| 7 | The constructor body. | Name `Amina`, status `NEW`, `createdCount` 1, trace complete. |
| 8 | `new PurchaseOrder("Mateo")` | No class initialisation any more. Steps 5 to 7 again: `WEB-4101`, `createdCount` 2. |

Only after both objects exist does `main` print their summaries, which is why the two "class initialized" lines come before any order appears. `Issued numbers: 2` is `nextNumber - FIRST_NUMBER`, 4102 - 4100.

`DEFAULT_STATUS` is `static final` too, but its value comes from a method call. That is not a constant expression, so reading it would initialise the class.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    static {
        System.out.print("S1 ");
    }

    int a = log("F1 ");

    {
        System.out.print("I1 ");
    }

    Q01() {
        System.out.print("C ");
    }

    static int s = log("S2 ");

    {
        System.out.print("I2 ");
    }

    static int log(String text) {
        System.out.print(text);
        return 1;
    }

    public static void main(String[] args) {
        System.out.print("M ");
        new Q01();
        new Q01();
        System.out.println();
    }
}
```

- [ ] A. `M S1 S2 F1 I1 I2 C F1 I1 I2 C`
- [ ] B. `S1 S2 M F1 I1 I2 C F1 I1 I2 C`
- [ ] C. `S1 M F1 I1 C S2 I2 F1 I1 C I2`
- [ ] D. `S1 S2 M F1 I1 C I2 F1 I1 C I2`
- [ ] E. `S1 S2 M F1 I1 I2 C S1 S2 F1 I1 I2 C`

<details><summary>Show answer</summary>

B. `main` is a method of `Q01`, so the class is initialised before `main` runs: the static block and the static field, in source order. Then `M`. Each `new` runs the instance field, the two instance blocks in source order, and the constructor body last. A is wrong because the class of `main` is initialised first. C and D are wrong because all static parts come before any instance part, and the constructor body comes after all instance initialisers even though it stands between them in the file. E repeats the static part, which runs once.

[Read more](#the-order-of-initialisation)
</details>

<br>

2. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    static class Order {
        static int count;
        int id;
        final int snapshot;

        Order() {
            id = ++count;
            snapshot = count;
        }
    }

    public static void main(String[] args) {
        Order a = new Order();
        Order b = new Order();
        Order c = new Order();
        a.count = 10;
        Order d = new Order();
        System.out.println(a.id + " " + b.id + " " + d.id + " " + a.snapshot + " " + Order.count + " " + c.count);
    }
}
```

- [ ] A. `1 2 4 1 4 3`
- [ ] B. `1 2 11 1 11 11`
- [ ] C. `1 2 11 10 11 11`
- [ ] D. `1 2 11 1 11 3`
- [ ] E. `10 2 11 10 11 11`

<details><summary>Show answer</summary>

B. `count` is one field for the whole class. After three objects it is 3; `a.count = 10` sets that one field, so the fourth object gets the id 11. `id` and `snapshot` are instance fields: `a` keeps its 1. `Order.count` and `c.count` are the same field, 11. A treats `a.count` as a field of `a` alone. C and E are wrong because the instance fields of `a` were set when `a` was created. D is wrong because `c` has no `count` of its own.

[Read more](#one-per-class-or-one-per-object)
</details>

<br>

3. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    static class Config {
        static String region = "EU";
        String code = "X";

        static String region() {
            return region;
        }
    }

    public static void main(String[] args) {
        Config config = null;
        System.out.println(config.region + " " + config.region());
        System.out.println(config.code);
        System.out.println("done");
    }
}
```

- [ ] A. A `NullPointerException`, and nothing is printed
- [ ] B. `EU EU`, then a `NullPointerException`
- [ ] C. `EU EU`, then `X`, then `done`
- [ ] D. `EU EU`, then `null`, then `done`
- [ ] E. It does not compile, because a static member is used through a variable.

<details><summary>Show answer</summary>

B. Static members are found through the type of the variable, `Config`; the variable itself is not followed, so `null` does no harm in the first line. `code` is an instance field. To read it, Java has to follow the reference, and there is no object. A is wrong about the static members. C and D are wrong because there is no object that could have a `code`. E is wrong because the access compiles, with a warning at most.

[Read more](#one-per-class-or-one-per-object)
</details>

<br>

4. Choose three. Which methods do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    int units = 5;
    static int limit = 10;

    static int a() {
        return units;
    }

    int b() {
        return limit + units;
    }

    static int c() {
        return new Q04().units;
    }

    static int d() {
        return this.units;
    }

    int e() {
        return c() + limit;
    }

    static int f() {
        return b();
    }

    public static void main(String[] args) {
        System.out.println(c());
    }
}
```

- [ ] A. `a`
- [ ] B. `b`
- [ ] C. `c`
- [ ] D. `d`
- [ ] E. `e`
- [ ] F. `f`

<details><summary>Show answer</summary>

A, D and F. A static method has no object of its own: it cannot read the instance field `units` by its plain name, it has no `this`, and it cannot call the instance method `b()` without an object. `b` compiles: an instance method may use both kinds of member. `c` compiles: it creates an object and reads that object's field. `e` compiles: an instance method may call a static method and read a static field.

[Read more](#what-a-static-method-may-use)
</details>

<br>

5. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    static int total = compute();
    static int base = 10;
    static int twice = base * 2;

    static int compute() {
        return base + 5;
    }

    public static void main(String[] args) {
        System.out.println(total + " " + base + " " + twice + " " + compute());
    }
}
```

- [ ] A. `15 10 20 15`
- [ ] B. `5 10 20 15`
- [ ] C. `5 10 20 5`
- [ ] D. `0 10 20 15`
- [ ] E. It does not compile, because of an illegal forward reference.

<details><summary>Show answer</summary>

B. The static initialisers run from the top. When `compute()` is called for `total`, `base` still has its default value 0, so `total` is 5. Then `base` becomes 10 and `twice` 20. The call in `main` happens after all of that and gives 15. A is wrong because `base` was not yet 10. C is wrong because the later call sees the initialised field. D is wrong because the method did run. E is wrong because the compiler only objects to a plain name in the initialiser itself, not to a method that reads the field.

[Read more](#reading-a-field-before-its-initialiser-has-run)
</details>

<br>

6. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    static class Rates {
        static final int FIXED = 7;
        static final int LOADED = load();

        static {
            System.out.print("init ");
        }

        static int load() {
            System.out.print("load ");
            return 9;
        }
    }

    public static void main(String[] args) {
        System.out.print("start ");
        System.out.print(Rates.FIXED + " ");
        System.out.print(Rates.LOADED + " ");
        System.out.println(Rates.FIXED);
    }
}
```

- [ ] A. `load init start 7 9 7`
- [ ] B. `start load init 7 9 7`
- [ ] C. `start 7 load init 9 7`
- [ ] D. `start 7 init load 9 7`
- [ ] E. `start 7 load init 9 load init 7`

<details><summary>Show answer</summary>

C. `FIXED` is a compile-time constant; reading it does not initialise `Rates`. `LOADED` gets its value from a method call, so reading it does: the static initialisers run in source order, `load` and then `init`, before the 9 is printed. A is wrong because a nested class is initialised when it is first needed, not when the program starts. B is wrong because the first read of `FIXED` needs no initialisation. D has the two static steps in the wrong order. E repeats an initialisation that happens once.

[Read more](#the-order-of-initialisation)
</details>

<br>

7. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    static class Item {
        static final int MAX;
        final String sku;
        final int units = 1;
        final long price;

        static {
            MAX = 99;
        }

        {
            price = 500;
        }

        Item(String sku) {
            this.sku = sku;
        }

        Item(int count) {
        }
    }

    public static void main(String[] args) {
        System.out.println(new Item("KB").sku + " " + Item.MAX);
    }
}
```

- [ ] A. `KB 99`
- [ ] B. It does not compile, because `MAX` is not assigned in its declaration.
- [ ] C. It does not compile, because `price` is assigned in an instance initialiser.
- [ ] D. It does not compile, because one constructor leaves `sku` without a value.
- [ ] E. It does not compile, because a class may not have two constructors.

<details><summary>Show answer</summary>

D. The constructor `Item(int count)` does not assign `sku`, and no initialiser does it for all constructors. It does not matter that `main` never calls that constructor. B is wrong because a static initialiser is a legal place for a `static final` field. C is wrong because an instance initialiser is a legal place for an instance `final` field. E is wrong because constructors can be overloaded. A is wrong because the code does not compile.

[Read more](#where-a-final-field-gets-its-value)
</details>

<br>

8. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    static class Box {
        int size = 2;

        {
            size *= 3;
        }

        Box() {
            this(4);
            size++;
        }

        Box(int extra) {
            size += extra;
        }

        {
            size -= 1;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Box().size + " " + new Box(1).size);
    }
}
```

- [ ] A. `10 6`
- [ ] B. `11 7`
- [ ] C. `15 6`
- [ ] D. `7 3`
- [ ] E. `10 10`

<details><summary>Show answer</summary>

A. For every object the field initialiser and the two blocks run first, in source order: 2, times 3 is 6, minus 1 is 5. `new Box(1)` then adds 1: 6. `new Box()` calls `this(4)`; the initialisers run once, before the body of the constructor that was called, which adds 4, and back in the first constructor `size++` gives 10. B forgets the second block. C runs the initialisers twice for the object created through `this(4)`. D forgets the initialisers. E is wrong because the two objects are created through different constructors.

[Read more](#the-order-of-initialisation)
</details>

<br>

9. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    static class A {
        static {
            System.out.print("A ");
        }

        static void hi() {
            System.out.print("hi ");
        }
    }

    static class B {
        static int x = 1;

        static {
            System.out.print("B ");
        }
    }

    public static void main(String[] args) {
        System.out.print("main ");
        A none = null;
        B[] several = new B[2];
        System.out.print("declared ");
        A.hi();
        int y = B.x + several.length;
        System.out.println("end " + y + (none == null));
    }
}
```

- [ ] A. `A B main declared hi end 3true`
- [ ] B. `main A B declared hi end 3true`
- [ ] C. `main declared A hi B end 3true`
- [ ] D. `main A declared hi B end 3true`
- [ ] E. `main declared hi end 3true`

<details><summary>Show answer</summary>

C. Declaring a variable of type `A` and creating an array of `B` do not initialise those classes: no object of either exists and no static member has been used. `A` is initialised by the first call of its static method, `B` by the first read of its static field, which is not `final`. A is wrong because nested classes are not initialised at program start. B and D are wrong because a declaration and an array creation are not uses. E is wrong because the static blocks do run when the members are used.

[Read more](#the-order-of-initialisation)
</details>

<br>

10. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    static int shared;
    int own;

    void add() {
        shared++;
        own++;
    }

    static void reset(Q10 target) {
        shared = 0;
        target.own = 0;
        target = new Q10();
        target.own = 9;
    }

    public static void main(String[] args) {
        Q10 a = new Q10();
        Q10 b = new Q10();
        a.add();
        a.add();
        b.add();
        reset(a);
        b.add();
        System.out.println(a.own + " " + b.own + " " + shared);
    }
}
```

- [ ] A. `0 2 1`
- [ ] B. `9 2 1`
- [ ] C. `0 2 4`
- [ ] D. `2 2 1`
- [ ] E. `0 0 1`

<details><summary>Show answer</summary>

A. After three calls of `add`, `a.own` is 2, `b.own` is 1 and `shared` is 3. `reset` sets the shared field to 0 and, through the copied reference, the `own` of the object `a`. Then it points its parameter at a new object; the 9 goes there and is lost. The last `add` makes `b.own` 2 and `shared` 1. B is wrong because reassigning a parameter does not change the caller's variable. C is wrong because the static field was reset. D is wrong because the method did change the object that `a` refers to. E is wrong because `reset` touched only one object's `own`.

[Read more](#one-per-class-or-one-per-object)
</details>

## Practice Lab

Write `TicketDesk.java` in a folder of your own: one class with a `main` method and a nested class `static class Ticket`.

1. Give `Ticket` a `static final String PREFIX` without a value, and a `private static int issued`.
2. Add a static initialiser that sets `PREFIX` to `T-` and prints `Ticket class ready`.
3. Give each ticket a `final String id` without a value and a `final StringBuilder trace` that starts with the text `field`.
4. Add an instance initialiser that appends ` > block` to the trace.
5. Write a constructor that counts the ticket, sets `id` to the prefix followed by 100 plus the count, and appends ` > constructor` to the trace.
6. Add a static method `issued()` that returns the count.
7. In `main`, print `desk opens`, create two tickets, and then print both ids on one line, the trace of the first ticket, and the count followed by ` issued`.
8. Write down the five lines you expect, in order, before you run it with `java TicketDesk.java`.
9. Move the line `desk opens` below the creation of the first ticket and predict the new order.
10. Try to read `id` inside `issued()` and read the compiler's message.

Try it before you open the model solution in [`solution/TicketDesk.java`](solution/TicketDesk.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 11](../11-classes-and-constructors/unit-11.md) turns to the constructor itself: overloading it, chaining with `this(...)`, and the constructor Java writes when you write none.
