[Index](../README.md) | Previous: [14 Abstract Classes and Interfaces](../14-abstract-classes-and-interfaces/unit-14.md) | Next: [16 Casting and instanceof](../16-casting-and-instanceof/unit-16.md)

# Object Lifecycle, Nested Types, and Enums

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: declare and instantiate objects, including nested class objects, and explain the object life-cycle, including garbage collection; override the methods of `Object`; create and use enums with fields, methods and constructors. |
| Prerequisites | [Unit 10](../10-static-members-and-initialization/unit-10.md) (static and instance, initialisation), [Unit 11](../11-classes-and-constructors/unit-11.md) (references) and [Unit 13](../13-inheritance-and-polymorphism/unit-13.md) (overriding). |
| Study time | About 6 hours: 2.5 hours of reading, 1.5 hours for the quiz, 2 hours for the lab. |

## Goal

This unit collects four topics about objects that the exam treats separately. After it you can override `toString`, `equals` and `hashCode` correctly and predict what each does when it is not overridden. You can say at which line an object can no longer be reached. You can declare, create and use each of the four kinds of nested class and say what each may access. And you can write an enum with fields, constructors and methods, and predict the order in which its parts run.

The unit has four parts, and each one is a place to stop.

## First Mental Model

**Part 1.** Every class inherits three methods from `Object` that describe an object to the outside: what it looks like as text, whether it counts as the same as another, and a number that goes with that sameness. Until you override them, they know nothing about your fields.

**Part 2.** An object lives as long as the program can still get to it. Think of objects as balloons and references as strings. A balloon is safe while a string leads from your hand to it, directly or by way of other balloons. Let go of the last string, and the balloon drifts off; Java collects it at some time of its own choosing.

**Part 3.** A class can be declared inside another class. The one question that sorts the four kinds is: does an object of the nested class belong to one particular object of the outer class? If yes, it can see that object's fields. If no, it is only stored there for tidiness.

**Part 4.** An enum is a class with a guest list of objects. The list is written at the top of the class, each guest is created exactly once, and nobody can create another.

## Vocabulary

| Term | Meaning |
| --- | --- |
| identity | Being one and the same object. Tested with `==`. |
| equality | Counting as the same by the rule a class defines in `equals`. |
| hash code | An `int` that `hashCode()` returns. Collections such as `HashSet` use it to find objects quickly. |
| reachable | Said of an object the running program can still get to through its variables. |
| garbage collection | The automatic removal of objects that are no longer reachable. |
| static nested class | A class declared with `static` inside another class. It needs no object of the outer class. |
| inner class | A class declared inside another class without `static`. Each of its objects belongs to one object of the outer class. |
| local class | A class declared inside a method. |
| anonymous class | A class without a name, declared and instantiated in one expression. |
| effectively final | Said of a local variable that is never assigned a second time, whether or not it is declared `final`. |
| enum | A class with a fixed list of named objects. |
| enum constant | One of the named objects of an enum. |

## Run This Unit

Open a terminal in this folder. The main example models orders: `Order` overrides the three `Object` methods and contains two nested types, `OrderStatus` is an enum, and `OrderObjectModelApplication` uses all of it, including a local and an anonymous class.

```sh
javac --release 21 -Xlint:all -Werror *.java
java OrderObjectModelApplication
```

Expected output:

```text
References: alias=true distinct=false
Contracts: equals=true hash=true
Nested: line=2800 summary=O-1001:P:2800
Enum: P cancel=true/false
Local: CHECKOUT-O-1001
Anonymous: O-1001@PAID
Reachable after alias cleared: Order[id=O-1001, customer=Ada, status=PAID]
Reachable through inner object: O-1001:P:2800
```

