[Index](../README.md)

# Values and Primitive Types

## Goal

This unit establishes the rules Java uses to represent values, convert them, and combine them into expressions. The 1Z0-830 exam frequently places several of these rules in one short snippet: a literal establishes a type, a promotion happens inside an arithmetic expression, assignment conversion either succeeds or fails, and an increment or Boolean operator changes the final result. Read source from declarations outward instead of guessing from a familiar-looking expression.

## First Mental Model

A value is one piece of information, such as a quantity, price, weight, character, or true/false answer. A type determines which values a variable can store, which operations Java permits, and how expressions combine those values.

In this unit's storefront feature, a `Product` groups catalog facts, `InventoryCalculator` applies business calculations, and `StorefrontApplication` supplies values and prints results. Follow each value from its literal to a variable, through an expression or method call, and finally to output.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| primitive | One of Java's eight built-in value types. |
| reference | A value that identifies an object or is `null`. |
| variable | A named storage location with a declared or inferred type. |
| literal | Source-code notation for a value, such as `8`, `12_999L`, `'A'`, or `true`. |
| expression | Code that Java evaluates to produce a value. |
| promotion | A numeric conversion Java applies to operands before calculation. |
| cast | An explicit request to convert a value to another compatible type. |
| `var` | Local-variable syntax that asks the compiler to infer one fixed type. |

## Run This Unit Independently

Open this directory and compile the three source files that form the storefront feature:

```sh
javac Product.java InventoryCalculator.java StorefrontApplication.java
java StorefrontApplication
```

Expected output:

```text
Mechanical keyboard inventory value: 103992 cents
Can fulfill 2: true
Shipment weight: 1.7 kg
```

The files have no package declarations and no dependency on another unit. `Product` is the entity, `InventoryCalculator` owns calculations, and `StorefrontApplication` is the entry point.

The boundary cases of this unit are collected in a fourth file that runs on its own:

