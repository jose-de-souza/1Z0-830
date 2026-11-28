[Index](../README.md) | Previous: [04 Operators, Casting, and Promotion](../04-operators-casting-and-promotion/unit-04.md) | Next: [06 Decisions and Switch Expressions](../06-decisions-and-switch-expressions/unit-06.md)

# Math, StringBuilder, and Precedence

| | |
| --- | --- |
| Exam objective | Handling Date, Time, Text, Numeric and Boolean Values: use the Math API, apply precedence rules and parentheses; manipulate text with the `StringBuilder` class. |
| Prerequisites | [Unit 03](../03-strings-text-blocks-and-wrappers/unit-03.md) (`String` methods and indexes) and [Unit 04](../04-operators-casting-and-promotion/unit-04.md) (all operators). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can put parentheses around any expression exactly where Java puts them, and from there work out its value. You know the methods of the `Math` class that the exam uses, with the type each one returns and its behaviour for negative numbers and for overflow. You can follow a chain of `StringBuilder` calls character by character, and you can explain why a `StringBuilder` behaves differently from a `String` when it is shared, passed to a method or compared.

## First Mental Model

Precedence is a rule about invisible parentheses. Before Java calculates anything, it groups the expression: the operators that bind tightest collect their operands first. `2 + 3 * 4` is grouped as `2 + (3 * 4)`. Grouping decides which operand belongs to which operator. It does not decide what is calculated first in time: that is still left to right, as Unit 04 showed.

`Math` is a toolbox of calculations that operators cannot express, such as rounding. Every tool is a static method, so you write `Math.round(x)` without creating anything.

A `String` is text carved in stone. A `StringBuilder` is the same text on a whiteboard: you can add to it, wipe parts out and write over them, and it stays the same board. Everyone who has a reference to the board sees every change.

## Vocabulary

| Term | Meaning |
| --- | --- |
| precedence | The rule that decides which operator gets its operands first when there are no parentheses. |
| associativity | The rule for operators of equal precedence: grouped from the left (`a - b - c`) or from the right (`a = b = c`). |
| static method | A method called on the class itself, as in `Math.max(3, 7)`. |
| overload | One of several methods with the same name and different parameter types. `Math.abs` has one for each numeric type. |
| exact method | A `Math` method that throws `ArithmeticException` instead of overflowing silently. |
| mutable | Able to change after it is created. A `StringBuilder` is mutable; a `String` is not. |
| method chaining | Calling a method on the result of the previous call: `sb.append("a").append("b")`. |
| alias | A second variable that refers to the same object. |
| capacity | The space a `StringBuilder` has reserved. It is not the length of its text. |

## Run This Unit

Open a terminal in this folder. The main example calculates the price of a checkout with `Math` methods and writes a receipt with a `StringBuilder`.

```sh
javac --release 21 -Xlint:all -Werror *.java
java CheckoutPricingApplication
```

Expected output:

```text
Expressions: 14/20/3.5
Rounding: floor=-3.0 ceil=-2.0 round=3
Division: floor=-3 remainder=2 ceiling=3
Price: PriceBreakdown[subtotalCents=3750, discountCents=375, shippingCents=499, pointsApplied=3375, totalCents=499, packages=2]
Receipt:
CHECKOUT
Order O-901
Subtotal: 3750
Discount: 375
Delivery: 499
Total: 499
Packages: 2
Overflow: ArithmeticException
```