The [Worked Trace](#worked-trace) goes through the eight lines.

## Part 1: The Methods of Object

### toString

**Rule: `toString()` is called whenever an object is turned into text; the inherited version returns the class name, an `@` and a number.**

`ObjectMethods.java` declares one class without overrides and one with:

```java
@Override
public String toString() {
    return "Tag[" + code + ", shelf " + shelf + "]";
}
```

`"" + tag`, `System.out.println(tag)` and `String.valueOf(tag)` all call it. Without the override the text would be something like `ObjectMethods$Tag@1b6d3586`, which says nothing about the fields.

### equals

**Rule: the inherited `equals` is `true` only for the same object; a class that wants two objects with the same content to be equal must override `equals(Object)`.**

```java
@Override
public boolean equals(Object other) {
    return other instanceof Tag tag && code.equals(tag.code) && shelf == tag.shelf;
}
```

The parameter type must be `Object`. A method `equals(Tag other)` would be an overload, not an override, and Unit 13 showed what that means: code that holds the object in a variable of type `Object`, as every collection does, would still call the inherited version.

The `instanceof` test with a pattern, from Unit 16, does three things at once: it rejects `null`, it rejects objects of other classes, and it gives the other object a name of the right type.

An `equals` method must keep five promises:

| Promise | Meaning |
| --- | --- |
| Reflexive | `x.equals(x)` is `true`. |
| Symmetric | `x.equals(y)` and `y.equals(x)` give the same answer. |
| Transitive | If `x` equals `y` and `y` equals `z`, then `x` equals `z`. |
| Consistent | The answer does not change while the objects do not change. |
| Not `null` | `x.equals(null)` is `false`, and it does not throw. |

### hashCode

**Rule: two objects that are equal according to `equals` must return the same `hashCode()`; so a class that overrides one must override the other.**

```java
@Override
public int hashCode() {
    return Objects.hash(code, shelf);
}
```

Use the same fields in both methods. The rule runs in one direction only: equal objects must have equal hash codes, but two unequal objects are allowed to have the same one.

A class that overrides `equals` and forgets `hashCode` compiles and seems to work, until its objects are put into a `HashSet` or used as keys in a `HashMap`. Those collections look in the place the hash code points to, and an equal object with a different hash code is not found there.

```sh
javac --release 21 -Xlint:all -Werror ObjectMethods.java
java ObjectMethods
```

Expected output:

```text
true false true
Tag[KB, shelf 3] false true false
true false false
```

The first line belongs to the class without overrides: its text starts with the class name and `@`, two objects with the same code are not equal, and an object equals itself. The second and third lines belong to `Tag`.

This is the end of Part 1.

## Part 2: When an Object Can Be Collected

**Rule: an object becomes eligible for garbage collection when no chain of references leads to it from a variable the program can still use.**

`Reachability.java`:

```java
Crate first = new Crate("first");
Crate second = new Crate("second");
Crate alias = first;

first = null;
System.out.println(alias.name);
```

Setting `first` to `null` drops one reference. The object is still reachable through `alias`, so nothing is eligible yet.

```java
second.inside = new Crate("inner");
Crate keep = second.inside;
second = null;
System.out.println(keep.name);
```

Now the crate named `second` has no reference left: it is eligible. The crate named `inner` is not, because `keep` still refers to it. The object that referred to it has gone; that does not matter.

```java
Crate left = new Crate("left");
Crate right = new Crate("right");
left.inside = right;
right.inside = left;
left = null;
right = null;
```

The two crates refer to each other, but no variable leads to either. References among unreachable objects do not keep them alive: both are eligible.

```sh
javac --release 21 -Xlint:all -Werror Reachability.java
java Reachability
```

Expected output:

```text
first
inner
true true
```

Four facts about the collector itself:

- Eligible does not mean collected. The JVM collects when it chooses to, possibly never before the program ends.
- `System.gc()` is a request. Nothing guarantees that anything is collected.
- A local variable stops counting when its method returns, or, for a variable of a block, when the block ends.
- Counting questions ask for objects, not variables. Count the `new` expressions and the literals that create objects, then cross off every object a live variable still leads to.

This is the end of Part 2.

## Part 3: Nested Types

### Static Nested Classes

**Rule: a static nested class is an ordinary class that happens to live inside another; it is created without an object of the outer class and cannot use the outer class's instance members by their plain names.**

`NestedTypes.java`:

```java
static class Size {
    final int width;

    Size(int width) {
        this.width = width;
    }
}
```

```java
NestedTypes.Size size = new NestedTypes.Size(40);
```

From outside, its name is `Outer.Nested`. It may use the static members of the outer class directly, and the private members of an outer object if it is handed one. Nested interfaces, enums and records are always static, without the word.

### Inner Classes

**Rule: an object of an inner class is tied to one object of the outer class, is created through that object, and can use its fields and methods directly.**

```java
class Label {
    final String text;

    Label(String text) {
        this.text = text;
        labels++;
    }

    String print() {
        return warehouse + "/" + text + " #" + NestedTypes.this.labels;
    }
}
```

`warehouse` and `labels` are fields of the surrounding `NestedTypes` object. `NestedTypes.this` names that object explicitly, which is needed when a field of the inner class has the same name as one of the outer class.

```java
NestedTypes east = new NestedTypes("EAST");
NestedTypes.Label first = east.new Label("KB-21");
NestedTypes.Label second = east.new Label("MS-10");
```

Outside an instance method of the outer class, an inner object is created with `outerObject.new Inner(...)`. Inside one, plain `new Label(...)` is enough, because `this` supplies the outer object. A static method such as `main` has no `this`, so plain `new Label(...)` does not compile there.

Both labels belong to the same outer object and see the same counter: each prints `#2`.

### Local and Anonymous Classes

**Rule: a class declared inside a method can use the method's local variables and parameters only if they are effectively final.**

```java
String localAndAnonymous(String prefix) {
    class Bracket {
        String wrap(String text) {
            return "[" + prefix + text + "]";
        }
    }
```

A local class has a name and exists only inside its block. It takes no access modifier.

```java
    Formatter shout = new Formatter() {
        @Override
        public String format(String text) {
            return text.toUpperCase() + "!";
        }
    };
```

An anonymous class is declared and instantiated in one expression: `new`, the name of one interface to implement or one class to extend, parentheses, and a class body. The statement ends with a semicolon after the closing brace. It has no name and therefore no constructor of its own.

Both kinds copy the values of the local variables they use. That is why those variables must not change afterwards: `prefix` is never reassigned, so it is effectively final. Changing a field of an object, or an element of an array, that such a variable refers to is allowed.

```sh
javac --release 21 -Xlint:all -Werror NestedTypes.java
java NestedTypes
```

Expected output:

```text
40
EAST/KB-21 #2 EAST/MS-10 #2
[sku:kb] KB!
```

| Kind | Declared | Needs an outer object | May use from its surroundings |
| --- | --- | --- | --- |
| Static nested | In a class, with `static` | No | Static members of the outer class |
| Inner | In a class, without `static` | Yes | All members of the outer object |
| Local | In a method, with a name | In an instance method: uses its `this` | Members as above, and effectively final locals |
| Anonymous | In an expression, without a name | The same | The same |

This is the end of Part 3.

## Part 4: Enums

### An Enum Is a Class with a Fixed List of Objects

**Rule: an enum lists its constants first; each constant is one object, created once when the enum is first used, and no other object of the enum can ever be created.**

`Enums.java`:

```java
enum Zone {
    LOCAL("L", 1), DOMESTIC("D", 3), ABROAD("A", 7);

    private final String code;
    private final int days;

    Zone(String code, int days) {
        this.code = code;
        this.days = days;
        System.out.println("creating " + this);
    }

    String code() {
        return code;
    }

    boolean slow() {
        return days > 2;
    }
}
```

- The list of constants comes first. If anything follows it, the list ends with a semicolon.
- The values in parentheses are the arguments of the constructor.
- An enum constructor is private, with or without the word; `public` and `protected` do not compile. `new Zone(...)` is not allowed anywhere.
- An enum may have fields, methods and static members, and may implement interfaces. It cannot extend a class, because it already extends `java.lang.Enum`.
- Because there is exactly one object per constant, `==` is the right way to compare enum values.

Every enum has these members without your writing them:

| Member | Returns |
| --- | --- |
| `Zone.values()` | An array of all constants, in declaration order. |
| `Zone.valueOf("LOCAL")` | The constant with exactly that name. Any other text throws `IllegalArgumentException`. |
| `zone.name()` and `zone.toString()` | The name as written in the source. Only `toString()` can be overridden. |
| `zone.ordinal()` | The position in the list, counted from 0. |
| `zone.compareTo(other)` | Negative, zero or positive by position. |

An enum can be the selector of a `switch`. A switch expression that names every constant needs no `default`, as Unit 06 showed.

### Constants with Their Own Behaviour

**Rule: a constant may have a body of its own that overrides methods of the enum; an abstract method in the enum forces every constant to have one.**

```java
enum Fee {
    FLAT {
        @Override
        long cents(int kilograms) {
            return 499;
        }
    },
    BY_WEIGHT {
        @Override
        long cents(int kilograms) {
            return 150L * kilograms;
        }
    };

    abstract long cents(int kilograms);
}
```

```sh
javac --release 21 -Xlint:all -Werror Enums.java
java Enums
```

Expected output:

```text
main starts
creating LOCAL
creating DOMESTIC
creating ABROAD
DOMESTIC DOMESTIC 1 D true
3 true -1
this week
FLAT 499
BY_WEIGHT 600
```

The three `creating` lines appear after `main starts`: the constants are created when the enum is first used, here by `Zone.valueOf`, and all of them at once. The constants are the first static fields of the enum, so their constructors run before any static initialiser that follows.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `equals` with the wrong parameter type.**

```java
public boolean equals(Money other) {
    return cents == other.cents;
}
```

```java
Object first = new Money(500);
Object second = new Money(500);
System.out.println(first.equals(second));
```

Prints `false`: the variables have the type `Object`, so the compiler chooses `equals(Object)`, which `Money` never overrode. Fix: `public boolean equals(Object other)`, with `@Override`.

**Trap 2: `equals` without `hashCode`.**

```java
Set<Sku> seen = new HashSet<>();
seen.add(new Sku("KB-21"));
System.out.println(seen.contains(new Sku("KB-21")));
```

Prints `false`, although the two objects are equal. Sets are taught in Unit 23. Fix: override `hashCode()` with the same field.

**Trap 3: printing an object without `toString`.**

```java
String text = "" + new Tag("KB");
```

The text is the class name, `@` and a number, not `KB`. Fix: override `toString()`.

**Trap 4: an inner class created from a static method.**

```java
class Label {
    String text = "KB-21";
}

public static void main(String[] args) {
    Label label = new Label();
```

```text
error: non-static variable this cannot be referenced from a static context
```

Fix: `outer.new Label()` with an object of the outer class, or declare the class `static`.

**Trap 5: changing a local variable from an anonymous class.**

```java
int count = 0;
Counter counter = new Counter() {
    @Override
    public int next() {
        return count++;
    }
};
```

```text
error: local variables referenced from an inner class must be final or effectively final
```

Fix: make the counter a field of the anonymous class.

**Trap 6: an instance field used in a static nested class.**

```java
private String warehouse = "EAST";

static class Label {
    String print() {
        return warehouse + "/KB-21";
    }
}
```

```text
error: non-static variable warehouse cannot be referenced from a static context
```

Fix: pass an object of the outer class to the method, or make the class an inner class.

**Trap 7: `new` on an enum.**

```java
Status status = new Status();
```

```text
error: enum classes may not be instantiated
```

Fix: `Status.NEW`.

**Trap 8: `valueOf` with the wrong case.**

```java
Status status = Status.valueOf("paid");
```

Throws `java.lang.IllegalArgumentException`. The name must match exactly. Fix: `Status.valueOf("PAID")`.

**Trap 9: a public enum constructor.**

```java
public Status(String code) {
```

```text
error: modifier public not allowed here
```

Fix: no modifier, or `private`.

## Worked Trace

`OrderObjectModelApplication.java` begins:

```java
Order.Line keyboard = new Order.Line("KB-21", 2, 1_400);
Order first = new Order("O-1001", "Ada", List.of(keyboard));
Order alias = first;
Order sameIdentity = new Order("O-1001", "Grace", List.of(keyboard));
```

`Order` defines equality by the order id alone:

```java
@Override
public boolean equals(Object other) {
    return this == other
            || other instanceof Order order && orderId.equals(order.orderId);
}

@Override
public int hashCode() {
    return orderId.hashCode();
}
```

| Output line | Why |
| --- | --- |
| `References: alias=true distinct=false` | `alias` holds the same reference as `first`. `sameIdentity` is a second object, so `==` is `false`. |
| `Contracts: equals=true hash=true` | Both orders have the id `O-1001`. The customers differ, but `equals` does not look at them, and `hashCode` uses the same single field. |
| `Nested: line=2800 summary=O-1001:P:2800` | `Line` is a nested record, static by nature, created with `new Order.Line(...)`. `Summary` is an inner class, created with `first.new Summary()`; it reads the id and the status of the order it belongs to. The status is `PAID` because `markPaid()` ran first. |
| `Enum: P cancel=true/false` | `OrderStatus.valueOf("PAID")` finds the constant; `code()` returns the value its constructor stored. `canCancel()` is abstract in the enum and each constant has its own body. |
| `Local: CHECKOUT-O-1001` | The local class `LocalFormatter` uses the parameters `order` and `prefix` of its method. Both are effectively final. |
| `Anonymous: O-1001@PAID` | An anonymous class implements the interface `OrderLabeler` on the spot. |
| `Reachable after alias cleared: ...` | `alias = null` drops one of two references. The object is printed through `first`, by its `toString()`. |
| `Reachable through inner object: O-1001:P:2800` | `first = null` drops the last variable that refers to the order directly. The order is still not eligible for collection: the `Summary` object holds a hidden reference to its outer object, and `summary` refers to the `Summary`. |

The last line is the reason to prefer a static nested class when the nested object does not need the outer one: an inner object keeps its outer object alive.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    static final class Sku {
        final String code;

        Sku(String code) {
            this.code = code;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Sku sku && code.equalsIgnoreCase(sku.code);
        }

        @Override
        public int hashCode() {
            return code.toLowerCase().hashCode();
        }

        @Override
        public String toString() {
            return "Sku:" + code;
        }
    }

    public static void main(String[] args) {
        Sku a = new Sku("kb");
        Sku b = new Sku("KB");
        Sku c = a;
        Object o = b;
        System.out.println((a == b) + " " + a.equals(b) + " " + a.equals(o) + " "
                + (a.hashCode() == b.hashCode()) + " " + a.equals("kb") + " " + a + " " + (a == c));
    }
}
```

- [ ] A. `false true true true false Sku:kb true`
- [ ] B. `false true false true false Sku:kb true`
- [ ] C. `false true true false false Sku:kb true`
- [ ] D. `false true true true true Sku:kb true`
- [ ] E. `true true true true false Sku:kb true`

<details><summary>Show answer</summary>

A. `a` and `b` are two objects. `equals` ignores case, so they are equal, and it makes no difference that the argument is held in a variable of type `Object`: the method takes an `Object`. Both hash codes are computed from the lower-case code, so they agree. A `String` is not a `Sku`, so the pattern test fails. `toString` gives `Sku:kb`, and `c` is an alias of `a`. B treats the parameter type like an overload. C forgets that `hashCode` lower-cases. D compares a `Sku` with a `String`. E confuses `==` with `equals`.

[Read more](#equals)
</details>

<br>

2. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    static class Tag {
        final String value;

        Tag(String value) {
            this.value = value;
        }

        public boolean equals(Tag other) {
            return value.equals(other.value);
        }
    }

    public static void main(String[] args) {
        Tag a = new Tag("x");
        Tag b = new Tag("x");
        Object o = b;
        System.out.println(a.equals(b) + " " + a.equals(o) + " " + o.equals(a) + " " + java.util.Objects.equals(a, b));
    }
}
```

