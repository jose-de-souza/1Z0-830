[Index](../README.md)

# Math, StringBuilder, and Expression Precedence

## Goal

Evaluate expressions by grouping, type, and runtime order; use `Math` APIs with their exact numeric contracts; and assemble editable checkout text with `StringBuilder`.

## Vocabulary and Purpose

**Precedence** determines how operators group when parentheses are absent. **Associativity** determines grouping when adjacent operators share a precedence level. Neither concept alone tells you every runtime step: after grouping, Java evaluates operands from left to right, except that short-circuit and conditional operators may skip operands.

**Numeric promotion** converts operands to a type used by an operation. Promotion can change division, overflow, comparison, and result type before a value is assigned.

The `Math` class provides static numeric operations. Some return approximations in floating-point types; others perform exact integer arithmetic and throw when a result cannot fit.

`StringBuilder` is a mutable sequence of characters. Unlike repeated String concatenation, one builder can append and edit text in place. Its indexes always refer to the current sequence after all earlier mutations.

This unit builds a checkout breakdown and receipt:

| Responsibility | Type |
| --- | --- |
| Immutable pricing input | `PricingInputs` |
| Immutable calculated output | `PriceBreakdown` |
| Grouped and checked arithmetic | `CheckoutPriceCalculator` |
| Mutable receipt assembly | `ReceiptTextBuilder` |
| Runnable expression and boundary trace | `CheckoutPricingApplication` |

Money remains in integer cents. That avoids binary floating-point representation errors in the business calculation while still allowing this unit to demonstrate floating-point promotion separately.

## Run This Unit Independently

Open this directory and run:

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

Remove generated `.class` files before compiling again from a clean state.

## Minimal Runnable Example

Precedence changes the first two values; promotion changes the third:

```java
int defaultGrouping = 2 + 3 * 4;      // 14
int explicitGrouping = (2 + 3) * 4;   // 20
double promotedDivision = 7 / 2.0;    // 3.5
```

The checkout calculation names every business step:

```java
int subtotal = Math.multiplyExact(unitPriceCents, quantity);
int discount = subtotal * discountPercent / 100;
int points = Math.clamp(requestedPoints, 0, subtotal - discount);
int total = Math.addExact(
        Math.subtractExact(subtotal, discount + points),
        shippingCents);
```

The receipt starts as appended lines and then edits the current character buffer:

```java
receipt.insert(0, "CHECKOUT\n");
int shippingLabel = receipt.indexOf("Shipping");
receipt.replace(shippingLabel,
        shippingLabel + "Shipping".length(), "Delivery");
```

## Reading the Example

Read the example in three passes.

1. In `CheckoutPricingApplication`, group each expression before calculating it. Notice that `2.0` promotes division to `double` before assignment.
2. In `CheckoutPriceCalculator`, trace cents through subtotal, discount, points, shipping, and package count. The requested `5000` points are clamped to `3375`, the merchandise amount remaining after discount.
3. In `ReceiptTextBuilder`, write the buffer after every append, insert, replace, and delete. Search operations compute indexes from the current text rather than relying on offsets from an earlier version.

The result records are printed with their generated `toString`, which makes each arithmetic field visible. Object-contract mechanics remain separate from the expression and mutable-text behavior taught here.

## Step-by-Step Execution Trace

### Expression Trace

1. In `2 + 3 * 4`, multiplication groups first and produces `12`.
2. Addition produces `14`.
3. In `(2 + 3) * 4`, parentheses produce `5` before multiplication produces `20`.
4. In `7 / 2.0`, the `int` operand is promoted to `double`; division produces `3.5`.

### Price Trace

1. `multiplyExact(1250, 3)` produces a subtotal of `3750` cents.
2. Multiplication binds before division in `3750 * 10 / 100`, producing a discount of `375`.
3. The post-discount merchandise amount is `3375`.
4. `Math.clamp(5000, 0, 3375)` limits applied points to `3375`.
5. Subtraction produces zero merchandise cents.
6. `addExact(0, 499)` adds shipping for a final total of `499`.
7. `ceilDiv(3, 2)` calculates two packages without converting to floating point.

