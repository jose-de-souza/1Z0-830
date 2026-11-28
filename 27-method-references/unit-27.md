[Index](../README.md) | Previous: [26 Lambdas and Functional Interfaces](../26-functional-interfaces-and-lambdas/unit-26.md) | Next: [28 Stream Pipelines](../28-stream-pipelines/unit-28.md)

# Method References

| | |
| --- | --- |
| Exam objective | Working with Streams and Lambda expressions: use Java object and primitive streams, including lambda expressions implementing functional interfaces, to create, filter, transform, process, and sort data. Method references are the short form of such lambdas. |
| Prerequisites | [Unit 26](../26-functional-interfaces-and-lambdas/unit-26.md) (functional interfaces, lambdas, target types) and [Unit 9](../09-methods-and-parameter-passing/unit-09.md) (overloads). |
| Study time | About 3.5 hours: 1 hour of reading, 1.5 hours for the quiz, 1 hour for the lab. |

## Goal

After this unit you can rewrite any method reference as the lambda it stands for, and say for a given functional interface whether the reference compiles. You can tell the four kinds apart, above all the two that look the same, `TypeName::staticMethod` and `TypeName::instanceMethod`. You can say which constructor or which overload a reference selects. And you know the one point in which a reference behaves differently from its lambda: when the object it refers to is looked up.

## First Mental Model

Many lambdas do nothing but call one method with the arguments they were given: `text -> Integer.parseInt(text)`, `text -> text.length()`, `line -> log.add(line)`. A method reference writes such a lambda without the parameters. It names the method and leaves it to the compiler to pass the arguments on: `Integer::parseInt`, `String::length`, `log::add`.

To read a method reference, do what the compiler does. Look at the target type and take the parameters of its one method. Then put those parameters into the call. There are only two ways they can go in: all of them as arguments, or the first as the object on which the method is called and the rest as arguments. Which of the two applies depends on what stands before the `::` and on whether the method is static.

A method reference is never more than a lambda could be. Everything about target types, functional interfaces and checked exceptions from Unit 26 applies unchanged.

## Vocabulary

| Term | Meaning |
| --- | --- |
| method reference | A type or an expression, two colons and a method name: `String::length`, `log::add`. No parentheses, no arguments. |
| static method reference | `Type::staticMethod`: all arguments go to the method. |
| bound instance method reference | `expression::method`: the method is called on the one object that the expression gave. |
| unbound instance method reference | `Type::instanceMethod`: the first argument is the object on which the method is called. |
| constructor reference | `Type::new`: the arguments go to a constructor. |
| receiver | The object on which an instance method is called: `text` in `text.length()`. |
| arity | The number of parameters. |

## Run This Unit

Open a terminal in this folder. The main example imports orders. `OrderRequest` is a record with two methods, `OrderRequestParser` has two static methods named `parse`, `OrderLabeler` puts a label in front of a text, and `OrderReferenceApplication` uses all of them through method references.

```sh
javac --release 21 -Xlint:all -Werror OrderRequest.java OrderRequestParser.java OrderLabeler.java OrderReferenceApplication.java
java OrderReferenceApplication
```

Expected output:

```text
Parsed row: O-100 x2
Parsed fields: O-101 x3
Bound label: [IMPORT] O-100 x2
Minimum 2: true
Constructed: O-102 x4
Array: 2/null
```

