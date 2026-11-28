[Index](../README.md) | Previous: [11 Classes and Constructors](../11-classes-and-constructors/unit-11.md) | Next: [13 Inheritance and Polymorphism](../13-inheritance-and-polymorphism/unit-13.md)

# Access Control and Encapsulation

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: apply encapsulation, and create immutable objects. |
| Prerequisites | [Unit 00](../00-installing-java/unit-00.md) (`-d` and `-cp`), [Unit 10](../10-static-members-and-initialization/unit-10.md) (`final` fields) and [Unit 11](../11-classes-and-constructors/unit-11.md) (constructors, references). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can look at any use of a class, field, method or constructor and say whether the compiler allows it, from the access modifier on the declaration and from where the using code stands. You know the two special cases that the exam likes: `private` among objects of the same class, and `protected` in a subclass of another package. You can explain what a class gains by keeping its fields private, and you can write a class whose objects cannot change after they are created, without leaving a back door open.

## First Mental Model

Think of a company building. Every room has one of four signs on its door:

- **private**: only the person whose office it is. In Java, "the person" is the class.
- no sign: everyone on the same floor. In Java, the floor is the package.
- **protected**: everyone on the same floor, and also the branch offices in other buildings. In Java, the branches are the subclasses.
- **public**: anyone who walks in from the street.

The compiler is the doorkeeper. It checks every access when the code is compiled, by looking at where the visitor comes from. Nothing is checked later while the program runs.

Encapsulation is the habit of putting `private` on every field and letting visitors in only through methods. A method can check what it is asked to do. A field cannot.

## Vocabulary

| Term | Meaning |
| --- | --- |
| package | A named group of classes. A file states its package in its first line, `package shop.stock;`, and lies in a folder of the same name. Unit 38 covers packages in full. |
| import | A line such as `import shop.stock.Product;` that lets a file use a class of another package by its short name. |
| access modifier | One of the words `private`, `protected` and `public` on a declaration. |
| package access | The access a member has when it carries no access modifier. Also called package-private or default access. |
| encapsulation | Keeping the fields of a class private and offering methods that guard them. |
| getter, setter | By convention, a method `getStock()` that returns a field and a method `setStock(int)` that changes it. A `boolean` getter may start with `is`. |
| invariant | A statement about an object that must always be true, such as "the stock is never negative". |
| immutable | Said of an object whose state cannot change after its constructor has finished. |
| defensive copy | A copy of a changeable object, made so that the class and its callers do not share one. |

## Run This Unit

Open a terminal in this folder. The main example lies in two packages. `commerce.inventory` holds an item, two services and an audit helper; `commerce.storefront` holds the application, which may only use what the first package makes public.

```sh
mkdir out
javac --release 21 -Xlint:all -Werror -d out commerce/inventory/*.java commerce/storefront/*.java
java -cp out commerce.storefront.InventoryAccessApplication
```

Expected output:

```text
KB-21 available: 8
Reserved: 6
KB-21 available: 2
Rejected: insufficient stock for KB-21
KB-21 available: 2
```

