[Index](../README.md) | Previous: [25 Deques and Wildcard Generics](../25-deques-and-wildcard-generics/unit-25.md) | Next: [27 Method References](../27-method-references/unit-27.md)

# Lambdas and Functional Interfaces

| | |
| --- | --- |
| Exam objective | Working with Streams and Lambda expressions: use Java object and primitive streams, including lambda expressions implementing functional interfaces, to create, filter, transform, process, and sort data. This unit covers lambda expressions and functional interfaces; streams start in Unit 28. |
| Prerequisites | [Unit 14](../14-abstract-classes-and-interfaces/unit-14.md) (interfaces, default methods), [Unit 8](../08-scope-and-var/unit-08.md) (scope, effectively final) and [Unit 24](../24-maps-and-generics/unit-24.md) (generic types). |
| Study time | About 4.5 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can say of any interface whether a lambda can implement it, and of any lambda whether it compiles for a given interface. You can write a lambda in each of its forms. You know the interfaces of `java.util.function` by their shape, what goes in and what comes out, and by the name of their one method. You can combine predicates, functions and consumers with their default methods and give the result. And you can say which variables a lambda may use from the code around it.

## First Mental Model

Until now, what you passed to a method was data: a number, a string, a list. A lambda lets you pass a piece of behaviour: "the test to apply to each element", "what to do with each line", "how to compute the price".

Java has no separate kind of value for behaviour. It uses what it already has, an interface with one method. `Predicate<String>` is an interface whose only abstract method takes a `String` and returns a `boolean`. A lambda such as `text -> text.isEmpty()` is a short way to write an object that implements that interface: the part before the arrow is the parameter list of the method, the part after it is the body.

A lambda alone has no type. It gets its type from the place where it stands, the variable it is assigned to or the parameter it is passed for. The same lambda can become a `Predicate<String>` in one place and a `Function<String, Boolean>` in another.

Writing a lambda does not run its body. The body runs when somebody calls the method of the interface, later and possibly many times.

## Vocabulary

| Term | Meaning |
| --- | --- |
| functional interface | An interface with exactly one abstract method. |
| lambda expression | Parameters, an arrow and a body: `(price, quantity) -> price * quantity`. |
| target type | The functional interface that a lambda is to implement, taken from where the lambda stands. |
| expression body | A body that is a single expression; its value is the result. |
| block body | A body in braces, with statements and, if a value is expected, `return`. |
| to capture | To use a variable of the surrounding code inside a lambda. |
| effectively final | Said of a variable that is assigned exactly once without being declared `final`. |
| `Supplier`, `Consumer`, `Predicate`, `Function` | The four basic shapes: nothing in and a value out; a value in and nothing out; a value in and a `boolean` out; a value in and a value out. |
| operator | A function whose result has the type of its arguments: `UnaryOperator<T>`, `BinaryOperator<T>`. |

## Run This Unit

Open a terminal in this folder. The main example computes the price of a shopping cart under a promotion. `CartItem` is one line of the cart. `PromotionEngine` knows the procedure and nothing about the rules: it receives six pieces of behaviour through its constructor. `PromotionApplication` writes those six as lambdas.

```sh
javac --release 21 -Xlint:all -Werror CartItem.java PromotionEngine.java PromotionApplication.java
java PromotionApplication
```

Expected output:

```text
Campaign: CART10
Applied: [KB-21] 1200->1080
Skipped: [MS-10]
Skipped: [VIP-1]
Total: 3480
Audit count: 4
Rejected count: 2
```

