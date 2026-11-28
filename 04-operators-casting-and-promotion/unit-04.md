[Index](../README.md) | Previous: [03 Strings, Text Blocks, and Wrappers](../03-strings-text-blocks-and-wrappers/unit-03.md) | Next: [05 Math, StringBuilder, and Precedence](../05-math-stringbuilder-and-precedence/unit-05.md)

# Operators, Casting, and Promotion

| | |
| --- | --- |
| Exam objective | Handling Date, Time, Text, Numeric and Boolean Values: arithmetic and boolean expressions, conversions, promotion and casting. |
| Prerequisites | [Unit 02](../02-values-and-primitive-types/unit-02.md) (promotion, narrowing, increments, short-circuiting) and [Unit 03](../03-strings-text-blocks-and-wrappers/unit-03.md) (boxing and unboxing). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you know every operator of the language by name and can say what type its result has. You can tell how far a cast reaches in an expression and what it does to a value that does not fit. You can work with single bits through the bitwise and shift operators. You can follow an expression in which assignments, increments and a conditional operator change variables along the way. Unit 02 gave the rules of promotion; this unit applies them to the operators that Unit 02 left out.

## First Mental Model

An expression is a small tree. Each operator is a fork with one, two or three branches, and each branch is again a value or a smaller tree. Java works through the tree with two fixed habits:

1. It evaluates the branches of a fork from left to right, and finishes each branch completely before it starts the next one.
2. Each fork gives back one value of one type. That type depends only on the fork's own branches, never on what is done with the value afterwards.

When a branch changes a variable, as `stock++` does, the change is visible to every branch that is evaluated later. Most exam questions on operators test exactly this: what a variable holds at the moment a later branch reads it.

## Vocabulary

| Term | Meaning |
| --- | --- |
| unary operator | An operator with one operand, such as `-x`, `!ready` or `x++`. |
| binary operator | An operator with two operands, such as `a + b`. |
| conditional operator | The only operator with three operands: `condition ? first : second`. Often called the ternary operator. |
| unary promotion | The widening of a single `byte`, `short` or `char` operand to `int`. |
| binary promotion | The widening of two operands to a common type, as taught in Unit 02. |
| bitwise operator | An operator that works on each bit of a whole number: `&`, `\|`, `^`, `~`. |
| shift operator | An operator that moves the bits of a whole number left or right: `<<`, `>>`, `>>>`. |
| flag | One bit used as a yes/no switch inside a number. |
| mask | A number whose set bits select the flags you want to read or change. |
| side effect | A change that evaluating an expression leaves behind, such as the new value of a variable. |

## Run This Unit

Open a terminal in this folder. The main example prices one line of an order: `OrderLine` holds the product selection, `PricingCalculator` calculates, `CheckoutApplication` prints.

```sh
javac --release 21 -Xlint:all -Werror OrderLine.java PricingCalculator.java CheckoutApplication.java
java CheckoutApplication
```

Expected output:

```text
Subtotal: 25998 cents
Discount: 3899 cents
Shipping: 1299 cents
Total: 23398 cents
Saved: 14%
Gift wrap: true
```

