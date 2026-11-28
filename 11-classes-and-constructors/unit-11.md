[Index](../README.md) | Previous: [10 Static Members and Initialization](../10-static-members-and-initialization/unit-10.md) | Next: [12 Access Control and Encapsulation](../12-access-control-and-encapsulation/unit-12.md)

# Classes and Constructors

| | |
| --- | --- |
| Exam objective | Using Object-Oriented Concepts in Java: declare and instantiate Java objects; create classes and define and use fields, methods and constructors. |
| Prerequisites | [Unit 08](../08-scope-and-var/unit-08.md) (`this` and shadowing), [Unit 09](../09-methods-and-parameter-passing/unit-09.md) (overloading, copies of references) and [Unit 10](../10-static-members-and-initialization/unit-10.md) (the order of initialisation). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can say what `new` does, step by step, and what the variable on the left holds afterwards. You can tell whether two variables refer to the same object. You can recognise a constructor, including the look-alike that is not one. You know when the compiler writes a constructor for you and when it stops doing so. And you can follow a chain of constructors that call one another with `this(...)`, and spot the chains that do not compile.

## First Mental Model

A class is a form. An object is one filled-in copy of the form, kept in a filing cabinet. A variable is not the copy: it is a slip of paper with the cabinet's drawer number on it.

`new` takes a blank copy, lets the constructor fill it in, files it, and hands you the slip.

From this picture everything else follows. Copying a variable copies the slip, not the form: two slips, one form. Comparing two variables with `==` compares the slips: same drawer or not. A slip can also be blank, which is `null`, and asking a blank slip for its form fails.

The constructor is the clerk who fills in the form. Its job is to make sure that no copy is ever filed half empty or with nonsense in it.

## Vocabulary

| Term | Meaning |
| --- | --- |
| class | The declaration of a kind of object: its fields, constructors and methods. |
| object | One instance of a class, created with `new`. |
| reference | The value a variable of a class type holds: it leads to an object, or it is `null`. |
| alias | A second variable that refers to the same object. |
| constructor | The code that runs when an object is created. It has the name of the class and no return type. |
| default constructor | The constructor without parameters that the compiler adds to a class that declares no constructor. |
| no-argument constructor | Any constructor without parameters, whether you wrote it or the compiler did. |
| constructor chaining | One constructor calling another of the same class with `this(...)`. |
| copy constructor | A constructor that takes an object of its own class and copies its fields. A convention, not a language feature. |

## Run This Unit

Open a terminal in this folder. The main example fills a small catalogue: `CatalogProduct` is a product with two constructors, `CatalogSession` is a class without any, and `CatalogConstructionApplication` creates objects of both.

```sh
javac --release 21 -Xlint:all -Werror CatalogProduct.java CatalogSession.java CatalogConstructionApplication.java
java CatalogConstructionApplication
```

Expected output:

```text
KB-21 | Mechanical Keyboard | 12999 cents | stock 4
MS-10 | Wireless Mouse | 4999 cents | stock 8
Featured aliases keyboard: true
Keyboard is mouse: false
Session: selected=KB-21, viewed=1
```