- [ ] A. `true true true true`
- [ ] B. `true false false false`
- [ ] C. `true false true false`
- [ ] D. `true false false true`
- [ ] E. `false false false false`

<details><summary>Show answer</summary>

B. `Tag` declares `equals(Tag)`, an overload. Only the first call has an argument declared as `Tag`, so only it picks the overload. In `a.equals(o)` the argument is declared as `Object`; in `o.equals(a)` the variable `o` has the type `Object`, which has only `equals(Object)`; and `Objects.equals` takes two `Object` parameters. All three run the inherited `equals`, which compares references. A assumes an override. C and D each assume it for one of the calls. E forgets that the overload does exist for a `Tag` argument.

[Read more](#equals)
</details>

<br>

3. What does this code print, and how many `Box` objects can no longer be reached at the end of `main`? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    static class Box {
        final String name;
        Box next;

        Box(String name) {
            this.name = name;
        }
    }

    public static void main(String[] args) {
        Box a = new Box("A");
        Box b = new Box("B");
        Box c = new Box("C");
        a.next = b;
        b.next = c;
        c.next = a;
        b = null;
        c = null;
        System.out.print(a.next.name + a.next.next.name + a.next.next.next.name + " ");
        a = null;
        Box d = new Box("D");
        d.next = d;
        System.out.println(d.next.next.name + " " + (a == null));
    }
}
```

- [ ] A. `BCA D true`, and no object is unreachable
- [ ] B. `BCA D true`, and one object is unreachable
- [ ] C. `BCA D true`, and three objects are unreachable
- [ ] D. `BCA D true`, and four objects are unreachable
- [ ] E. A `NullPointerException`, because `b` and `c` were set to `null`

<details><summary>Show answer</summary>

C. After `b = null` and `c = null`, the boxes B and C are still reachable from `a` through the `next` fields, which is why the first print works. After `a = null`, no variable leads into the circle of A, B and C. They still refer to one another, but that does not count: all three are unreachable. D refers to itself and is reachable through the variable `d`. A and B stop counting too early. D counts the box that `d` still holds. E forgets that setting a variable to `null` does not change the objects.

[Read more](#part-2-when-an-object-can-be-collected)
</details>

<br>

4. Choose two. Which lines of `main` do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    class Inner {
    }

    static class Nested {
    }

    void instance() {
        Inner fromInstance = new Inner();
    }

    public static void main(String[] args) {
        Nested a = new Nested();
        Inner b = new Inner();
        Q04 outer = new Q04();
        Inner c = outer.new Inner();
        Q04.Nested d = new Q04.Nested();
        Inner e = new Q04().new Inner();
        Nested f = outer.new Nested();
        System.out.println("" + a + b + c + d + e + f);
    }
}
```