The [Worked Trace](#worked-trace) recalculates every line of this output by hand.

## The Operators at a Glance

| Group | Operators | Operands | Result |
| --- | --- | --- | --- |
| Postfix and prefix | `x++` `x--` `++x` `--x` | A numeric variable | The variable's type |
| Unary | `+x` `-x` `~x` | Numeric (`~`: whole numbers only) | At least `int` |
| Logical not | `!x` | `boolean` | `boolean` |
| Cast | `(type) x` | Any compatible value | The named type |
| Multiplicative | `*` `/` `%` | Numeric | The promoted type |
| Additive | `+` `-` | Numeric, or a `String` for `+` | The promoted type, or `String` |
| Shift | `<<` `>>` `>>>` | Whole numbers | The promoted type of the left operand |
| Relational | `<` `<=` `>` `>=` | Numeric | `boolean` |
| Equality | `==` `!=` | Two numbers, two `boolean` values, or two references | `boolean` |
| Bitwise and logical | `&` `^` `\|` | Two whole numbers, or two `boolean` values | The promoted type, or `boolean` |
| Short-circuit | `&&` `\|\|` | `boolean` | `boolean` |
| Conditional | `? :` | A `boolean` and two values | See [The Conditional Operator](#the-conditional-operator) |
| Assignment | `=` `+=` `-=` `*=` `/=` `%=` `&=` `^=` `\|=` `<<=` `>>=` `>>>=` | A variable and a value | The variable's type |

The groups are listed from the one applied first to the one applied last. Unit 05 turns this order, the precedence, into a rule of its own. The operator `instanceof` belongs to the relational group and is taught in Unit 16.

## Unary Operators Promote Too

**Rule: `+`, `-` and `~` widen a `byte`, `short` or `char` operand to `int` before they do anything, so their result is never smaller than `int`.**

`UnaryAndCasts.java`:

```java
byte level = 10;
int negated = -level;
int inverted = ~level;
boolean closed = !(level > 5);
```

`-level` is an `int`, so `byte negated = -level;` would not compile. The same is true of `+level`, which changes nothing in the value but still promotes.

`~` flips every bit. For any whole number, `~x` equals `-x - 1`, so `~10` is -11.

`!` works on a `boolean` only. `!level` does not compile, because Java never treats a number as true or false.

The increment and decrement operators are the exception in this group: `level++` keeps the type `byte`, with the hidden cast that Unit 02 described for compound assignment.

## A Cast Applies to the Next Operand Only

**Rule: a cast is a unary operator, so it converts the single operand that follows it; to convert the result of a calculation, the calculation needs parentheses.**

```java
double price = 7.9;
System.out.println((int) price / 2 + " " + (int) (price / 2) + " " + (int) price / 2.0);
```

In `(int) price / 2`, the cast turns `price` into 7 first, and then 7 / 2 is whole-number division: 3. In `(int) (price / 2)`, the division 3.95 comes first and the cast cuts it to 3. The two happen to agree here; with `* 2` instead of `/ 2` they give 14 and 15. In `(int) price / 2.0`, the cast gives 7 and the division by a `double` gives 3.5.

A cast from a floating-point type to a whole-number type does not wrap around the way a cast between whole-number types does:

```java
System.out.println((long) 1e10 + " " + (int) 1e10 + " " + (int) Double.NaN + " " + (int) -7.9);
System.out.println((char) 66 + " " + (int) 'B' + " " + (short) 70_000 + " " + (byte) -129);
```

| Cast | Result | Reason |
| --- | --- | --- |
| `(int) -7.9` | -7 | The fraction is cut off, towards zero. |
| `(int) 1e10` | 2147483647 | A floating-point value that is too large becomes the largest value of the target type. |
| `(int) Double.NaN` | 0 | `NaN` becomes 0. |
| `(short) 70_000` | 4464 | Between whole-number types the low bits are kept: 70,000 - 65,536. |
| `(byte) -129` | 127 | The same wrap-around in the other direction: -129 + 256. |

```sh
javac --release 21 -Xlint:all -Werror UnaryAndCasts.java
java UnaryAndCasts
```

Expected output:

```text
-10 -11 false
3 3 3.5
10000000000 2147483647 0 -7
B 66 4464 127
```

## Comparing Values

**Rule: the relational operators compare numbers after binary promotion; `==` and `!=` compare two numbers, two `boolean` values or two references, and never a mix of those.**

`Comparisons.java`:

```java
System.out.println((5 == 5.0) + " " + ('a' == 97) + " " + (10L == 10) + " " + (0.1 + 0.2 == 0.3));
System.out.println((5 >= 5) + " " + (3 != 4) + " " + ('a' < 'b'));
```

`5 == 5.0` promotes 5 to `double` and is `true`. A `char` is compared as its number. Mixing kinds does not compile: `true == 1` is an error, and so is a comparison of a `boolean` with `<`.

A comparison produces a `boolean`, and that is why a range cannot be written the way mathematics writes it:

```java
int quantity = 5;
boolean inRange = 1 <= quantity && quantity <= 10;
```

`1 <= quantity <= 10` would first produce a `boolean` from `1 <= quantity` and then try to compare that `boolean` with 10.

The last line of the file shows that `&&` is applied before `||`:

```java
System.out.println((true || false && false) + " " + ((true || false) && false));
```

```sh
javac --release 21 -Xlint:all -Werror Comparisons.java
java Comparisons
```

Expected output:

```text
true true true false
true true true
true false true
true false
```

## Bitwise Operators and Flags

**Rule: on whole numbers, `&`, `|` and `^` combine two values bit by bit: `&` keeps a bit that is set in both, `|` a bit that is set in at least one, `^` a bit that is set in exactly one.**

A whole number is a row of bits. Several yes/no options fit into one `int` when each option gets a bit of its own. `PricingCalculator.java` declares two:

```java
public static final int GIFT_WRAP = 1;
public static final int EXPRESS_SHIPPING = 1 << 1;
```

In binary these are `01` and `10`. `|` puts options together and `&` asks whether one is present:

```java
public static boolean hasOption(int options, int option) {
    return (options & option) != 0;
}
```

The parentheses are required. `!=` is applied before `&`, so without them Java would read `options & (option != 0)` and refuse to combine an `int` with a `boolean`.

`BitsAndShifts.java` uses three flags, 1, 2 and 4:

```java
int options = gift | fragile;

System.out.println(options + " " + (options & express) + " " + (options & fragile)
        + " " + (options ^ gift) + " " + ~options);
```

| Expression | Binary | Value |
| --- | --- | ---: |
| `gift \| fragile` | `001 \| 100` = `101` | 5 |
| `options & express` | `101 & 010` = `000` | 0 |
| `options & fragile` | `101 & 100` = `100` | 4 |
| `options ^ gift` | `101 ^ 001` = `100` | 4 |
| `~options` | every bit flipped | -6 |

To switch a flag off, combine `&` with `~`: `options & ~gift` keeps every bit except the gift bit.

On two `boolean` operands the same three symbols are the logical operators of Unit 02, which evaluate both sides.

## Shift Operators

**Rule: `<<` moves bits to the left and fills with zeros, `>>` moves them to the right and keeps the sign, `>>>` moves them to the right and fills with zeros.**

```java
System.out.println((8 >> 1) + " " + (-8 >> 1) + " " + (-8 >>> 28) + " " + (1 << 33) + " " + (1L << 33));
```

Shifting left by one doubles a number; shifting right by one halves it. `-8 >> 1` is -4, because `>>` copies the sign bit into the gap. `>>>` fills the gap with zeros instead, so a negative number becomes a large positive one: of the 32 bits of -8, the top 28 are ones, and after `>>> 28` only four ones are left, which is 15.

Two details decide exam questions:

- The type of the result is the promoted type of the left operand alone. `1 << 33` is an `int`, whatever the right operand is.
- The shift distance is reduced to the size of that type: for an `int`, only the remainder of the distance divided by 32 is used, for a `long` the remainder divided by 64. `1 << 33` is therefore `1 << 1`, which is 2. `1L << 33` really shifts 33 places.

```sh
javac --release 21 -Xlint:all -Werror BitsAndShifts.java
java BitsAndShifts
```

Expected output:

```text
5 0 4 4 -6
4 -4 15 2 8589934592
false true 1 7 6
```

## An Assignment Is an Expression

**Rule: an assignment stores a value and then has that value as its own result, and assignments are grouped from right to left.**

`AssignmentExpressions.java`:

```java
a = b = c = 7;
```

This is `a = (b = (c = 7))`. Each assignment hands 7 on to the one on its left.

Because an assignment has a value, it can stand inside a larger expression:

```java
int total = 10;
int result = (total = 4) + total;
```

The left branch is evaluated first. It sets `total` to 4 and has the value 4. The right branch then reads `total`, which is already 4. The result is 8.

It can also stand in a condition, if the value is a `boolean`:

```java
boolean ready = false;
if (ready = true) {
    System.out.println("the condition assigned true and then tested it");
}
```

This compiles and the block always runs. With an `int` variable the same slip is a compile error, because `if (stock = 5)` gives the `if` an `int`.

A compound assignment reads its left side before it evaluates its right side:

```java
int x = 3;
x += x++ * 2;
```

Java notes the 3 on the left, then evaluates `x++ * 2` as 3 × 2 = 6 (and `x` is briefly 4), then stores 3 + 6. The 4 is overwritten.

```java
int i = 2;
int z = i++ + i * --i;
```

Left to right: `i++` gives 2 and makes `i` 3. The next `i` reads 3. `--i` makes `i` 2 and gives 2. Now the operators are applied, multiplication first: 2 + 3 × 2 = 8.

```sh
javac --release 21 -Xlint:all -Werror AssignmentExpressions.java
java AssignmentExpressions
```

Expected output:

```text
21
8 4
the condition assigned true and then tested it
9
8 2
```

## The Conditional Operator

**Rule: `condition ? first : second` evaluates the condition and then exactly one of the two other operands; its type is fixed by both operands together, whichever one is chosen.**

`PricingCalculator.java` uses it twice:

```java
return validDiscount
        ? subtotalInCents(line) * discountPercent / 100
        : 0;
```

Only the chosen branch is evaluated. `TernaryTypes.java` proves it with a counter:

```java
int calls = 0;
int chosen = stock > 0 ? ++calls : calls + 100;
```

The type is where the surprises are:

```java
System.out.println(stock > 5 ? 1 : 2.0);
System.out.println(true ? 1 : 2.0);
System.out.println(true ? 'a' : 0);
System.out.println(true ? 'a' : stock);
```

| Operands | Type of the whole expression |
| --- | --- |
| Two values of the same type | That type. |
| Two numeric types | The binary promotion of both. `1` and `2.0` give `double`, so the chosen 1 prints as `1.0`. |
| A `char`, `byte` or `short` and an `int` constant that fits into it | The smaller type. `'a'` and `0` give `char`. |
| A `char` and an `int` variable | `int`. `'a'` and `stock` give `int`, so `a` prints as 97. |
| A primitive and its wrapper | The primitive. The wrapper is unboxed, and unboxing `null` throws `NullPointerException`. |

Conditional operators can be chained, and a chain is grouped from the right:

```java
String size = stock > 10 ? "large" : stock > 2 ? "medium" : "small";
```

This reads as `stock > 10 ? "large" : (stock > 2 ? "medium" : "small")`.

```sh
javac --release 21 -Xlint:all -Werror TernaryTypes.java
java TernaryTypes
```

Expected output:

```text
in stock
2.0
1.0
a
97
1 1
medium
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `=` instead of `==` with a number.**

```java
int stock = 5;
if (stock = 5) {
```

```text
error: incompatible types: int cannot be converted to boolean
```

Fix: `stock == 5`.

**Trap 2: `=` instead of `==` with a `boolean`.**

```java
boolean shipped = false;
if (shipped = true) {
    System.out.println("shipped");
} else {
    System.out.println("waiting");
}
```

It compiles and prints `shipped`. Fix: `if (shipped)` prints `waiting`.

**Trap 3: a range written as in mathematics.**

```java
boolean inRange = 1 <= quantity <= 10;
```

```text
error: bad operand types for binary operator '<='
  first type:  boolean
  second type: int
```

Fix: `1 <= quantity && quantity <= 10`.

**Trap 4: a cast that reaches less far than it looks.**

```java
double price = 7.5;
int doubled = (int) price * 2;
```

`doubled` is 14: the cast made 7 out of 7.5 before the multiplication. Fix: `(int) (price * 2)` is 15.

**Trap 5: a shift distance larger than the type.**

```java
long flag = 1 << 33;
```

`flag` is 2. The shift is done in `int`, where a distance of 33 means 1, and the result is widened afterwards. Fix: `1L << 33` is 8589934592.

**Trap 6: a conditional operator that unboxes.**

```java
Integer fallback = null;
int stock = 0;
Integer limit = stock > 0 ? 10 : fallback;
```

Throws `java.lang.NullPointerException`. The operands are an `int` and an `Integer`, so the type of the expression is `int`, and `fallback` is unboxed. Fix: make both operands wrappers, `stock > 0 ? Integer.valueOf(10) : fallback`, which gives `null`.

**Trap 7: negating a `byte`.**

```java
byte level = 10;
level = -level;
```

```text
error: incompatible types: possible lossy conversion from int to byte
```

Fix: `level = (byte) -level;`.

**Trap 8: `&` and a comparison without parentheses.**

```java
boolean hasExpress = options & express != 0;
```

```text
error: bad operand types for binary operator '&'
  first type:  int
  second type: boolean
```

Fix: `(options & express) != 0`.

## Worked Trace

`CheckoutApplication.java` prices two keyboards at 12,999 cents each with a 15 percent discount:

```java
OrderLine keyboard = new OrderLine("KB-21", 12_999L, 2, true);
int options = PricingCalculator.GIFT_WRAP | PricingCalculator.EXPRESS_SHIPPING;

long subtotal = PricingCalculator.subtotalInCents(keyboard);
long discount = PricingCalculator.discountInCents(keyboard, 15);
long shipping = PricingCalculator.shippingInCents(options);
long total = subtotal - discount + shipping;
```

The methods it calls:

```java
public static long shippingInCents(int options) {
    return hasOption(options, EXPRESS_SHIPPING) ? 1_299 : 499;
}
```

```java
public static int percentageSaved(OrderLine line, int discountPercent) {
    long subtotal = subtotalInCents(line);
    long discount = discountInCents(line, discountPercent);
    return subtotal == 0 ? 0 : (int) (discount * 100 / subtotal);
}
```

| Step | Expression | Types | Value |
| --- | --- | --- | ---: |
| 1 | `GIFT_WRAP \| EXPRESS_SHIPPING` | `int \| int`: `01 \| 10` = `11` | 3 |
| 2 | `unitPriceInCents() * quantity()` | `long * int`, done in `long` | 25998 |
| 3 | `discountEligible() && 15 > 0 && 15 <= 100` | three `boolean` values, all evaluated because none is `false` | `true` |
| 4 | `subtotalInCents(line) * discountPercent / 100` | left to right in `long`: 25998 × 15 = 389970, then whole-number division by 100 | 3899 |
| 5 | `(options & EXPRESS_SHIPPING) != 0` | `11 & 10` = `10`, which is 2, and 2 is not 0 | `true` |
| 6 | `... ? 1_299 : 499` | two `int` values; the `int` is widened to the `long` return type | 1299 |
| 7 | `subtotal - discount + shipping` | left to right in `long`: 25998 - 3899 = 22099, then + 1299 | 23398 |
| 8 | `(int) (discount * 100 / subtotal)` | in `long`: 389900 / 25998 = 14, then cast to `int` | 14 |
| 9 | `(options & GIFT_WRAP) != 0` | `11 & 01` = `01`, which is 1 | `true` |

Step 4 loses 70 hundredths of a cent, because 389970 / 100 is 3899.7 and whole-number division cuts the fraction off. Step 8 shows the consequence: a 15 percent discount is reported as 14 percent saved, since 3899 is slightly less than 15 percent of 25998 and the division is cut off again. Multiplying before dividing, as both lines do, keeps the loss as small as whole numbers allow. Dividing first would be far worse: `15 / 100` is 0.

In step 8 the parentheses around the calculation matter. `(int) discount * 100 / subtotal` would cast only `discount`.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q01 {
    public static void main(String[] args) {
        double price = 9.99;
        int quantity = 3;
        int a = (int) price * quantity;
        int b = (int) (price * quantity);
        double c = (int) price / 2;
        short d = (short) 40_000;
        System.out.println(a + " " + b + " " + c + " " + d);
    }
}
```

- [ ] A. `29 29 4.5 -25536`
- [ ] B. `27 29 4.0 -25536`
- [ ] C. `27 29 4.5 32767`
- [ ] D. `27 30 4.0 -25536`
- [ ] E. `27 29 4.0 32767`

<details><summary>Show answer</summary>

B. For `a`, the cast reaches only `price`: 9 × 3 = 27. For `b`, the product 29.97 is calculated first and then cut to 29. For `c`, the cast gives 9, the division 9 / 2 is whole-number division and gives 4, and the 4 is widened to `4.0`. A cast between whole-number types keeps the low bits: 40,000 - 65,536 = -25536. A is wrong because the cast is applied before the multiplication and the division. C and E are wrong because only a cast from a floating-point value stops at the largest value. D is wrong because a cast cuts off; it does not round.

[Read more](#a-cast-applies-to-the-next-operand-only)
</details>

<br>

2. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q02 {
    public static void main(String[] args) {
        int flags = 0b0110;
        flags |= 1;
        flags &= ~0b0010;
        flags ^= 0b1100;
        System.out.println(flags + " " + (flags << 2) + " " + (flags >> 1) + " " + (-flags >> 1)
                + " " + (-1 >>> 31) + " " + (1 << 32));
    }
}
```

- [ ] A. `9 36 4 -5 1 1`
- [ ] B. `9 36 4 -4 1 0`
- [ ] C. `13 52 6 -7 1 1`
- [ ] D. `9 36 4 -5 -1 0`
- [ ] E. `9 18 4 -5 1 1`

<details><summary>Show answer</summary>

A. `0110 | 0001` is `0111`. `& ~0010` clears the second bit: `0101`. `^ 1100` flips the two top bits: `1001`, which is 9. `9 << 2` is 36 and `9 >> 1` is 4. `-9 >> 1` keeps the sign and rounds towards the smaller number: -5. `-1 >>> 31` leaves a single one bit: 1. `1 << 32` uses the distance 32 % 32 = 0 and stays 1. B is wrong about `-9 >> 1`, which is not -9 / 2, and about the distance 32. C is wrong because `^` clears a bit that is set on both sides. D is wrong because `>>>` fills with zeros. E is wrong because `<< 2` multiplies by 4.

[Read more](#shift-operators)
</details>

<br>

3. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q03 {
    public static void main(String[] args) {
        int a = 2;
        int b = 3;
        int c = a++ * b-- + --a;
        b += a = 5;
        int d = (a = 1) + a++ + a;
        System.out.println(a + " " + b + " " + c + " " + d);
    }
}
```

- [ ] A. `2 7 8 4`
- [ ] B. `2 8 8 4`
- [ ] C. `2 7 9 4`
- [ ] D. `1 7 8 3`
- [ ] E. `2 7 8 3`

<details><summary>Show answer</summary>

A. Third line: `a++` gives 2 (`a` is 3), `b--` gives 3 (`b` is 2), `--a` makes `a` 2 and gives 2; 2 × 3 + 2 = 8. Fourth line: the compound assignment notes the 2 in `b`, then `a = 5` has the value 5, and `b` becomes 7. Fifth line: `(a = 1)` gives 1; `a++` gives 1 and makes `a` 2; the last `a` reads 2; 1 + 1 + 2 = 4. B is wrong because `b` was already lowered to 2 by `b--`. C is wrong because `--a` reads the 3 that `a++` left and gives 2. D and E are wrong because the last `a` sees the increment before it.

[Read more](#an-assignment-is-an-expression)
</details>

<br>

4. What does this code print, line by line? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q04 {
    public static void main(String[] args) {
        int n = 0;
        System.out.println(n == 0 ? 1 : 2.5);
        System.out.println(n != 0 ? 'x' : 120);
        System.out.println(n == 0 ? 'x' : n);
        System.out.println((n == 0 ? 10 : 20L) / 4);
        System.out.println((n == 0 ? 10 : 20.0) / 4);
    }
}
```

- [ ] A. `1`, `120`, `x`, `2`, `2.5`
- [ ] B. `1.0`, `120`, `x`, `2`, `2.5`
- [ ] C. `1.0`, `x`, `120`, `2`, `2.5`
- [ ] D. `1.0`, `x`, `120`, `2.5`, `2.5`
- [ ] E. `1.0`, `x`, `x`, `2`, `2`

<details><summary>Show answer</summary>

C. Line 1: `int` and `double` give `double`, so 1 prints as `1.0`. Line 2: a `char` and the constant 120, which fits into a `char`, give `char`; the chosen 120 prints as the character `x`. Line 3: a `char` and an `int` variable give `int`; the chosen `'x'` prints as 120. Line 4: `int` and `long` give `long`, and 10 / 4 in whole numbers is 2. Line 5: `int` and `double` give `double`, and 10.0 / 4 is 2.5. A is wrong because the type does not depend on the chosen branch. B is wrong because lines 2 and 3 have the types the other way round. D is wrong because `long` division drops the fraction. E is wrong about lines 3 and 5.

[Read more](#the-conditional-operator)
</details>

<br>

5. Choose three. Which lines do not compile? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q05 {
    public static void main(String[] args) {
        int quantity = 5;
        boolean ok = true;
        boolean a = 1 < quantity < 10;
        boolean b = quantity == 5.0;
        boolean c = ok == 1;
        boolean d = !quantity;
        int e = ok ? 1 : 0;
        boolean f = ok & quantity > 3;
        System.out.println("" + a + b + c + d + e + f);
    }
}
```

- [ ] A. `boolean a = 1 < quantity < 10;`
- [ ] B. `boolean b = quantity == 5.0;`
- [ ] C. `boolean c = ok == 1;`
- [ ] D. `boolean d = !quantity;`
- [ ] E. `int e = ok ? 1 : 0;`
- [ ] F. `boolean f = ok & quantity > 3;`

<details><summary>Show answer</summary>

A, C and D. In A, `1 < quantity` is a `boolean`, which cannot be compared with 10. In C, a `boolean` cannot be compared with a number. In D, `!` needs a `boolean`. B compiles: an `int` and a `double` are compared after promotion. E compiles: this is the legal way to turn a `boolean` into a number. F compiles: the comparison `quantity > 3` is applied before `&`, which then has two `boolean` operands.

[Read more](#comparing-values)
</details>

<br>

6. What is the result? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q06 {
    static Integer limit(int stock, Integer fallback) {
        return stock > 0 ? stock * 2 : fallback;
    }

    public static void main(String[] args) {
        System.out.println(limit(4, null));
        System.out.println(limit(0, 7));
        System.out.println(limit(0, null));
        System.out.println("done");
    }
}
```

- [ ] A. `8`, then `7`, then `null`, then `done`
- [ ] B. `8`, then `7`, then a `NullPointerException`
- [ ] C. A `NullPointerException`, and nothing is printed
- [ ] D. `8`, then `7`, then `0`, then `done`
- [ ] E. It does not compile, because the branches have different types.

<details><summary>Show answer</summary>

B. The operands are an `int` and an `Integer`, so the expression has the type `int` and the chosen `Integer` is unboxed. In the first call the `null` branch is not chosen and therefore not evaluated. In the second call 7 is unboxed and boxed again. In the third call `null` is unboxed, which throws. A is wrong because the method never gets as far as returning `null`. C is wrong because only the chosen branch is evaluated. D is wrong because `null` does not become 0. E is wrong because a primitive and its wrapper are a legal pair.

[Read more](#the-conditional-operator)
</details>

<br>

7. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q07 {
    public static void main(String[] args) {
        byte b = 127;
        b++;
        short s = 10;
        s += 5.7;
        char c = 'A';
        c += 1;
        int i = 10;
        i /= 4;
        i <<= 3;
        i -= -i;
        long l = 5;
        l %= 3;
        System.out.println(b + " " + s + " " + c + " " + i + " " + l);
    }
}
```

- [ ] A. `-128 15 B 32 2`
- [ ] B. `128 15 B 32 2`
- [ ] C. `-128 16 B 32 2`
- [ ] D. `-128 15 66 32 2`
- [ ] E. `-128 15 B 0 2`

<details><summary>Show answer</summary>

A. `b++` contains a hidden cast: 128 does not fit and wraps to -128. `s += 5.7` calculates 15.7 and cuts it to 15. `c += 1` gives the `char` `B`. `i /= 4` is 2, `i <<= 3` is 16, and `i -= -i` is 16 - (-16) = 32. `5 % 3` is 2. B is wrong because a `byte` cannot hold 128. C is wrong because the cast cuts off instead of rounding. D is wrong because `c` is still a `char` and prints as a character. E is wrong because subtracting a negative number adds.

[Read more](#unary-operators-promote-too)
</details>

<br>

8. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q08 {
    public static void main(String[] args) {
        int i = 16_777_217;
        float f = i;
        double d = i;
        System.out.println((i == f) + " " + (i == d) + " " + (f == d) + " " + ((int) f == i)
                + " " + ('a' + 1 == 'b') + " " + ((char) ('a' + 1) == 98));
    }
}
```

- [ ] A. `true true true true true true`
- [ ] B. `false true false false true true`
- [ ] C. `true true false false true true`
- [ ] D. `true true false false false true`
- [ ] E. `true true false true true true`

<details><summary>Show answer</summary>

C. Unit 02 showed that this `int` loses its last digit as a `float`: `f` is 16777216. In `i == f`, `i` is promoted to `float` too and loses the same digit, so the two are equal. A `double` holds the value exactly, so `i == d` is `true`. `f == d` promotes `f` to `double`, 16777216.0, which is not 16777217.0. `(int) f` is 16777216, not `i`. `'a' + 1` is the `int` 98 and `'b'` is 98. The last comparison is 98 with 98. A is wrong about `f == d`. B is wrong because the comparison promotes `i` before it compares. D is wrong because a `char` is compared as a number. E is wrong because the cast cannot bring the lost digit back.

[Read more](#comparing-values)
</details>

<br>

9. What does this code print, line by line? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q09 {
    public static void main(String[] args) {
        int a = 17;
        int b = 5;
        System.out.println(a / b * b + a % b);
        System.out.println(-a / b + " " + -a % b + " " + a % -b);
        System.out.println(1 + 2 * 3 - 4 / 2 % 3);
        System.out.println(a + b + "" + a + b);
    }
}
```

- [ ] A. `17`, then `-3 -2 2`, then `5`, then `22175`
- [ ] B. `17`, then `-4 -2 -2`, then `5`, then `22175`
- [ ] C. `17`, then `-3 -2 2`, then `7`, then `2222`
- [ ] D. `19`, then `-3 -2 2`, then `5`, then `175175`
- [ ] E. `17`, then `-3 3 2`, then `5`, then `22175`

<details><summary>Show answer</summary>

A. Line 1: `/`, `*` and `%` are applied before `+`, from left to right: 17 / 5 = 3, 3 × 5 = 15, 17 % 5 = 2, and 15 + 2 = 17. Line 2: whole-number division cuts towards zero, so -17 / 5 is -3; the remainder takes the sign of the left operand, so -17 % 5 is -2 and 17 % -5 is 2. Line 3: 2 × 3 = 6; 4 / 2 = 2 and 2 % 3 = 2; 1 + 6 - 2 = 5. Line 4: 17 + 5 = 22 before the first string, then `17` and `5` are appended. B is wrong about the direction of rounding and the sign of the remainder. C is wrong because `%` is applied before `-`, and because `+` concatenates after the string. D is wrong because the first `+` in line 4 still adds. E is wrong about the sign of -17 % 5.

[Read more](#the-operators-at-a-glance)
</details>

<br>

10. Choose three. Which lines do not compile? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q10 {
    public static void main(String[] args) {
        byte a = 10;
        byte b = 20;
        final byte step = 1;
        a += b;
        a = (byte) a + b;
        byte c = (byte) (a + b);
        byte d = a++;
        byte e = +a;
        byte f = step + 1;
        byte g = a + 1;
        System.out.println(a + b + c + d + e + f + g);
    }
}
```

- [ ] A. `a += b;`
- [ ] B. `a = (byte) a + b;`
- [ ] C. `byte d = a++;`
- [ ] D. `byte e = +a;`
- [ ] E. `byte f = step + 1;`
- [ ] F. `byte g = a + 1;`

<details><summary>Show answer</summary>

B, D and F. In B the cast reaches only `a`; the addition that follows gives an `int`. In D the unary plus promotes `a` to `int`. In F, `a + 1` is an `int`, and `a` is not a constant. A compiles because a compound assignment contains a cast. C compiles because `a++` has the type of the variable, `byte`. E compiles because `step` is `final` and initialised with a constant, so `step + 1` is a constant expression with the value 2, and a constant that fits may be assigned to a `byte`.

[Read more](#unary-operators-promote-too)
</details>

## Practice Lab

Write `CheckoutOptions.java` in a folder of your own: one class with a `main` method that keeps checkout options as flags in one `int` and prices an order with them.

1. Declare three constants: `GIFT_WRAP` as 1, `EXPRESS` as `1 << 1` and `INSURED` as `1 << 2`.
2. Write `static int add(int options, int option)`, `static int remove(int options, int option)` and `static boolean has(int options, int option)` with the bitwise operators.
3. Write `static long totalInCents(long unitPriceInCents, int quantity, int discountPercent, int options)`. The subtotal is price times quantity. A discount percentage from 1 to 100 is applied; any other percentage means no discount. Shipping costs 1,299 cents with `EXPRESS` and 499 without. Gift wrap costs 250 cents for each unit. Insurance costs one fiftieth of the discounted subtotal. Use the conditional operator for each choice, and whole-number arithmetic in `long` throughout.
4. In `main`, start with gift wrap and insurance. Print the options as a number, the result of `has` for each of the three flags, and the total for two units at 12,999 cents with a 15 percent discount.
5. Then add express shipping, remove the gift wrap, and print the same two lines again.
6. Finally print the total for the same order with a discount of 150 percent and no options.
7. Work out all five lines by hand, with a table like the one in the worked trace, before you run it with `java CheckoutOptions.java`.

Try it before you open the model solution in [`solution/CheckoutOptions.java`](solution/CheckoutOptions.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 05](../05-math-stringbuilder-and-precedence/unit-05.md) puts all operators into one precedence table and adds the `Math` class and `StringBuilder`.