### Receipt Trace

The initial append phase produces:

```text
Order O-901
Subtotal: 3750
Discount: 375
Shipping: 499
Points: 3375
Total: 499
Packages: 2
```

Then each mutation uses the current text:

1. `insert(0, "CHECKOUT\n")` adds a heading before index zero.
2. `indexOf("Shipping")` finds the shifted label after insertion.
3. `replace(start, end, "Delivery")` replaces the half-open range containing `Shipping`.
4. `indexOf("Points:")` finds the optional points line.
5. `indexOf("\n", pointsLine) + 1` includes that line's newline.
6. `delete(pointsLine, pointsLineEnd)` removes the full half-open range.
7. `toString()` creates the immutable receipt returned to the caller.

Finally, `multiplyExact(Integer.MAX_VALUE, 2)` cannot fit in an `int`, so it throws `ArithmeticException` instead of silently wrapping.

## Operator Mechanics

From tighter to looser grouping, the most commonly tested operator levels are:

| Level | Operators | Associativity |
| --- | --- | --- |
| Postfix | `expr++`, `expr--` | Left to right |
| Unary | `++expr`, `--expr`, `+`, `-`, `!`, `~`, cast | Right to left |
| Multiplicative | `*`, `/`, `%` | Left to right |
| Additive | `+`, `-` | Left to right |
| Shift | `<<`, `>>`, `>>>` | Left to right |
| Relational | `<`, `<=`, `>`, `>=`, `instanceof` | Left to right |
| Equality | `==`, `!=` | Left to right |
| Bitwise | `&`, then `^`, then `|` | Left to right |
| Conditional AND/OR | `&&`, then `||` | Left to right |
| Conditional | `?:` | Right to left |
| Assignment | `=`, `+=`, `-=`, and others | Right to left |

Precedence gives an expression tree. For example:

```java
boolean eligible = quantity > 0 && member || manager;
```

It groups as:

```java
boolean eligible = ((quantity > 0) && member) || manager;
```

Use parentheses when they clarify intent, even when precedence already produces the desired grouping.

Operators at one level usually associate left to right:

```java
int value = 20 / 5 * 2; // (20 / 5) * 2 == 8
int other = 20 - 5 - 2; // (20 - 5) - 2 == 13
```

Assignment associates right to left:

```java
int first;
int second;
first = second = 7;
```

Both variables receive `7` because the right assignment produces the value assigned to `first`.

## Evaluation Order and Side Effects

Java evaluates operands from left to right after grouping. Consider:

```java
int index = 1;
int result = index++ + index * 2;
```

The left operand of `+` yields `1`, then increments `index` to `2`. The right operand computes `2 * 2`, so the result is `5` and the final index is `2`.

Precedence does not make the multiplication execute before the left operand of addition. It determines that the right side is the grouped expression `index * 2`; operand evaluation still begins on the left.

Short-circuit operators skip work:

```java
boolean valid = quantity > 0 && inventory.reserve(quantity);
```

If `quantity > 0` is false, `reserve` is not called. `||` skips its right operand when the left operand is true.

The non-short-circuit Boolean operators `&` and `|` evaluate both operands:

```java
boolean valid = quantity > 0 & inventory.reserve(quantity);
```

They also operate bitwise on integral operands. Know the operand types before interpreting the symbol.

The conditional operator evaluates its condition and exactly one branch:

```java
int fee = expedited ? expressFee() : standardFee();
```

The unchosen method is not called.

## Promotion, Division, and Assignment

Binary numeric promotion generally promotes `byte`, `short`, and `char` operands to `int`. If either operand is `double`, the operation uses `double`; otherwise `float`, then `long`, then `int` wins.

```java
byte quantity = 3;
byte packages = 2;
int combined = quantity + packages;
```

