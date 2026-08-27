# Strings, Text Blocks, and Wrappers

## Goal

Strings, multiline text, and wrapper objects show how Java represents text and adapts primitive values to object-oriented APIs. The exam combines these rules with equality, method calls, parsing, and null handling.

## Run This Unit Independently

Open a terminal in this unit's directory:

```text
javac StringsExample.java
java StringsExample
```

## Strings and Text Blocks

`String` is an immutable reference type. Operations such as concatenation, `replace`, and `toUpperCase` return a new String; they do not alter the original object. Use `equals` for character content and `==` only when object identity is intended. String literals can be interned, so `==` can appear to work in simple code and still be the wrong comparison.

String indexes are zero-based. `charAt(index)` reads one character, while `substring(start, end)` uses the half-open range `[start, end)`. `indexOf` returns the first matching index or `-1`. Tests such as `startsWith`, `endsWith`, and `contains` answer questions without changing the String. `replace` replaces matching characters or sequences, and `repeat` creates repeated text; both return new Strings.

`split` interprets its argument as a regular expression and returns an array. By default it discards trailing empty strings, so delimiters and empty fields require deliberate handling. `String.join` performs the complementary task for already-separated character sequences, but it does not reverse every possible regular-expression split.

A text block begins with `"""` followed by a physical line break and ends with another delimiter. It is useful for structured text such as JSON and SQL. Java removes incidental indentation based on the least-indented content or closing delimiter, but a line break before the closing delimiter remains part of the value. Within a text block, `\s` preserves one space and a backslash immediately before a physical line ending suppresses that newline. `strip` removes leading and trailing Unicode whitespace. `indent(n)` adjusts every line's indentation and normalizes line termination.

## Wrapper Types

Each primitive except `void` has a wrapper: `Integer`, `Double`, `Boolean`, and so on. Boxing converts a primitive to a wrapper; unboxing converts the wrapper back. The compiler can insert both conversions, but unboxing a null reference throws `NullPointerException`. Parsing, such as `Integer.parseInt("21")`, produces a primitive; `Integer.valueOf("21")` produces a wrapper and can throw `NumberFormatException`.

## Reading the Example

Read the labeled output in three groups. First, `charAt`, `indexOf`, and `substring` show that `streams` begins at index 5 and occupies `[5, 12)`. The tests and transformations then show that queries leave `source` unchanged, while `replace`, `repeat`, `split`, and `join` produce new values.

Finally, `visible` renders spaces as `_` and newlines as `\n`. This makes the retained final newline observable: `strip()` removes it, while `indent(2)` adds spaces and retains a normalized final newline. The escaped block proves that `\s` preserves a trailing space and line continuation joins `beta` directly to `gamma`.

## First Mental Model

Text is an object in Java. When a String operation appears to change text, it actually produces a new String value; the original text remains unchanged.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| String | An immutable sequence of characters. |
| text block | A multiline String literal delimited by triple quotation marks. |
| wrapper | An object type corresponding to a primitive type. |
| unboxing | Conversion from a wrapper reference to its primitive value. |

## Exam Traps

- Text-block opening delimiters require a newline.
- `charAt(length())` is out of bounds, and substring end indexes are exclusive.
- `indexOf` reports `-1` rather than throwing when no match exists.
- `split` takes a regular expression; metacharacters such as `.` need escaping for a literal match.
- `split` drops trailing empty results unless a negative limit is supplied.
- `indent` can add or remove indentation and normalizes line endings.
- `\s` preserves a space; a trailing backslash suppresses a text block's physical newline.
- `String` is immutable even though a variable can be reassigned.
- `Integer` values should not be compared with `==` because cached instances can hide the identity error.
- Parsing invalid text fails at runtime, not compilation.

## Quiz

1. What is the result of this expression?

   ```java
   "a" == new String("a")
   ```

   - [ ] A. `true`
   - [ ] B. `false`
   - [ ] C. It does not compile.
   - [ ] D. It throws `NullPointerException`.

<details>
<summary>Show answer</summary>

B. `==` compares object identity for references. The literal and the newly constructed String are different objects.

</details>

<br>

2. A String has the value `"red,green,blue"`. What does `substring(4, 9)` return?

   - [ ] A. `green`
   - [ ] B. `,green`
   - [ ] C. `green,`
   - [ ] D. `gree`

<details>
<summary>Show answer</summary>


A. The start index is included and the end index is excluded, so indexes 4 through 8 form `green`.

</details>

<br>

3. What happens when Java executes this code?

   ```java
   Integer x = null;
   int y = x;
   ```

   - [ ] A. `y` becomes zero.
   - [ ] B. The code does not compile.
   - [ ] C. Java throws `NullPointerException` while unboxing.
   - [ ] D. `y` becomes `null`.

<details>
<summary>Show answer</summary>

C. Converting a null wrapper reference to a primitive requires unboxing and fails at runtime.

</details>

## Debugging

When a text range fails, write indexes under the characters and check `0 <= start <= end <= length()`. When split results surprise you, inspect the regular expression and whether trailing empty fields matter. Render whitespace explicitly, as the example does, before reasoning about text blocks, `strip`, or `indent`. For wrapper failures, separate parsing from unboxing and check for `null` before converting to a primitive.

## Practice Lab

**Challenge:** Turn a small comma-separated text block into a normalized report.

1. Declare a text block containing `name,score` and two data rows, then use `strip` to remove surrounding whitespace.
2. Use `split("\\R")` for rows and split one row into fields. Print one `charAt`, one successful `indexOf`, and one half-open `substring` result.
3. Use `startsWith`, `contains`, and `endsWith` to validate the normalized report.
4. Replace commas with `" | "`, repeat a separator, and join the parsed fields with `String.join`.
5. Apply `indent(2)`, add one `\s` and one line continuation, and render spaces and newlines visibly.

**Deliverable:** source code with labeled output for every operation and a short index/whitespace trace.

**Completion check:** explain every half-open range, the regular-expression role in `split`, the retained or removed newlines, and why `replace` did not mutate the source.

**Requirements:**
- Work in this unit's existing Java example; do not add dependencies.
- Make the requested behavior observable through output, a returned value, or a deliberate compiler/runtime result.
- Compile after each change and keep the final example independently runnable.

**Verify:** Re-run the unit from its own directory and explain the result in terms of this unit's core rule.