The [Worked Trace](#worked-trace) follows these five lines.

## A Variable Holds a Reference

**Rule: `new` creates an object and gives back a reference to it; assigning that reference to another variable makes a second way to the same object, not a second object.**

`ObjectsAndReferences.java`:

```java
Product keyboard = new Product();
System.out.println(keyboard.name + " " + keyboard.stock);

keyboard.name = "Keyboard";
keyboard.stock = 4;

Product featured = keyboard;
featured.stock = 3;
System.out.println(keyboard.stock + " " + (featured == keyboard));
```

A new object starts with the default values of its fields, `null` and 0 here. `featured = keyboard` copies the reference. The change made through `featured` is seen through `keyboard`, because there is only one object.

**Rule: `==` on two references is `true` only when both refer to the very same object.**

```java
Product twin = new Product();
twin.name = "Keyboard";
twin.stock = 3;
System.out.println(twin == keyboard);
```

Two objects with equal fields are still two objects: `false`. Comparing the content of objects is the job of `equals`, which Unit 15 teaches.

```java
featured = null;
System.out.println(keyboard.name + " " + (featured == null));
```

Setting a variable to `null` changes that variable. The object is unaffected and still reachable through `keyboard`. Using `featured.name` now would throw `NullPointerException`.

```sh
javac --release 21 -Xlint:all -Werror ObjectsAndReferences.java
java ObjectsAndReferences
```

Expected output:

```text
null 0
3 true
false
Keyboard true
```

## What Makes a Constructor

**Rule: a constructor has exactly the name of its class and no return type, not even `void`.**

```java
public CatalogProduct(String sku, String name, long unitPriceCents, int stockQuantity) {
```

A constructor may have any access modifier and any parameters. It may not be `static`, `final` or `abstract`, and it does not return a value, although a bare `return;` is allowed in it.

The return type is what tells a constructor from a method. A method is allowed to have the name of its class, and then it is only a method. `DefaultConstructor.java`:

```java
static class Basket {
    int items;

    void Basket() {
        items = 5;
    }
}
```

`new Basket()` does not run this code. `items` stays 0 until somebody calls the method by its odd name, `basket.Basket()`.

## The Default Constructor

**Rule: if a class declares no constructor at all, the compiler adds one without parameters and with an empty body; as soon as the class declares any constructor, the compiler adds none.**

```java
static class Session {
    String selected;
    int viewed;
}
```

```java
Session session = new Session();
System.out.println(session.selected + " " + session.viewed);
```

`Session` has no constructor in its source, yet `new Session()` compiles. The fields keep their defaults.

`CatalogProduct` declares two constructors, both with parameters. It therefore has no constructor without parameters, and `new CatalogProduct()` does not compile. This is the commonest constructor question on the exam: a class that worked with `new X()` stops working the moment someone adds `X(int size)`.

The default constructor has the same access as its class.

```sh
javac --release 21 -Xlint:all -Werror DefaultConstructor.java
java DefaultConstructor
```

Expected output:

```text
null 0
0
5
```

## Overloaded Constructors and this(...)

**Rule: a class may have several constructors with different parameter lists, and one may hand over to another with `this(...)`, which must be the first statement of its body.**

`ConstructorChain.java`:

```java
Product(String sku) {
    this(sku, 0);
    System.out.println("1 argument done");
}

Product(String sku, long cents) {
    this(sku, cents, 0);
    System.out.println("2 arguments done");
}

Product(String sku, long cents, int stock) {
    this.sku = sku;
    this.cents = cents;
    this.stock = stock;
    System.out.println("3 arguments done");
}
```

Which constructor a `new` expression calls is decided as for overloaded methods in Unit 09. The chain lets one constructor, the one with the most parameters, do all the work, while the others only supply default values.

```sh
javac --release 21 -Xlint:all -Werror ConstructorChain.java
java ConstructorChain
```

Expected output:

```text
3 arguments done
2 arguments done
1 argument done
KB-21 0 0
3 arguments done
MS-10 4999 8
```

`new Product("KB-21")` enters the first constructor, which immediately calls the second, which immediately calls the third. The bodies therefore finish in the opposite order: innermost first.

Four rules apply to `this(...)`:

| Rule | Reason |
| --- | --- |
| It must be the first statement. | Nothing may touch the object before the other constructor has set it up. |
| A constructor contains at most one such call. | There is only one first statement. |
| Its arguments may not use instance fields or instance methods of the object being created. | Those do not have their values yet. Static members and the constructor's own parameters are fine. |
| The calls may not form a circle. | `A()` calling `A(int)` calling `A()` would never end; the compiler reports a recursive constructor invocation. |

The instance initialisers of Unit 10 run once per object, before the body of the constructor at the end of the chain.

`this(...)` is not the same thing as `this.`: the first calls a constructor, the second reaches a member.

## A Constructor Guards the State

**Rule: a constructor is the one place every object must pass through, so it is where a class refuses values that would make the object invalid.**

`CatalogProduct.java`:

```java
if (sku == null || sku.isBlank()) {
    throw new IllegalArgumentException("sku must not be blank");
}
```

`throw` ends the constructor without creating a usable object; Unit 18 explains exceptions. Because the three-parameter constructor chains to the four-parameter one, both go through the same checks.

When the fields are `final` as well, as `sku`, `name` and `unitPriceCents` are, an object that passed the checks cannot become invalid later in those fields.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `new X()` after a constructor with parameters was added.**

```java
static class Product {
    String sku;

    Product(String sku) {
        this.sku = sku;
    }
}
```

```java
Product product = new Product();
```

```text
error: constructor Product in class Product cannot be applied to given types;
  required: String
  found:    no arguments
```

Fix: declare the constructor without parameters yourself.

**Trap 2: a method that looks like a constructor.**

```java
void Product() {
    sku = "KB-21";
}
```

`new Product().sku` is `null`. Fix: remove `void`.

**Trap 3: a statement before `this(...)`.**

```java
Product(String sku) {
    stock = 1;
    this(sku, 0);
}
```

```text
error: call to this must be first statement in constructor
```

Fix: the call first, the assignment after it.

**Trap 4: two constructors that call each other.**

```java
Product() {
    this("NONE");
}

Product(String sku) {
    this();
    this.sku = sku;
}
```

```text
error: recursive constructor invocation
```

Fix: one end of the chain must not call `this(...)`.

**Trap 5: an instance field as an argument of `this(...)`.**

```java
int defaultStock = 10;

Product() {
    this(defaultStock);
}
```

```text
error: cannot reference defaultStock before supertype constructor has been called
```

Fix: a `static final` constant.

**Trap 6: an alias taken for a copy.**

```java
Product original = new Product(12_999);
Product discounted = original;
discounted.cents = 9_999;
```

`original.cents` is 9999 as well. Fix: a real second object, for example through a copy constructor, `new Product(original)`.

**Trap 7: a field that was never given an object.**

```java
static class Session {
    String selected;
}
```

`session.selected.length()` throws `java.lang.NullPointerException`. The object `session` exists; its field `selected` is `null`. Fix: give the field a value, or test for `null`.

**Trap 8: a private constructor.**

```java
class Registry {
    private Registry() {
    }
}
```

`new Registry()` from another class:

```text
error: Registry() has private access in Registry
```

Fix: a static method of `Registry` that creates the object and returns it. Unit 12 covers access.

## Worked Trace

`CatalogConstructionApplication.java`:

```java
var keyboard = new CatalogProduct("KB-21", "Mechanical Keyboard", 12_999, 4);
var mouse = new CatalogProduct("MS-10", "Wireless Mouse", 4_999);
var featuredProduct = keyboard;
var session = new CatalogSession();

mouse.receiveStock(8);
session.select("KB-21");
```

The shorter constructor of `CatalogProduct`:

```java
public CatalogProduct(String sku, String name, long unitPriceCents) {
    this(sku, name, unitPriceCents, 0);
}
```

| Step | What happens | State afterwards |
| ---: | --- | --- |
| 1 | `new CatalogProduct(...)` with four arguments calls the long constructor. The three checks pass, and the four fields are assigned. | `keyboard`: stock 4 |
| 2 | `new CatalogProduct(...)` with three arguments calls the short constructor, which calls the long one with a stock of 0. The `int` 4999 widens to the `long` parameter. | `mouse`: stock 0 |
| 3 | `featuredProduct = keyboard` copies the reference. | Two variables, one keyboard object. |
| 4 | `new CatalogSession()` calls the default constructor. | `selectedSku` is `null`, `viewedProducts` is 0 |
| 5 | `mouse.receiveStock(8)` | `mouse`: stock 8 |
| 6 | `session.select("KB-21")` | `selectedSku` is `KB-21`, `viewedProducts` is 1 |

Three objects of `CatalogProduct` and `CatalogSession` exist: two products and one session. There are four variables. `featuredProduct == keyboard` is `true`, because they hold the same reference; `keyboard == mouse` is `false`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    static class Product {
        String name = "none";
        int stock;

        Product() {
            this("basic");
            System.out.print("A ");
        }

        Product(String name) {
            this(name, 1);
            System.out.print("B ");
        }

        Product(String name, int stock) {
            this.name = name;
            this.stock += stock;
            System.out.print("C ");
        }

        {
            stock = 10;
            System.out.print("I ");
        }
    }

    public static void main(String[] args) {
        Product product = new Product();
        System.out.println(product.name + " " + product.stock);
    }
}
```

- [ ] A. `A B C I basic 10`
- [ ] B. `I A B C basic 11`
- [ ] C. `I C B A basic 11`
- [ ] D. `C B A I basic 10`
- [ ] E. `I C I B I A basic 11`

<details><summary>Show answer</summary>

C. The first constructor calls the second, which calls the third. Before the body of the third runs, the field initialiser and the instance block run, once: `I`, and `stock` is 10. The third body adds 1 and prints `C`; then the bodies of the second and the first finish. A and B are wrong because each `this(...)` call comes before the rest of its constructor. D is wrong because the initialiser runs before any constructor body. E repeats the initialiser, which runs once per object.

[Read more](#overloaded-constructors-and-this)
</details>

<br>

2. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q02 {
    static class Item {
        int quantity;

        Item(int quantity) {
            this.quantity = quantity;
        }
    }

    public static void main(String[] args) {
        Item a = new Item(1);
        Item b = a;
        Item c = new Item(1);
        b.quantity++;
        a = c;
        a.quantity += 5;
        System.out.println(a.quantity + " " + b.quantity + " " + c.quantity + " " + (a == c) + " " + (a == b));
    }
}
```