The [Worked Trace](#worked-trace) explains the price and the receipt. The two records and the `try` block belong to Units 17 and 18.

## Part 1: Precedence

### The Precedence Table

**Rule: an operator higher in this table collects its operands before an operator lower in it.**

| Level | Operators | Grouped from |
| ---: | --- | --- |
| 1 | `x++` `x--` | |
| 2 | `++x` `--x` `+x` `-x` `~` `!` `(type)` | the right |
| 3 | `*` `/` `%` | the left |
| 4 | `+` `-` | the left |
| 5 | `<<` `>>` `>>>` | the left |
| 6 | `<` `<=` `>` `>=` `instanceof` | the left |
| 7 | `==` `!=` | the left |
| 8 | `&` | the left |
| 9 | `^` | the left |
| 10 | `\|` | the left |
| 11 | `&&` | the left |
| 12 | `\|\|` | the left |
| 13 | `? :` | the right |
| 14 | `=` `+=` `-=` and the other assignments | the right |

You do not need the level numbers. You need the order, and it follows a pattern: single-operand operators first, then arithmetic, then shifts, then comparisons, then the bit and logic operators, then the conditional operator, and assignment last. Within the bit and logic group the order is `&`, `^`, `|`, `&&`, `||`.

`Precedence.java` prints each expression with the grouping Java uses and with a different one:

```java
System.out.println(a + b * c + " " + (a + b) * c);
System.out.println(c - b - a + " " + (c - (b - a)));
System.out.println((a + b << 1) + " " + (a + (b << 1)));
System.out.println((a | b & c) + " " + ((a | b) & c));
System.out.println(a + b * c > 20 && c - a == 2 || b % 2 != 0);
System.out.println(-a * b + " " + -(a * b) + " " + (!(a > b) == b < c));
```

With `a` 3, `b` 4 and `c` 5:

| Expression | Java groups it as | Value |
| --- | --- | --- |
| `a + b * c` | `a + (b * c)` | 23 |
| `c - b - a` | `(c - b) - a` | -2 |
| `a + b << 1` | `(a + b) << 1` | 14 |
| `a \| b & c` | `a \| (b & c)` | 7 |
| `a + b * c > 20 && c - a == 2 \|\| b % 2 != 0` | `(((a + (b * c)) > 20) && ((c - a) == 2)) \|\| ((b % 2) != 0)` | `true` |
| `!(a > b) == b < c` | `(!(a > b)) == (b < c)` | `true` |

Two rows hold the surprises. Shifts bind less tightly than addition, so `a + b << 1` is not `a + (b << 1)`. And the comparison operators bind more tightly than `&`, which is the reason for the parentheses in `(options & flag) != 0` in Unit 04.

### Grouping from the Right

**Rule: the conditional operator and the assignments group from the right; everything with two operands above them groups from the left.**

```java
int largest = a > b ? a : b > c ? b : c;
int total = a;
total += b * c;
```

The first line is `a > b ? a : (b > c ? b : c)`. In the third line, assignment is last in the table, so the whole right side `b * c` is calculated before it is added to `total`.

```sh
javac --release 21 -Xlint:all -Werror Precedence.java
java Precedence
```

Expected output:

```text
23 35
-2 4
14 11
7 5
true
-12 -12 true
5 23
```

Parentheses cost nothing. In your own code, write them wherever a reader might hesitate. On the exam, add them in your head first and calculate second.

## Part 2: The Math Class

`Math` is in the package `java.lang` and needs no import. All its methods are static.

### Rounding

**Rule: `round` goes to the nearest whole number and returns a whole-number type; `floor` and `ceil` go down and up and return a `double`.**

`MathRounding.java`:

```java
long rounded = Math.round(2.5);
int roundedFloat = Math.round(2.5F);
double floor = Math.floor(-2.7);
double ceiling = Math.ceil(-2.7);
```

| Call | Returns | Direction |
| --- | --- | --- |
| `Math.round(double)` | `long` | Nearest whole number; a tie of .5 goes up, towards the larger number. |
| `Math.round(float)` | `int` | The same. |
| `Math.floor(double)` | `double` | Down, towards the smaller number. |
| `Math.ceil(double)` | `double` | Up, towards the larger number. |
| `(int) value` | `int` | Towards zero: the fraction is cut off. |

"Up" and "down" refer to the number line, and that matters for negative values. `Math.floor(-2.7)` is -3.0, `Math.ceil(-2.7)` is -2.0, and `Math.round(-2.5)` is -2, because the tie goes up.

The return types are the exam's favourite: `int cents = Math.round(19.5);` does not compile, because `round` with a `double` argument returns a `long`.

### Other Methods

**Rule: `max`, `min` and `abs` return the type of their promoted arguments; `pow` and `sqrt` always return a `double`.**

```java
System.out.println(Math.max(3, 7) + " " + Math.min(3, 7.0) + " " + Math.max(3, 7L));
System.out.println(Math.abs(-5) + " " + Math.abs(-5.5) + " " + Math.pow(2, 10) + " " + Math.sqrt(81));
```

`Math.min(3, 7.0)` promotes 3 to `double` and returns 3.0. `Math.pow(2, 10)` is 1024.0, never 1024.

`Math.random()` returns a `double` that is at least 0.0 and less than 1.0. To get a whole number from 1 to 6:

```java
int dice = (int) (Math.random() * 6) + 1;
```

The parentheses around the multiplication are essential. Without them the cast would apply to `Math.random()` alone, which is always 0 after the cast.

```sh
javac --release 21 -Xlint:all -Werror MathRounding.java
java MathRounding
```

Expected output:

```text
3 3 -3.0 -2.0
-2 -3 2 2
7 3.0 7
5 5.5 1024.0 9.0
true true
```

### Overflow and Division That Rounds Down

**Rule: the methods ending in `Exact` throw `ArithmeticException` where the operator would overflow silently; `floorDiv` and `floorMod` round towards the smaller number where `/` and `%` round towards zero.**

`MathExact.java`:

```java
System.out.println(Integer.MAX_VALUE + 1);
try {
    System.out.println(Math.addExact(Integer.MAX_VALUE, 1));
} catch (ArithmeticException e) {
    System.out.println("addExact: " + e.getMessage());
}
```

| Method | Does |
| --- | --- |
| `addExact`, `subtractExact`, `multiplyExact` | The operation, or `ArithmeticException` on overflow. For `int` and for `long`. |
| `toIntExact(long)` | The value as an `int`, or `ArithmeticException` if it does not fit. |
| `floorDiv(a, b)` | Division rounded down. `floorDiv(-7, 2)` is -4; `-7 / 2` is -3. |
| `floorMod(a, b)` | The remainder that belongs to `floorDiv`. It has the sign of `b`: `floorMod(-7, 2)` is 1; `-7 % 2` is -1. |
| `ceilDiv(a, b)` | Division rounded up. `ceilDiv(7, 2)` is 4. *Since Java 18.* |
| `clamp(value, min, max)` | `value` if it lies between `min` and `max`, otherwise the nearer bound. *Since Java 21.* |

For positive numbers, `floorDiv` and `/` agree. They differ only when exactly one operand is negative.

One method overflows without telling: `Math.abs(Integer.MIN_VALUE)` returns `Integer.MIN_VALUE`, a negative number, because the positive value does not fit into an `int`.

```sh
javac --release 21 -Xlint:all -Werror MathExact.java
java MathExact
```

Expected output:

```text
-2147483648
addExact: integer overflow
toIntExact: integer overflow
-2147483648
-3 -4 4
-1 1
10 0 7
```

## Part 3: StringBuilder

### A StringBuilder Changes in Place

**Rule: the methods of `StringBuilder` change the object they are called on and return that same object.**

`BuilderBasics.java`:

```java
StringBuilder receipt = new StringBuilder("Order");
StringBuilder same = receipt.append(' ').append("O-901").append(':').append(2).append(true);
System.out.println(receipt + " " + (same == receipt) + " " + receipt.length());
```

Each `append` adds to the one builder and hands it back, so the next `append` works on it again. `same` is not a copy: it is the same object as `receipt`. `append` takes any type and adds its text.

There are three ways to create a builder, and the third is a trap:

| Constructor | Result |
| --- | --- |
| `new StringBuilder()` | An empty builder. |
| `new StringBuilder("Order")` | A builder that holds `Order`. |
| `new StringBuilder(96)` | An empty builder with room reserved for 96 characters. Its length is 0. |

The number is a capacity, not a content. A `char` is a number, so `new StringBuilder('A')` is an empty builder with a capacity of 65.

A `StringBuilder` cannot be created from a literal alone: `StringBuilder sb = "Order";` does not compile.

### The Methods That Edit

**Rule: `insert`, `replace`, `delete`, `deleteCharAt`, `setCharAt`, `setLength` and `reverse` change the builder; `substring`, `charAt`, `indexOf` and `length` only read it.**

```java
receipt.insert(0, "# ");
receipt.replace(2, 7, "Cart");
receipt.delete(receipt.indexOf(":"), receipt.length());
receipt.deleteCharAt(0).setCharAt(0, '>');
```

| Method | Does |
| --- | --- |
| `append(x)` | Adds the text of `x` at the end. |
| `insert(offset, x)` | Adds the text of `x` so that it starts at `offset`. `offset` may be at most `length()`. |
| `replace(start, end, text)` | Replaces the characters from `start` up to, not including, `end` with `text`, which may be longer or shorter. |
| `delete(start, end)` | Removes the characters from `start` up to, not including, `end`. An `end` beyond the length is treated as the length. |
| `deleteCharAt(index)` | Removes one character. |
| `setCharAt(index, c)` | Overwrites one character. Returns nothing, so it must be last in a chain. |
| `setLength(n)` | Cuts the text to `n` characters, or pads it. Returns nothing. |
| `reverse()` | Reverses the characters. |
| `toString()` | Returns the current text as a `String`. |

`substring` is the method that looks like an edit and is not one:

```java
String part = receipt.substring(1, 5);
System.out.println(part + " " + receipt + " " + receipt.charAt(1));
```

It returns a new `String` and leaves the builder as it was. There is also no `strip`, `toUpperCase` or `contains` on a builder; for those, call `toString()` first.

```sh
javac --release 21 -Xlint:all -Werror BuilderBasics.java
java BuilderBasics
```

Expected output:

```text
Order O-901:2true true 17
# Order O-901:2true
# Cart O-901:2true
# Cart O-901
>Cart O-901
Cart >Cart O-901 C
traC> false
```

### Sharing and Comparing Builders

**Rule: two variables can refer to one builder, and then a change through either is seen through both; `equals` on a builder compares references, not text.**

`BuilderSharing.java`:

```java
String text = "KB";
StringBuilder builder = new StringBuilder("KB");
StringBuilder alias = builder;
StringBuilder copy = new StringBuilder(builder);

addSuffix(text, builder);
```

```java
static void addSuffix(String text, StringBuilder builder) {
    text += "-21";
    builder.append("-21");
}
```

A method receives a copy of each reference. `text += "-21"` creates a new `String` and assigns it to the method's own variable; the caller's `text` still refers to `KB`. `builder.append("-21")` changes the one builder object, and the caller sees it, through `builder` and through `alias`. `copy` is a separate builder that was filled with the text at the time; it does not change. Unit 09 returns to this under the name pass-by-value.

`StringBuilder` does not define its own `equals`. It inherits the one that compares references, so two builders with the same text are not equal:

```java
StringBuilder other = new StringBuilder("KB-21");
System.out.println((builder == alias) + " " + (builder == other) + " " + builder.equals(other));
System.out.println(builder.toString().equals(other.toString()) + " " + (builder.compareTo(other) == 0)
        + " " + "KB-21".contentEquals(builder) + " " + "KB-21".equals(builder.toString()));
```

To compare text, convert to `String` first, use `compareTo`, or call `contentEquals` on a `String`. A `String` is never equal to a `StringBuilder`: `"KB-21".equals(builder)` is `false`, and `"KB-21" == builder` does not even compile, because the two types are unrelated.

```sh
javac --release 21 -Xlint:all -Werror BuilderSharing.java
java BuilderSharing
```

Expected output:

```text
KB KB-21 KB-21 KB
true false false
true true true true
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `Math.round` of a `double` is a `long`.**

```java
int cents = Math.round(1999.5);
```

```text
error: incompatible types: possible lossy conversion from long to int
```

Fix: `long cents = Math.round(1999.5);`, or a cast, or `Math.toIntExact`.

**Trap 2: `%` with a negative left operand.**

```java
int shelves = 5;
int current = 0;
int previous = (current - 1) % shelves;
```

`previous` is -1, which is not a valid shelf. Fix: `Math.floorMod(current - 1, shelves)` is 4.

**Trap 3: `equals` on two builders.**

```java
StringBuilder first = new StringBuilder("KB-21");
StringBuilder second = new StringBuilder("KB-21");
System.out.println(first.equals(second));
```

Prints `false`. Fix: `first.compareTo(second) == 0`, or compare `first.toString()` with `second.toString()`.

**Trap 4: `substring` does not shorten a builder.**

```java
StringBuilder sku = new StringBuilder("KB-21-BLACK");
sku.substring(0, 5);
System.out.println(sku);
```

Prints `KB-21-BLACK`. Fix: `sku.setLength(5);` or `sku.delete(5, sku.length());`.

**Trap 5: a literal is not a builder.**

```java
StringBuilder sku = "KB-21";
```

```text
error: incompatible types: String cannot be converted to StringBuilder
```

Fix: `new StringBuilder("KB-21")`.

**Trap 6: a second variable is not a backup.**

```java
StringBuilder original = new StringBuilder("KB-21");
StringBuilder backup = original;
original.append("-BLACK");
System.out.println(backup);
```

Prints `KB-21-BLACK`. Fix: `new StringBuilder(original)` makes a real copy.

**Trap 7: a `char` in the constructor is a capacity.**

```java
StringBuilder grade = new StringBuilder('A');
grade.append("+");
System.out.println(grade + " " + grade.length());
```

Prints `+ 1`. Fix: `new StringBuilder("A")` prints `A+ 2`.

**Trap 8: `*` before `+`, and `+` from the left.**

```java
int boxes = 2;
System.out.println("labels: " + boxes * 2 + 1 + boxes + 1);
```

Prints `labels: 4121`. The multiplication is done first; everything else is appended to the string from left to right. Fix: `"labels: " + (boxes * 2 + 1 + boxes + 1)` prints `labels: 8`.

**Trap 9: inserting beyond the end.**

```java
StringBuilder code = new StringBuilder("KB");
code.insert(3, "-21");
```

Throws `java.lang.StringIndexOutOfBoundsException`. The largest legal offset is the length, 2. Fix: `code.insert(code.length(), "-21")`, or simply `append`.

## Worked Trace

`CheckoutPriceCalculator.java` prices 3 units at 1,250 cents with a 10 percent discount, 499 cents of shipping and a request to pay 5,000 loyalty points:

```java
int subtotal = Math.multiplyExact(inputs.unitPriceCents(), inputs.quantity());
int discount = subtotal * inputs.discountPercent() / 100;
int points = Math.clamp(inputs.requestedPoints(), 0, subtotal - discount);
int total = Math.addExact(
        Math.subtractExact(subtotal, discount + points),
        inputs.shippingCents());
int packages = Math.ceilDiv(inputs.quantity(), ITEMS_PER_PACKAGE);
```

| Variable | Calculation | Value |
| --- | --- | ---: |
| `subtotal` | 1250 × 3, checked for overflow | 3750 |
| `discount` | `(subtotal * 10) / 100`: 37500 / 100 | 375 |
| `points` | 5000 clamped to the range 0 to 3750 - 375 | 3375 |
| `total` | 3750 - (375 + 3375) = 0, then 0 + 499 | 499 |
| `packages` | 3 / 2 rounded up | 2 |

The customer asked to pay 5,000 points, but `clamp` limits the points to what is left after the discount. Only the shipping remains to be paid.

`ReceiptTextBuilder.java` first appends seven lines to one builder and then edits it:

```java
receipt.insert(0, "CHECKOUT\n");
int shippingLabel = receipt.indexOf("Shipping");
receipt.replace(shippingLabel, shippingLabel + "Shipping".length(), "Delivery");
int pointsLine = receipt.indexOf("Points:");
int pointsLineEnd = receipt.indexOf("\n", pointsLine) + 1;
receipt.delete(pointsLine, pointsLineEnd);
```

| Step | Effect on the text |
| --- | --- |
| `insert(0, "CHECKOUT\n")` | A new first line. Every character that was already there moves 9 places to the right. |
| `indexOf("Shipping")` | The index of the `S`, found after the insert, so it is already the moved position. |
| `replace(start, start + 8, "Delivery")` | The 8 characters of `Shipping` are replaced by the 8 of `Delivery`. |
| `indexOf("Points:")` | The start of the points line. |
| `indexOf("\n", pointsLine) + 1` | The index just after the line break that ends that line. |
| `delete(pointsLine, pointsLineEnd)` | The whole points line disappears, including its line break. |

The order of the steps matters. An index is only valid for the text as it is at that moment; after an `insert` or a `delete`, every index behind the change means a different character. The code therefore looks each index up immediately before it uses it.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q01 {
    public static void main(String[] args) {
        int a = 3;
        int b = 4;
        int c = 5;
        boolean r1 = a + b * c > 20 && c - a == 2 || b % 2 != 0;
        int r2 = a + b << 1;
        int r3 = a | b & c;
        int r4 = c - b - a;
        int r5 = a > b ? a : b > c ? b : c;
        boolean r6 = !(a > b) == b < c;
        System.out.println(r1 + " " + r2 + " " + r3 + " " + r4 + " " + r5 + " " + r6);
    }
}
```

- [ ] A. `true 14 7 -2 5 true`
- [ ] B. `true 11 7 -2 5 true`
- [ ] C. `true 14 5 -2 5 true`
- [ ] D. `true 14 7 4 5 true`
- [ ] E. `false 14 7 -2 4 true`

<details><summary>Show answer</summary>

A. `r1`: 3 + 20 = 23 > 20 is `true`, 5 - 3 == 2 is `true`, so the `&&` is `true` and the `||` needs nothing more. `r2`: addition before shift, 7 << 1 = 14. `r3`: `&` before `|`, 4 & 5 = 4 and 3 | 4 = 7. `r4`: from the left, (5 - 4) - 3 = -2. `r5`: `a > b` is `false`, so the second conditional decides: `b > c` is `false`, giving `c`. `r6`: `!false` is `true`, `b < c` is `true`, and they are equal. B is wrong because the shift does not come before the addition. C is wrong because `|` does not come before `&`. D is wrong because subtraction groups from the left. E is wrong about `r1` and `r5`.

[Read more](#the-precedence-table)
</details>

<br>

2. Choose three. Which lines do not compile? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q02 {
    public static void main(String[] args) {
        int a = Math.round(2.5F);
        int b = Math.round(2.5);
        int c = Math.max(3, 4L);
        double d = Math.pow(2, 3);
        int e = Math.abs(-5);
        int f = Math.floor(2.7);
        int g = (int) Math.sqrt(16);
        System.out.println(a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `int a = Math.round(2.5F);`
- [ ] B. `int b = Math.round(2.5);`
- [ ] C. `int c = Math.max(3, 4L);`
- [ ] D. `int e = Math.abs(-5);`
- [ ] E. `int f = Math.floor(2.7);`
- [ ] F. `int g = (int) Math.sqrt(16);`

<details><summary>Show answer</summary>

B, C and E. `round` with a `double` argument returns a `long`. `max` with an `int` and a `long` promotes to `long` and returns a `long`. `floor` returns a `double`. None of these fits into an `int` without a cast. A compiles: `round` with a `float` argument returns an `int`. D compiles: `abs` with an `int` returns an `int`. F compiles because of the cast.

[Read more](#rounding)
</details>

<br>

3. What does this code print, line by line? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q03 {
    public static void main(String[] args) {
        System.out.println(Math.round(2.5) + " " + Math.round(-2.5) + " " + Math.round(-2.6));
        System.out.println(Math.floor(-2.5) + " " + Math.ceil(-2.5) + " " + (int) -2.5);
        System.out.println(Math.max(2, 2.5) + " " + Math.min(-0, 3) + " " + Math.pow(3, 2) + " " + Math.abs(-4));
    }
}
```

- [ ] A. `3 -3 -3`, then `-3.0 -2.0 -2`, then `2.5 0 9.0 4`
- [ ] B. `3 -2 -3`, then `-3.0 -2.0 -2`, then `2.5 0 9.0 4`
- [ ] C. `3 -2 -3`, then `-2.0 -3.0 -2`, then `2.5 0 9.0 4`
- [ ] D. `3 -2 -3`, then `-3.0 -2.0 -3`, then `2.5 0 9 4`
- [ ] E. `3.0 -2.0 -3.0`, then `-3 -2 -2`, then `2.5 0 9.0 4`

<details><summary>Show answer</summary>

B. A tie goes towards the larger number: 2.5 to 3, -2.5 to -2. -2.6 is nearer to -3. `floor` goes down to -3.0, `ceil` up to -2.0, and the cast cuts towards zero: -2. `max(2, 2.5)` is a `double`, `min(-0, 3)` is the `int` 0, `pow` returns the `double` 9.0, and `abs(-4)` is the `int` 4. A is wrong about the tie at -2.5. C has `floor` and `ceil` the wrong way round. D is wrong because a cast does not round down, and `pow` returns a `double`. E has the return types the wrong way round: `round` gives whole-number types, `floor` and `ceil` give `double`.

[Read more](#rounding)
</details>

<br>

4. What is the result? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q04 {
    public static void main(String[] args) {
        System.out.println(-7 / 2 + " " + Math.floorDiv(-7, 2) + " " + -7 % 2 + " " + Math.floorMod(-7, 2)
                + " " + Math.ceilDiv(7, 2) + " " + Math.clamp(15, 0, 10));
        System.out.println(Math.abs(Integer.MIN_VALUE) < 0);
        System.out.println(Math.addExact(Integer.MAX_VALUE, 1));
        System.out.println("done");
    }
}
```

- [ ] A. `-3 -4 -1 1 4 10`, then `true`, then an `ArithmeticException`
- [ ] B. `-3 -4 -1 1 4 10`, then `false`, then an `ArithmeticException`
- [ ] C. `-4 -4 -1 -1 4 10`, then `true`, then an `ArithmeticException`
- [ ] D. `-3 -4 -1 1 4 10`, then `true`, then `-2147483648`, then `done`
- [ ] E. `-3 -4 -1 1 3 15`, then `true`, then an `ArithmeticException`

<details><summary>Show answer</summary>

A. `/` cuts towards zero: -3. `floorDiv` rounds down: -4. `%` takes the sign of the left operand: -1. `floorMod` takes the sign of the right operand: 1. `ceilDiv(7, 2)` rounds 3.5 up to 4. `clamp` limits 15 to the upper bound 10. `abs` of the smallest `int` overflows silently and stays negative. `addExact` does not overflow silently: it throws. B is wrong about `abs`. C treats the operators like the `floor` methods. D is wrong because that is what the `+` operator would do, not `addExact`. E is wrong about `ceilDiv` and `clamp`.

[Read more](#overflow-and-division-that-rounds-down)
</details>

<br>

5. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q05 {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder("storefront");
        sb.insert(5, "-").replace(0, 1, "S").delete(sb.length() - 2, sb.length()).append(21).reverse();
        System.out.println(sb + " " + sb.length());
    }
}
```

- [ ] A. `12orf-erotS 11`
- [ ] B. `12tnorf-erotS 13`
- [ ] C. `Store-fro21 11`
- [ ] D. `12or-erotS 10`
- [ ] E. `storefront 10`

<details><summary>Show answer</summary>

A. `insert(5, "-")` gives `store-front`. `replace(0, 1, "S")` gives `Store-front`. By the time the arguments of `delete` are evaluated, the builder has 11 characters, so it is `delete(9, 11)`: `Store-fro`. `append(21)` gives `Store-fro21`, and `reverse` gives `12orf-erotS`, 11 characters. B is wrong because `delete` removes two characters. C is wrong because `reverse` changes the builder. D is wrong because the length used in `delete` is 11, not the original 10. E is wrong because every one of these methods changes the builder.

[Read more](#the-methods-that-edit)
</details>

<br>

6. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q06 {
    static void change(String text, StringBuilder builder) {
        text = text + "!";
        text.concat("?");
        builder.append("!");
        builder = new StringBuilder("new");
        builder.append("?");
    }

    public static void main(String[] args) {
        String text = "a";
        StringBuilder builder = new StringBuilder("a");
        StringBuilder alias = builder;
        change(text, builder);
        alias.append("#");
        System.out.println(text + " " + builder + " " + (alias == builder));
    }
}
```

- [ ] A. `a! a!# true`
- [ ] B. `a a!# true`
- [ ] C. `a new?# false`
- [ ] D. `a a# true`
- [ ] E. `a!? new? false`

<details><summary>Show answer</summary>

B. Inside `change`, `text` is the method's own variable; assigning to it does not touch the caller's `text`, and the result of `concat` is thrown away in any case. `builder.append("!")` changes the caller's builder object. The next line makes the method's variable refer to a new builder, so the `?` goes to that new object, which the caller never sees. Back in `main`, `alias` and `builder` are still the same object, and `#` is appended to it. A and E are wrong because a method cannot change which object the caller's variable refers to. C is wrong for the same reason. D is wrong because the first `append` did reach the caller's object.

[Read more](#sharing-and-comparing-builders)
</details>

<br>

7. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q07 {
    public static void main(String[] args) {
        StringBuilder a = new StringBuilder("kb");
        StringBuilder b = new StringBuilder("kb");
        StringBuilder c = a.append("");
        String s = "kb";
        System.out.println((a == b) + " " + a.equals(b) + " " + (a == c) + " " + s.equals(a)
                + " " + s.equals(a.toString()) + " " + s.contentEquals(a) + " " + (a.compareTo(b) == 0));
    }
}
```

- [ ] A. `false true true true true true true`
- [ ] B. `false false false false true true true`
- [ ] C. `false false true false true true true`
- [ ] D. `false false true true true true true`
- [ ] E. `false false true false true false true`

<details><summary>Show answer</summary>

C. `a` and `b` are two objects, and `equals` on a builder compares references, so the first two are `false`. `append` returns the builder it was called on, so `c` is `a`. A `String` is never equal to a `StringBuilder`. It is equal to the builder's text as a `String`, and `contentEquals` compares the characters directly. `compareTo` compares the text of two builders. A is wrong about `a.equals(b)`. B is wrong about `a == c`. D is wrong about `s.equals(a)`. E is wrong about `contentEquals`.

[Read more](#sharing-and-comparing-builders)
</details>

<br>

8. What is the result? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q08 {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder("12345");
        sb.deleteCharAt(0);
        sb.setCharAt(1, 'x');
        String part = sb.substring(1, 3);
        sb.setLength(3);
        System.out.println(sb + " " + part + " " + sb.length() + " " + sb.indexOf("4") + " " + sb.charAt(2));
        sb.delete(1, 10);
        System.out.println(sb);
        sb.insert(2, "!");
        System.out.println(sb);
    }
}
```

- [ ] A. `2x4 x4 3 2 4`, then a `StringIndexOutOfBoundsException`
- [ ] B. `2x4 x4 3 2 4`, then `2`, then a `StringIndexOutOfBoundsException`
- [ ] C. `2x4 x4 3 2 4`, then `2`, then `2!`
- [ ] D. `x4 x4 2 1 4`, then `x`, then a `StringIndexOutOfBoundsException`
- [ ] E. `2x45 x4 4 2 4`, then `2`, then a `StringIndexOutOfBoundsException`

<details><summary>Show answer</summary>

B. `deleteCharAt(0)` leaves `2345`, `setCharAt(1, 'x')` gives `2x45`, `substring(1, 3)` reads `x4` without changing anything, and `setLength(3)` cuts to `2x4`. `delete(1, 10)` is legal: an end beyond the length is treated as the length, so `2` remains. `insert(2, "!")` is not legal: the builder has length 1, and the offset may be at most 1. A is wrong because `delete` accepts the large end. C is wrong because `insert` does not. D is wrong because `substring` does not shorten the builder. E is wrong because `setLength(3)` does.

[Read more](#the-methods-that-edit)
</details>

<br>

9. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q09 {
    public static void main(String[] args) {
        StringBuilder a = new StringBuilder(5);
        StringBuilder b = new StringBuilder("5");
        StringBuilder c = new StringBuilder('5');
        a.append(2 + 3).append('2' + 3).append("2" + 3).append('2').append(3);
        System.out.println(a + " " + a.length() + " " + b.length() + " " + c.length());
    }
}
```

- [ ] A. `5532323 7 1 0`
- [ ] B. `5532323 7 1 1`
- [ ] C. `5232323 7 1 0`
- [ ] D. `55532323 8 1 0`
- [ ] E. `5532323 12 1 0`

<details><summary>Show answer</summary>

A. `new StringBuilder(5)` and `new StringBuilder('5')` are both empty: the argument is a capacity, and `'5'` is the number 53. Only the one built from `"5"` has a character. The appends add `5` (2 + 3), `53` (the `char` `'2'` is 50, plus 3), `23` (a string and a number), `2` and `3`: `5532323`, seven characters. B is wrong because a `char` argument does not become content. C is wrong because `'2' + 3` is arithmetic. D is wrong because the 5 in the constructor is not content. E is wrong because the length counts the characters, not the capacity.

[Read more](#a-stringbuilder-changes-in-place)
</details>

<br>

10. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q10 {
    public static void main(String[] args) {
        int x = 5;
        int y = x++ + ++x * 2 - x-- % 3;
        x += y > 15 ? x-- : --x;
        boolean z = x > 10 ^ y > 10 | x == y & false;
        System.out.println(x + " " + y + " " + z);
    }
}
```

- [ ] A. `12 18 false`
- [ ] B. `11 18 true`
- [ ] C. `12 18 true`
- [ ] D. `5 18 false`
- [ ] E. `12 23 false`

<details><summary>Show answer</summary>

A. Second line, operands from left to right: `x++` gives 5 (`x` is 6), `++x` gives 7 (`x` is 7), `x--` gives 7 (`x` is 6). Grouped by precedence: 5 + (7 × 2) - (7 % 3) = 5 + 14 - 1 = 18. Third line: the compound assignment notes the 6 in `x`; 18 > 15, so `x--` is chosen and gives 6; 6 + 6 = 12, and the decrement is overwritten. Fourth line: comparisons first, then `&`, then `^`, then `|`: `(true ^ true) | (false & false)` is `false | false`. B and D are wrong because the value noted on the left of `+=` is 6 and the assignment happens last. C is wrong because `^` of two `true` values is `false`. E is wrong because `%` is applied before `-`.

[Read more](#the-precedence-table)
</details>

## Practice Lab

Write `ReceiptWriter.java` in a folder of your own: one class with a `main` method and one static method that returns the text of a receipt.

1. Write `static String receipt(String orderId, int unitCents, int quantity, int discountPercent)`.
2. Calculate the subtotal with a `Math` method that throws when the multiplication overflows.
3. Limit the discount percentage to the range 0 to 100 with `Math.clamp`. Calculate the discount as a percentage of the subtotal, rounded to the nearest cent with `Math.round`, and convert the result to an `int` with a method that throws if it does not fit.
4. A package holds 4 units. Calculate the number of packages with a `Math` method that rounds up.
5. Build the text in one `StringBuilder`: the lines `Order`, `Subtotal`, `Discount`, `Total` and `Packages`, each with its value, separated by line breaks.
6. When the discount is 0, delete the whole `Discount` line from the builder, using `indexOf` and `delete`. Then insert the line `RECEIPT` at the very beginning.
7. In `main`, print the receipt for 5 units at 1,999 cents with 15 percent, for 4 units at 250 cents with 0 percent, and for 3,000 units at 1,000,000 cents with 10 percent.
8. Before you run it with `java ReceiptWriter.java`, write down both complete receipts and say what happens in the third call and why.

Try it before you open the model solution in [`solution/ReceiptWriter.java`](solution/ReceiptWriter.java). The expected result is written in the comment at the top of that file.

## What Next

[Unit 06](../06-decisions-and-switch-expressions/unit-06.md) uses the `boolean` expressions of the last four units to choose between paths with `if` and `switch`.
