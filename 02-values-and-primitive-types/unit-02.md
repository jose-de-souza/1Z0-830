[Index](../README.md) | Previous: [01 A Tour of the Java Language](../01-a-tour-of-the-java-language/unit-01.md) | Next: [03 Strings, Text Blocks, and Wrappers](../03-strings-text-blocks-and-wrappers/unit-03.md)

# Values and Primitive Types

| | |
| --- | --- |
| Exam objective | Handling Date, Time, Text, Numeric and Boolean Values: primitives, arithmetic and boolean expressions, conversions and casting. Local variable type inference (`var`) belongs to Using Object-Oriented Concepts in Java. |
| Prerequisites | [Unit 00](../00-installing-java/unit-00.md) (a working JDK 21) and [Unit 01](../01-a-tour-of-the-java-language/unit-01.md) (compiling and running one file). |
| Study time | About 3 hours: 1 hour of reading, 1 hour for the quiz, 1 hour for the lab. |

## Goal

After this unit you can say, for any literal, variable or arithmetic expression, which type it has and which value it produces. You can decide whether an assignment compiles, whether it needs a cast, and what a cast does to a value that does not fit. You can predict the result of increments, compound assignments, integer division, overflow and short-circuit conditions. These are the rules the exam hides inside short snippets, usually several at once.

## First Mental Model

Think of a variable as a labelled box of a fixed size. The label says what kind of thing the box holds: a whole number, a number with a fraction, one character, or a yes/no answer. The size never changes after the box is made.

Three things can happen when you move a value from one box to another:

1. The new box is bigger. The value always fits, so Java moves it without asking.
2. The new box is smaller. The value may not fit, so Java refuses unless you say "I accept the loss" in writing. That written permission is a cast.
3. Two boxes of different sizes meet in a calculation. Java first copies both values into boxes of the same, larger size, and only then calculates.

The third case is the one that surprises people. The calculation finishes before Java looks at where the result will be stored. A result that was already damaged in a small box stays damaged, however big the box it lands in.

## Vocabulary

| Term | Meaning |
| --- | --- |
| primitive type | One of Java's eight built-in value types: `byte`, `short`, `int`, `long`, `float`, `double`, `char`, `boolean`. |
| reference type | Any other type. Its variable holds a reference to an object, or `null`. |
| literal | A value written directly in the source, such as `8`, `12_999L`, `0.85`, `'A'` or `true`. |
| expression | Code that Java evaluates to produce one value. |
| operand | A value that an operator works on. In `7 / 2`, the operands are `7` and `2`. |
| widening | A conversion to a type with a larger range. Automatic. |
| narrowing | A conversion to a type with a smaller range. Needs a cast. |
| cast | A type in parentheses before a value, such as `(byte) 130`, that forces a conversion. |
| promotion | The widening Java applies to operands before a calculation. |
| overflow | A result too large for its type. Whole-number types wrap around silently. |
| short-circuit | Skipping the right operand of `&&` or `\|\|` when the left one already decides the result. |
| `var` | A word that asks the compiler to work out the type of a local variable from its initial value. |

## Run This Unit

Open a terminal in this folder. The unit's main example is a small storefront in three files: `Product` holds the facts of one product, `InventoryCalculator` calculates with them, and `StorefrontApplication` creates a product and prints the results.

```sh
javac --release 21 -Xlint:all -Werror Product.java InventoryCalculator.java StorefrontApplication.java
java StorefrontApplication
```

Expected output:

```text
Mechanical keyboard inventory value: 103992 cents
Can fulfill 2: true
Shipment weight: 1.7 kg
```

The three flags are the same in every unit of this course. `--release 21` compiles against Java 21 exactly. `-Xlint:all` turns on every compiler warning. `-Werror` makes a warning stop the build, so nothing questionable passes unnoticed.

`Product` is declared with the word `record`, a short way to declare a class that only carries data. Records are taught in [Unit 17](../17-records-sealed-and-patterns/unit-17.md). Here you only need to know that `product.stockQuantity()` returns the stock quantity that was passed in when the product was created.

Each rule below has its own small file in this folder, with its command and its output next to the rule.

## A Literal Decides Its Type

**Rule: the way a literal is written fixes its type before anything else happens.**

A whole number without a suffix is an `int`. With `L` it is a `long`. A number with a decimal point or an exponent is a `double`. With `F` it is a `float`. Single quotes make a `char`, and `true` and `false` are the only two `boolean` values.

