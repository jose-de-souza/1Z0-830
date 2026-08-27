# Math, StringBuilder, and Expression Precedence

## Goal

Use Java's precedence rules, selected `Math` methods, and mutable `StringBuilder` operations to calculate and assemble values deliberately.

## Run This Unit Independently

```sh
javac ExpressionTextExample.java
java ExpressionTextExample
```

## Reading Expressions by Precedence

Java groups operators by precedence before evaluating them. Postfix operations and unary operators bind tightly; multiplication, division, and remainder bind before addition and subtraction; comparisons bind before equality; `&&` binds before `||`; assignment binds more weakly than these operators. Operators at the same precedence usually associate left to right, but assignment associates right to left. Parentheses override the default grouping and are preferable when an expression's intended order is not immediately clear.

In `2 + 3 * 4`, multiplication produces `12` before addition produces `14`. `(2 + 3) * 4` produces `20`. Precedence determines grouping, not the complete runtime order of every operand. Java evaluates operands from left to right after grouping, and short-circuit operators may skip an operand.

## Using the Math API

`java.lang.Math` is imported automatically. Its static methods include `abs`, `min`, `max`, `clamp`, `round`, `ceil`, `floor`, `pow`, `sqrt`, `hypot`, and `random`. Overloads determine parameter and return types. For example, `Math.max(2, 5)` returns `int`, `Math.sqrt(9)` returns `double`, and `Math.round(2.6)` returns `long` because its argument is a `double`.

`Math.ceil` returns the least integral `double` not below its argument, while `Math.floor` returns the greatest integral `double` not above it. Thus `Math.ceil(-2.7)` is `-2.0` and `Math.floor(-2.7)` is `-3.0`. `Math.random()` returns a `double` in the half-open range $[0.0, 1.0)$; it is not suitable for security-sensitive randomness.

## Building Mutable Text

`String` is immutable, but `StringBuilder` is mutable. Methods such as `append`, `insert`, `delete`, `deleteCharAt`, `replace`, `reverse`, and `setCharAt` modify the same builder and usually return that builder, enabling chained calls. `length` is the number of characters currently stored; `capacity` is the amount of storage available before growth is needed.

Builder positions are zero-based. `insert(offset, value)` inserts before the character at `offset`. `delete(start, end)` and `replace(start, end, text)` use start-inclusive, end-exclusive ranges, while `deleteCharAt(index)` removes exactly one character. `reverse` mutates the current sequence. Because each mutation changes later indexes, trace the current value rather than the original value.

`setLength` truncates when the requested length is smaller. When it extends a builder, the added characters are null characters (`'\u0000'`), not spaces. `length()` reports characters currently stored; `capacity()` reports available storage before growth. Capacity is an implementation storage detail and does not shrink merely because characters are deleted. `toString()` creates a separate immutable snapshot: later builder changes do not alter the earlier String.

`StringBuilder` does not override `equals`, so two builders with identical characters are not content-equal through `equals`. Convert to String or compare character sequences deliberately when content equality is required.

## Reading the Example

First compare the grouped and ungrouped arithmetic expressions. The builder begins with capacity 32, and each labeled line shows its current content, length, and capacity after one mutation. Trace `ace` to `aBce`, `aBe`, `aB`, `Java`, `avaJ`, and finally `av`; every range is applied to the value produced immediately before it.

The String snapshot is taken while the builder contains `av`. Appending `!` changes only the builder. A second builder also contains `av!`, but `StringBuilder.equals` remains false because the references have different identities; converting both to String enables a content comparison that returns true.

## First Mental Model

Precedence supplies an expression tree, `Math` supplies named calculations, and `StringBuilder` supplies one mutable character buffer. Determine grouping first, then types, then values and mutations.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| precedence | The rules that group operators when parentheses are absent. |
| associativity | The grouping direction for operators at the same precedence. |
| half-open range | A range including its lower bound but excluding its upper bound. |
| capacity | The builder storage available before internal growth. |

## Exam Traps

- `Math.ceil`, `floor`, and `sqrt` return floating-point values.
- Negative values make `ceil` and `floor` easy to reverse mentally.
- `StringBuilder` mutation changes indexes used by later operations.
- `delete` and `replace` exclude their end index; `deleteCharAt` takes one index.
- Extending with `setLength` appends null characters, not visible spaces.
- `length` is content size; `capacity` is storage and may exceed the length.
- `builder.toString()` does not create a live view of the builder.
- `StringBuilder.equals` uses object identity, not character content.

## Quiz

1. What is the value of `2 + 3 * 4`?

   - [ ] A. `14`
   - [ ] B. `20`
   - [ ] C. `24`
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

A. Multiplication binds before addition.

</details>

<br>

2. Choose two. Which statements are true?

   - [ ] A. `Math.floor(-2.7)` is `-3.0`.
   - [ ] B. `Math.ceil(-2.7)` is `-3.0`.
   - [ ] C. `Math.sqrt(9)` returns a `double`.
   - [ ] D. `Math.random()` can return `1.0`.

<details>
<summary>Show answer</summary>

A and C. Ceiling moves toward positive infinity, and `random` excludes its upper bound.

</details>

<br>

3. A builder contains `"abc"`. What is true after `String snapshot = builder.toString(); builder.reverse();`?

   - [ ] A. Both values contain `"cba"`.
   - [ ] B. `snapshot` contains `"abc"` and the builder contains `"cba"`.
   - [ ] C. `snapshot` contains `"cba"` and the builder contains `"abc"`.
   - [ ] D. The code does not compile.

<details>
<summary>Show answer</summary>

B. `toString()` creates an immutable snapshot; reversing the builder cannot change that String.

</details>

## Debugging

For a wrong expression result, add parentheses showing Java's grouping and write the promoted type beside each subexpression. For a wrong builder result, write the complete text and indexes after every mutation instead of applying several index operations mentally. Print null characters as integer code points when diagnosing an extended `setLength`; ordinary output can make them look like missing data. Compare builder content through Strings rather than `equals`.

## Practice Lab

Extend `ExpressionTextExample` with a second builder trace. Start with an explicit capacity and use `insert`, `delete`, `deleteCharAt`, `replace`, and `reverse`, printing content, length, and capacity after each operation. Truncate with `setLength`, then extend it and print the integer value of every added character. Take a String snapshot, mutate the builder, and compare the snapshot, builder, and a separate same-content builder.

**Deliverable:** A runnable example plus an index trace showing every half-open range, all length/capacity observations, snapshot independence, and the difference between identity and content equality. Preserve the existing Math and precedence outputs.