- [ ] A. `Nested a = new Nested();`
- [ ] B. `Inner b = new Inner();`
- [ ] C. `Inner c = outer.new Inner();`
- [ ] D. `Q04.Nested d = new Q04.Nested();`
- [ ] E. `Inner e = new Q04().new Inner();`
- [ ] F. `Nested f = outer.new Nested();`

<details><summary>Show answer</summary>

B and F. An inner class needs an outer object, and the static method `main` has no `this` to supply one. A static nested class has no outer object, so it cannot be created through one. A and D create the static nested class directly, with or without the outer class's name. C and E supply an outer object in front of `new`. The method `instance()` compiles too: an instance method has a `this`.

[Read more](#inner-classes)
</details>

<br>

5. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    String name = "outer";

    class Inner {
        String name = "inner";

        String show(String name) {
            return name + " " + this.name + " " + Q05.this.name;
        }
    }

    public static void main(String[] args) {
        Q05 outer = new Q05();
        Q05.Inner inner = outer.new Inner();
        outer.name = "changed";
        System.out.println(inner.show("param"));
    }
}
```

- [ ] A. `param inner outer`
- [ ] B. `param inner changed`
- [ ] C. `param param param`
- [ ] D. `inner inner changed`
- [ ] E. It does not compile, because three variables are named `name`.

<details><summary>Show answer</summary>

B. The plain `name` is the parameter. `this.name` is the field of the inner object. `Q05.this.name` is the field of the outer object the inner object belongs to, read at the time of the call, after it was changed. A assumes the inner object copied the outer field when it was created. C and D ignore the shadowing rules of Unit 08. E is wrong because a parameter may shadow a field, and an inner field may shadow an outer one.

[Read more](#inner-classes)
</details>

<br>

6. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    interface Labeler {
        String label(String text);
    }

    static Labeler make(String prefix) {
        int[] counter = {0};
        return new Labeler() {
            @Override
            public String label(String text) {
                counter[0]++;
                return prefix + counter[0] + text;
            }
        };
    }

    public static void main(String[] args) {
        Labeler a = make("A");
        Labeler b = make("B");
        System.out.println(a.label("x") + " " + a.label("y") + " " + b.label("z"));
    }
}
```

