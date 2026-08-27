# Operators, Casting, and Promotion

## Goal

This unit separates the type of an expression from the type of the variable receiving it. That distinction explains many certification questions about arithmetic, casts, overflow, and Boolean evaluation.

## Run This Unit Independently

Open a terminal in this unit's directory:

```text
javac OperatorsExample.java
java OperatorsExample
```

## Numeric Rules

Java widens safely from smaller integral types toward `int`, `long`, `float`, and `double`. Narrowing requires a cast because information may be lost. Before most arithmetic, `byte`, `short`, and `char` promote to `int`, so adding two bytes produces an int. A cast applies after the expression has been evaluated.

Integer division discards the fractional part. One floating-point operand changes the calculation to floating point. A narrowing conversion retains representable low-order bits; casting 257 to byte produces 1. Overflow in integral arithmetic wraps silently using two's-complement representation.

## Boolean and Assignment Operators

Comparisons produce booleans. `&&` and `||` short-circuit, so the right operand may not execute. `&` and `|` evaluate both Boolean operands and also serve as bitwise operators for integral values. Compound assignment, such as `b += 1`, includes an implicit narrowing conversion that `b = b + 1` does not.

Integral bitwise operators combine bits: `&`, `|`, and `^` compute AND, OR, and XOR, while unary `~` flips every bit. `<<` shifts left with zero fill, `>>` preserves the sign bit, and `>>>` shifts right with zero fill. Shift distances use only five low bits for `int` and six for `long`, so shifting an `int` by 32 is equivalent to shifting it by zero.

The conditional expression `condition ? first : second` evaluates only one result operand. It groups right to left, so `a ? b : c ? d : e` means `a ? b : (c ? d : e)`. Its type depends on both result operands and target context, not merely on the branch selected at runtime.

## Reading the Example

The byte value promotes for addition, 257 narrows to 1, and a comparison evaluates to `true`. The bitwise line distinguishes signed and unsigned shifts. `false && evaluated()` skips its helper, while `false & evaluated()` invokes it, leaving one recorded evaluation. The right-associated ternary classifies 257 as `medium`.

Adding `1` to the `byte` value `10` promotes it to `int`, so `promoted` becomes `11`. Casting `257` to `byte` narrows it to `1`, and the comparison `number > 0` is true, producing `11 1 true`.

## First Mental Model

An expression is a small calculation. Java first evaluates that calculation, determines its type, and only then assigns the result to a variable.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| operand | A value on which an operator acts. |
| promotion | Conversion applied before a numeric operation. |
| cast | An explicit request to convert a value to another type. |
| short-circuit | Skipping the right operand when a Boolean result is already known. |

## Exam Traps

- An assignment target does not change a prior expression's type.
- `5 / 2` is 2; `5 / 2.0` is 2.5.
- A cast can make code compile while changing the value.
- Short-circuiting can prevent exceptions and side effects.
- `^` is XOR, not exponentiation; `~` flips every bit of a promoted integral value.
- `>>` preserves sign while `>>>` shifts in zero bits.
- Nested conditional expressions associate from right to left.

## Quiz

Answer each option independently before opening the feedback.

1. What happens when Java compiles this statement?

   ```java
   byte b = 1;
   b = b + 1;
   ```

   - [ ] A. It compiles and assigns `2` to `b`.
   - [ ] B. It does not compile because `b + 1` has type `int`.
   - [ ] C. It throws `ArithmeticException` at runtime.
   - [ ] D. It assigns `1` to `b`.

<details>
<summary>Show answer</summary>

B. Binary numeric promotion turns the `byte` expression into `int`; an explicit cast or compound assignment is required.

</details>

<br>

2. Choose two. Which are widening conversions from `int`?

   - [ ] A. `int` to `long`
   - [ ] B. `int` to `double`
   - [ ] C. `int` to `byte`
   - [ ] D. `int` to `boolean`

<details>
<summary>Show answer</summary>

A and B. Both are widening primitive conversions. Widening does not necessarily preserve exact precision, but `byte` is narrower and `boolean` is not numeric.

</details>

<br>

3. What does `false && test()` guarantee?

   - [ ] A. `test()` runs once.
   - [ ] B. `test()` is skipped.
   - [ ] C. Both operands become integers.
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

B. `&&` short-circuits when its left operand already determines the result.

</details>

## Debugging

When an arithmetic assignment does not compile, write down the promoted type of each operand and of the result. Add a cast only after deciding whether narrowing and overflow are acceptable.

## Practice Lab

**Challenge:** Print integer and floating division, narrowing, XOR, complement, and all three shifts. Compare `&&` with `&` using an observable helper, then parenthesize a nested ternary's grouping. **Verify:** predict every value and side effect before running.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