```java
int stock = 8;
long priceInCents = 12_999L;
double weight = 0.85;
float ratio = 0.85F;
char aisle = 'A';
boolean active = true;
```

Whole numbers can be written in four number systems. A `0b` prefix means binary, a `0x` prefix means hexadecimal, and a leading `0` alone means octal. The last one is easy to miss: `012` is ten, not twelve.

```java
int binary = 0b1010;
int octal = 012;
int hexadecimal = 0xA;
```

Underscores may be placed between digits to make a long number readable. They change nothing in the value and never appear in the output. An underscore must have a digit on both sides: `1_000_000` and `0xCA_FE` compile, while `_100`, `100_`, `0x_FF`, `1_.5` and `1_000_L` do not.

```sh
javac --release 21 -Xlint:all -Werror Literals.java
java Literals
```

Expected output:

```text
int 8, long 12999, double 0.85, float 0.85, char A, boolean true
0b1010, 012 and 0xA are 10, 10 and 10
1_000_000 prints as 1000000
'A' + 1 is the int 66
(char) ('A' + 1) is the char B
```

The last two lines show that a `char` is a number underneath. `'A'` is stored as 65. The section on [promotion](#arithmetic-promotes-before-it-calculates) explains why `'A' + 1` is an `int`.

## The Eight Primitive Types

**Rule: each primitive type has a fixed size and a fixed range, the same on every computer.**

| Type | Size | Range | Storefront use |
| --- | ---: | --- | --- |
| `byte` | 8 bits | -128 to 127 | Raw file and network data. |
| `short` | 16 bits | -32,768 to 32,767 | Rare in ordinary code. |
| `int` | 32 bits | about -2.1 billion to 2.1 billion | Stock and requested quantities. |
| `long` | 64 bits | about -9.2 quintillion to 9.2 quintillion | Money in cents, large counts. |
| `float` | 32 bits | about 7 significant digits | Rare in business code. |
| `double` | 64 bits | about 15 significant digits | Shipping weight. |
| `char` | 16 bits | 0 to 65,535 | One character, here an aisle code. |
| `boolean` | not specified | `true` or `false` | Active or inactive. |

Three facts from this table come up in exam questions. `char` is the only whole-number type without negative values. `boolean` is not a number: Java never converts between `boolean` and any numeric type, with or without a cast, so `if (stock)` does not compile when `stock` is an `int`. And `String` is not in the table. It is a reference type, taught in Unit 03.

## Widening Is Automatic, Narrowing Needs a Cast

**Rule: Java converts to a larger type by itself and to a smaller type only with a cast.**

The widening direction is `byte` → `short` → `int` → `long` → `float` → `double`, and `char` → `int`. An assignment along an arrow compiles without a cast.

```java
int quantity = 8;
long widened = quantity;
```

Widening always keeps the size of the number, but not always every digit. A `float` has only about 7 significant digits, so a large `int` loses its last digits on the way:

```java
int exact = 16_777_217;
float rounded = exact;
```

Against the arrows, the compiler demands a cast. A cast between whole-number types keeps the low bits and throws the rest away, which can change the value completely. A cast from a floating-point type to a whole-number type cuts off the fraction; it does not round.

```java
int large = 130;
byte narrowed = (byte) large;

double price = 3.99;
int truncated = (int) price;
```

There is one exception that makes everyday code pleasant. A constant `int` expression may be assigned to a `byte`, `short` or `char` without a cast when the compiler can see that the value fits. A constant is a literal, a `final` variable initialised with a constant, or a calculation made only of those.

```java
byte fits = 100;
```

`byte fits = 128;` does not compile, because 128 is outside the range of `byte`. `byte fits = quantity;` does not compile either, even when `quantity` holds 8, because an ordinary variable is not a constant.

```sh
javac --release 21 -Xlint:all -Werror Conversions.java
java Conversions
```

Expected output:

```text
int 8 widened to long: 8
int 16777217 widened to float: 1.6777216E7
(byte) 130: -126
(int) 3.99: 3
byte fits = 100 compiles: 100
available += 30 on a byte holding 100: -126
```

Why is `(byte) 130` equal to -126? A `byte` counts from -128 to 127. Going past 127 continues at -128, so 128 becomes -128, 129 becomes -127 and 130 becomes -126. A quick way to get the answer is to subtract 256: 130 - 256 = -126.

## Arithmetic Promotes Before It Calculates

**Rule: before an arithmetic operator calculates, Java brings both operands to one type, and that type is never smaller than `int`.**

The steps are always the same:

1. If either operand is a `double`, the other becomes a `double`.
2. Otherwise, if either is a `float`, the other becomes a `float`.
3. Otherwise, if either is a `long`, the other becomes a `long`.
4. Otherwise, both become `int`. This includes `byte`, `short` and `char` operands.

The result has the type the operands were brought to. The variable that receives the result plays no part.

`InventoryCalculator` uses step 3 and step 1:

```java
public static long stockValueInCents(Product product) {
    return product.unitPriceInCents() * product.stockQuantity();
}

public static double shipmentWeightInKilograms(Product product, int requestedQuantity) {
    return product.shippingWeightInKilograms() * requestedQuantity;
}
```

The price is a `long` and the stock quantity an `int`, so the quantity is promoted to `long` and the multiplication is done in `long`. The weight is a `double`, so the quantity is promoted to `double`.

Step 4 explains two results that look wrong at first. Two `byte` values added together give an `int`, so the sum cannot be stored in a `byte` without a cast. And `'A' + 1` is the `int` 66, not the character `B`.

The same rule decides the result of a division. With two whole-number operands, Java does whole-number division and drops the fraction. As soon as one operand is a floating-point value, the division keeps the fraction.

```java
System.out.println("7 / 2 = " + (7 / 2));
System.out.println("7 / 2.0 = " + (7 / 2.0));
System.out.println("-7 % 2 = " + (-7 % 2));
```

The `%` operator gives the remainder of a division. Its sign is the sign of the left operand, so `-7 % 2` is -1.

Promotion is also why overflow can hide. In the first line below, both operands are `int`, the multiplication is done in `int`, and the result wraps around before it is widened to `long`:

```java
long wrong = 12_999 * 200_000;
long right = 12_999L * 200_000;
```

```sh
javac --release 21 -Xlint:all -Werror Expressions.java
java Expressions
```

Expected output:

```text
7 / 2 = 3
7 / 2.0 = 3.5
-7 % 2 = -1
before = 5, after = 7, count = 7
12_999 * 200_000 as int: -1695167296
12_999L * 200_000 as long: 2599800000
&& evaluated the right side 0 times: false
& evaluated the right side 1 time: false
```

Unit 04 gives the complete list of operators, and Unit 05 the order in which they are applied.

## Increment and Compound Assignment

**Rule: `count++` gives the old value and then adds one; `++count` adds one and then gives the new value.**

Both forms change the variable. They differ only in the value the expression itself produces.

```java
int count = 5;
int before = count++;
int after = ++count;
```

After the second line, `before` is 5 and `count` is 6. After the third line, `count` is 7 and `after` is 7. The decrement forms `count--` and `--count` work the same way.

**Rule: a compound assignment such as `+=` contains a hidden cast to the type of the variable on the left.**

`available += 30` means `available = (byte) (available + 30)` when `available` is a `byte`. That is why it compiles where `available = available + 30` does not, and also why it can overflow without any warning:

```java
byte available = 100;
available += 30;
```

The value is now -126, as the last line of the `Conversions` output shows. The same hidden cast applies to `-=`, `*=`, `/=` and `%=`.

*Since Java 20,* `-Xlint:all` warns about a hidden cast that can lose data when the right side is not a constant: `[lossy-conversions] implicit cast from int to byte in compound assignment is possibly lossy`. It is a warning, not an error: the code is still legal Java. `RestockTrace.java` contains such a line on purpose and switches the warning off with `@SuppressWarnings("lossy-conversions")`.

## Overflow and Division by Zero

**Rule: whole-number arithmetic never reports an overflow, and only whole-number division by zero throws an exception.**

`BoundaryCases.java` collects the edge cases:

```sh
javac --release 21 -Xlint:all -Werror BoundaryCases.java
java BoundaryCases
```

Expected output:

```text
Integer.MAX_VALUE + 1 = -2147483648
(byte) 130 = -126
1.0 / 0.0 = Infinity
0.0 / 0.0 = NaN
1 / 0 compiled, then threw ArithmeticException: / by zero
1 / zero compiled, then threw ArithmeticException: / by zero
var message = "Java " + 21 holds the String Java 21
```

Read the output in three groups.

Whole-number overflow wraps around. One more than the largest `int` is the smallest `int`. No exception is thrown and no warning is printed.

Floating-point division by zero does not fail. It produces `Infinity`, `-Infinity` or `NaN`, which stands for "not a number". `NaN` has one strange property: it is not equal to anything, not even to itself.

Whole-number division by zero throws `ArithmeticException` when the program runs. This is true for `1 / zero` and also for the literal `1 / 0`. The expression `1 / 0` is legal Java, so it is not a compile error. The compiler only gives the warning `[divzero]` under `-Xlint:all`, and it is the `-Werror` flag, not the language, that would stop the build. `BoundaryCases.java` switches that one warning off with `@SuppressWarnings("divzero")` so it can show what the language does. The exam asks about the language: `1 / 0` compiles and throws.

## Boolean Operators and Short-Circuiting

**Rule: `&&` and `||` evaluate the right operand only when the left one has not already decided the result; `&` and `|` always evaluate both.**

With `&&`, a `false` on the left makes the whole condition `false`, so the right side is skipped. With `||`, a `true` on the left makes the whole condition `true`, so the right side is skipped. `InventoryCalculator` uses this to check the cheapest condition first:

```java
public static boolean canFulfill(Product product, int requestedQuantity) {
    return product.active()
            && requestedQuantity > 0
            && product.stockQuantity() >= requestedQuantity;
}
```

Skipping matters as soon as the right side does something: calls a method, changes a variable, or could throw an exception. `Expressions.java` counts how often the right side runs:

```java
boolean active = false;
boolean shortCircuit = active && inStock();
boolean both = active & inStock();
```

The `Expressions` output above shows that `&&` called `inStock()` zero times and `&` called it once. There is a third operator, `^`, which is `true` when exactly one of its operands is `true`. It always evaluates both sides, because it cannot know the answer from one.

The comparison operators `<`, `<=`, `>`, `>=`, `==` and `!=` produce a `boolean`. For primitive values, `==` compares the values. For references, it compares whether both refer to the same object, which Unit 03 takes up with `String`.

## Local Type Inference with `var`

*Since Java 10.*

**Rule: `var` lets the compiler choose the type of a local variable from its initial value, once and for good.**

```java
var message = "Java " + 21;
String text = message;
```

`message` is a `String`, exactly as if `String` had been written. `var` does not make a variable flexible. After `var count = 1;`, the variable `count` is an `int` forever, and `count = 1L;` does not compile.

Because the type comes from the initial value, the compiler rejects every case in which that value does not name one complete type:

| Does not compile | Reason |
| --- | --- |
| `var count;` | No initial value. |
| `var supplier = null;` | `null` has no type of its own. |
| `var pair = {1, 2};` | An array initialiser needs a stated type. `var pair = new int[] {1, 2};` compiles. |
| `var a = 1, b = 2;` | Only one variable per `var` declaration. |
| A field, a method parameter or a return type declared with `var` | `var` is for local variables only. |

The type that `var` picks follows the rules of this unit. `var price = 12_999L;` is a `long`, `var half = 3 / 2;` is an `int` holding 1, and `var letter = 'A' + 1;` is an `int`, because the addition was promoted.

Unit 08 returns to `var` together with scope.

## Why Money Is a `long`

**Rule: `float` and `double` store most decimal fractions only approximately, so they are the wrong types for money.**

A `double` stores a number in binary. One tenth cannot be written exactly in binary, just as one third cannot be written exactly in decimal. The small errors show up as soon as you compare:

```java
double first = 0.1;
double second = 0.2;
System.out.println(first + second == 0.3);
System.out.println(first + second);
```

This prints `false` and `0.30000000000000004`. The storefront therefore keeps prices as a `long` number of cents, where every amount is exact. A `double` is acceptable for the shipping weight, where a difference in the fifteenth digit does not matter. Unit 05 comes back to money with `BigDecimal`, for amounts that need more than whole cents.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: the sum of two bytes is an `int`.**

```java
byte stock = 10;
byte incoming = 20;
byte total = stock + incoming;
```

```text
error: incompatible types: possible lossy conversion from int to byte
```

Fix: `int total = stock + incoming;` prints `30`. Both operands were promoted to `int` before the addition, so the result needs an `int`.

**Trap 2: the multiplication overflows before the result is widened.**

```java
long stockValue = 12_999 * 200_000;
```

It compiles and prints `-1695167296`. Fix: `long stockValue = 12_999L * 200_000;` prints `2599800000`. One `long` operand is enough to make the whole multiplication a `long` multiplication.

**Trap 3: a leading zero means octal.**

```java
int shelf = 08;
```

```text
error: ';' expected
```

Octal has only the digits 0 to 7. The compiler reads `0` as a complete number and then does not know what to do with the `8`. Fix: write `8`. Remember also that `012` compiles and is ten.

**Trap 4: assigning a post-increment back to the same variable.**

```java
int stock = 5;
stock = stock++;
```

`stock` is still 5. The expression `stock++` produces the old value 5, then raises `stock` to 6, and then the assignment writes the 5 back. Fix: write `stock++;` alone, which leaves 6.

**Trap 5: only whole-number division by zero throws.**

```java
int boxes = 0;
System.out.println(10.0 / boxes);
System.out.println(10 / boxes);
```

The first line prints `Infinity`, because `boxes` was promoted to `double`. The second throws `java.lang.ArithmeticException: / by zero`. Fix: test for zero before dividing, as in `int perBox = boxes == 0 ? 0 : 10 / boxes;`.

**Trap 6: `var` cannot learn a type from `null`.**

```java
var supplier = null;
```

```text
error: cannot infer type for local variable supplier
```

Fix: state the type, `String supplier = null;`.

**Trap 7: `aisle + 1` is an `int`, but `aisle += 1` is allowed.**

```java
char aisle = 'A';
aisle = aisle + 1;
```

```text
error: incompatible types: possible lossy conversion from int to char
```

Fix: `aisle += 1;` or `aisle++;`, which both contain the hidden cast and leave `B`.

**Trap 8: comparing floating-point results with `==`.**

```java
double first = 0.1;
double second = 0.2;
System.out.println(first + second == 0.3);
System.out.println(first + second);
```

```text
false
0.30000000000000004
```

Fix: calculate in whole cents with `long`, where `10 + 20 == 30` is `true`.

## Worked Trace

`RestockTrace.java` puts most of this unit's rules into one short method. Predict the four output lines before you read on.

```java
int stock = 8;
int sold = 3;
long priceInCents = 12_999L;
byte shelf = 120;

stock -= sold++;
int pairs = stock / 2;
int single = stock % 2;
long value = priceInCents * stock;
shelf += stock + sold;
boolean reorder = stock < 6 && ++sold > 4;
```

| Line | What happens | `stock` | `sold` | Result |
| --- | --- | ---: | ---: | --- |
| `stock -= sold++;` | `sold++` gives the old value 3, then `sold` becomes 4. 8 - 3 is 5. | 5 | 4 | |
| `int pairs = stock / 2;` | Whole-number division, the fraction is dropped. | 5 | 4 | `pairs` 2 |
| `int single = stock % 2;` | The remainder of 5 divided by 2. | 5 | 4 | `single` 1 |
| `long value = priceInCents * stock;` | `stock` is promoted to `long`. 12,999 × 5. | 5 | 4 | `value` 64995 |
| `shelf += stock + sold;` | 5 + 4 is 9. 120 + 9 is 129 as an `int`. The hidden cast to `byte` gives 129 - 256. | 5 | 4 | `shelf` -127 |
| `boolean reorder = stock < 6 && ++sold > 4;` | 5 < 6 is `true`, so the right side runs. `++sold` makes `sold` 5 and gives 5. 5 > 4 is `true`. | 5 | 5 | `reorder` true |

```sh
javac --release 21 -Xlint:all -Werror RestockTrace.java
java RestockTrace
```

Expected output:

```text
stock 5, sold 5
pairs 2, single 1
value 64995, shelf -127
reorder true
```

If `stock` had been 6 or more, the right side of `&&` would have been skipped and `sold` would have stayed 4. The method for every question of this kind is the one used in the table: one line at a time, write the type of each operand, promote, calculate, and note every variable that changed.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q02.java`.

1. Choose three. Which lines do not compile? (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q01 {
    public static void main(String[] args) {
        var count = 10;
        var names = new String[] {"Ada"};
        var empty = null;
        var ratio = 4 / 2.0;
        var pair = {1, 2};
        count = 10L;
        ratio = count;
        System.out.println(count + names.length + ratio);
    }
}
```

- [ ] A. `var names = new String[] {"Ada"};`
- [ ] B. `var empty = null;`
- [ ] C. `var ratio = 4 / 2.0;`
- [ ] D. `var pair = {1, 2};`
- [ ] E. `count = 10L;`
- [ ] F. `ratio = count;`

<details><summary>Show answer</summary>

B, D and E. B fails because `null` gives the compiler no type. D fails because an array initialiser without `new int[]` has no type either. E fails because `count` was fixed as an `int` and a `long` does not fit into an `int` without a cast. A compiles: the array creation names the type `String[]`. C compiles: `4 / 2.0` is a `double`. F compiles: `ratio` is a `double`, and an `int` widens to `double`.

[Read more](#local-type-inference-with-var)
</details>

<br>

2. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q02 {
    public static void main(String[] args) {
        int items = 7;
        int boxes = 2;
        double a = items / boxes;
        double b = items / (double) boxes;
        double c = (double) (items / boxes);
        int d = items % boxes;
        int e = -items % boxes;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
```

- [ ] A. `3.5 3.5 3.5 1 -1`
- [ ] B. `3.0 3.5 3.0 1 -1`
- [ ] C. `3.0 3.5 3.0 1 1`
- [ ] D. `3 3.5 3 1 -1`
- [ ] E. It does not compile.

<details><summary>Show answer</summary>

B. For `a`, both operands are `int`, so the division gives 3, and only then is 3 widened to `3.0`. For `b`, the cast turns one operand into a `double` first, so the division keeps the fraction. For `c`, the parentheses make the `int` division happen first, and the cast arrives too late. A is wrong because the target type `double` does not change how `items / boxes` is calculated. C is wrong because the remainder takes the sign of the left operand, -7. D is wrong because a `double` always prints with a decimal point. E is wrong because an `int` result may be assigned to a `double`.

[Read more](#arithmetic-promotes-before-it-calculates)
</details>

<br>

3. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q03 {
    public static void main(String[] args) {
        int stock = 5;
        int sold = stock++ + ++stock;
        stock = stock--;
        int left = stock-- - --stock;
        System.out.println(sold + " " + stock + " " + left);
    }
}
```

- [ ] A. `11 5 2`
- [ ] B. `12 5 2`
- [ ] C. `12 4 2`
- [ ] D. `12 5 0`

<details><summary>Show answer</summary>

B. In the second line, `stock++` gives 5 and makes `stock` 6; `++stock` makes it 7 and gives 7; 5 + 7 is 12. The third line changes nothing: `stock--` gives 7, lowers `stock` to 6, and the assignment writes the 7 back. In the fourth line, `stock--` gives 7 and makes `stock` 6; `--stock` makes it 5 and gives 5; 7 - 5 is 2. A is wrong because `++stock` sees the 6 that `stock++` left behind and gives 7, not 6. C is wrong because `stock = stock--` leaves `stock` unchanged. D is wrong because the two operands of the subtraction are 7 and 5, not twice the same value.

[Read more](#increment-and-compound-assignment)
</details>

<br>

4. What is the result? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q04 {
    public static void main(String[] args) {
        byte level = 120;
        level += 10;
        char aisle = 'A';
        aisle += 2;
        short step = 3;
        step *= 2.5;
        System.out.println(level + " " + aisle + " " + (aisle + 1) + " " + (char) (aisle + 1) + " " + step);
    }
}
```

- [ ] A. It does not compile, because 130 does not fit into a `byte`.
- [ ] B. It does not compile, because a `short` cannot be multiplied by 2.5.
- [ ] C. `130 C D D 7`
- [ ] D. `-126 C 68 D 7`
- [ ] E. `-126 C 68 D 7.5`

<details><summary>Show answer</summary>

D. Every compound assignment casts its result to the type of the variable on the left. `level += 10` is `(byte) 130`, which is -126. `aisle += 2` is `(char) 67`, the letter `C`. `step *= 2.5` calculates 7.5 as a `double` and casts it to `short`, which cuts off the fraction and leaves 7. `aisle + 1` is an `int`, so it prints 68, and the cast to `char` prints `D`. A and B are wrong because the hidden cast makes both lines compile. C is wrong because a `byte` cannot hold 130 and `aisle + 1` is not a `char`. E is wrong because `step` is a `short` and has no fraction.

[Read more](#increment-and-compound-assignment)
</details>

<br>

5. Choose two. Which declarations compile? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q05 {
    public static void main(String[] args) {
        final int limit = 100;
        int base = 100;
        byte a = limit;
        byte b = base;
        byte c = 127 + 0;
        byte d = 128;
        char e = -1;
        float f = 1.5;
        long g = 1.0F;
        System.out.println(a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `byte a = limit;`
- [ ] B. `byte b = base;`
- [ ] C. `byte c = 127 + 0;`
- [ ] D. `byte d = 128;`
- [ ] E. `char e = -1;`
- [ ] F. `float f = 1.5;`
- [ ] G. `long g = 1.0F;`

<details><summary>Show answer</summary>

A and C. A constant `int` expression may be assigned to a `byte` when its value fits. `limit` is `final` and initialised with a literal, so it is a constant with the value 100. `127 + 0` is a constant with the value 127. B fails because `base` is not `final`, so the compiler treats it as any `int`. D fails because 128 is outside the range of `byte`. E fails because a `char` has no negative values. F fails because `1.5` is a `double`, and `double` to `float` is narrowing. G fails because `float` to `long` is narrowing: the fraction would be lost.

[Read more](#widening-is-automatic-narrowing-needs-a-cast)
</details>

<br>

6. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q06 {
    private static int calls;

    public static void main(String[] args) {
        boolean a = check(false) && check(true);
        boolean b = check(true) || check(false);
        boolean c = check(false) & check(true);
        boolean d = check(true) | check(false);
        boolean e = check(true) ^ check(true);
        System.out.println(calls + " " + a + " " + b + " " + c + " " + d + " " + e);
    }

    private static boolean check(boolean result) {
        calls++;
        return result;
    }
}
```

- [ ] A. `8 false true false true false`
- [ ] B. `6 false true false true false`
- [ ] C. `10 false true false true false`
- [ ] D. `8 false true false true true`

<details><summary>Show answer</summary>

A. `&&` stops after its `false` left side: 1 call. `||` stops after its `true` left side: 1 call. `&`, `|` and `^` always evaluate both sides: 2 calls each. That is 1 + 1 + 2 + 2 + 2 = 8. `true ^ true` is `false`, because `^` is `true` only when the two sides differ. B is wrong because it treats `&` and `|` as short-circuit operators. C is wrong because it lets `&&` and `||` evaluate both sides. D is wrong about `^`.

[Read more](#boolean-operators-and-short-circuiting)
</details>

<br>

7. What does this code print, line by line? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q07 {
    public static void main(String[] args) {
        int big = Integer.MAX_VALUE;
        long a = big + 1;
        long b = big + 1L;
        int c = (int) 3.99 + (int) -3.99;
        int d = (char) -1;
        byte e = (byte) 200;
        System.out.println(a);
        System.out.println(b);
        System.out.println(c + " " + d + " " + e);
    }
}
```

- [ ] A. `2147483648`, then `2147483648`, then `0 65535 -56`
- [ ] B. `-2147483648`, then `2147483648`, then `0 65535 -56`
- [ ] C. `-2147483648`, then `2147483648`, then `1 -1 -56`
- [ ] D. `-2147483648`, then `2147483648`, then `0 65535 127`
- [ ] E. It does not compile, because -1 cannot be cast to `char`.

<details><summary>Show answer</summary>

B. `big + 1` is an `int` addition that wraps around to the smallest `int` before it is widened. `big + 1L` is a `long` addition and does not overflow. A cast to `int` cuts off the fraction towards zero, so the two casts give 3 and -3. `(char) -1` keeps the low 16 bits, which are all ones: 65535. `(byte) 200` is 200 - 256 = -56. A is wrong because the `long` target does not rescue the `int` addition. C is wrong because casts do not round and a `char` is never negative. D is wrong because a cast does not stop at the largest value of the type. E is wrong because a cast makes the narrowing legal; only the assignment `char e = -1;` without a cast is rejected.

[Read more](#widening-is-automatic-narrowing-needs-a-cast)
</details>

<br>

8. What is the result? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q08 {
    public static void main(String[] args) {
        int stock = 0;
        double a = 5.0 / stock;
        double b = 0.0 / stock;
        System.out.println(a);
        System.out.println(b == b);
        System.out.println(5 % stock);
        System.out.println("done");
    }
}
```

- [ ] A. `Infinity`, then `true`, then an `ArithmeticException`
- [ ] B. `Infinity`, then `false`, then an `ArithmeticException`
- [ ] C. An `ArithmeticException`, and nothing is printed
- [ ] D. `Infinity`, then `false`, then `NaN`, then `done`
- [ ] E. `Infinity`, then `false`, then `0`, then `done`

<details><summary>Show answer</summary>

B. In the two divisions, `stock` is promoted to `double`, and floating-point division by zero does not throw: it gives `Infinity` and `NaN`. `NaN` is not equal to itself, so `b == b` is `false`. `5 % stock` has two `int` operands, and the remainder of a whole-number division by zero throws `ArithmeticException`, like the division itself. `done` is never printed. A is wrong about `NaN`. C is wrong because the first two divisions are floating-point divisions. D and E are wrong because `%` with `int` operands is whole-number arithmetic.

[Read more](#overflow-and-division-by-zero)
</details>

<br>

9. Choose two. Which lines do not compile? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q09 {
    public static void main(String[] args) {
        int a = 0b1010_1010;
        int b = 0xCA_FE;
        int c = 1_000__000;
        long d = 1_000L;
        double e = 1e3;
        float f = 1e3;
        char g = 65;
        boolean h = 1;
        int i = 'A' * 2;
        System.out.println(a + b + c + d + e + f + g + i);
        System.out.println(h);
    }
}
```

- [ ] A. `int c = 1_000__000;`
- [ ] B. `double e = 1e3;`
- [ ] C. `float f = 1e3;`
- [ ] D. `char g = 65;`
- [ ] E. `boolean h = 1;`
- [ ] F. `int i = 'A' * 2;`

<details><summary>Show answer</summary>

C and E. `1e3` is a `double` literal (1000.0), and a `double` does not fit into a `float` without a cast or the suffix `F`. A number is never converted to a `boolean`. A compiles: several underscores in a row are allowed between digits. B compiles: an exponent makes a `double`. D compiles: 65 is a constant that fits into a `char`. F compiles: `'A'` is promoted to the `int` 65, and the result 130 is an `int`.

[Read more](#a-literal-decides-its-type)
</details>

<br>

10. What does this code print? The six `type` methods are overloads, taught in Unit 09: the compiler calls the one whose parameter type matches the type of the argument. (Objective: Using Object-Oriented Concepts in Java)

```java
public class Q10 {
    public static void main(String[] args) {
        var price = 12_999L;
        var quantity = 3;
        var total = price * quantity;
        var half = quantity / 2;
        var average = quantity / 2F;
        var letter = 'A' + quantity;
        var label = "" + 'A' + quantity;
        System.out.println(type(total) + " " + type(half) + " " + type(average)
                + " " + type(letter) + " " + type(label));
        System.out.println(half + " " + average + " " + letter + " " + label);
    }

    private static String type(int value) { return "int"; }
    private static String type(long value) { return "long"; }
    private static String type(float value) { return "float"; }
    private static String type(double value) { return "double"; }
    private static String type(char value) { return "char"; }
    private static String type(String value) { return "String"; }
}
```

- [ ] A. `long int float int String`, then `1 1.5 68 A3`
- [ ] B. `long int double int String`, then `1 1.5 68 A3`
- [ ] C. `long int float char String`, then `1 1.5 D A3`
- [ ] D. `long double float int String`, then `1.5 1.5 68 A3`
- [ ] E. `long int float int String`, then `1 1.5 68 68`

<details><summary>Show answer</summary>

A. `var` takes the type of the initial value, and that type follows the promotion rules. `long * int` is a `long`. `int / int` is an `int`, here 1. `int / float` is a `float`, here 1.5. `char + int` is an `int`, here 65 + 3 = 68. An expression that starts with a `String` stays a `String`: `"" + 'A'` is `"A"`, and adding 3 gives `"A3"`. B is wrong because `2F` is a `float`, not a `double`. C is wrong because arithmetic on a `char` gives an `int`. D is wrong because dividing two `int` values never gives a fraction. E is wrong because the `+` operations are applied from left to right, and the first one already produces a `String`.

[Read more](#arithmetic-promotes-before-it-calculates)
</details>

## Practice Lab

Write `ReorderCalculator.java` in this folder: one class with a `main` method that works out how many units of a product must be ordered to reach a target stock level, and what the order costs.

1. Write a method `static int unitsToOrder(int currentStock, int targetStock)`. It returns the number of missing units, and 0 when the target is at or below the current stock, or negative.
2. Write a method `static long orderValueInCents(int units, long priceInCents)`. The multiplication must be done in `long`.
3. In `main`, use a current stock of 8 and a price of `12_999L` cents. Print one line for each of the targets 5, 8, 20, -1 and 200,000 in this form: `target 20: order 12 units for 155988 cents`.
4. Before you run the program, write down the five lines you expect.
5. Compile with `javac --release 21 -Xlint:all -Werror ReorderCalculator.java` and compare the output with your prediction.
6. Change the type of `priceInCents` to `int` everywhere, run again and explain the line for the target 200,000. Then change it back.

Try it before you open the model solution in [`solution/ReorderCalculator.java`](solution/ReorderCalculator.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 03](../03-strings-text-blocks-and-wrappers/unit-03.md) moves from primitive values to objects that hold text, and to the wrapper classes that turn a primitive into an object.