- [ ] A. `A1x A2y B1z`
- [ ] B. `A1x A2y B3z`
- [ ] C. `A1x A1y B1z`
- [ ] D. It does not compile, because `counter` is changed inside the anonymous class.
- [ ] E. It does not compile, because `prefix` is not declared `final`.

<details><summary>Show answer</summary>

A. Each call of `make` creates its own array and its own anonymous object. The variable `counter` is never reassigned; only an element of the array it refers to changes, which is allowed. The first labeler counts 1 and 2; the second starts again at 1. B assumes one shared counter. C assumes the array is copied anew on each call of `label`. D confuses changing the variable with changing the object. E is wrong because effectively final is enough.

[Read more](#local-and-anonymous-classes)
</details>

<br>

7. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    enum Size { SMALL, MEDIUM, LARGE }

    public static void main(String[] args) {
        Size size = Size.valueOf("MEDIUM");
        System.out.println(size.ordinal() + " " + size.name() + " " + Size.values().length + " "
                + size.compareTo(Size.LARGE) + " " + (size == Size.MEDIUM) + " " + size.equals(Size.MEDIUM)
                + " " + Size.LARGE);
    }
}
```

- [ ] A. `2 MEDIUM 3 -1 true true LARGE`
- [ ] B. `1 MEDIUM 3 -1 true true LARGE`
- [ ] C. `1 MEDIUM 3 1 true true LARGE`
- [ ] D. `1 MEDIUM 3 -1 false true LARGE`
- [ ] E. `1 MEDIUM 3 -1 true true 2`

<details><summary>Show answer</summary>

B. Positions start at 0, so `MEDIUM` has the ordinal 1. `compareTo` gives the difference of the positions, 1 - 2. There is one object per constant, so `==` is `true`. Printing a constant prints its name. A counts from 1. C has the sign the wrong way round. D assumes `valueOf` creates a new object. E prints the ordinal instead of the name.

[Read more](#an-enum-is-a-class-with-a-fixed-list-of-objects)
</details>

<br>

8. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    enum Level {
        LOW(1), HIGH(5);

        static {
            System.out.print("static ");
        }

        final int weight;

        Level(int weight) {
            this.weight = weight;
            System.out.print("ctor" + weight + " ");
        }
    }

    public static void main(String[] args) {
        System.out.print("main ");
        Level level = Level.HIGH;
        System.out.print(level.weight + " ");
        System.out.println(Level.LOW.weight);
    }
}
```

