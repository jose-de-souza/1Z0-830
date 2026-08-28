[Index](../README.md)

# Operators, Casting, and Promotion

## Goal

This unit separates the type of an expression from the type of the variable receiving it. That distinction explains many certification questions about arithmetic, casts, overflow, and Boolean evaluation.

## First Mental Model

An expression is a calculation that produces a value and has a type. Java determines operand conversions and the expression type before assigning the result. The destination variable cannot reach backward and change how the calculation occurred.

In this unit's checkout feature, operators calculate a subtotal, percentage discount, shipping choice, total, and option flags. Trace each calculation from its operands through promotion and evaluation to assignment.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| operator | A symbol that requests a calculation or comparison. |
| operand | A value on which an operator acts. |
| precedence | Rules determining which operators group first. |
| associativity | Grouping direction among operators with equal precedence. |
| promotion | Conversion applied to operands before a numeric operation. |
| widening | Conversion to a type with a broader supported range. |
| narrowing | Conversion to a type that can lose range or precision. |
| cast | An explicit request to perform a permitted conversion. |
| short-circuit | Skipping a Boolean operand after the result is known. |
| bit mask | An integer whose individual bits represent independent options. |

## Run This Unit Independently

Open a terminal in this unit's directory:

```sh
javac OrderLine.java PricingCalculator.java CheckoutApplication.java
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

`OrderLine` holds checkout input, `PricingCalculator` owns calculations and option masks, and `CheckoutApplication` combines and displays the results.

## Reading the Checkout Calculation

Trace the feature in order:

1. The order line stores unit price `12_999L`, quantity `2`, and discount eligibility `true`. The `L` makes the price a `long`.
2. `unitPriceInCents() * quantity()` combines `long` and `int`. Binary numeric promotion widens quantity to `long`, so the subtotal is the `long` value `25_998`.
3. Discount validity uses `&&`. Java checks eligibility, then positive percentage, then the upper bound; evaluation stops as soon as one operand is false.
4. `subtotal * 15 / 100` evaluates multiplication and division from left to right. Both operations use `long`; integer division discards the remainder, producing `3_899` cents.
5. `GIFT_WRAP | EXPRESS_SHIPPING` combines option bits `01` and `10` into `11`. `hasOption` uses `&` to test one bit.
6. The conditional operator chooses express shipping price `1_299` because its option bit is set.
7. `subtotal - discount + shipping` groups left to right, producing `23_398`.
8. `percentageSaved` derives the same subtotal and valid discount from the order line. `discount * 100 / subtotal` produces `14`, not `15`, because the earlier discount rounded down to whole cents. For trusted nonnegative order values, the validated discount is bounded by the subtotal, so the explicit cast from `long` to `int` is justified after division.

The record syntax generates `OrderLine` accessors and is developed in Unit 15. Here, focus on expression types and values moving through the calculator.

## Numeric Rules

Java widens safely from smaller integral types toward `int`, `long`, `float`, and `double`. Narrowing requires a cast because information may be lost. Before most arithmetic, `byte`, `short`, and `char` promote to `int`, so adding two bytes produces an int. A cast applies after the expression has been evaluated.

Integer division discards the fractional part. One floating-point operand changes the calculation to floating point. A narrowing conversion retains representable low-order bits; casting 257 to byte produces 1. Overflow in integral arithmetic wraps silently using two's-complement representation.

## Boolean and Assignment Operators

Comparisons produce booleans. `&&` and `||` short-circuit, so the right operand may not execute. `&` and `|` evaluate both Boolean operands and also serve as bitwise operators for integral values. Compound assignment, such as `b += 1`, includes an implicit narrowing conversion that `b = b + 1` does not.

Integral bitwise operators combine bits: `&`, `|`, and `^` compute AND, OR, and XOR, while unary `~` flips every bit. `<<` shifts left with zero fill, `>>` preserves the sign bit, and `>>>` shifts right with zero fill. Shift distances use only five low bits for `int` and six for `long`, so shifting an `int` by 32 is equivalent to shifting it by zero.

The conditional expression `condition ? first : second` evaluates only one result operand. It groups right to left, so `a ? b : c ? d : e` means `a ? b : (c ? d : e)`. Its type depends on both result operands and target context, not merely on the branch selected at runtime.

## Compare Operator Families

| Family | Operators | Result or effect | Checkout example |
| --- | --- | --- | --- |
| Arithmetic | `+ - * / %` | Numeric calculation | `subtotal - discount + shipping` |
| Relational | `< <= > >=` | `boolean` | `discountPercent <= 100` |
| Equality | `== !=` | `boolean` | `(options & option) != 0` |
| Conditional Boolean | `&& ||` | Short-circuit `boolean` | Eligibility and range checks |
| Bitwise integral | `& | ^` | Combines corresponding bits | Store and inspect checkout options |
| Shift | `<< >> >>>` | Moves integral bits | `1 << 1` creates option bit 2 |
| Conditional | `condition ? a : b` | One selected operand | Express or standard shipping |
| Assignment | `= += -= *= /=` | Stores a value | Accumulating a running total |

| Expression | Expression type | Reason |
| --- | --- | --- |
| `12_999L * 2` | `long` | One operand is `long`. |
| `(byte) 257` | `byte` | Explicit narrowing keeps low-order bits. |
| `5 / 2` | `int` | Both operands are `int`. |
| `5 / 2.0` | `double` | One operand is `double`. |
| `1 << 1` | `int` | Unary numeric promotion applies to shift operands. |
| `false && method()` | `boolean` | Right operand is skipped. |

## Boundary and Failure Cases

Integral overflow wraps without an exception. Even a `long` destination cannot prevent earlier `int` overflow: `long total = 50_000 * 50_000;` multiplies as `int` first. Make an operand `long`, as in `50_000L * 50_000`, when the calculation requires that range.

A cast changes the converted value, not the original evaluation rules. `(long) (50_000 * 50_000)` casts an already-overflowed `int`; `(long) 50_000 * 50_000` widens before multiplication. Parenthesis placement therefore changes correctness.

Integer division truncates toward zero, so `-7 / 2` is `-3` and `-7 % 2` is `-1`. Division by integer zero throws `ArithmeticException`, while floating-point division can produce infinity or `NaN`.

Compound assignment includes an implicit cast. Given `byte quantity = 127`, `quantity += 1` compiles and wraps to `-128`, while `quantity = quantity + 1` fails compilation because the expression is `int`. Compilation is not proof that narrowing is safe.

Shift distances are masked: an `int` shift uses only the low five bits, so `1 << 32` equals `1 << 0`. The signed right shift `>>` copies the sign bit; `>>>` shifts in zeros. Bit masks should use distinct powers of two so each option occupies one bit.

The current pricing methods trust nonnegative prices and quantities and do not detect `long` multiplication overflow. They also round percentage discounts down to whole cents. Later decision and exception units add explicit validation and checked arithmetic policies.

## Exam-Level Combinations

Use four passes for dense expressions:

1. Add parentheses required by precedence and associativity.
2. Determine operand promotions and each subexpression type.
3. Evaluate left to right where the grouping permits, recording prefix and postfix side effects.
4. Apply assignment conversion or an explicit cast last.

For `int quantity = 2; long value = 12_999L * quantity++ + 500;`, multiplication uses the old quantity `2` and produces `25_998L`; addition produces `26_498L`; only then is quantity `3`. The destination type did not control these steps.

For `boolean accepted = eligible && stock >= requested || managerOverride;`, `&&` groups before `||`. It means `(eligible && stock >= requested) || managerOverride`. If `eligible` is false, the stock comparison is skipped, but the override is still evaluated because the left side of `||` is false.

For `byte code = (byte) (1 << 7);`, shifting produces the `int` value `128`, then narrowing produces `-128`. Moving the cast to `(byte) 1 << 7` does not make the whole expression a byte: unary promotion converts the cast operand back to `int` for shifting.

## Practical Design Tradeoffs

`PricingCalculator` uses integer cents so addition and subtraction remain exact. Its percentage calculation intentionally applies an explicit rounding policy: integer division rounds toward zero. A production checkout must name its rounding rule and may use `BigDecimal` when tax, currency conversion, or fractional rates require decimal precision.

The `long` subtotal protects ordinary orders from the smaller `int` range, but multiplication can still overflow. Production code can constrain prices and quantities or use `Math.multiplyExact` and translate overflow into a domain failure.

Bit masks compactly represent independent Boolean options and teach integral operators, but an enum set becomes clearer as the option list grows. Numeric flags also require stable bit assignments across persisted or transmitted data.

The calculator keeps expressions in small named methods. That makes promotion, rounding, and short-circuit policies testable without coupling them to console output. `CheckoutApplication` orchestrates one scenario rather than owning pricing rules.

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

[Read more](#numeric-rules)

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

[Read more](#numeric-rules)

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

[Read more](#boolean-and-assignment-operators)

</details>

<br>

4. What value is assigned to `total`?

```java
long total = 50_000 * 50_000;
```

   - [ ] A. `2_500_000_000L`
   - [ ] B. `-1_794_967_296L`
   - [ ] C. Compilation fails because the result exceeds `int`.
   - [ ] D. An exception is thrown.

<details>
<summary>Show answer</summary>

B. Both operands are `int`, so multiplication overflows as `int` before the wrapped value widens to `long`.

[Read more](#boundary-and-failure-cases)

</details>

<br>

5. Which expression calculates the full `long` product before overflow can occur?

   - [ ] A. `(long) (50_000 * 50_000)`
   - [ ] B. `(long) 50_000 * 50_000`
   - [ ] C. `(int) 50_000L * 50_000`
   - [ ] D. `50_000 * (byte) 50_000`

<details>
<summary>Show answer</summary>

B. Casting one operand before multiplication promotes the other operand and makes the operation `long` arithmetic.

[Read more](#boundary-and-failure-cases)

</details>

<br>

6. Given `byte quantity = 127;`, what is the result of `quantity += 1;`?

   - [ ] A. Compilation fails.
   - [ ] B. `quantity` becomes `128`.
   - [ ] C. `quantity` becomes `-128`.
   - [ ] D. An overflow exception is thrown.

<details>
<summary>Show answer</summary>

C. Compound assignment includes narrowing back to `byte`, and integral overflow wraps.

[Read more](#boundary-and-failure-cases)

</details>

<br>

7. What does `1 << 32` evaluate to?

   - [ ] A. `0`
   - [ ] B. `1`
   - [ ] C. `32`
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

B. An `int` shift uses only the low five distance bits; 32 is therefore treated as zero.

[Read more](#boundary-and-failure-cases)

</details>

<br>

8. If `GIFT_WRAP` is `1` and `EXPRESS_SHIPPING` is `2`, which expression enables both options?

   - [ ] A. `GIFT_WRAP && EXPRESS_SHIPPING`
   - [ ] B. `GIFT_WRAP & EXPRESS_SHIPPING`
   - [ ] C. `GIFT_WRAP | EXPRESS_SHIPPING`
   - [ ] D. `GIFT_WRAP ^ GIFT_WRAP`

<details>
<summary>Show answer</summary>

C. Bitwise OR sets every bit present in either option mask, producing `3`.

[Read more](#boolean-and-assignment-operators)

</details>

<br>

9. What is printed?

```java
int quantity = 2;
long value = 100L * quantity++ + 5;
System.out.println(value + ":" + quantity);
```

   - [ ] A. `205:3`
   - [ ] B. `305:3`
   - [ ] C. `205:2`
   - [ ] D. `300:3`

<details>
<summary>Show answer</summary>

A. Postfix increment contributes the old value `2`, then changes quantity to `3`.

[Read more](#exam-level-combinations)

</details>

<br>

10. How does Java group this expression?

```java
eligible && stock >= requested || managerOverride
```

   - [ ] A. `eligible && (stock >= requested || managerOverride)`
   - [ ] B. `(eligible && stock >= requested) || managerOverride`
   - [ ] C. `((eligible && stock) >= requested) || managerOverride`
   - [ ] D. It is ambiguous and does not compile.

<details>
<summary>Show answer</summary>

B. Relational comparison groups before `&&`, and `&&` has higher precedence than `||`.

[Read more](#exam-level-combinations)

</details>

## Debugging

When checkout arithmetic is wrong, rewrite one expression per line and annotate every operand and intermediate result with its type. Add parentheses for intended grouping, then apply promotion before calculating values. Inspect assignment only after the expression is complete.

For a suspicious total, test zero, one, the largest accepted price and quantity, and one value beyond the accepted boundary. Compare `Math.multiplyExact` with ordinary multiplication to expose overflow. For a wrong discount, print the value after multiplication and before division to locate truncation.

For option flags, print binary values with `Integer.toBinaryString`. Verify that each constant contains one distinct bit, OR enables bits, AND tests bits, and XOR toggles bits. For Boolean side effects or exceptions, replace `&` with `&&` only after identifying whether eager evaluation was intended.

## Practice Lab

**Challenge:** Add a `TaxCalculator.java` service and extend checkout pricing without moving arithmetic into `CheckoutApplication`.

1. Calculate tax in cents from a subtotal and a rate expressed in basis points, where `825` means `8.25%`.
2. Ensure multiplication occurs as `long` before division by `10_000`.
3. Add a ternary policy that applies tax to either the pre-discount or post-discount amount.
4. Add a `TAX_EXEMPT` option bit and use short-circuit evaluation to skip tax calculation when it is set.
5. Demonstrate `Math.multiplyExact` with a deliberately excessive input and classify the failure.
6. Print binary option masks and demonstrate OR, AND, and XOR without changing existing flag assignments.

**Deliverable:** The existing checkout feature plus `TaxCalculator.java`, with expected subtotal, discount, tax, shipping, and total output.

**Requirements:** Keep monetary values as `long` cents. State the rounding policy, justify every cast, test zero and maximum accepted inputs, write expected output first, and compile all Unit 04 files after each change.