The [Worked Trace](#worked-trace) follows the seven lines.

## Functional Interfaces

**Rule: a lambda can implement an interface that has exactly one abstract method; default methods, static methods and methods that `Object` already has do not count.**

`FunctionalInterfaces.java` declares one:

```java
@FunctionalInterface
interface PriceRule {
    int apply(int cents);

    default PriceRule twice() {
        return cents -> apply(apply(cents));
    }

    static PriceRule none() {
        return cents -> cents;
    }

    @Override
    String toString();
}
```

It has four methods and is still functional. `twice` has a body. `none` is static. `toString()` is abstract here, but every object has it from `Object`, so an implementing class never has to supply it. That leaves `apply`.

`@FunctionalInterface` is optional. It asks the compiler to reject the interface if it does not have exactly one abstract method. A lambda works with any interface that qualifies, annotated or not.

The file then implements the interface three times:

```java
PriceRule asClass = new HalfPrice();
PriceRule asAnonymousClass = new PriceRule() {
    @Override
    public int apply(int cents) {
        return cents / 2;
    }
};
PriceRule asLambda = cents -> cents / 2;
```

The three objects do the same. The lambda says only what differs from one rule to the next: the parameter and the computation. Everything else, the interface, the method name and the types, the compiler takes from the target type `PriceRule`.

**Rule: the body of a lambda runs when the interface method is called, not where the lambda is written.**

```java
System.out.println("before");
PriceRule loud = cents -> {
    System.out.println("the rule runs now");
    return cents;
};
System.out.println("after the lambda was written");
loud.apply(1);
```

```sh
javac --release 21 -Xlint:all -Werror FunctionalInterfaces.java
java FunctionalInterfaces
```

Expected output:

```text
500 500 500
900 1000 250
before
after the lambda was written
the rule runs now
```

## Lambda Syntax

**Rule: a lambda is a parameter list, the arrow `->` and a body; the parentheses may be left out only for a single parameter without a type, and the braces only for a single expression.**

`LambdaSyntax.java` writes the same function five times:

```java
Function<String, Integer> shortest = text -> text.length();
Function<String, Integer> withParentheses = (text) -> text.length();
Function<String, Integer> withType = (String text) -> text.length();
Function<String, Integer> withVar = (var text) -> text.length();
Function<String, Integer> withBlock = text -> {
    int length = text.length();
    return length;
};
```

The parameter list:

| Form | Legal? |
| --- | --- |
| `text -> ...` | Yes: one parameter, no type. |
| `(text) -> ...` | Yes. |
| `(String text) -> ...` | Yes. |
| `String text -> ...` | No: a type needs parentheses. |
| `() -> ...` | Yes: no parameters; the parentheses are required. |
| `(price, quantity) -> ...` | Yes. |
| `price, quantity -> ...` | No: two parameters need parentheses. |
| `(Integer price, Integer quantity) -> ...` | Yes. |
| `(var price, var quantity) -> ...` | Yes. Modifiers are possible in this form: `(final var price, var quantity)`. |
| `(Integer price, quantity) -> ...` | No: all parameters have a type, or all have `var`, or none has anything. |
| `(var price, Integer quantity) -> ...` | No, for the same reason. |

The body:

| Form | Legal? |
| --- | --- |
| `text -> text.length()` | Yes: the value of the expression is returned. No `return`, no semicolon inside. |
| `text -> { return text.length(); }` | Yes: a block needs `return` and semicolons. |
| `text -> return text.length();` | No: `return` needs a block. |
| `text -> { text.length(); }` | Not for a `Function`: the block returns nothing. Fine for a `Consumer`. |
| `() -> { }` | Yes, for an interface whose method returns nothing, such as `Runnable`. |

A lambda with a block body must return a value on every path if the method returns one, and must not return a value if the method is `void`.

One convenience applies to expression bodies. If the interface method is `void`, an expression body is accepted when it is a method call, an assignment or an increment, something that could stand as a statement of its own, and its value is thrown away. `text -> list.add(text)` is a valid `Consumer<String>` although `add` returns a `boolean`. `text -> text + "!"` is not: that expression is no statement.

```sh
javac --release 21 -Xlint:all -Werror LambdaSyntax.java
java LambdaSyntax
```

Expected output:

```text
10
CART10 1200 1200 1200
run
```

The first line is 2 five times, added as numbers.

## Four Core Shapes

**Rule: `Supplier<T>` gives a value with `get()`, `Consumer<T>` takes one with `accept(t)`, `Predicate<T>` tests one with `test(t)`, `Function<T, R>` turns one into another with `apply(t)`.**

| Interface | Method | In | Out | A lambda |
| --- | --- | --- | --- | --- |
| `Supplier<T>` | `T get()` | nothing | `T` | `() -> "CART10"` |
| `Consumer<T>` | `void accept(T t)` | `T` | nothing | `text -> System.out.println(text)` |
| `Predicate<T>` | `boolean test(T t)` | `T` | `boolean` | `text -> text.length() < 4` |
| `Function<T, R>` | `R apply(T t)` | `T` | `R` | `text -> text.length()` |

All are in the package `java.util.function`. You need the method names, because code that receives a lambda has to call it. `CoreShapes.java`:

```java
String code = campaign.get();
printer.accept(code);
boolean answer = isShort.test(code);
int size = length.apply(code);
```

You have used these interfaces since Unit 21 without their names: `removeIf` takes a `Predicate`, `replaceAll` on a list takes a `UnaryOperator`, `forEach` takes a `Consumer`, and `computeIfAbsent` takes a `Function`.

Two older interfaces are functional as well and appear in questions: `Runnable`, with `void run()`, which takes nothing and returns nothing, and `Comparator<T>`, with `int compare(T first, T second)`.

A `Supplier` runs its body on every call. `() -> new ArrayList<>()` returns a new list each time, as the last line of the file shows.

```sh
javac --release 21 -Xlint:all -Werror CoreShapes.java
java CoreShapes
```

Expected output:

```text
printed CART10
false 6
printed KB-21
printed CB-7
[x] [] false
```

## Two Arguments and Operators

**Rule: the prefix `Bi` means two parameters; an operator is a function whose parameters and result all have one type.**

| Interface | Method | In | Out |
| --- | --- | --- | --- |
| `BiFunction<T, U, R>` | `R apply(T t, U u)` | `T`, `U` | `R` |
| `BiPredicate<T, U>` | `boolean test(T t, U u)` | `T`, `U` | `boolean` |
| `BiConsumer<T, U>` | `void accept(T t, U u)` | `T`, `U` | nothing |
| `UnaryOperator<T>` | `T apply(T t)` | `T` | `T` |
| `BinaryOperator<T>` | `T apply(T first, T second)` | `T`, `T` | `T` |

`UnaryOperator<T>` extends `Function<T, T>`, and `BinaryOperator<T>` extends `BiFunction<T, T, T>`. They have one type argument where the general form has two or three. There is no `BiSupplier`: a method returns one value.

`TwoArguments.java`:

```java
BiFunction<String, Integer, String> repeat = (text, times) -> text.repeat(times);
BinaryOperator<Integer> larger = (first, second) -> first >= second ? first : second;
```

In the type arguments of `BiFunction` the result comes last. Count them when you read a declaration: `BiFunction<String, Integer, String>` takes a `String` and an `Integer` and returns a `String`.

The map methods of Unit 24 use these shapes: `merge` takes a `BinaryOperator` for old and new value, `forEach` on a map takes a `BiConsumer` for key and value, and `compute` and `replaceAll` take a `BiFunction` for key and value.

```sh
javac --release 21 -Xlint:all -Werror TwoArguments.java
java TwoArguments
```

Expected output:

```text
ababab true
KB-21 x 2
SALE! 8 3
KB-21 x 10
{KB-21=20} 6
```

## Primitive Specializations

**Rule: for `int`, `long` and `double` there are interfaces that take or return the primitive type directly; the name says where the primitive stands, and the method name says what comes out.**

A `Function<Integer, Integer>` boxes and unboxes on every call. The specialised interfaces avoid that. They follow a naming scheme, shown here for `int`; `Long` and `Double` have the same set.

| Interface | Method | Meaning of the name |
| --- | --- | --- |
| `IntSupplier` | `int getAsInt()` | supplies an `int` |
| `IntConsumer` | `void accept(int value)` | consumes an `int` |
| `IntPredicate` | `boolean test(int value)` | tests an `int` |
| `IntFunction<R>` | `R apply(int value)` | from an `int` to an object |
| `ToIntFunction<T>` | `int applyAsInt(T value)` | from an object to an `int` |
| `IntToDoubleFunction` | `double applyAsDouble(int value)` | from an `int` to a `double` |
| `IntUnaryOperator` | `int applyAsInt(int operand)` | from an `int` to an `int` |
| `IntBinaryOperator` | `int applyAsInt(int left, int right)` | from two `int` values to an `int` |
| `ObjIntConsumer<T>` | `void accept(T t, int value)` | consumes an object and an `int` |

Two rules cover the scheme. A primitive name at the front, `IntFunction`, describes the parameter; `To` and a primitive name, `ToIntFunction`, describe the result. And whenever the result is a primitive, the method name says so: `getAsInt`, `applyAsInt`, `applyAsDouble`.

For `boolean` there is only `BooleanSupplier`, with `getAsBoolean()`. There are no specialisations for `byte`, `short`, `char` or `float`.

These interfaces have no type relation to the generic ones. An `IntUnaryOperator` is not a `Function<Integer, Integer>`, and a lambda does not make them interchangeable. The streams of `int` in Unit 28 use them throughout.

```sh
javac --release 21 -Xlint:all -Werror PrimitiveShapes.java
java PrimitiveShapes
```

Expected output:

```text
12 true false 900 7
#5 5 2.5 12.0
KB-21 x 2
901 true
```

## Composition

**Rule: predicates combine with `and`, `or` and `negate`, which short-circuit like `&&` and `||`; functions chain with `andThen` and `compose`; consumers chain with `andThen`.**

These are default methods of the interfaces. Each returns a new object and leaves the old ones as they are. `Composition.java`:

```java
Predicate<String> startsWithK = text -> text.startsWith("K");
Predicate<String> isLong = text -> text.length() > 4;
```

| Expression | Is `true` when |
| --- | --- |
| `startsWithK.and(isLong)` | both are |
| `startsWithK.or(isLong)` | at least one is |
| `startsWithK.negate()` | `startsWithK` is not |
| `Predicate.not(isLong)` | `isLong` is not; a static method |
| `Predicate.isEqual("KB")` | the argument equals `KB` |

`and` does not call the second predicate when the first is `false`, and `or` does not call it when the first is `true`. The file shows that with a second predicate that prints when it runs.

A chain such as `a.and(b).or(c)` is evaluated from left to right as written: it means "(a and b) or c". Method calls have no precedence rules of the kind that `&&` and `||` have.

For functions, the order is the whole question:

```java
Function<Integer, Integer> addTen = number -> number + 10;
Function<Integer, Integer> doubled = number -> number * 2;
System.out.println(addTen.andThen(doubled).apply(5) + " " + addTen.compose(doubled).apply(5) + " "
```

| Expression | Order | For 5 |
| --- | --- | --- |
| `addTen.andThen(doubled)` | first `addTen`, then `doubled` | (5 + 10) * 2 = 30 |
| `addTen.compose(doubled)` | first `doubled`, then `addTen` | 5 * 2 + 10 = 20 |

`andThen` reads in the order of execution. `compose` runs its argument first. `Function.identity()` returns its argument unchanged.

`andThen` exists on `Consumer`, where both consumers receive the same value one after the other, and on `BiFunction`, where a `Function` is applied to the result. `Supplier` has no composition methods.

```sh
javac --release 21 -Xlint:all -Werror Composition.java
java Composition
```

Expected output:

```text
true false true false true true
false
[second test runs] true
30 20 5 same
length 5
first KB, second KB
```

## Effective Finality

**Rule: a lambda may read a local variable or parameter of the surrounding method only if that variable is final or effectively final; fields are not restricted.**

`Capture.java`:

```java
int minimum = 1000;
String prefix = "over ";
Supplier<String> text = () -> prefix + minimum;
```

Both variables are assigned once, so they are effectively final and may be used. A second assignment to `minimum` anywhere in the method, before or after the lambda, inside it or outside, would make this lambda a compile error. The lambda keeps a copy of the value, and the rule makes sure that the copy and the variable can never differ.

Fields are another matter. A lambda in an instance method captures `this`, and through it reads and writes fields freely:

```java
IntSupplier next() {
    return () -> ++counter;
}
```

The restriction is on the variable, not on the object it refers to. A list or an array held in an effectively final variable can be changed from inside a lambda:

```java
List<String> log = new ArrayList<>();
int[] calls = {0};
Runnable record = () -> {
    log.add("called");
    calls[0]++;
};
```

In loops: the variable of a classic `for` loop changes with `index++` and cannot be captured, so the file copies it into a new variable on each pass. The variable of an enhanced `for` loop is a new one on each pass and can be captured directly.

**Rule: a lambda is not a new scope for names: its parameters and the variables in its body may not have the name of a local variable that is in scope, and `this` means the object of the surrounding method.**

`String sku = "x"; Function<String, String> f = sku -> sku.trim();` does not compile, because `sku` is declared twice. In an anonymous class, by contrast, `this` is the anonymous object itself and its fields may shadow outer names; question 9 of the quiz shows the difference.

```sh
javac --release 21 -Xlint:all -Werror Capture.java
java Capture
```

Expected output:

```text
over 1000
1 2 2 desk true 1
[called, called] 2
0 10 20 1 1
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a captured variable that is assigned again.**

```java
int discount = 10;
IntSupplier price = () -> 1000 - discount;
discount = 20;
```

```text
error: local variables referenced from a lambda expression must be final or effectively final
```

The error is reported at the lambda, although the lambda stands before the second assignment. Fix: a second variable that is assigned once.

**Trap 2: a lambda parameter with the name of a local variable.**

```java
String sku = "kb-21";
Function<String, String> upper = sku -> sku.toUpperCase();
```

```text
error: variable sku is already defined in method main(String[])
```

Fix: another name.

**Trap 3: a block body without `return`.**

```java
Function<Integer, Integer> doubled = number -> { number * 2; };
```

```text
error: not a statement
```

Fix: `{ return number * 2; }`, or the expression without braces.

**Trap 4: `var` for a lambda.**

```java
var doubled = number -> number * 2;
```

```text
error: cannot infer type for local variable doubled
  (lambda expression needs an explicit target-type)
```

A lambda takes its type from the variable, and `var` takes its type from the value: neither has one to give. Fix: name the interface.

**Trap 5: one parameter with a type and one without.**

```java
BiFunction<Integer, Integer, Integer> total = (Integer price, quantity) -> price * quantity;
```

```text
error: invalid lambda parameter declaration
  (cannot mix implicitly-typed and explicitly-typed parameters)
```

Fix: give both a type, or neither.

**Trap 6: an interface with two abstract methods.**

```java
interface Checker {
    boolean check(String text);

    boolean checkAll(String... texts);
}
```

```java
Checker notEmpty = text -> !text.isEmpty();
```

```text
error: incompatible types: Checker is not a functional interface
    multiple non-overriding abstract methods found in interface Checker
```

Fix: give one of the methods a default body.

**Trap 7: a checked exception in a lambda.**

```java
Supplier<String> loader = () -> load();
```

```text
error: unreported exception IOException; must be caught or declared to be thrown
```

`load()` declares `IOException`, and `Supplier.get()` declares nothing. A lambda body is the body of the interface method and may throw only what that method declares. That `main` might declare the exception does not help. Fix: catch it inside the lambda, or use an interface of your own whose method declares it.

**Trap 8: `compose` read as `andThen`.**

```java
Function<Integer, Integer> addTax = cents -> cents + 200;
Function<Integer, Integer> halve = cents -> cents / 2;
System.out.println(addTax.compose(halve).apply(1000));
```

Prints `700`: the argument of `compose` runs first, 1000 / 2 + 200. Fix, if the tax is to be added first: `addTax.andThen(halve)`, which gives 600.

**Trap 9: a value as the body of a `Consumer`.**

```java
Consumer<String> shout = text -> text + "!";
```

```text
error: incompatible types: lambda body is not compatible with a void functional interface
```

Fix: a body that does something, such as `System.out.println(text + "!")`.

## Worked Trace

`PromotionEngine` declares what it needs as six fields, each of a different functional interface:

```java
private final Predicate<CartItem> eligible;
private final ToIntFunction<CartItem> subtotal;
private final IntUnaryOperator discount;
private final Function<CartItem, String> label;
private final Supplier<String> campaign;
private final Consumer<String> audit;
```

`PromotionApplication` builds the predicate from three smaller ones:

```java
int minimumSubtotal = 1_000;
Predicate<CartItem> hasQuantity = item -> item.quantity() > 0;
Predicate<CartItem> reachesMinimum = item -> item.subtotalCents() >= minimumSubtotal;
Predicate<CartItem> publicItem = item -> !item.memberOnly();
Predicate<CartItem> eligible = hasQuantity.and(reachesMinimum).and(publicItem);
```

`reachesMinimum` captures the local variable `minimumSubtotal`, which is effectively final. The label is `skuLabel.andThen(bracket)`: upper case first, then brackets. The audit is `storeAudit.andThen(printAudit)`: every line is added to a list and then printed.

`discountedTotal` first calls `audit.accept("Campaign: " + campaign.get())`, which gives the first line. Then, for each item:

| Item | Subtotal | `eligible.test(item)` | Audit line | Added to the total |
| --- | --- | --- | --- | --- |
| `kb-21`, 600 x 2 | 1200 | quantity yes, minimum yes, public yes: `true` | `Applied: [KB-21] 1200->1080` | 1080, from `discount.applyAsInt(1200)` |
| `ms-10`, 400 x 1 | 400 | quantity yes, minimum no: `false`; the third predicate is not called | `Skipped: [MS-10]` | 400 |
| `vip-1`, 2000 x 1 | 2000 | quantity yes, minimum yes, public no: `false` | `Skipped: [VIP-1]` | 2000 |

1080 + 400 + 2000 is 3480. The audit list has four lines: the campaign and one per item.

The last line of the output counts the items that fail `eligible`, with `eligible.negate()` in a stream (Unit 28): two.

The engine is written once. Another promotion is another set of lambdas, and no line of `PromotionEngine` changes.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. Choose three. Which lines do not compile? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Predicate;

public class Q01 {
    public static void main(String[] args) {
        Predicate<String> a = s -> s.isEmpty();
        Predicate<String> b = (String s) -> { return s.isEmpty(); };
        Predicate<String> c = s -> { s.isEmpty(); };
        Predicate<String> d = (s, t) -> s.isEmpty();
        Predicate<String> e = s -> s.length();
        Predicate<String> f = (var s) -> s.isEmpty();
        System.out.println("" + a + b + c + d + e + f);
    }
}
```

- [ ] A. `Predicate<String> a = s -> s.isEmpty();`
- [ ] B. `Predicate<String> b = (String s) -> { return s.isEmpty(); };`
- [ ] C. `Predicate<String> c = s -> { s.isEmpty(); };`
- [ ] D. `Predicate<String> d = (s, t) -> s.isEmpty();`
- [ ] E. `Predicate<String> e = s -> s.length();`
- [ ] F. `Predicate<String> f = (var s) -> s.isEmpty();`

<details><summary>Show answer</summary>

C, D and E. In C, the block calls `isEmpty()` and returns nothing, while `test` must return a `boolean`. In D, the lambda has two parameters and `test` has one. In E, the body is an `int`, which is not a `boolean`. A is the shortest form. B has a typed parameter and a block with `return`. F uses `var` for the parameter, which is allowed with parentheses.

[Read more](#lambda-syntax)
</details>

<br>

2. Choose three. Which interfaces do not compile? (Objective: Working with Streams and Lambda expressions)

```java
public class Q02 {
    @FunctionalInterface
    interface A {
        void run();
    }

    @FunctionalInterface
    interface B {
        void run();

        default void twice() {
            run();
            run();
        }
    }

    @FunctionalInterface
    interface C {
        void run();

        void stop();
    }

    @FunctionalInterface
    interface D {
        default void run() {
        }
    }

    @FunctionalInterface
    interface E {
        void run();

        boolean equals(Object other);
    }

    @FunctionalInterface
    interface F extends A {
        void pause();
    }

    public static void main(String[] args) {
        A a = () -> System.out.println("compiled");
        a.run();
    }
}
```

- [ ] A. `A`
- [ ] B. `B`
- [ ] C. `C`
- [ ] D. `D`
- [ ] E. `E`
- [ ] F. `F`

<details><summary>Show answer</summary>

C, D and F. The annotation demands exactly one abstract method. `C` has two. `D` has none, since its only method has a body. `F` inherits `run()` from `A` and adds `pause()`, which makes two. `B` has one abstract method and a default method, which does not count. `E` has one abstract method and declares `equals(Object)`, which every object has from `Object` and which does not count either.

[Read more](#functional-interfaces)
</details>

<br>

3. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Q03 {
    public static void main(String[] args) {
        StringBuilder log = new StringBuilder();
        Supplier<String> supplier = () -> "ab";
        Function<String, Integer> function = text -> text.length() * 10;
        Predicate<Integer> predicate = number -> number > 15;
        Consumer<Object> consumer = value -> log.append(value).append(';');

        String text = supplier.get();
        consumer.accept(text);
        int number = function.apply(text + text);
        consumer.accept(number);
        consumer.accept(predicate.test(number));
        consumer.accept(predicate.negate().test(function.apply("a")));
        System.out.println(log);
    }
}
```

- [ ] A. `ab;40;true;true;`
- [ ] B. `ab;20;true;false;`
- [ ] C. `ab;40;true;false;`
- [ ] D. `ab;4;false;true;`
- [ ] E. `ab;40;false;true;`

<details><summary>Show answer</summary>

A. The supplier gives `ab`. The function is applied to `abab`: 4 times 10 is 40. 40 is greater than 15: `true`. For the last line, the function gives 10 for `a`; the predicate would say `false`, and `negate()` turns that into `true`. B applies the function to `ab`. C forgets the `negate()`. D leaves out the multiplication. E tests the wrong way round.

[Read more](#four-core-shapes)
</details>

<br>

4. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Function;
import java.util.function.Predicate;

public class Q04 {
    public static void main(String[] args) {
        Function<Integer, Integer> plusTwo = n -> n + 2;
        Function<Integer, Integer> timesThree = n -> n * 3;
        Predicate<Integer> even = n -> n % 2 == 0;
        Predicate<Integer> big = n -> n > 10;
        System.out.println(plusTwo.andThen(timesThree).apply(4) + " " + plusTwo.compose(timesThree).apply(4) + " "
                + plusTwo.andThen(plusTwo).compose(timesThree).apply(1) + " " + even.and(big.negate()).test(8) + " "
                + even.or(big).negate().test(7) + " " + even.negate().and(big).or(even).test(4));
    }
}
```

- [ ] A. `18 14 7 true true true`
- [ ] B. `14 18 7 true true true`
- [ ] C. `18 14 9 true true true`
- [ ] D. `18 14 7 true false true`
- [ ] E. `18 14 7 false true false`

<details><summary>Show answer</summary>

A. `andThen`: (4 + 2) * 3 is 18. `compose` runs its argument first: 4 * 3 + 2 is 14. In the third expression `compose(timesThree)` runs first, then the two additions: 1 * 3 + 2 + 2 is 7. 8 is even and not big: `true`. 7 is neither even nor big, and the negation of `false` is `true`. The last chain is read from the left: (not even and big) is `false` for 4, or even, which is `true`. B swaps `andThen` and `compose`. C applies `timesThree` last. D forgets the `negate()`. E misreads the predicates.

[Read more](#composition)
</details>

<br>

5. What is the result? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.IntSupplier;

public class Q05 {
    private int sold = 0;

    IntSupplier seller() {
        int local = 0;
        IntSupplier first = () -> ++sold;
        IntSupplier second = () -> local + sold;
        IntSupplier third = () -> ++local;
        return () -> first.getAsInt() + second.getAsInt() + third.getAsInt();
    }

    public static void main(String[] args) {
        System.out.println(new Q05().seller().getAsInt());
    }
}
```

- [ ] A. `3`
- [ ] B. `2`
- [ ] C. It does not compile, because of the lambda `first` only.
- [ ] D. It does not compile, because of the lambda `third` only.
- [ ] E. It does not compile, because of the lambdas `second` and `third`.

<details><summary>Show answer</summary>

E. `third` assigns to the local variable `local`. That is an error in itself, and it also means that `local` is not effectively final, so `second`, which only reads it, is rejected as well. `first` is fine: `sold` is a field, and fields may be read and changed in a lambda. A and B are wrong because the class does not compile. C blames the field. D overlooks that one assignment spoils every lambda that uses the variable.

[Read more](#effective-finality)
</details>

<br>

6. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Supplier;

public class Q06 {
    static Supplier<String> make(String label) {
        System.out.print("make-" + label + " ");
        return () -> {
            System.out.print("run-" + label + " ");
            return label;
        };
    }

    public static void main(String[] args) {
        Supplier<String> a = make("a");
        Supplier<String> b = make("b");
        System.out.print("start ");
        String result = b.get() + a.get() + b.get();
        System.out.println(result);
    }
}
```

- [ ] A. `make-a make-b start run-b run-a run-b bab`
- [ ] B. `make-a run-a make-b run-b start bab`
- [ ] C. `start make-a make-b run-b run-a run-b bab`
- [ ] D. `make-a make-b start run-b run-a bab`
- [ ] E. `make-a make-b start run-a run-b run-b bab`

<details><summary>Show answer</summary>

A. Each call of `make` prints at once and returns a lambda without running it. The bodies run when `get()` is called, in the order of the expression, `b`, `a`, `b`, and each call runs the body again. B runs the body when the lambda is created. C delays `make` itself. D thinks the second `b.get()` reuses the first result. E evaluates the operands out of order.

[Read more](#functional-interfaces)
</details>

<br>

7. Choose three. Which lines do not compile? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class Q07 {
    public static void main(String[] args) {
        IntFunction<String> a = i -> "x" + i;
        ToIntFunction<String> b = s -> s.length();
        IntUnaryOperator c = i -> i * 2;
        IntSupplier d = () -> 2.5;
        IntPredicate e = i -> i;
        Supplier<int> f = () -> 1;
        BooleanSupplier g = () -> true;
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `IntFunction<String> a = i -> "x" + i;`
- [ ] B. `ToIntFunction<String> b = s -> s.length();`
- [ ] C. `IntUnaryOperator c = i -> i * 2;`
- [ ] D. `IntSupplier d = () -> 2.5;`
- [ ] E. `IntPredicate e = i -> i;`
- [ ] F. `Supplier<int> f = () -> 1;`

<details><summary>Show answer</summary>

D, E and F. An `IntSupplier` returns an `int`, and 2.5 is a `double` that is not narrowed without a cast. An `IntPredicate` returns a `boolean`, and `i` is an `int`. A type argument cannot be a primitive type; the interface for that purpose is `IntSupplier`. A takes an `int` and returns an object. B takes an object and returns an `int`. C takes an `int` and returns an `int`.

[Read more](#primitive-specializations)
</details>

<br>

8. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;

public class Q08 {
    public static void main(String[] args) {
        BiFunction<String, Integer, Integer> lengthTimes = (text, times) -> text.length() * times;
        BinaryOperator<String> join = (left, right) -> right + left;
        UnaryOperator<String> twice = text -> text + text;
        String joined = join.andThen(twice).apply("a", "b");
        System.out.println(joined + " " + lengthTimes.apply(joined, 2) + " "
                + lengthTimes.andThen(number -> number + 1).apply("abc", 3) + " "
                + twice.andThen(twice).apply("x").length());
    }
}
```

- [ ] A. `baba 8 10 4`
- [ ] B. `abab 8 10 4`
- [ ] C. `baba 8 12 4`
- [ ] D. `ba 4 10 2`
- [ ] E. `baba 8 10 2`

<details><summary>Show answer</summary>

A. `join` puts its second argument first: `ba`. `andThen(twice)` doubles the result: `baba`. Its length 4 times 2 is 8. For `abc` and 3, the product 9 is computed first and then 1 is added. `twice` applied twice to `x` gives four characters. B joins in the order of the arguments. C adds 1 before multiplying. D leaves out `andThen(twice)`. E applies `twice` once.

[Read more](#two-arguments-and-operators)
</details>

<br>

9. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Supplier;

public class Q09 {
    private final String name = "outer";

    @Override
    public String toString() {
        return name;
    }

    Supplier<String> asLambda() {
        return () -> this.toString();
    }

    Supplier<String> asAnonymousClass() {
        return new Supplier<String>() {
            @Override
            public String get() {
                return this.toString();
            }

            @Override
            public String toString() {
                return "inner";
            }
        };
    }

    public static void main(String[] args) {
        Q09 quiz = new Q09();
        System.out.println(quiz.asLambda().get() + " " + quiz.asAnonymousClass().get());
    }
}
```

- [ ] A. `outer inner`
- [ ] B. `outer outer`
- [ ] C. `inner inner`
- [ ] D. `inner outer`
- [ ] E. It does not compile, because a lambda cannot use `this`.

<details><summary>Show answer</summary>

A. In a lambda, `this` is the object of the surrounding method, the `Q09` object, whose `toString()` returns `outer`. An anonymous class is a class of its own: inside it, `this` is the anonymous object, which overrides `toString()` to return `inner`. B treats the anonymous class like a lambda. C treats the lambda like a class. D has them the wrong way round. E is wrong: a lambda in an instance method may use `this`.

[Read more](#effective-finality)
</details>

<br>

10. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Predicate;

public class Q10 {
    static int calls = 0;

    static Predicate<Integer> counting(Predicate<Integer> inner) {
        return number -> {
            calls++;
            return inner.test(number);
        };
    }

    public static void main(String[] args) {
        Predicate<Integer> positive = counting(n -> n > 0);
        Predicate<Integer> small = counting(n -> n < 10);
        Predicate<Integer> even = counting(n -> n % 2 == 0);
        boolean first = positive.and(small).and(even).test(-4);
        boolean second = positive.or(small).or(even).test(-4);
        boolean third = positive.and(small).or(even).test(12);
        System.out.println(first + " " + second + " " + third + " " + calls);
    }
}
```

- [ ] A. `false true true 6`
- [ ] B. `false true true 9`
- [ ] C. `false true true 7`
- [ ] D. `false true false 6`
- [ ] E. `false false true 5`

<details><summary>Show answer</summary>

A. For -4, `positive` is `false`, so the `and` chain stops after one call. In the `or` chain, `positive` is `false` and `small` is `true`, which stops it after two calls. For 12, `positive` is `true` and `small` is `false`, so the `and` part is `false` and `even` has to be asked: three calls, and 12 is even. One plus two plus three is six. B calls every predicate every time. C lets the first chain make two calls. D reads the third chain as "positive and (small or even)" and gets the value wrong besides. E stops the `or` chain at the first `false`.

[Read more](#composition)
</details>

## Practice Lab

Write `DiscountRules.java` in a folder of your own: one class with a `main` method, a nested record, a nested functional interface and one static method. Use lambdas only; method references come in the next unit.

1. The record `Item` has a product code, a price in cents, a quantity and a flag `memberOnly`, and a method `subtotal()`.
2. The functional interface `Rule` has the method `int priceOf(Item item)`. Annotate it.
3. Add a default method `unless(Predicate<Item> exception)` to `Rule`. It returns a new rule that gives the plain subtotal for an item on which the exception is `true`, and otherwise asks this rule.
4. Write `static int total(List<Item> items, Rule rule, Consumer<String> audit)`. For each item it computes the price by the rule, hands the text `<sku>=<price>` to the consumer, and adds up the prices.
5. In `main`, declare a local variable `minimum` of 1000 and three predicates: `reachesMinimum`, which uses that variable; `memberOnly`; and `eligible`, composed from the two: reaches the minimum and is not for members only.
6. Declare two `IntUnaryOperator` values, ten percent off and one euro off, and a third, `both`, that applies them in this order.
7. Declare the rule `discount`: for an eligible item, `both` applied to the subtotal; otherwise the subtotal.
8. Create the items `kb-21` (600 cents, 2, not for members), `ms-10` (400, 1, not for members) and `vip-1` (2000, 1, members only), and a list `log` with a consumer that adds to it. Print the result of a `Supplier` that gives `CART10`, the total under `discount`, and the log.
9. Clear the log. Print the total under `discount.unless(...)` with the exception "quantity greater than 1", and the log.
10. On one line, print: a label function, upper case and then brackets, applied to the first item; `both` applied to 1000; the two operators in the opposite order applied to 1000; and `eligible.negate()` for the third item. Write down all three lines before you run it with `java DiscountRules.java`. Then add `minimum = 500;` at the end of `main` and read the compiler's message.

Try it before you open the model solution in [`solution/DiscountRules.java`](solution/DiscountRules.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 27](../27-method-references/unit-27.md) shows a still shorter way to write a lambda that only calls one existing method.