- [ ] A. `static ctor1 ctor5 main 5 1`
- [ ] B. `main static ctor1 ctor5 5 1`
- [ ] C. `main ctor5 static 5 ctor1 1`
- [ ] D. `main ctor1 ctor5 static 5 1`
- [ ] E. `main ctor1 ctor5 static 5 ctor1 1`

<details><summary>Show answer</summary>

D. The enum is initialised when it is first used, after `main` has printed. The constants are its first static fields, so both constructors run, in declaration order, before the static block. Using `Level.LOW` later creates nothing. A initialises the enum before `main` starts. B runs the static block before the constants. C creates only the constant that is named. E creates `LOW` a second time.

[Read more](#constants-with-their-own-behaviour)
</details>

<br>

9. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    enum Op {
        ADD {
            @Override
            int apply(int a, int b) {
                return a + b;
            }
        },
        MUL {
            @Override
            int apply(int a, int b) {
                return a * b;
            }
        };

        abstract int apply(int a, int b);

        String symbol() {
            return switch (this) {
                case ADD -> "+";
                case MUL -> "*";
            };
        }
    }

    public static void main(String[] args) {
        int result = 0;
        for (Op op : Op.values()) {
            result += op.apply(3, 4);
        }
        System.out.println(result + " " + Op.MUL.symbol() + " " + Op.valueOf("ADD").apply(1, 1));
    }
}
```

- [ ] A. `19 * 2`
- [ ] B. `7 * 2`
- [ ] C. `12 * 2`
- [ ] D. `19 * 1`
- [ ] E. It does not compile, because the `switch` has no `default`.

<details><summary>Show answer</summary>

A. The loop visits both constants: 3 + 4 and 3 × 4 give 19. `symbol()` switches on `this`; for `MUL` it gives `*`. `valueOf("ADD")` returns the `ADD` constant, whose body adds: 2. B and C use only one constant. D multiplies 1 by 1. E is wrong because a switch expression that names every constant of an enum is exhaustive.

[Read more](#constants-with-their-own-behaviour)
</details>

<br>

10. Choose three. Which lines do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    enum Status {
        NEW, PAID;

        public Status() {
        }
    }

    public static void main(String[] args) {
        Status a = Status.valueOf("NEW");
        Status b = new Status();
        int c = Status.PAID.ordinal();
        Status.NEW = Status.PAID;
        System.out.println(a + " " + b + " " + c);
    }
}
```