The [Worked Trace](#worked-trace) follows the six lines.

## Static Method References

**Rule: `Type::staticMethod` stands for a lambda that passes all its parameters to that static method.**

`StaticReferences.java` writes the lambda and the reference next to each other:

```java
Function<String, Integer> parseLambda = text -> Integer.parseInt(text);
Function<String, Integer> parse = Integer::parseInt;
```

| Reference | Target type | The lambda it stands for |
| --- | --- | --- |
| `Integer::parseInt` | `Function<String, Integer>` | `text -> Integer.parseInt(text)` |
| `Math::max` | `BinaryOperator<Integer>` | `(a, b) -> Math.max(a, b)` |
| `Integer::sum` | `IntBinaryOperator` | `(a, b) -> Integer.sum(a, b)` |
| `StaticReferences::priceWithTax` | `Function<Integer, Integer>` | `cents -> StaticReferences.priceWithTax(cents)` |
| `List::of` | `Supplier<List<String>>` | `() -> List.of()` |

Boxing, unboxing and widening happen as in an ordinary call. `Math.max` takes two `int` values and is given two `Integer` objects; `parseInt` returns an `int` where the function is to return an `Integer`.

`numbers.sort(Integer::compare)` at the end of the file uses a static method with two parameters as a `Comparator<Integer>`.

```sh
javac --release 21 -Xlint:all -Werror StaticReferences.java
java StaticReferences
```

Expected output:

```text
42 42 8 11 1200 []
[3, 7, 12]
```

## Bound Instance References

**Rule: `expression::method` stands for a lambda that calls the method on the object the expression refers to, with all its parameters as arguments; the expression is evaluated once, when the reference is created.**

`BoundReferences.java`:

```java
BoundReferences importer = new BoundReferences("IMPORT");
Function<String, String> lambda = text -> importer.label(text);
Function<String, String> reference = importer::label;
```

The expression before the `::` can be any expression that gives an object:

| Reference | The lambda it stands for |
| --- | --- |
| `importer::label` | `text -> importer.label(text)` |
| `log::add` | `line -> log.add(line)` |
| `System.out::println` | `value -> System.out.println(value)` |
| `List.of("KB-21", "MS-10")::contains` | a test against that one list |
| `this::label` | `text -> this.label(text)`, in an instance method |
| `super::title` | a call of the superclass version, in an instance method |
| `"kb-21"::toUpperCase` | `() -> "kb-21".toUpperCase()` |

`System.out::println` is the one you will see most. `System.out` is a static field that holds a `PrintStream` object, so this is a bound reference to that object's `println`.

The second half of the rule is where a reference and a lambda differ:

```java
StringBuilder builder = new StringBuilder("a");
Supplier<Integer> length = builder::length;
builder.append("bcd");
System.out.print(length.get() + " ");
builder = new StringBuilder("replaced object");
System.out.println(length.get());
```

Both calls print 4. The reference took the object out of the variable `builder` when it was created and holds on to that object. Changes to the object show: its length is 4 after the `append`. A new object in the variable does not show: the reference never looks at the variable again.

Two consequences:

- The variable before the `::` need not be effectively final. The file assigns to `builder` after using it in the reference, which a lambda would not allow.
- If the expression is `null`, the `NullPointerException` occurs at the line that creates the reference. The lambda `() -> text.length()` with a `null` variable throws only when it is called.

```sh
javac --release 21 -Xlint:all -Werror BoundReferences.java
java BoundReferences
```

Expected output:

```text
[IMPORT] O-1 [IMPORT] O-1 [WEB] O-2
stored and printed
true false 1
4 4
```

## Unbound Instance References

**Rule: `Type::instanceMethod` stands for a lambda whose first parameter is the object on which the method is called; the remaining parameters are the arguments.**

No object is named, so one has to come from somewhere, and it comes from the first parameter of the interface method. `UnboundReferences.java`:

```java
Function<String, Integer> lengthLambda = text -> text.length();
Function<String, Integer> length = String::length;
```

`length()` has no parameters, yet the reference fits an interface with one: that one is the string itself. With two parameters:

```java
BiFunction<String, String, Boolean> startsLambda = (text, prefix) -> text.startsWith(prefix);
BiPredicate<String, String> starts = String::startsWith;
```

| Reference | Target type | The lambda it stands for |
| --- | --- | --- |
| `String::length` | `Function<String, Integer>` | `text -> text.length()` |
| `String::toUpperCase` | `UnaryOperator<String>` | `text -> text.toUpperCase()` |
| `String::isEmpty` | `Predicate<String>` | `text -> text.isEmpty()` |
| `String::startsWith` | `BiPredicate<String, String>` | `(text, prefix) -> text.startsWith(prefix)` |
| `String::compareTo` | `BiFunction<String, String, Integer>` | `(a, b) -> a.compareTo(b)` |
| `String::charAt` | `BiFunction<String, Integer, Character>` | `(text, index) -> text.charAt(index)` |
| `Order::id` | `Function<Order, String>` | `order -> order.id()` |

So an unbound reference always needs an interface with one parameter more than the method has. That is the count to make in every question: a method without parameters fits a `Function` and never a `Supplier`; a method with one parameter fits a `BiFunction` and never a `Function`.

The order is fixed: the first parameter is the receiver. `String::compareTo` as a `Comparator<String>` compares the first string with the second, and `String::indexOf` searches in the first string for the second.

This is the kind that `Comparator.comparing(Parcel::id)` and `replaceAll(String::toLowerCase)` used in earlier units.

`Type::name` is written the same for a static method and for an unbound instance method. The compiler tells them apart by looking the method up. You have to do the same: `Integer::parseInt` is static, `String::length` is not.

```sh
javac --release 21 -Xlint:all -Werror UnboundReferences.java
java UnboundReferences
```

Expected output:

```text
5 5 KB-21 true
true false -2 2
O-1 true false
[cb, kb, ms]
```

## Constructor References

**Rule: `Type::new` stands for a lambda that creates an object with its parameters as constructor arguments; which constructor is called depends on the target type.**

`ConstructorReferences.java` has a class with three constructors and uses one reference text for all of them:

```java
Supplier<Order> noArguments = Order::new;
Function<String, Order> oneArgument = Order::new;
BiFunction<String, Integer, Order> twoArguments = Order::new;
```

| Target type | The lambda it stands for |
| --- | --- |
| `Supplier<Order>` | `() -> new Order()` |
| `Function<String, Order>` | `id -> new Order(id)` |
| `BiFunction<String, Integer, Order>` | `(id, quantity) -> new Order(id, quantity)` |

The reference itself does not say which constructor is meant. If the class has no constructor for the parameters of the interface, the line does not compile.

With a generic class the type arguments come from the target: `Supplier<List<String>> listMaker = ArrayList::new;`. And the same text, as a `Function<Integer, List<String>>`, calls the constructor that takes a capacity.

An array type can stand before `::new`. The one parameter is the length:

```java
IntFunction<int[]> intArray = int[]::new;
IntFunction<Order[]> orderArray = Order[]::new;
```

`int[]::new` stands for `length -> new int[length]`. The elements of the new array have their default values. `list.toArray(String[]::new)` uses this form to get an array of the right type.

```sh
javac --release 21 -Xlint:all -Werror ConstructorReferences.java
java ConstructorReferences
```

Expected output:

```text
none x0, O-1 x1, O-2 x5
[x] 0 bk
3 null
2 MS-10
```

## Choosing by Target Type

**Rule: a method reference has no type of its own; the compiler takes the parameter types from the target interface and then looks for a method that can be called with them, by the rules for overloads.**

`Resolution.java`:

```java
Function<String, Integer> oneArgument = Integer::parseInt;
BiFunction<String, Integer, Integer> withRadix = Integer::parseInt;
```

`Integer` has `parseInt(String)` and `parseInt(String, int)`. The same reference selects the first for a `Function` and the second for a `BiFunction`; `parseInt("101", 2)` reads the text as a binary number and gives 5.

The return value is adapted as in a lambda with an expression body:

```java
Consumer<String> ignoresResult = log::add;
Function<String, Boolean> usesResult = log::add;
```

`add` returns a `boolean`. As a `Consumer`, the reference throws the value away; as a `Function`, it returns it. A method that returns nothing fits only an interface whose method is `void`.

The compiler considers both readings of `Type::name`, the static one and the unbound one. Usually only one of them finds a method. When both do, the reference is ambiguous and does not compile. The standard example is `Integer::toString` as a `Function<Integer, String>`: `Integer` has the static `toString(int)`, which fits with the parameter as argument, and the instance method `toString()`, which fits with the parameter as receiver.

When a reference cannot replace a lambda:

| Lambda | As a reference? |
| --- | --- |
| `text -> text.length()` | `String::length` |
| `text -> text.substring(1)` | No: the argument 1 has no place in a reference. |
| `text -> text.length() + 1` | No: more than one call. |
| `(a, b) -> b.compareTo(a)` | No: the parameters are used in another order. |
| `() -> new ArrayList<>(100)` | No: a fixed argument. |
| `text -> log.add(text.trim())` | No: two calls. |

A method reference can express exactly one call that passes the parameters through in their order.

```sh
javac --release 21 -Xlint:all -Werror Resolution.java
java Resolution
```

Expected output:

```text
101 5
object a, two strings ab
2 2 2
true [a, b]
KB-21 MS-10
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: a reference that fits a static method and an instance method.**

```java
Function<Integer, String> text = Integer::toString;
```

```text
error: incompatible types: invalid method reference
    reference to toString is ambiguous
      both method toString(int) in Integer and method toString() in Integer match
```

Fix: the lambda `number -> number.toString()`, which says which one is meant.

**Trap 2: `var` for a method reference.**

```java
var length = String::length;
```

```text
error: cannot infer type for local variable length
  (method reference needs an explicit target-type)
```

Fix: name the interface, for example `ToIntFunction<String>`.

**Trap 3: a bound reference to `null`.**

```java
String missing = null;
Supplier<Integer> length = missing::length;
System.out.println("the reference was created");
```

Throws `NullPointerException` at the second line; nothing is printed. Fix: a lambda, which looks at the variable only when it runs, and can test it then.

**Trap 4: expecting a bound reference to follow its variable.**

```java
String code = "KB";
Supplier<Integer> length = code::length;
code = "KB-21-BLACK";
System.out.println(length.get());
```

Compiles, and prints `2`: the reference holds the first string. Fix: create the reference after the variable has its final value.

**Trap 5: an unbound reference with too few parameters in the target.**

```java
Function<String, String> addSuffix = String::concat;
```

```text
error: incompatible types: invalid method reference
    unexpected instance method concat(String) found in unbound lookup
```

`concat` needs a receiver and one argument, and a `Function` supplies one value. Fix: `BinaryOperator<String>`.

**Trap 6: an instance method without parameters as a `Supplier`.**

```java
Supplier<Integer> length = String::length;
```

```text
error: incompatible types: invalid method reference
    unexpected instance method length() found in unbound lookup
```

A `Supplier` has no parameter that could be the string. Fix: bind it to an object, `"KB-21"::length`, or use a `Function<String, Integer>`.

**Trap 7: a constructor reference without a matching constructor.**

```java
record Order(String id, int quantity) {
}
```

```java
Supplier<Order> maker = Order::new;
```

```text
error: incompatible types: invalid constructor reference
    constructor Order in record Order cannot be applied to given types
```

The record has one constructor, with two parameters. Fix: `BiFunction<String, Integer, Order>`.

**Trap 8: `this::method` in a static method.**

```java
public static void main(String[] args) {
    Runnable task = this::report;
```

```text
error: non-static variable this cannot be referenced from a static context
```

Fix: an object, `new Trap08Fixed()::report`.

## Worked Trace

`OrderReferenceApplication` declares seven references. For each, take the parameters of the target type and put them into the call:

| Declaration | Kind | The lambda it stands for |
| --- | --- | --- |
| `Function<String, OrderRequest> parseRow = OrderRequestParser::parse;` | static | `row -> OrderRequestParser.parse(row)` |
| `BiFunction<String, Integer, OrderRequest> parseFields = OrderRequestParser::parse;` | static, the other overload | `(id, quantity) -> OrderRequestParser.parse(id, quantity)` |
| `Function<OrderRequest, String> summarize = OrderRequest::summary;` | unbound | `request -> request.summary()` |
| `BiPredicate<OrderRequest, Integer> hasMinimum = OrderRequest::hasMinimumQuantity;` | unbound, one argument | `(request, minimum) -> request.hasMinimumQuantity(minimum)` |
| `Function<String, String> addLabel = labeler::label;` | bound | `text -> labeler.label(text)` |
| `BiFunction<String, Integer, OrderRequest> construct = OrderRequest::new;` | constructor | `(id, quantity) -> new OrderRequest(id, quantity)` |
| `IntFunction<OrderRequest[]> newArray = OrderRequest[]::new;` | array constructor | `length -> new OrderRequest[length]` |

The first two lines of the table have the same text on the right of the `=`. The two overloads of `parse` are told apart by the target type alone.

The output:

- `Parsed row: O-100 x2`. `parseRow.apply("O-100:2")` splits the row at the colon; `summarize` calls `summary()` on the result.
- `Parsed fields: O-101 x3`. The overload with two parameters.
- `Bound label: [IMPORT] O-100 x2`. `addLabel` calls `label` on the one `OrderLabeler` that was created with `IMPORT`.
- `Minimum 2: true`. `hasMinimum.test(parsed, 2)` calls `parsed.hasMinimumQuantity(2)`: the first argument became the receiver.
- `Constructed: O-102 x4`. The record's constructor, through `construct`.
- `Array: 2/null`. `newArray.apply(2)` creates an array of length 2. Element 0 is assigned afterwards; element 1 keeps the default, `null`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q01 {
    public static void main(String[] args) {
        Function<String, Integer> a = Integer::valueOf;
        Supplier<String> b = "kb-21"::toUpperCase;
        Function<String, String> c = String::trim;
        Function<String, StringBuilder> d = StringBuilder::new;
        BiFunction<String, String, String> e = String::concat;
        System.out.println(a.apply("7") + 1 + " " + b.get() + " " + c.apply(" x ") + d.apply("ab").reverse() + " "
                + e.apply("p", "q"));
    }
}
```

- [ ] A. `8 KB-21 xba pq`
- [ ] B. `71 KB-21 xba pq`
- [ ] C. `8 KB-21  x ba pq`
- [ ] D. `8 KB-21 xab pq`
- [ ] E. `8 KB-21 xba qp`

<details><summary>Show answer</summary>

A. `Integer::valueOf` gives the number 7, and 7 + 1 is 8 before any string is involved. The bound reference upper-cases its one string. `String::trim` removes the spaces around `x`. `StringBuilder::new` creates a builder with `ab`, which is reversed. `String::concat` calls `concat` on the first argument with the second: `pq`. B concatenates the 7 and the 1. C leaves the spaces. D forgets the `reverse()`. E takes the second argument as the receiver.

[Read more](#unbound-instance-references)
</details>

<br>

2. Choose three. Which lines do not compile? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q02 {
    public static void main(String[] args) {
        Function<String, Integer> a = String::length;
        Supplier<Integer> b = String::length;
        BiFunction<String, String, Boolean> c = String::equals;
        Function<String, String> d = String::concat;
        Function<Integer, String> e = Integer::toString;
        Supplier<List<String>> f = ArrayList::new;
        System.out.println("" + a + b + c + d + e + f);
    }
}
```

- [ ] A. `Function<String, Integer> a = String::length;`
- [ ] B. `Supplier<Integer> b = String::length;`
- [ ] C. `BiFunction<String, String, Boolean> c = String::equals;`
- [ ] D. `Function<String, String> d = String::concat;`
- [ ] E. `Function<Integer, String> e = Integer::toString;`
- [ ] F. `Supplier<List<String>> f = ArrayList::new;`

<details><summary>Show answer</summary>

B, D and E. `length()` is an instance method and needs a string to be called on; a `Supplier` has no parameter to provide it. `concat` needs a receiver and one argument, two values where a `Function` provides one. `Integer::toString` is ambiguous between the static `toString(int)` and the instance method `toString()`. A compiles: the parameter is the receiver. C compiles: the first string is the receiver and the second is the argument of `equals(Object)`. F compiles: the constructor without arguments, with the type argument taken from the target.

[Read more](#choosing-by-target-type)
</details>

<br>

3. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class Q03 {
    public static void main(String[] args) {
        List<String> items = new ArrayList<>(List.of("a"));
        Supplier<Integer> byReference = items::size;
        List<String> current = items;
        Supplier<Integer> byLambda = () -> current.size();
        items.add("b");
        items = new ArrayList<>(List.of("x", "y", "z", "w"));
        current.add("c");
        System.out.println(byReference.get() + " " + byLambda.get() + " " + items.size());
    }
}
```

- [ ] A. `3 3 4`
- [ ] B. `4 3 4`
- [ ] C. `1 3 4`
- [ ] D. `2 3 4`
- [ ] E. It does not compile, because `items` is assigned again after `items::size`.

<details><summary>Show answer</summary>

A. The reference took the first list out of `items` when it was created. That list gets `b` and, through `current`, `c`: three elements. `current` refers to the same list, so the lambda gives 3 as well. The variable `items` refers to a new list of four by the end, which the reference never sees. B lets the reference follow the variable. C and D freeze the content of the list, where only the choice of object is fixed. E is wrong: the rule of effective finality is for lambdas that capture a variable; the receiver of a bound reference is evaluated on the spot.

[Read more](#bound-instance-references)
</details>

<br>

4. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public class Q04 {
    public static void main(String[] args) {
        BiFunction<String, String, Integer> a = String::indexOf;
        BiFunction<String, String, Integer> b = String::compareTo;
        BiPredicate<String, String> c = String::contains;
        BiFunction<String, Integer, String> d = String::substring;
        System.out.println(a.apply("order", "d") + " " + a.apply("d", "order") + " " + b.apply("b", "a") + " "
                + c.test("kb", "kb-21") + " " + d.apply("kb-21", 3));
    }
}
```

- [ ] A. `2 -1 1 false 21`
- [ ] B. `-1 2 1 false 21`
- [ ] C. `2 -1 -1 false 21`
- [ ] D. `2 -1 1 true 21`
- [ ] E. `2 -1 1 false kb-`

<details><summary>Show answer</summary>

A. In each call the first argument is the receiver. `"order".indexOf("d")` is 2, and `"d".indexOf("order")` is -1. `"b".compareTo("a")` is positive, 1. `"kb".contains("kb-21")` is `false`: the short string does not contain the long one. `"kb-21".substring(3)` is `21`. B, C and D take the second argument as the receiver. E reads `substring(3)` as "the first three characters".

[Read more](#unbound-instance-references)
</details>

<br>

5. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q05 {
    static class Box {
        final String text;

        Box() {
            this("empty");
        }

        Box(String text) {
            this.text = text;
        }

        Box(String text, Integer times) {
            this.text = text.repeat(times);
        }

        Box(Object anything) {
            this.text = "object";
        }
    }

    public static void main(String[] args) {
        Supplier<Box> a = Box::new;
        Function<String, Box> b = Box::new;
        Function<Integer, Box> c = Box::new;
        BiFunction<String, Integer, Box> d = Box::new;
        System.out.println(a.get().text + " " + b.apply("kb").text + " " + c.apply(7).text + " "
                + d.apply("ab", 2).text);
    }
}
```

- [ ] A. `empty kb object abab`
- [ ] B. `empty kb 7 abab`
- [ ] C. `empty object object abab`
- [ ] D. `empty kb object ab2`
- [ ] E. It does not compile, because `Box::new` is ambiguous.

<details><summary>Show answer</summary>

A. Each target type supplies different arguments, and the constructor is chosen for them as for a `new` expression. No arguments: the first constructor, which passes `empty` on. A `String`: both `Box(String)` and `Box(Object)` could take it, and the more specific one wins. An `Integer`: only `Box(Object)` fits. A `String` and an `Integer`: the third constructor, which repeats the text. B invents a conversion from the number to text. C prefers `Object` for a `String`. D concatenates. E is wrong: overload resolution has a clear answer in each case.

[Read more](#constructor-references)
</details>

<br>

6. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.List;
import java.util.function.IntFunction;

public class Q06 {
    public static void main(String[] args) {
        IntFunction<int[]> numbers = int[]::new;
        IntFunction<String[]> texts = String[]::new;
        int[] made = numbers.apply(3);
        String[] empty = texts.apply(2);
        String[] copied = List.of("a", "b", "c").toArray(String[]::new);
        System.out.println(made.length + " " + made[0] + " " + empty[1] + " " + copied.length + copied[2]);
    }
}
```

- [ ] A. `3 0 null 3c`
- [ ] B. `3 3 null 3c`
- [ ] C. `0 0 null 3c`
- [ ] D. `3 0  3c`
- [ ] E. `3 0 null 0null`

<details><summary>Show answer</summary>

A. `int[]::new` with 3 creates an array of length 3 filled with zeros. `String[]::new` with 2 creates two `null` elements. `toArray(String[]::new)` gives an array with the three elements of the list. B takes the argument for the content. C takes it for a first element and leaves the array empty. D prints `null` as an empty string. E forgets that `toArray` fills the array.

[Read more](#constructor-references)
</details>

<br>

7. What is the result? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Supplier;

public class Q07 {
    public static void main(String[] args) {
        String text = null;
        Supplier<Integer> lambda = () -> text.length();
        System.out.println("one");
        Supplier<Integer> reference = text::length;
        System.out.println("two");
        System.out.println(lambda.get());
    }
}
```

- [ ] A. `one`, then a `NullPointerException`
- [ ] B. `one`, `two`, then a `NullPointerException`
- [ ] C. A `NullPointerException`, and nothing is printed
- [ ] D. `one`, `two`, `0`
- [ ] E. It does not compile.

<details><summary>Show answer</summary>

A. Creating the lambda does not touch `text`; `one` is printed. Creating the bound reference evaluates `text` at once, finds `null` and throws, before `two`. B treats the reference like the lambda. C treats the lambda like the reference. D invents a default. E is wrong: `text` is assigned once, and both lines are legal.

[Read more](#bound-instance-references)
</details>

<br>

8. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.Supplier;

public class Q08 {
    static class Report {
        String title() {
            return "report";
        }

        Supplier<String> viaThis() {
            return this::title;
        }
    }

    static class SalesReport extends Report {
        @Override
        String title() {
            return "sales";
        }

        Supplier<String> viaSuper() {
            return super::title;
        }
    }

    public static void main(String[] args) {
        SalesReport sales = new SalesReport();
        Report plain = new Report();
        Supplier<String> unboundLike = sales::title;
        System.out.println(sales.viaThis().get() + " " + sales.viaSuper().get() + " " + plain.viaThis().get() + " "
                + unboundLike.get());
    }
}
```

- [ ] A. `sales report report sales`
- [ ] B. `report report report sales`
- [ ] C. `sales sales report sales`
- [ ] D. `sales report sales sales`
- [ ] E. `report sales report report`

<details><summary>Show answer</summary>

A. `this::title` is an ordinary virtual call on the object: for the `SalesReport` it runs the overriding method, although `viaThis` is declared in `Report`. `super::title` calls the superclass version, as `super.title()` would. On a plain `Report`, `this::title` gives `report`. `sales::title` is again a virtual call on the sales object. B binds `this::title` to the class in which it is written. C ignores `super`. D and E mix up the objects.

[Read more](#bound-instance-references)
</details>

<br>

9. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Q09 {
    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("bb", "a", "ccc", "A", "B"));
        codes.sort(String::compareTo);
        String natural = String.join("", codes);
        codes.sort(String::compareToIgnoreCase);
        String ignoringCase = String.join("", codes);
        codes.sort(Comparator.comparing(String::length).reversed());
        System.out.println(natural + " " + ignoringCase + " " + String.join("", codes));
    }
}
```

- [ ] A. `ABabbccc AaBbbccc cccbbAaB`
- [ ] B. `ABabbccc AaBbbccc cccbbBaA`
- [ ] C. `aABbbccc AaBbbccc cccbbAaB`
- [ ] D. `ABabbccc aABbbccc cccbbaAB`
- [ ] E. `ABabbccc AaBbbccc AaBbbccc`

<details><summary>Show answer</summary>

A. `String::compareTo` as a comparator is the natural order: capitals first, so `A`, `B`, `a`, `bb`, `ccc`. `compareToIgnoreCase` calls `A` and `a` equal, and the sort is stable, so they keep their order: `A`, `a`, `B`, `bb`, `ccc`. Sorting by length, longest first, moves `ccc` and `bb` to the front and leaves the three strings of length 1 in the order they had. B reverses the equal elements too; `reversed()` reverses the comparison, and equal stays equal. C sorts small letters first. D puts `a` before `A`. E forgets the last sort.

[Read more](#unbound-instance-references)
</details>

<br>

10. What does this code print? (Objective: Working with Streams and Lambda expressions)

```java
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class Q10 {
    static String mark(String text) {
        return "<" + text + ">";
    }

    String mark(String text, String symbol) {
        return symbol + text + symbol;
    }

    public static void main(String[] args) {
        Function<String, Integer> one = Integer::parseInt;
        BiFunction<String, Integer, Integer> two = Integer::parseInt;
        BinaryOperator<Integer> three = Integer::sum;
        UnaryOperator<String> four = Q10::mark;
        BinaryOperator<String> five = new Q10()::mark;
        System.out.println(one.apply("11") + " " + two.apply("11", 2) + " " + three.apply(one.apply("11"), 1) + " "
                + four.apply("a") + " " + five.apply("a", "*"));
    }
}
```

- [ ] A. `11 3 12 <a> *a*`
- [ ] B. `11 11 12 <a> *a*`
- [ ] C. `11 3 111 <a> *a*`
- [ ] D. `11 3 12 <a> <a*>`
- [ ] E. It does not compile, because `mark` is both static and an instance method.

<details><summary>Show answer</summary>

A. With one parameter, `Integer::parseInt` is `parseInt(String)`: 11. With two, it is `parseInt(String, int)`: `11` read as a binary number is 3. `Integer::sum` adds 11 and 1. `Q10::mark` as a `UnaryOperator<String>` can only be the static method with one parameter. `new Q10()::mark` as a `BinaryOperator<String>` is the instance method with two, on that object. B ignores the radix. C concatenates. D calls the static method for both. E is wrong: the two methods differ in their parameter lists, and each target fits only one.

[Read more](#choosing-by-target-type)
</details>

## Practice Lab

Write `ImportDesk.java` in a folder of your own: one class with a field, a constructor, an instance method, a generic static method, a `main` method and a nested record. In `main`, every functional interface is to be given a method reference, except where a step says otherwise.

1. The record `Order` has an id and a quantity. It has a static method `parse(String row)` for rows of the form `O-1:2`, an instance method `atLeast(int minimum)` and an instance method `summary()` that returns `O-1 x2`.
2. `ImportDesk` has a field `source`, set by its constructor, and a method `label(String text)` that returns `[<source>] <text>`.
3. Write `static <T, R> List<R> convert(List<T> items, Function<T, R> converter)`, which returns a new `ArrayList` with the converted items.
4. In `main`, declare seven variables: a `Function` for `parse`; a `BiFunction` for the constructor of `Order`; a `Function` for `summary`; a `BiPredicate` for `atLeast`; a `Function` for `label` on a desk with the source `IMPORT`; a `Supplier` for a new list of strings; an `IntFunction` for a new array of orders. Before you write each one, say which of the four kinds it is.
5. Convert the rows `O-1:2`, `O-2:5` and `O-3:1` into orders. Add a fourth order, `O-4` with quantity 7, through the `BiFunction`. Print the list of summaries, made with `convert`.
6. Get a new list from the `Supplier` and a `Consumer<String>` that adds to it. For each order with a quantity of at least 3, hand the labelled summary to the consumer; build "summary, then label" with `andThen`. Print the list.
7. Copy the orders into an array with `toArray` and your `IntFunction`.
8. Sort the list by quantity, largest first. Here a lambda is needed; say why no method reference will do.
9. Print the length of the array, the id of its first element, the id of the first element of the sorted list, and element 1 of a new array of length 2 from your `IntFunction`.
10. Write down the three lines you expect before you run it with `java ImportDesk.java`. Then change the type of the first variable to `Supplier<Order>` and read the compiler's message.

Try it before you open the model solution in [`solution/ImportDesk.java`](solution/ImportDesk.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 28](../28-stream-pipelines/unit-28.md) puts lambdas and method references to work: a stream takes the elements of a collection through a chain of steps, and each step is given its behaviour as a function.