The addition result is `int`, not `byte`.

Integer division discards the fractional part toward zero:

```java
int positive = 7 / 3;  // 2
int negative = -7 / 3; // -2
```

Promotion must happen before division to retain a fraction:

```java
double lost = 7 / 2;     // int division 3, then widened to 3.0
double kept = 7 / 2.0;   // double division 3.5
```

Compound assignment includes an implicit cast:

```java
short count = 3;
count += 4; // roughly count = (short) (count + 4)
```

`count = count + 4` does not compile without an explicit cast because the addition is promoted to `int`.

Increment also includes conversion back to the variable type. Overflow can therefore occur without a compiler error:

```java
byte maximum = 127;
maximum++; // -128
```

## Overflow and Exact Arithmetic

Ordinary integer arithmetic wraps in two's-complement form:

```java
int wrapped = Integer.MAX_VALUE + 1; // Integer.MIN_VALUE
```

Java does not automatically report this overflow. The exact methods throw `ArithmeticException`:

| Method | Checked operation |
| --- | --- |
| `addExact` | Addition |
| `subtractExact` | Subtraction |
| `multiplyExact` | Multiplication |
| `incrementExact` | Add one |
| `decrementExact` | Subtract one |
| `negateExact` | Unary negation |
| `toIntExact` | Narrow `long` to `int` |

The calculator uses exact multiplication for unit price times quantity and exact operations for the final total. It does not use exact arithmetic around `subtotal * discountPercent`, so a production calculator with unrestricted inputs should also protect or widen that intermediate expression.

Widen before an operation, not afterward:

```java
long tooLate = largeInt * largeInt;          // int multiplication may overflow
long widened = (long) largeInt * largeInt;   // long multiplication
```

The cast changes the operation type because it applies to an operand.

## Remainder, Floor Division, and Ceiling Division

Ordinary `/` truncates toward zero, and `%` satisfies:

$$
(a / b) \times b + (a \% b) = a
$$

For `-7 / 3`, the quotient is `-2` and remainder is `-1`.

`Math.floorDiv` rounds the quotient toward negative infinity. `Math.floorMod` supplies the matching remainder:

```java
Math.floorDiv(-7, 3) // -3
Math.floorMod(-7, 3) // 2
```

The identity still holds: $(-3 \times 3) + 2 = -7$.

`Math.ceilDiv` rounds toward positive infinity:

```java
Math.ceilDiv(7, 3)  // 3
Math.ceilDiv(-7, 3) // -2
```

This is useful for package counts when each package has fixed capacity. It avoids fragile formulas such as `(quantity + capacity - 1) / capacity`, whose addition can overflow and whose negative-input behavior may be surprising.

Division by integer zero throws `ArithmeticException`. Floating-point division by zero follows IEEE 754 and can produce infinity or NaN.

## Math API Mechanics

`Math` is in `java.lang`, so no import is needed. Its methods are static and frequently overloaded.

| Method | Key contract |
| --- | --- |
| `abs` | Magnitude, with a minimum-value overflow edge for integer types. |
| `min`, `max` | Select one operand under numeric comparison rules. |
| `clamp` | Constrain a value to an inclusive lower and upper bound. |
| `ceil`, `floor` | Integral-valued `double` toward positive or negative infinity. |
| `round` | Nearest integral `long` for `double`, `int` for `float`. |
| `sqrt` | Square root as `double`; negative input produces NaN. |
| `pow` | Floating-point exponentiation. |
| `hypot` | Computes $\sqrt{x^2 + y^2}$ with improved overflow/underflow behavior. |
| `random` | Pseudorandom `double` in $[0.0, 1.0)$. |

Negative rounding is easy to reverse mentally:

```java
Math.floor(-2.7) // -3.0
Math.ceil(-2.7)  // -2.0
Math.round(-2.5) // -2
```

`round` behaves as if taking `floor(value + 0.5)` for finite values, so ties do not mean "away from zero."