A class in a package is started by its full name, `commerce.storefront.InventoryAccessApplication`, from the folder that contains the top package folder; here that is `out`. The [Worked Trace](#worked-trace) follows the five lines.

## The Four Access Levels

**Rule: each member of a class has exactly one of four access levels, and each level includes the one before it.**

| Code that wants access is... | `private` | no modifier | `protected` | `public` |
| --- | --- | --- | --- | --- |
| in the same class | Yes | Yes | Yes | Yes |
| in another class of the same package | No | Yes | Yes | Yes |
| in a subclass in another package | No | No | Yes, with a condition | Yes |
| anywhere else | No | No | No | Yes |

Members are fields, methods, constructors and nested types. `InventoryItem.java` uses three of the levels:

```java
public final class InventoryItem {
    private final String sku;
    private int availableQuantity;
```

```java
    public void reserve(int quantity) {
```

```java
    void receive(int quantity) {
```

The fields are private: only code inside `InventoryItem` can touch them. `reserve` is public. `receive` has no modifier, so it can be called from `commerce.inventory` and from nowhere else. `InventoryRestockService`, in the same package, calls it; the storefront application cannot.

The compiler's messages name the level that stopped you:

| Message | Level of the member |
| --- | --- |
| `stock has private access in Item` | `private` |
| `receive(int) is not public in StockItem; cannot be accessed from outside package` | no modifier |
| `adjust(int) has protected access in StockItem` | `protected` |

Local variables and parameters have no access level. Writing `private int stock = 5;` inside a method does not compile.

## Access to the Class Itself

**Rule: a top-level class is either `public` or has package access; before a member can be reached, its class must be reachable.**

```java
final class InventoryAudit {
```

`InventoryAudit` has no `public`. Outside `commerce.inventory` the class does not exist as far as the compiler is concerned, and it makes no difference that its method might be public. A top-level class cannot be `private` or `protected`. A source file may contain at most one public top-level class, and the file must be named after it.

The same applies to constructors. A public class whose only constructor has package access can be used everywhere but created only inside its package; a `static` method of the class can then hand out the objects.

## private Means the Class, Not the Object

**Rule: code in a class may use the private members of any object of that class, not only of `this`.**

`PrivatePerClass.java`:

```java
static class Account {
    private long cents;

    boolean holdsMoreThan(Account other) {
        return cents > other.cents;
    }

    void takeAllFrom(Account other) {
        cents += other.cents;
        other.cents = 0;
    }
```

`other.cents` is the private field of a different object, and the code may read it and even change it, because the code stands in the class `Account`.

A nested class counts as part of the class around it. The outer class may use the private members of its nested classes, and they may use its private members.

```sh
javac --release 21 -Xlint:all -Werror PrivatePerClass.java
java PrivatePerClass
```

Expected output:

```text
false
1200 0
```

## protected in Another Package

**Rule: `protected` allows access from the same package, and from a subclass in another package only for objects of that subclass's own type.**

A subclass is a class that `extends` another one; Unit 13 teaches inheritance. For this rule you need only this much: `class Main extends StockItem` makes every `Main` object a `StockItem` with its members.

The case [`traps/Trap03`](traps/Trap03) has a class `StockItem` in the package `shop.stock` with a protected method `adjust`, and a subclass in the package `shop.web`:

```java
public class Main extends StockItem {
    void correct(StockItem other) {
        other.adjust(-1);
    }
```

This does not compile: `adjust(int) has protected access in StockItem`. `Main` is a subclass, but `other` is declared as a plain `StockItem`, and the branch office only has the key to its own rooms. Inside `Main`, in another package, these are allowed:

| Expression | Allowed? |
| --- | --- |
| `adjust(-1)` and `this.adjust(-1)` | Yes: the object is a `Main`. |
| `otherMain.adjust(-1)`, where `otherMain` is declared as `Main` | Yes. |
| `plain.adjust(-1)`, where `plain` is declared as `StockItem` | No. |

In the same package none of this matters, because `protected` includes package access.

## Encapsulation

**Rule: a class that keeps its fields private and changes them only in its own methods can guarantee its invariants.**

`InventoryItem` promises that the available quantity is never negative. It can keep that promise because there are exactly three places where the field changes, all in the class, and each one checks first:

```java
public void reserve(int quantity) {
    if (quantity <= 0) {
        throw new IllegalArgumentException("reservation quantity must be positive");
    }
    if (quantity > availableQuantity) {
        throw new IllegalArgumentException("insufficient stock for " + sku);
    }
    availableQuantity -= quantity;
}
```

With a public field, any line anywhere could write `item.availableQuantity = -5;`, and the promise would be worth nothing.

Encapsulation does not mean a getter and a setter for every field. `InventoryItem` has no setter at all: it offers the operations of its trade, `reserve` and `receive`. A setter that assigns without checking is only a public field with more typing.

## Immutable Objects

**Rule: an object is immutable when all its fields are private and final, no method changes them, and nothing changeable is shared with the outside.**

`ImmutableOrder.java` shows the part that is easy to get wrong. Both classes below have a private final field and no setter:

```java
static final class LeakyOrder {
    private final int[] quantities;

    LeakyOrder(int[] quantities) {
        this.quantities = quantities;
    }

    int[] quantities() {
        return quantities;
    }
}
```

`final` fixes the reference, not the array. The constructor keeps the caller's array, and the getter hands the same array out, so there are two ways to change the "immutable" order from outside.

```java
SafeOrder(String sku, int[] quantities) {
    this.sku = sku;
    this.quantities = quantities.clone();
}
```

```java
int[] quantities() {
    return quantities.clone();
}
```

`SafeOrder` copies on the way in and on the way out. A `String` needs no copy, because strings are immutable themselves.

The checklist:

1. Make the class `final`, so that no subclass can add a way to change it.
2. Make every field `private` and `final`.
3. Write no method that changes a field.
4. Copy every changeable object that comes in through the constructor.
5. Copy every changeable object before a method hands it out.

An immutable object is "changed" by creating a new one:

```java
SafeOrder withSku(String newSku) {
    return new SafeOrder(newSku, quantities);
}
```

```sh
javac --release 21 -Xlint:all -Werror ImmutableOrder.java
java ImmutableOrder
```

Expected output:

```text
leaky: 99 77
safe: 1 2
KB-21 KB-22 false
```

Records, in Unit 17, write points 1 to 3 for you. Points 4 and 5 remain your job there too.

## Exam Traps

Traps 1 to 3 need two packages, so each is a folder with several files instead of one file. To try one, open a terminal in its folder, for example `traps/Trap01`, and run:

```text
javac -d out shop/stock/*.java shop/web/*.java
java -cp out shop.web.Main
```

The file `Case.txt` in each folder says what must happen. The other traps are single files, run as usual with `java traps/Trap04.java`. The corrected version is next to each, with `Fixed` in its name.

**Trap 1: a method without a modifier, called from another package.**

`StockItem` in `shop.stock` declares `void receive(int quantity)`. In `shop.web`:

```java
keyboard.receive(3);
```

```text
error: receive(int) is not public in StockItem; cannot be accessed from outside package
```

Fix: go through a public class of that package, `new Restock().deliver(keyboard, 3);`.

**Trap 2: a class without a modifier, used from another package.**

```java
import shop.stock.Audit;
```

```text
error: Audit is not public in shop.stock; cannot be accessed from outside package
```

Fix: make the class and its method public, or leave it alone.

**Trap 3: a protected member through a reference of the superclass type.**

```java
void correct(StockItem other) {
    other.adjust(-1);
}
```

```text
error: adjust(int) has protected access in StockItem
```

Fix: declare the parameter as `Main`, the subclass.

**Trap 4: a private field of another class.**

```java
class Item {
    private int stock;
}
```

`item.stock = -5;` from another class:

```text
error: stock has private access in Item
```

Fix: a method in `Item` that does the change and checks it.

**Trap 5: a public field has no guard.**

```java
static class Item {
    public int stock;
}
```

`item.stock = -5;` compiles and prints `-5`. Fix: a private field and a method that rejects the value.

**Trap 6: a getter that hands out the original.**

```java
int[] quantities() {
    return quantities;
}
```

`order.quantities()[0] = 99;` changes the order. Fix: `return quantities.clone();`.

**Trap 7: a private top-level class.**

```java
private class Helper {
```

```text
error: modifier private not allowed here
```

Fix: no modifier.

**Trap 8: an access modifier on a local variable.**

```java
public static void main(String[] args) {
    private int stock = 5;
```

```text
error: illegal start of expression
```

Fix: `int stock = 5;`.

## Worked Trace

`InventoryAccessApplication.java` is in the package `commerce.storefront`:

```java
var keyboard = new InventoryItem("KB-21", 5);
var restockService = new InventoryRestockService();
var operations = new InventoryOperations();

restockService.restock(keyboard, 3);
System.out.println(keyboard.summary());
System.out.println(operations.tryReserve(keyboard, 6));
System.out.println(keyboard.summary());
System.out.println(operations.tryReserve(keyboard, 4));
System.out.println(keyboard.summary());
```

| Step | Call | Who may make it | Available afterwards |
| ---: | --- | --- | ---: |
| 1 | `new InventoryItem("KB-21", 5)` | Anyone: the class and the constructor are public. | 5 |
| 2 | `restockService.restock(keyboard, 3)` | Anyone. Inside, the service calls `item.receive(3)`, which only its own package may do. | 8 |
| 3 | `operations.tryReserve(keyboard, 6)` | Anyone. Inside, `item.reserve(6)` passes both checks. | 2 |
| 4 | `operations.tryReserve(keyboard, 4)` | Anyone. `reserve` finds 4 > 2 and throws; `tryReserve` catches the exception and asks `InventoryAudit`, a class with package access, for the text. | 2 |

The application never sees `receive` or `InventoryAudit`. If it tried to use either, it would not compile. From its point of view, an item can be created, restocked through a service, reserved from, and asked for a summary, and there is no way to give it a negative quantity.

That is what the unit's two ideas buy together. Access control is the mechanism; encapsulation is the design that uses it; and the result is a class whose promise holds however the rest of the program is written.

## Quiz

Questions 1, 2, 3 and 9 are folders with several files in [`quiz/`](quiz); run them like the first three traps. The other questions are single files.

1. `StockItem` is in the package `shop.stock`, and `Main` is in `shop.web`. Choose three. Which lines of `Main` do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
package shop.stock;

public class StockItem {
    public int a = 1;
    protected int b = 2;
    int c = 3;
    private int d = 4;
}
```

```java
package shop.web;

import shop.stock.StockItem;

public class Main {
    public static void main(String[] args) {
        StockItem item = new StockItem();
        int total = item.a;
        total += item.b;
        total += item.c;
        total += item.d;
        System.out.println(total);
    }
}
```

- [ ] A. `int total = item.a;`
- [ ] B. `total += item.b;`
- [ ] C. `total += item.c;`
- [ ] D. `total += item.d;`

<details><summary>Show answer</summary>

B, C and D. `Main` is in another package and is not a subclass of `StockItem`. Of the four levels, only `public` reaches it. `b` is protected, which would need the same package or a subclass. `c` has package access. `d` is private. A compiles because `a` is public.

[Read more](#the-four-access-levels)
</details>

<br>

2. The same `StockItem`, and now `Main` extends it. Choose two. Which lines do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
package shop.web;

import shop.stock.StockItem;

public class Main extends StockItem {
    int sum() {
        int total = a;
        total += b;
        total += c;
        total += d;
        return total;
    }

    public static void main(String[] args) {
        System.out.println(new Main().sum());
    }
}
```

- [ ] A. `int total = a;`
- [ ] B. `total += b;`
- [ ] C. `total += c;`
- [ ] D. `total += d;`

<details><summary>Show answer</summary>

C and D. Being a subclass adds exactly one thing: access to protected members. `c` has package access, and the subclass is in another package. `d` is private to `StockItem`, and a subclass is a different class. A compiles because `a` is public. B compiles because `b` is protected and is used on the subclass's own object.

[Read more](#the-four-access-levels)
</details>

<br>

3. The same `StockItem` once more. Which line of `test` does not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
package shop.web;

import shop.stock.StockItem;

public class Main extends StockItem {
    int test(StockItem plain, Main web) {
        int first = b;
        int second = this.b;
        int third = web.b;
        int fourth = plain.b;
        return first + second + third + fourth;
    }

    public static void main(String[] args) {
        System.out.println(new Main().test(new StockItem(), new Main()));
    }
}
```

- [ ] A. `int first = b;`
- [ ] B. `int second = this.b;`
- [ ] C. `int third = web.b;`
- [ ] D. `int fourth = plain.b;`
- [ ] E. None. The code prints `8`.

<details><summary>Show answer</summary>

D. In a subclass outside the package, a protected member may be used only through a reference whose type is that subclass. `plain` is declared as `StockItem`. A and B use the object itself, which is a `Main`. C uses a variable declared as `Main`. E would be right if `Main` were in the package `shop.stock`.

[Read more](#protected-in-another-package)
</details>

<br>

4. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    static class Account {
        private int cents;

        Account(int cents) {
            this.cents = cents;
        }

        boolean richerThan(Account other) {
            return cents > other.cents;
        }

        void take(Account other) {
            cents += other.cents;
            other.cents = 0;
        }

        int cents() {
            return cents;
        }
    }

    public static void main(String[] args) {
        Account a = new Account(5);
        Account b = new Account(7);
        System.out.print(a.richerThan(b) + " ");
        a.take(b);
        System.out.println(a.cents() + " " + b.cents());
    }
}
```

- [ ] A. `false 12 0`
- [ ] B. `false 12 7`
- [ ] C. `true 12 0`
- [ ] D. It does not compile, because `other.cents` is private to another object.
- [ ] E. It does not compile, because a private field cannot be changed after the constructor.

<details><summary>Show answer</summary>

A. `private` is checked against the class in which the code stands. Code in `Account` may read and change the `cents` of any `Account`. 5 is not greater than 7; then `a` takes the 7 and sets the other field to 0. B is wrong because the assignment to `other.cents` works. C is wrong about 5 > 7. D is wrong about what `private` means. E confuses `private` with `final`.

[Read more](#private-means-the-class-not-the-object)
</details>

<br>

5. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    static final class Order {
        private final int[] sizes;
        private final StringBuilder note;

        Order(int[] sizes, StringBuilder note) {
            this.sizes = sizes.clone();
            this.note = note;
        }

        int[] sizes() {
            return sizes;
        }

        String note() {
            return note.toString();
        }
    }

    public static void main(String[] args) {
        int[] sizes = {1, 2};
        StringBuilder note = new StringBuilder("a");
        Order order = new Order(sizes, note);
        sizes[0] = 9;
        note.append("b");
        order.sizes()[1] = 7;
        String text = order.note();
        text = text + "c";
        System.out.println(order.sizes()[0] + "" + order.sizes()[1] + " " + order.note());
    }
}
```

- [ ] A. `12 a`
- [ ] B. `17 ab`
- [ ] C. `97 ab`
- [ ] D. `17 abc`
- [ ] E. `12 ab`

<details><summary>Show answer</summary>

B. The class has two leaks and two protections. The array is copied on the way in, so `sizes[0] = 9` does not reach it; but the getter hands out the original, so `order.sizes()[1] = 7` does. The builder is not copied on the way in, so `append("b")` reaches it; but the getter returns a `String`, and changing the local variable `text` changes nothing in the order. A would be the output of a properly immutable class. C is wrong because of the copy in the constructor. D is wrong because `text` is a separate string. E forgets the leaking getter.

[Read more](#immutable-objects)
</details>

<br>

6. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    static class Stock {
        private int units;

        void setUnits(int units) {
            if (units >= 0) {
                this.units = units;
            }
        }

        int getUnits() {
            return units;
        }

        boolean isEmpty() {
            return units == 0;
        }
    }

    public static void main(String[] args) {
        Stock stock = new Stock();
        stock.setUnits(5);
        stock.setUnits(-3);
        int copy = stock.getUnits();
        copy = 0;
        System.out.println(stock.getUnits() + " " + stock.isEmpty() + " " + copy);
    }
}
```

- [ ] A. `-3 false 0`
- [ ] B. `0 true 0`
- [ ] C. `5 false 0`
- [ ] D. `5 false 5`
- [ ] E. `0 true 5`

<details><summary>Show answer</summary>

C. The setter ignores a negative value, so the field stays 5. The getter returns a copy of the number; setting the local variable `copy` to 0 does not touch the field. A is wrong because the setter guards the field. B and E are wrong because nothing sets the field to 0. D is wrong because `copy` itself was changed.

[Read more](#encapsulation)
</details>

<br>

7. Choose two. Which class declarations do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    public static void main(String[] args) {
        System.out.println("started");
    }
}

class A {
}

final class B {
}

private class C {
}

protected class D {
}

abstract class E {
}
```

- [ ] A. `class A`
- [ ] B. `final class B`
- [ ] C. `private class C`
- [ ] D. `protected class D`
- [ ] E. `abstract class E`

<details><summary>Show answer</summary>

C and D. A top-level class can be public or have package access, nothing else. `private` and `protected` are for members. A, B and E compile: `final` and `abstract` are not access modifiers, and several classes without `public` may share one file.

[Read more](#access-to-the-class-itself)
</details>

<br>

8. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    private int secret = 1;

    static class Inner {
        private int hidden = 2;

        int read(Q08 outer) {
            return outer.secret + hidden;
        }
    }

    int read(Inner inner) {
        return secret + inner.hidden * 10;
    }

    public static void main(String[] args) {
        System.out.println(new Inner().read(new Q08()) + " " + new Q08().read(new Inner()));
    }
}
```

- [ ] A. `3 21`
- [ ] B. `3 30`
- [ ] C. It does not compile, because `Inner` reads the private field `secret`.
- [ ] D. It does not compile, because `Q08` reads the private field `hidden`.
- [ ] E. It does not compile, for both reasons.

<details><summary>Show answer</summary>

A. A nested class and the class around it may use each other's private members. The first call gives 1 + 2, the second 1 + 2 × 10. B applies the multiplication to the sum. C, D and E are wrong because private access reaches as far as the outermost class in the file.

[Read more](#private-means-the-class-not-the-object)
</details>

<br>

9. `Shelf` and `Audit` are in `shop.stock`, and `Main` is in `shop.web`. Choose two. Which lines of `Main` do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
package shop.stock;

public class Shelf {
    private final int size;

    Shelf(int size) {
        this.size = size;
    }

    public static Shelf of(int size) {
        return new Shelf(size);
    }

    public int size() {
        return size;
    }
}
```

```java
package shop.stock;

class Audit {
    static void note(String text) {
        System.out.println("audit: " + text);
    }
}
```

```java
package shop.web;

import shop.stock.Shelf;

public class Main {
    public static void main(String[] args) {
        Shelf first = Shelf.of(3);
        Shelf second = new Shelf(3);
        shop.stock.Audit.note("created");
        int size = first.size();
        System.out.println(size);
    }
}
```

- [ ] A. `Shelf first = Shelf.of(3);`
- [ ] B. `Shelf second = new Shelf(3);`
- [ ] C. `shop.stock.Audit.note("created");`
- [ ] D. `int size = first.size();`

<details><summary>Show answer</summary>

B and C. The constructor of `Shelf` has package access, so only code in `shop.stock` may write `new Shelf(3)`; the public static method `of` is the way in for everyone else. `Audit` is a class with package access, and writing its full name does not make it visible. A compiles: the class and the method are public. D compiles: `size()` is public; the private field behind it is not touched from outside.

[Read more](#access-to-the-class-itself)
</details>

<br>

10. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    static final class Route {
        private final int[] stops;

        Route(int[] stops) {
            this.stops = stops;
        }

        int[] stops() {
            return stops.clone();
        }

        int first() {
            return stops[0];
        }
    }

    public static void main(String[] args) {
        int[] data = {1, 2};
        Route route = new Route(data);
        route.stops()[0] = 5;
        data[0] = 8;
        System.out.println(route.first() + " " + route.stops()[0] + " " + data[0]);
    }
}
```

- [ ] A. `1 1 8`
- [ ] B. `5 5 8`
- [ ] C. `8 8 8`
- [ ] D. `1 5 8`
- [ ] E. `8 5 8`

<details><summary>Show answer</summary>

C. The getter returns a copy, so `route.stops()[0] = 5` changes an array that is thrown away at once. The constructor, however, kept the caller's array, so `data[0] = 8` changes the route itself. A would be the output with a copy in the constructor as well. B and D are wrong because the 5 went into a copy. E is wrong because each call of `stops()` copies the current state, which starts with 8.

[Read more](#immutable-objects)
</details>

## Practice Lab

Build a small program in two packages, in a folder of your own. Create the folders `shop/stock` and `shop/web` in it.

1. In `shop/stock/Product.java`, write a public final class `Product` in the package `shop.stock` with a private final `sku` and a private `units`.
2. Give it a public constructor that throws an `IllegalArgumentException` for a `null` or blank SKU and for negative units, and the public methods `sku()` and `units()`.
3. Add `public boolean reserve(int quantity)`: it returns `false` and changes nothing when the quantity is not positive or more than there is; otherwise it takes the units and returns `true`.
4. Add `void receive(int quantity)` with package access.
5. In the same package, write a class `Log` with package access and a static method `line(String text)` that prints `log: ` and the text.
6. In the same package, write a public final class `Deliveries` with `public void deliver(Product product, int quantity)`. It rejects a quantity that is not positive, calls `receive`, and logs the SKU, a space, `+` and the quantity.
7. In `shop/web/Main.java`, in the package `shop.web`, create the product `KB-21` with 5 units and deliver 3. Print the units. Then print the result of `reserve(6)` with the units, and of `reserve(4)` with the units.
8. Write down the four lines you expect, then compile and run from your folder with `javac -d out shop/stock/*.java shop/web/*.java` and `java -cp out shop.web.Main`.
9. In `Main`, call `keyboard.receive(1)` and then `Log.line("x")` with an import. Read both messages, and remove the lines.

Try it before you open the model solution in [`solution/StockAccess`](solution/StockAccess). The expected output is in its `Case.txt`.

## What Next

[Unit 13](../13-inheritance-and-polymorphism/unit-13.md) explains `extends`, which this unit needed for `protected`: what a subclass inherits, what it may replace, and which method runs.