- [ ] A. `6 2 6 true false`
- [ ] B. `7 7 1 false true`
- [ ] C. `6 2 1 false false`
- [ ] D. `7 2 6 true false`
- [ ] E. `6 6 6 true true`

<details><summary>Show answer</summary>

A. There are two objects. `b.quantity++` raises the first to 2. `a = c` makes `a` refer to the second object, and `a.quantity += 5` raises that one to 6. So `a` and `c` are the second object, and `b` is still the first. B is wrong because `a = c` moved `a` away from the first object. C is wrong because `a` and `c` are now the same object. D is wrong because the increment went to the first object. E is wrong because `b` was not moved.

[Read more](#a-variable-holds-a-reference)
</details>

<br>

3. Choose two. Which lines of `main` do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q03 {
    static class A {
    }

    static class B {
        B(int x) {
        }
    }

    static class C {
        void C() {
        }
    }

    static class D {
        D() {
        }

        D(String s) {
            this();
        }
    }

    public static void main(String[] args) {
        Object a1 = new A();
        Object a2 = new A(5);
        Object b1 = new B();
        Object b2 = new B(1);
        Object c1 = new C();
        Object d1 = new D("x");
        System.out.println("" + a1 + a2 + b1 + b2 + c1 + d1);
    }
}
```

- [ ] A. `new A()`
- [ ] B. `new A(5)`
- [ ] C. `new B()`
- [ ] D. `new B(1)`
- [ ] E. `new C()`
- [ ] F. `new D("x")`

<details><summary>Show answer</summary>

B and C. `A` has only the default constructor, which takes no arguments. `B` declares a constructor, so it gets no default constructor, and nothing fits a call without arguments. A compiles through the default constructor. D compiles through the declared one. E compiles: `void C()` is a method, so `C` declares no constructor and gets the default one. F compiles: the two constructors of `D` chain correctly.

[Read more](#the-default-constructor)
</details>

<br>

4. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q04 {
    static class Shelf {
        int level;
        String code;

        void Shelf() {
            level = 5;
            code = "S";
        }
    }

    public static void main(String[] args) {
        Shelf shelf = new Shelf();
        System.out.print(shelf.level + " " + shelf.code + " ");
        shelf.Shelf();
        System.out.println(shelf.level + " " + shelf.code);
    }
}
```

- [ ] A. `5 S 5 S`
- [ ] B. `0 null 5 S`
- [ ] C. `0 null 0 null`
- [ ] D. It does not compile, because a method may not have the name of its class.
- [ ] E. It does not compile, because a constructor cannot be called on an object.

<details><summary>Show answer</summary>

B. `void Shelf()` has a return type, so it is a method. `new Shelf()` uses the default constructor and leaves the fields at their defaults. The explicit call of the method then sets them. A treats the method as a constructor. C is wrong because the method does run when it is called. D is wrong because the name is legal, though confusing. E is wrong because what is called here is a method.

[Read more](#what-makes-a-constructor)
</details>

<br>

5. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q05 {
    static class Tag {
        static int next = 1;
        int id;
        String text;

        Tag() {
            this("none");
        }

        Tag(String text) {
            this(text, next++);
        }

        Tag(String text, int id) {
            this.text = text;
            this.id = id;
        }

        Tag(int id) {
            this.id = id;
            this("numbered");
        }
    }

    public static void main(String[] args) {
        System.out.println(new Tag().id + " " + new Tag("x").id);
    }
}
```

- [ ] A. `1 2`
- [ ] B. `0 1`
- [ ] C. It does not compile, because `Tag(String text)` uses `next++` in `this(...)`.
- [ ] D. It does not compile, because of the constructor `Tag(int id)`.
- [ ] E. It does not compile, because four constructors form a circle.

<details><summary>Show answer</summary>

D. In `Tag(int id)`, the call `this("numbered")` is not the first statement. C is wrong because `next` is static, and static members may be used in the arguments of `this(...)`. E is wrong because the chain ends in the two-parameter constructor, which calls no other. A would be the output without the fourth constructor. B is wrong for the same reason, and because `next++` gives 1 the first time.

[Read more](#overloaded-constructors-and-this)
</details>

<br>

6. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q06 {
    static class Cart {
        int items;
        long cents;

        Cart add(int count, long price) {
            items += count;
            cents += count * price;
            return this;
        }

        Cart copy() {
            Cart copy = new Cart();
            copy.items = items;
            copy.cents = cents;
            return copy;
        }
    }

    public static void main(String[] args) {
        Cart a = new Cart().add(2, 100).add(1, 50);
        Cart b = a.add(1, 10);
        Cart c = a.copy().add(10, 1);
        System.out.println(a.items + " " + a.cents + " " + (a == b) + " " + c.items + " " + c.cents);
    }
}
```

- [ ] A. `3 250 false 14 270`
- [ ] B. `4 260 true 14 270`
- [ ] C. `14 270 true 14 270`
- [ ] D. `4 260 false 14 270`
- [ ] E. `4 260 true 10 10`

<details><summary>Show answer</summary>

B. `add` returns `this`, the object it was called on, so every call in the first line works on one cart: 3 items, 250 cents. `b = a.add(1, 10)` changes that same cart to 4 items and 260 cents and makes `b` an alias. `copy()` creates a second cart with the same values, and only that one receives the last ten items. A and D are wrong because `add` returns the same object. C is wrong because the copy is a separate object. E is wrong because the copy starts with the values of `a`.

[Read more](#a-variable-holds-a-reference)
</details>

<br>

7. What is the result? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q07 {
    static class Session {
        String selected;
        int viewed;

        String shout() {
            return selected.toUpperCase();
        }
    }

    public static void main(String[] args) {
        Session session = new Session();
        System.out.println(session.viewed + " " + session.selected);
        System.out.println(session.shout());
        System.out.println("done");
    }
}
```

- [ ] A. `0 null`, then `NULL`, then `done`
- [ ] B. `0 null`, then a `NullPointerException`
- [ ] C. A `NullPointerException`, and nothing is printed
- [ ] D. `0`, then a `NullPointerException`
- [ ] E. It does not compile, because the fields are never assigned.

<details><summary>Show answer</summary>

B. The default constructor leaves the fields at 0 and `null`. Printing a `null` reference is harmless and shows the text `null`. Calling a method on it is not: `selected.toUpperCase()` throws. A is wrong because `null` is not a string. C is wrong because the first line only concatenates. D is wrong for the same reason. E is wrong because fields, unlike local variables, have default values.

[Read more](#the-default-constructor)
</details>

<br>

8. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q08 {
    static class Meter {
        int reading = start();
        int offset = 5;

        Meter() {
            reading += offset;
        }

        int start() {
            return offset + 1;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Meter().reading);
    }
}
```

- [ ] A. `6`
- [ ] B. `11`
- [ ] C. `1`
- [ ] D. `5`
- [ ] E. It does not compile, because `start()` reads `offset` before its declaration.

<details><summary>Show answer</summary>

A. The field initialisers run from the top. `start()` runs while `offset` still holds its default 0 and returns 1. Then `offset` becomes 5, and the constructor body adds it: 6. B assumes `offset` was already 5 for `start()`. C forgets the constructor body. D forgets the initialiser of `reading`. E is wrong because the compiler does not check what a method reads.

[Read more](#overloaded-constructors-and-this)
</details>

<br>

9. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q09 {
    static class Price {
        String kind;

        Price(int cents) {
            kind = "int";
        }

        Price(long cents) {
            kind = "long";
        }

        Price(Integer cents) {
            kind = "Integer";
        }

        Price(Object cents) {
            kind = "Object";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Price(5).kind + " " + new Price(5L).kind + " " + new Price('5').kind
                + " " + new Price("5").kind + " " + new Price(Integer.valueOf(5)).kind + " " + new Price(5.0).kind);
    }
}
```

- [ ] A. `int long int Object Integer Object`
- [ ] B. `int long Object Object Integer long`
- [ ] C. `int long int Object int Object`
- [ ] D. `int long int Object Integer long`
- [ ] E. It does not compile, because `new Price(5.0)` fits no constructor.

<details><summary>Show answer</summary>

A. Constructors are chosen like overloaded methods. An `int` and a `long` match exactly; a `char` widens to `int`; a `String` is an `Object`; an `Integer` matches exactly. A `double` cannot widen to any of the primitive parameters, so it is boxed to `Double`, which is an `Object`. B is wrong about the `char`. C is wrong because an exact match with `Integer` comes before unboxing. D and E are wrong because a `double` does not narrow to `long`, but it can be boxed.

[Read more](#overloaded-constructors-and-this)
</details>

<br>

10. What does this code print? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    static class Order {
        final StringBuilder note;
        final int[] sizes;

        Order(StringBuilder note, int[] sizes) {
            this.note = note;
            this.sizes = sizes.clone();
        }
    }

    public static void main(String[] args) {
        StringBuilder note = new StringBuilder("a");
        int[] sizes = {1, 2};
        Order order = new Order(note, sizes);
        note.append("b");
        sizes[0] = 9;
        order.sizes[1] = 7;
        System.out.println(order.note + " " + order.sizes[0] + order.sizes[1] + " " + sizes[0] + sizes[1]);
    }
}
```

- [ ] A. `a 12 92`
- [ ] B. `ab 97 97`
- [ ] C. `ab 17 92`
- [ ] D. `a 17 92`
- [ ] E. It does not compile, because an element of a `final` array is changed.

<details><summary>Show answer</summary>

C. The constructor stores the reference to the caller's builder, so the object and `main` share one builder, and `append` is seen by both. It stores a copy of the array, so the two arrays are independent: the 9 goes into the caller's array only, the 7 into the order's only. A and D are wrong because the builder is shared. B is wrong because the arrays are not. E is wrong because `final` fixes the reference in the field, not the contents of the array.

[Read more](#a-constructor-guards-the-state)
</details>

## Practice Lab

Write `ProductCatalog.java` in a folder of your own: one class with a `main` method and a nested class `static class Product`.

1. Give `Product` the fields `sku`, `name` and `cents`, all `private final`, and a `private int stock`. Add a constant `DEFAULT_NAME` with the value `Unnamed`.
2. Write a constructor with all four values. It throws an `IllegalArgumentException` when the SKU is `null` or blank, or the price or the stock is negative.
3. Write a constructor with `sku`, `name` and `cents` that chains to the first with a stock of 0.
4. Write a constructor with only `sku` that chains to the second with the default name and a price of 0.
5. Write a copy constructor `Product(Product other)` that chains to the first.
6. Write `Product receive(int quantity)`, which adds to the stock and returns the product itself, and `String describe()`, which returns the four values separated by ` | `.
7. In `main`, create a product with only the SKU `SM-01`, and a keyboard `KB-21`, `Keyboard`, 12,999 cents, stock 4. Make an alias of the keyboard and a copy of it.
8. Through the alias, receive 2 and then 1 in one chained statement. Give the copy 10.
9. Print the three descriptions, and then whether the alias and the copy are the same object as the keyboard.
10. Write down the four lines you expect before you run it with `java ProductCatalog.java`. Then add `new Product()` to `main` and read the compiler's message.

Try it before you open the model solution in [`solution/ProductCatalog.java`](solution/ProductCatalog.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 12](../12-access-control-and-encapsulation/unit-12.md) explains the words `private` and `public` that this unit's classes already used, and what a class gains by hiding its fields.