`Math.abs(Integer.MIN_VALUE)` is still negative because positive `2147483648` cannot fit in `int`. `Math.absExact` throws for that boundary.

`Math.clamp(value, min, max)` includes both bounds and throws `IllegalArgumentException` when the minimum is greater than the maximum. Floating-point clamp also has NaN and signed-zero details; read the overload contract when those values are possible.

`Math.random()` is not suitable for secrets, tokens, or security-sensitive identifiers. It is also nondeterministic, so this unit does not include it in exact output.

## Floating-Point Boundaries

Binary floating-point cannot represent every decimal fraction exactly:

```java
double total = 0.1 + 0.2;
System.out.println(total == 0.3); // false
```

Special values include positive infinity, negative infinity, and NaN:

```java
1.0 / 0.0        // Infinity
-1.0 / 0.0       // -Infinity
0.0 / 0.0        // NaN
Math.sqrt(-1.0)  // NaN
```

NaN is unequal to every value, including itself:

```java
double value = Double.NaN;
value == value;          // false
Double.isNaN(value);     // true
```

For currency, integer minor units or `BigDecimal` with an explicit rounding policy are common choices. `BigDecimal` is not a `Math` method and has its own scale/equality contracts. This example uses integer cents so percentage truncation is deliberate and visible.

## StringBuilder Construction and Capacity

Common constructors are:

```java
new StringBuilder();          // empty, initial capacity 16
new StringBuilder(96);        // empty, explicit capacity
new StringBuilder("Order");   // content plus additional capacity
```

`length()` is the number of UTF-16 code units currently stored. `capacity()` is available storage before growth is needed. Capacity is not a maximum and normally does not shrink when content is deleted.

When appending exceeds capacity, the builder grows according to an implementation policy. Code should not depend on the exact grown capacity except where the API specifies a minimum effect. `ensureCapacity` requests room; `trimToSize` may reduce storage.

Appending primitives converts them to text:

```java
receipt.append("Total: ").append(499);
```

Most mutation methods return the same builder, enabling chains. The identity remains the same:

```java
StringBuilder receipt = new StringBuilder();
boolean same = receipt == receipt.append("Order"); // true
```

`StringBuilder` is not synchronized. Do not mutate one instance concurrently without external protection. Usually keep it confined to one method or thread.

## StringBuilder Mutation Mechanics

Indexes are zero-based UTF-16 positions. The main methods are:

| Method | Mutation |
| --- | --- |
| `append(value)` | Add at the end. |
| `insert(offset, value)` | Add before `offset`. |
| `delete(start, end)` | Remove half-open range `[start, end)`. |
| `deleteCharAt(index)` | Remove one code unit. |
| `replace(start, end, text)` | Replace half-open range. |
| `setCharAt(index, value)` | Replace one code unit. |
| `reverse()` | Reverse the current sequence. |
| `setLength(n)` | Truncate or extend. |

After every mutation, later indexes refer to new content. Searching immediately before replacement is safer than embedding a stale numeric offset:

```java
int start = receipt.indexOf("Shipping");
receipt.replace(start, start + "Shipping".length(), "Delivery");
```

`delete` permits an end greater than current length by treating it as the current length, but its start must be valid and not exceed end. Other methods have their own boundary contracts; do not generalize one method's forgiving behavior to all builder methods.

`setLength` truncates when shorter. When longer, it appends null characters `\u0000`, not spaces. These may look invisible when printed, so inspect integer character values when debugging.

`reverse` operates over UTF-16 while preserving valid surrogate pairs according to its contract. Character counting and user-perceived grapheme handling can require APIs beyond simple builder indexes.

## Snapshots, Identity, and Content

`toString()` creates an immutable String snapshot:

```java
StringBuilder builder = new StringBuilder("Order");
String snapshot = builder.toString();
builder.append(" O-901");
```

`snapshot` remains `"Order"`; it is not a live view.

`StringBuilder` inherits identity-based `equals` from `Object`:

```java
new StringBuilder("abc").equals(new StringBuilder("abc")) // false
```

Compare content through Strings or a deliberate character-sequence operation:

```java
first.toString().equals(second.toString())
```

Do not use a mutable builder as a stable map key. Mutation would also make any content-based key strategy dangerous unless a snapshot is taken.

## Comparison Tables

### Grouping Versus Execution

| Concept | Question |
| --- | --- |
| Precedence | Which operators form subexpressions? |
| Associativity | How do equal-precedence operators group? |
| Evaluation order | Which operand is evaluated first at runtime? |
| Short-circuiting | Is an operand evaluated at all? |
| Promotion | Which numeric type performs the operation? |

### Numeric Division

| Expression | Result | Rule |
| --- | --- | --- |
| `7 / 2` | `3` | Integer division toward zero. |
| `7 / 2.0` | `3.5` | Binary promotion to `double`. |
| `-7 / 3` | `-2` | Integer division toward zero. |
| `floorDiv(-7, 3)` | `-3` | Quotient toward negative infinity. |
| `ceilDiv(7, 3)` | `3` | Quotient toward positive infinity. |

### String and StringBuilder

| Property | `String` | `StringBuilder` |
| --- | --- | --- |
| Mutable | No | Yes |
| Content equality with `equals` | Yes | No, identity inherited from `Object` |
| Thread-safe mutation | Not applicable | No |
| Editing methods | Return new Strings | Usually mutate and return same builder |
| Snapshot boundary | Already immutable | `toString()` creates String snapshot |

## Boundary and Failure Cases

### Overflow Before Widening

```java
long total = Integer.MAX_VALUE * 2;
```

The multiplication occurs as `int` and wraps before assignment. Cast an operand or use an exact method.

### Percentage Truncation

```java
int discount = subtotal * percent / 100;
```

Integer division discards fractional cents. This can be intentional, but the business rule must state whether to truncate, round, or retain higher precision.

### Invalid Clamp Bounds

A minimum greater than maximum throws `IllegalArgumentException`. Validate dynamic policy bounds before applying them.

### Minimum Absolute Value

`Math.abs(Integer.MIN_VALUE)` returns `Integer.MIN_VALUE`. Use `absExact` when silent overflow is unacceptable.

### NaN Comparison

Relational comparisons with NaN are false, and NaN is not equal to itself. Use `Double.isNaN` or `Float.isNaN`.

### Builder Index Drift

Inserting a heading shifts every later index. Compute indexes from current content or update an explicit index model after each mutation.

### Missing Search Text

`indexOf` returns `-1`. Passing that result to `replace`, `delete`, or `setCharAt` produces an index exception. Check optional sections before editing.

### Aliased Builder Mutation

Two variables can reference one builder. Mutation through either variable changes the same character sequence. Take a String snapshot when an immutable boundary is required.

### Null Append

Appending a null reference writes the four characters `"null"`; it does not throw merely because the reference is null. Other overload selection and operations on the reference can still throw.

## Exam-Level Combinations

Use this sequence for dense expression questions:

1. Apply parentheses and precedence to draw subexpressions.
2. Resolve prefix/postfix side effects.
3. Determine operand evaluation from left to right.
4. Mark skipped short-circuit or conditional branches.
5. Apply unary and binary numeric promotion.
6. Perform division, remainder, overflow, and casts in the operation type.
7. Apply assignment conversion last.

Consider:

```java
int number = 2;
int result = number++ * 3 + ++number;
```

The postfix operand yields `2`, then `number` becomes `3`. Multiplication gives `6`. The prefix increment changes `number` to `4` and yields `4`. The result is `10`, and final `number` is `4`.

For builders, replace that sequence with a mutation table:

| Step | Operation | Current text |
| --- | --- | --- |
| 0 | Construct | `Order` |
| 1 | `append("-901")` | `Order-901` |
| 2 | `insert(5, " O")` | `Order O-901` |
| 3 | `replace(0, 5, "Receipt")` | `Receipt O-901` |
| 4 | `delete(7, 9)` | `Receipt-901` |