- [ ] A. `public Status() { }`
- [ ] B. `Status a = Status.valueOf("NEW");`
- [ ] C. `Status b = new Status();`
- [ ] D. `int c = Status.PAID.ordinal();`
- [ ] E. `Status.NEW = Status.PAID;`

<details><summary>Show answer</summary>

A, C and E. An enum constructor cannot be public. An enum cannot be instantiated with `new`. A constant is a `static final` field and cannot be assigned. B and D use two of the members every enum has.

[Read more](#an-enum-is-a-class-with-a-fixed-list-of-objects)
</details>

## Practice Lab

Write `OrderBook.java` in a folder of your own: one class with a `main` method, a nested enum and a nested class.

1. The enum `Status` has the constants `NEW`, `PAID` and `SHIPPED`. Each has a code, `N`, `P` or `S`, and a flag that says whether an order in this state can still be cancelled: the first two can, the third cannot. Add a constructor and the methods `code()` and `cancellable()`.
2. The static nested class `Order` is final. It has a final id, a final customer name, and a status that starts as `NEW`.
3. Give `Order` a method `advance()` that moves the status one step forward with a switch expression; `SHIPPED` stays `SHIPPED`.
4. Override `equals` and `hashCode` so that two orders are equal when their ids are equal.
5. Override `toString` to give `Order[O-1, Ada, NEW]`.
6. Inside `Order`, declare an inner class `Summary` with a method `text()` that returns the id, the status code and either `can cancel` or `final`, separated by colons.
7. In `main`, create an order `O-1` for Ada and an order `O-1` for Grace, and a summary of the first.
8. Print whether the two orders are the same object, whether they are equal, and whether their hash codes are equal. Print the first order and its summary. Advance the first order twice and print both again. Print the ordinal of `PAID` and the number of constants.
9. Write down the four lines you expect before you run it with `java OrderBook.java`. Note that the summary was created once, before the order changed.
10. Remove `hashCode()`, put both orders into a `java.util.HashSet`, and print its size. Explain the number.

Try it before you open the model solution in [`solution/OrderBook.java`](solution/OrderBook.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 16](../16-casting-and-instanceof/unit-16.md) looks closely at `instanceof` and at casts, which this unit used in every `equals` method.