```sh
javac BoundaryCases.java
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

## Reading the Storefront Feature

Trace the program across the files in this order:

1. `new Product(...)` receives six values. The price literal `12_999L` is a `long`, stock quantity `8` is an `int`, weight `0.85` is a `double`, aisle code `'A'` is a `char`, and active status `true` is a `boolean`. The product name is a `String` reference.
2. `var product` is inferred as `Product`. Inference fixes that type at compilation; `var` does not make the variable dynamically typed.
3. `stockValueInCents` multiplies a `long` price by an `int` quantity. Binary numeric promotion converts the `int` operand to `long`, producing the `long` value `103_992`.
4. `canFulfill` evaluates left to right. Because the product is active, Java checks that requested quantity `2` is positive and that stock `8` is at least `2`. All three operands are true.
5. `shipmentWeightInKilograms` multiplies `double` value `0.85` by `int` value `2`. Promotion produces the `double` result `1.7`.
6. The application prints the three derived values. Underscores improve source readability but do not appear in numeric output.

The `record` declaration is a compact way to define the product data carrier. Java generates its constructor and accessors such as `name()` and `stockQuantity()`. Records are developed fully in Unit 15; here, concentrate on the types and values inside it.

## Primitive Values, References, and Variables

A variable has a declared type, a name, and a value. The eight primitive types hold their values directly: `byte`, `short`, `int`, `long`, `float`, `double`, `char`, and `boolean`. A variable of a reference type holds either a reference to an object or `null`; a `String` variable does not contain all its characters in the way an `int` contains its numeric value.

Integer literals are `int` by default. Use `L` for a `long` literal when the value cannot fit in `int` or when the type matters. Decimal literals are `double` by default, so `3.5f` is needed for `float`. Character literals use single quotes and represent one UTF-16 code unit. String literals use double quotes. `boolean` has only `true` and `false`; Java does not convert an integer to a Boolean condition.

Integral literals may be decimal, binary (`0b1010`), octal (`012`), or hexadecimal (`0xA`); these three nondecimal examples all represent decimal 10. Underscores may separate digits, as in `1_000_000`, but cannot begin or end a literal, touch a decimal point, or appear immediately beside a radix prefix or numeric suffix. Thus `0xCA_FE` compiles, while `_100`, `100_`, `0x_FF`, and `1.0_F` do not.

Every numeric primitive except `boolean` can participate in numeric conversion. A widening conversion is permitted without an explicit cast, such as `int` to `long` or `int` to `float`. Widening preserves the overall magnitude range but does not always preserve an exact value: converting a large `int` to `float`, or a `long` to `float` or `double`, can lose low-order precision. Narrowing conversion requires a cast because range or precision can be lost: `byte small = (byte) 130` produces `-126` because the low eight bits are retained. A constant `int` expression can be assigned to `byte`, `short`, or `char` without a cast only when its value is in range.

## Compare the Primitive Types

| Type | Size | Example value | Storefront use |
| --- | ---: | --- | --- |
| `byte` | 8 bits | `(byte) 100` | Very small signed counts when memory layout truly matters. |
| `short` | 16 bits | `(short) 2_000` | Uncommon in ordinary domain models. |
| `int` | 32 bits | `8` | Stock and requested quantities. |
| `long` | 64 bits | `12_999L` | Money in cents and large identifiers or counts. |
| `float` | 32 bits | `0.85F` | Lower-precision measurements; uncommon in business calculations. |
| `double` | 64 bits | `0.85` | Shipping weight and general floating-point calculations. |
| `char` | 16 bits | `'A'` | One UTF-16 code unit, used here as an aisle code. |
| `boolean` | JVM-dependent storage | `true` | Active/inactive and other two-state decisions. |

The language specifies value ranges and behavior, not a standalone storage size for a `boolean` variable. Numeric primitives are signed except `char`, whose range is `0` through `65_535`.

| Conversion | Example | Explicit cast? | Important limit |
| --- | --- | --- | --- |
| Widening | `long total = 8;` | No | Floating-point targets can still lose precision. |
| Narrowing | `int cents = (int) longCents;` | Yes | High-order bits or fractional data can be lost. |
| Constant assignment | `byte quantity = 100;` | No | The constant value must fit the destination type. |
| Expression promotion | `12_999L * 8` | No | Operand types determine the result before assignment. |

## Expression Evaluation

Most arithmetic expressions promote `byte`, `short`, and `char` to `int` before calculation. Consequently, `byte result = first + second` does not compile even when both operands are bytes; the expression has type `int`. A cast may make the assignment compile, but it also makes overflow possible.

Integer division discards the fractional part. `7 / 2` evaluates to `3`; `7 / 2.0` evaluates to `3.5` because the `double` operand promotes the other operand. Remainder uses `%`, and its sign follows the dividend. The increment forms are deliberately distinct: `count++` evaluates to the old value and then increments, while `++count` increments first and evaluates to the new value. In certification questions, expand a dense expression into its individual evaluation steps before deciding its output.

Comparison operators produce `boolean`. `&&` and `||` short-circuit: Java evaluates the right side only when needed. `&` and `|` can also operate on Booleans but evaluate both sides, which matters when the right operand has a side effect or can throw. `==` compares primitive values directly, but compares object references for identity. Use `equals` when two objects should be compared by content, after considering a possible `null` reference.

## Local Type Inference with `var`

`var` is not a type; it asks the compiler to infer the type of a local variable from its initializer. It is permitted only for local variables with an initializer, including loop variables and resource variables. It cannot infer a type from `null`, an untyped array initializer, a lambda expression, or a method reference. It cannot be used for fields, parameters, return types, or multiple declarations in one statement. For example, `var message = "Java " + 21;` is inferred as `String`; `BoundaryCases.java` proves it by assigning `message` to a `String` variable.

Inference is fixed at compile time. `var counter = 1` declares an `int`, not a variable that can later hold every numeric type. Choose an explicit declared type when it tells a reader something useful, particularly at an API boundary or where an initializer's type is not obvious.

## Boundary and Failure Cases

Every case in this section is executed by `BoundaryCases.java`; its command and expected output are under [Run This Unit Independently](#run-this-unit-independently).

Integer overflow does not throw an exception. `Integer.MAX_VALUE + 1` wraps to `Integer.MIN_VALUE`. A narrowing cast keeps only the low-order bits, so `(byte) 130` produces `-126`. Floating-point values can represent positive infinity, negative infinity, and `NaN`; `0.0 / 0.0` produces `NaN` rather than throwing.

Integer division by a variable whose value is zero throws `ArithmeticException` at runtime. The expression `1 / 0` behaves the same way: it compiles, because a division that cannot complete normally is not a compile-time constant, and it throws `ArithmeticException` when it runs. `javac -Xlint:all` reports the warning `[divzero]` for it, and with `-Werror` that warning stops the build; that is a compiler option at work, not a language rule. Floating-point division by zero produces infinity or `NaN`. A `char` can participate in arithmetic and is promoted to `int`, but a `boolean` never converts to or from a number.

Short-circuiting creates a safety boundary. In `product.active() && requestedQuantity > 0`, the second operand is skipped when the product is inactive. Prefer `&&` and `||` for conditions; Boolean `&` and `|` always evaluate both operands.

## Exam-Level Combinations

Analyze dense numeric snippets in four passes:

1. Determine each literal and variable type.
2. Apply unary and binary numeric promotion to each expression.
3. Evaluate operators in precedence and left-to-right order, including prefix/postfix side effects.
4. Check whether assignment conversion, constant narrowing, or an explicit cast permits the final value.

For `long total = 12_999 * 100_000;`, both literals are `int`, so multiplication occurs as `int` and overflows before the damaged value widens to `long`. Writing `12_999L * 100_000` promotes the second operand first and performs `long` multiplication.

For `byte available = 100; available += 30;`, compound assignment includes an implicit cast and produces `-126`. The superficially similar `available = available + 30` does not compile because addition promotes both operands to `int`.

## Practical Design Tradeoffs

The storefront stores money as a `long` count of cents. Binary floating-point cannot represent every decimal fraction exactly, so `double` is unsuitable for exact currency totals. A later unit introduces `BigDecimal` for arbitrary-precision decimal calculations. A production system must also define currency and overflow limits rather than treating a bare number as a complete monetary model.

An `int` is a natural stock quantity while its range is sufficient. Use a wider type because the domain requires a wider range, not merely because it appears safer. Keep measurements such as shipping weight as `double` only when small binary rounding differences are acceptable.

`InventoryCalculator` separates derived rules from stored product facts. The pure calculations do not mutate `Product`, which makes inputs and outputs easier to test. `StorefrontApplication` remains responsible for constructing the example and displaying results.

This first slice uses trusted literals. `Product` does not yet reject a negative price, stock quantity, or weight, and the calculator assumes a non-null product. Unit 05 adds decisions that can validate values, while Unit 16 adds exceptions for reporting invalid input. Until then, treat nonnegative values and a non-null product as explicit preconditions.

## Exam Traps

- An assignment target does not change the type of an arithmetic expression; promotion has already happened.
- `char` is numeric for promotion rules, but a character literal is not a `String`.
- `1 / 0` is not a compile-time error. It compiles and throws `ArithmeticException` at runtime, exactly like integer division by a nonconstant zero; only `-Xlint:all -Werror` turns its `[divzero]` warning into a failed build.
- Floating-point division by zero does not throw `ArithmeticException`; it can produce infinity or `NaN`.
- A leading zero makes an integer literal octal; `08` does not compile because 8 is not an octal digit.
- Underscores separate digits but cannot touch a prefix, suffix, or decimal point.
- `var name = null` and `var values = {1, 2}` do not compile because neither initializer identifies a complete type.

## Quiz

1. Choose two. Which declarations compile?
   - [ ] A. `var count;`
   - [ ] B. `var names = new String[] {"Ada"};`
   - [ ] C. `var empty = null;`
   - [ ] D. `var ratio = 4 / 2.0;`
   - [ ] E. `var action = System.out::println;`

<details>
<summary>Show answer</summary>

B and D. `var` needs an initializer from which a concrete type can be inferred. The array creation and arithmetic expression provide one; `null` and a standalone method reference do not.

[Read more](#local-type-inference-with-var)

</details>

<br>

2. What is printed by `System.out.println(5 / 2 + 5 / 2.0);`?
   - [ ] A. `4`
   - [ ] B. `4.5`
   - [ ] C. `5.0`
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

B. The first division is integer division and produces `2`; the second produces `2.5`. Addition promotes the first result to `double`.

[Read more](#expression-evaluation)

</details>

<br>

3. Choose two. Which literals compile?
   - [ ] A. `int a = 0b10_10;`
   - [ ] B. `int b = 08;`
   - [ ] C. `double c = 1_.5;`
   - [ ] D. `long d = 1_000L;`

<details>
<summary>Show answer</summary>

A and D. Underscores may separate digits. Eight is invalid in an octal literal, and an underscore cannot touch the decimal point.

[Read more](#primitive-values-references-and-variables)

</details>

<br>

4. What is the type and value of `12_999L * 8`?

   - [ ] A. `int` with value `103_992`
   - [ ] B. `long` with value `103_992`
   - [ ] C. `double` with value `103_992.0`
   - [ ] D. It does not compile because the operands differ.

<details>
<summary>Show answer</summary>

B. The `L` makes the first operand a `long`, so binary numeric promotion converts `8` to `long` before multiplication.

[Read more](#compare-the-primitive-types)

</details>

<br>

5. Which replacement makes this code compile without changing the operands?

```java
byte stock = 10;
byte incoming = 20;
byte total = stock + incoming;
```

   - [ ] A. `byte total = (byte) (stock + incoming);`
   - [ ] B. `byte total = stock + (byte) incoming;`
   - [ ] C. `var total;`
   - [ ] D. `boolean total = stock + incoming;`

<details>
<summary>Show answer</summary>

A. Addition promotes both `byte` operands to `int`; an explicit cast is required to narrow the result.

[Read more](#expression-evaluation)

</details>

<br>

6. What is the value of `(byte) 130`?

   - [ ] A. `130`
   - [ ] B. `127`
   - [ ] C. `-126`
   - [ ] D. The cast throws an exception.

<details>
<summary>Show answer</summary>

C. Narrowing retains the low eight bits; Java does not throw for primitive numeric overflow.

[Read more](#boundary-and-failure-cases)

</details>

<br>

7. Given `boolean active = false`, which expression avoids evaluating `10 / 0 > 1`?

   - [ ] A. `active & 10 / 0 > 1`
   - [ ] B. `active && 10 / 0 > 1`
   - [ ] C. `active | 10 / 0 > 1`
   - [ ] D. `!active && 10 / 0 > 1`

<details>
<summary>Show answer</summary>

B. The false left operand determines the result of `&&`, so Java skips the right operand.

[Read more](#boundary-and-failure-cases)

</details>

<br>

8. What type does Java infer for `var price = 12_999L;`?

   - [ ] A. `int`
   - [ ] B. `long`
   - [ ] C. `Long`
   - [ ] D. A type that changes with later assignments

<details>
<summary>Show answer</summary>

B. The literal suffix determines `long`, and local type inference fixes that primitive type at compile time.

[Read more](#local-type-inference-with-var)

</details>

<br>

9. What is printed by `System.out.println('A' + 1);`?

   - [ ] A. `A1`
   - [ ] B. `B`
   - [ ] C. `66`
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

C. Numeric promotion converts the `char` value for `A`, which is 65, to `int` before addition.

[Read more](#boundary-and-failure-cases)

</details>

<br>

10. Choose two. Which expressions complete normally?

   - [ ] A. `int result = 1 / 0;`
   - [ ] B. `int zero = 0; int result = 1 / zero;`
   - [ ] C. `double result = 1.0 / 0.0;`
   - [ ] D. `double result = 0.0 / 0.0;`

<details>
<summary>Show answer</summary>

C and D. They produce positive infinity and `NaN`. A and B both compile and throw `ArithmeticException` at runtime.

[Read more](#boundary-and-failure-cases)

</details>

## Debugging

When a storefront calculation fails, classify the phase and then inspect types before values:

```java
long stockValue = 12_999 * 200_000;
```

This compiles but multiplies as `int` and can overflow before assignment. Add `L` to one operand so multiplication occurs as `long`.

```java
byte total = currentStock + incomingStock;
```

This fails to compile because arithmetic promotes both operands to `int`. Prefer an `int` quantity; cast only when the domain guarantees the narrowed range.

```java
var product = null;
```

This fails to compile because `null` supplies no type for inference. Declare an explicit reference type if null is genuinely required.

```java
boolean available = product.active() & requested > 0 & product.stockQuantity() >= requested;
```

This compiles, but `&` evaluates every condition. Use `&&` for a decision whose later checks should be skipped after the result is known.

For each failure, write the literal and operand types above the expression, apply promotion, and only then inspect assignment. Test boundary values such as zero, one, the maximum expected quantity, and one value beyond it.

## Practice Lab

**Challenge:** Add a `ReorderCalculator.java` service that calculates how many units must be ordered to reach a target stock level and the order value in cents. Update `StorefrontApplication` to print the result. Keep `Product` unchanged.

**Deliverable:** The existing three-file storefront plus the new calculator, all independently compiling in this unit.

**Requirements:** Use `int` for quantities and `long` for money. Reject or safely handle a negative target. Ensure multiplication occurs as `long`, test target values below, equal to, and above current stock, and record expected output before running the program. Explain why `double` is not used for the order value.