Never apply step four's indexes to step zero's text.

A combined trap is:

```java
StringBuilder builder = new StringBuilder("12");
int value = builder.append(3).length() * 2;
```

`append(3)` mutates content to `"123"` and returns the same builder. `length()` is `3`, so value is `6`.

## Practical Design Tradeoffs

Use parentheses and named intermediate values for business calculations. Compact expressions are not better when they hide rounding or overflow policy.

Keep currency in a representation whose precision and rounding are explicit. Integer cents work for fixed minor-unit calculations within range; `BigDecimal` is appropriate when scale and decimal rounding need richer control.

Use exact arithmetic where overflow means invalid business data. If high ranges are legitimate, widen the model rather than catching overflow as ordinary flow.

Use `floorDiv`, `floorMod`, and `ceilDiv` when their rounding direction matches the domain. Their names communicate intent better than hand-built formulas.

Use one local `StringBuilder` for multi-step mutable assembly. Return a String at the API boundary so callers cannot mutate internal report state.

Search current text before optional edits and check for `-1`. For structured formats such as JSON, XML, or HTML, use a suitable structured writer rather than ad hoc builder escaping.

## Quiz

1. What is the value of `20 / 5 * 2`?

   - [ ] A. `2`
   - [ ] B. `8`
   - [ ] C. `10`
   - [ ] D. `20`

<details>
<summary>Show answer</summary>

B. Division and multiplication share precedence and associate left to right: `(20 / 5) * 2`.

