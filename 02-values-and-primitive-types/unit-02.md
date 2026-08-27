# Data Types and Operators

## Goal

This unit establishes the rules Java uses to represent values, convert them, and combine them into expressions. The 1Z0-830 exam frequently places several of these rules in one short snippet: a literal establishes a type, a promotion happens inside an arithmetic expression, assignment conversion either succeeds or fails, and an increment or Boolean operator changes the final result. Read source from declarations outward instead of guessing from a familiar-looking expression.

## Run This Unit Independently

Open this directory and compile only its source file:

```sh
javac DataTypesExample.java
java DataTypesExample
```

`DataTypesExample` has no package declaration and no dependency on another lesson. The generated `.class` file remains local to this unit and is overwritten by the next compilation.

## Primitive Values, References, and Variables

A variable has a declared type, a name, and a value. The eight primitive types hold their values directly: `byte`, `short`, `int`, `long`, `float`, `double`, `char`, and `boolean`. A variable of a reference type holds either a reference to an object or `null`; a `String` variable does not contain all its characters in the way an `int` contains its numeric value.

Integer literals are `int` by default. Use `L` for a `long` literal when the value cannot fit in `int` or when the type matters. Decimal literals are `double` by default, so `3.5f` is needed for `float`. Character literals use single quotes and represent one UTF-16 code unit. String literals use double quotes. `boolean` has only `true` and `false`; Java does not convert an integer to a Boolean condition.

Integral literals may be decimal, binary (`0b1010`), octal (`012`), or hexadecimal (`0xA`); these three nondecimal examples all represent decimal 10. Underscores may separate digits, as in `1_000_000`, but cannot begin or end a literal, touch a decimal point, or appear immediately beside a radix prefix or numeric suffix. Thus `0xCA_FE` compiles, while `_100`, `100_`, `0x_FF`, and `1.0_F` do not.

Every numeric primitive except `boolean` can participate in numeric conversion. A widening conversion is permitted without an explicit cast, such as `int` to `long` or `int` to `float`. Widening preserves the overall magnitude range but does not always preserve an exact value: converting a large `int` to `float`, or a `long` to `float` or `double`, can lose low-order precision. Narrowing conversion requires a cast because range or precision can be lost: `byte small = (byte) 130` produces `-126` because the low eight bits are retained. A constant `int` expression can be assigned to `byte`, `short`, or `char` without a cast only when its value is in range.

## Expression Evaluation

Most arithmetic expressions promote `byte`, `short`, and `char` to `int` before calculation. Consequently, `byte result = first + second` does not compile even when both operands are bytes; the expression has type `int`. A cast may make the assignment compile, but it also makes overflow possible.

Integer division discards the fractional part. `7 / 2` evaluates to `3`; `7 / 2.0` evaluates to `3.5` because the `double` operand promotes the other operand. Remainder uses `%`, and its sign follows the dividend. The increment forms are deliberately distinct: `count++` evaluates to the old value and then increments, while `++count` increments first and evaluates to the new value. In certification questions, expand a dense expression into its individual evaluation steps before deciding its output.

Comparison operators produce `boolean`. `&&` and `||` short-circuit: Java evaluates the right side only when needed. `&` and `|` can also operate on Booleans but evaluate both sides, which matters when the right operand has a side effect or can throw. `==` compares primitive values directly, but compares object references for identity. Use `equals` when two objects should be compared by content, after considering a possible `null` reference.

## Local Type Inference with `var`

`var` is not a type; it asks the compiler to infer the type of a local variable from its initializer. It is permitted only for local variables with an initializer, including loop variables and resource variables. It cannot infer a type from `null`, an untyped array initializer, a lambda expression, or a method reference. It cannot be used for fields, parameters, return types, or multiple declarations in one statement. In the example, `var message = "Java " + 21` is inferred as `String`.

Inference is fixed at compile time. `var counter = 1` declares an `int`, not a variable that can later hold every numeric type. Choose an explicit declared type when it tells a reader something useful, particularly at an API boundary or where an initializer's type is not obvious.

## Reading the Example

The program combines an `int`, a `double`, a `char`, a `boolean`, and an inferred local `String`. The division uses `2.0`, making it floating-point division. The Boolean condition demonstrates `&&`, and `printf` exposes the resulting values without any external library. Change `2.0` to `2` and predict the printed quotient before running it. Then change `whole` to a negative value and trace the Boolean expression.

`main` stores `7` in `whole`, computes `3.5` for `quotient`, checks that `whole > 0` and `initial == 'J'`, and builds the text `Java 21`. The radix literals all print as decimal 10 because spelling changes source representation, not numeric value.

## First Mental Model

A value is a piece of information, such as a number, character, or true/false answer. A type tells Java which operations are valid for that value and how it is represented.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| primitive | A built-in type whose variable stores its value directly. |
| reference | A value that identifies an object or is `null`. |
| promotion | The conversion Java applies to operands before numeric calculation. |
| var | Local-variable syntax that asks the compiler to infer a fixed type. |

## Exam Traps

- An assignment target does not change the type of an arithmetic expression; promotion has already happened.
- `char` is numeric for promotion rules, but a character literal is not a `String`.
- `1 / 0` is a compile-time error for an integer constant expression, while integer division by a nonconstant zero throws `ArithmeticException` at runtime.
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
   - E. `var action = System.out::println;`

<details>
<summary>Show answer</summary>

B and D. `var` needs an initializer from which a concrete type can be inferred. The array creation and arithmetic expression provide one; `null` and a standalone method reference do not.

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

</details>

## Debugging

When a numeric assignment fails, determine the expression type before looking at the destination type. For `var`, inspect the initializer and verify that it supplies one complete type. Separate compiler errors from runtime failures such as integer division by a variable whose value is zero.

## Practice Lab

**Challenge:** Add long, float, and char variables plus equivalent binary, octal, hexadecimal, and grouped literals. Test four invalid literal forms one at a time and record why each fails. Change the divisor from 2.0 to 2. **Verify:** explain literal syntax and the changed expression type.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