[Read more](#operator-mechanics)

</details>

<br>

2. What value is assigned by `double result = 7 / 2;`?

   - [ ] A. `3.0`
   - [ ] B. `3.5`
   - [ ] C. `4.0`
   - [ ] D. The code does not compile

<details>
<summary>Show answer</summary>

A. Both operands are int, so integer division produces `3` before widening to `double`.

[Read more](#promotion-division-and-assignment)

</details>

<br>

3. Choose two. Which expressions produce `3`?

   - [ ] A. `7 / 2`
   - [ ] B. `Math.ceilDiv(7, 3)`
   - [ ] C. `Math.floorDiv(-7, 3)`
   - [ ] D. `(int) Math.floor(2.9)`

<details>
<summary>Show answer</summary>

A and B. The floor expressions produce `-3` and `2`, respectively.

[Read more](#remainder-floor-division-and-ceiling-division)

</details>

<br>

4. What happens when `Math.multiplyExact(Integer.MAX_VALUE, 2)` executes?

   - [ ] A. It returns `-2`
   - [ ] B. It returns `Integer.MAX_VALUE`
   - [ ] C. It throws `ArithmeticException`
   - [ ] D. It returns a long

<details>
<summary>Show answer</summary>

C. The exact method reports an int result that cannot fit instead of wrapping.

[Read more](#overflow-and-exact-arithmetic)

</details>

<br>

5. Which statement about `Math.floor(-2.7)` and `Math.ceil(-2.7)` is correct?

   - [ ] A. Both return `-2.0`
   - [ ] B. Floor returns `-3.0`; ceiling returns `-2.0`
   - [ ] C. Floor returns `-2.0`; ceiling returns `-3.0`
   - [ ] D. Both return long

<details>
<summary>Show answer</summary>

B. Floor moves toward negative infinity and ceiling toward positive infinity; both return double.

[Read more](#math-api-mechanics)

</details>

<br>

6. A builder contains `"abcd"`. What remains after `delete(1, 3)`?

   - [ ] A. `"a"`
   - [ ] B. `"ad"`
   - [ ] C. `"acd"`
   - [ ] D. `"bc"`

<details>
<summary>Show answer</summary>

B. The half-open range removes characters at indexes one and two.

[Read more](#stringbuilder-mutation-mechanics)

</details>

<br>

7. What does `builder.indexOf("missing")` return when the text is absent?

   - [ ] A. `0`
   - [ ] B. `null`
   - [ ] C. `-1`
   - [ ] D. It throws immediately

<details>
<summary>Show answer</summary>

C. Validate the result before using it as a mutation index.

[Read more](#stringbuilder-mutation-mechanics)

</details>

<br>

8. Choose two. Which statements about `StringBuilder` are true?

   - [ ] A. Most mutation methods return the same builder
   - [ ] B. `equals` compares character content
   - [ ] C. `toString` creates an immutable snapshot
   - [ ] D. Deleting content always shrinks capacity to length

<details>
<summary>Show answer</summary>

A and C. Builder equality is identity-based, and capacity need not shrink after deletion.

[Read more](#snapshots-identity-and-content)

</details>

<br>

9. What characters are added when `setLength` extends a builder?

   - [ ] A. Spaces
   - [ ] B. Newlines
   - [ ] C. Null characters `\u0000`
   - [ ] D. The text `"null"`

<details>
<summary>Show answer</summary>

C. Extension appends null characters, which may be invisible in ordinary output.

[Read more](#stringbuilder-construction-and-capacity)

</details>

<br>

10. Why is `(long) left * right` different from `(long) (left * right)` when both variables are int?

   - [ ] A. The first performs long multiplication; the second may overflow as int before casting
   - [ ] B. The second always throws
   - [ ] C. Cast placement never changes an operation type
   - [ ] D. The first performs floating-point multiplication

<details>
<summary>Show answer</summary>

A. Widening an operand changes binary numeric promotion before multiplication; casting the completed product can be too late.

[Read more](#promotion-division-and-assignment)

</details>

## Debugging

For a wrong numeric result, annotate the expression in this order:

1. Add parentheses showing grouping.
2. Mark left-to-right operand evaluation and side effects.
3. Write the promoted type beside every arithmetic subexpression.
4. Record integer division or remainder before assignment conversion.
5. Check overflow in intermediate operations, especially before widening.
6. State the intended rounding policy in words.

For a wrong receipt, print or write the complete current text with indexes after every mutation. Search for labels immediately before editing them and handle `indexOf == -1`. Treat start indexes as inclusive and end indexes as exclusive. When extended builder content appears blank, inspect character code points for `\u0000`.

For floating-point surprises, print enough precision, test `Double.isNaN` and `Double.isInfinite`, and avoid exact equality when values arise from approximate calculations. For money, verify the chosen cent or decimal policy rather than adding an arbitrary epsilon.

For unexpected negative totals, inspect ordinary integer wraparound and the `Integer.MIN_VALUE` absolute-value edge. Replace unchecked operations with exact methods where overflow is invalid.

## Practice Lab

Extend the checkout feature with tax, a minimum order rule, and an optional receipt note.

**Expected behavior:** all money remains in cents, percentage rounding is documented, excessive points are clamped, package count uses ceiling division, and the final immutable receipt contains no stale optional line.

**Requirements:**

1. Write exact output before changing code.
2. Add one expression containing postfix increment, multiplication, and short-circuit evaluation; trace grouping and runtime order separately.
3. Add tax with an explicit truncation or rounding policy.
4. Use exact arithmetic for every intermediate multiplication and addition that can overflow.
5. Demonstrate the difference between widening before and after multiplication.
6. Add negative `floorDiv`, `floorMod`, and `ceilDiv` cases and verify their identities.
7. Build the receipt in one local `StringBuilder` with append, insert, replace, and conditional delete.
8. Check every search result before using it as an index.
9. Take a String snapshot, mutate the builder, and prove snapshot independence.
10. Extend a separate builder with `setLength` and print the integer values of the new characters.
11. Compile with strict Java 21 lint settings.
12. Remove generated `.class` files after validation.

**Transfer question:** A percentage discount produces a fractional cent and the order may use currencies with different minor units. Explain why one hard-coded integer formula is insufficient, then define where currency scale and rounding policy should enter the pricing model.
