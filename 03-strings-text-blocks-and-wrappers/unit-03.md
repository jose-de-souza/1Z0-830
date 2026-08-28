[Index](../README.md)

# Strings, Text Blocks, and Wrappers

## Goal

Strings, multiline text, and wrapper objects show how Java represents text and adapts primitive values to object-oriented APIs. The exam combines these rules with equality, method calls, parsing, and null handling.

## First Mental Model

Text is an immutable object in Java. A String operation returns a value rather than changing the existing String. In the storefront, raw catalog text flows through normalization and parsing into a `CatalogProduct`; each step either reuses a String or produces another one.

Wrapper classes let primitive-like values participate where objects are required. `Integer` can hold an integer object or the reference value `null`, while `int` always holds a numeric value.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| `String` | An immutable sequence of UTF-16 code units. |
| immutable | Unable to change after construction; operations produce other values. |
| index | A zero-based position within a String. |
| half-open range | A range that includes its start and excludes its end, written `[start, end)`. |
| regular expression | A pattern language interpreted by methods such as `split`. |
| text block | A multiline String literal delimited by three double quotes. |
| wrapper | An object type corresponding to a primitive type, such as `Integer` for `int`. |
| boxing | Conversion from a primitive value to its wrapper type. |
| unboxing | Conversion from a wrapper reference to its primitive value. |
| parsing | Converting text into a value of another type. |

## Run This Unit Independently

Open a terminal in this unit's directory and compile the catalog import feature:

```sh
javac CatalogProduct.java CatalogRowParser.java CatalogImportApplication.java
java CatalogImportApplication
```

Expected output:

```text
KB-21 | Mechanical Keyboard | 12 | Quiet switches
MS-10 | Wireless Mouse | 20 | Compact travel mouse
Imported products: 2
```

The feature is self-contained. `CatalogProduct` carries imported data, `CatalogRowParser` converts one trusted row, and `CatalogImportApplication` owns the sample payload and output.

## Reading the Catalog Import

Trace values across the files:

1. `catalogText` refers to a text block containing one header and two product rows. The closing delimiter controls incidental indentation, and the value ends with a newline.
2. `catalogText.strip()` returns a new String without surrounding whitespace. It does not modify the original text block.
3. `normalizedCatalog.split("\\R")` interprets `\\R` as a regular expression for a line-break sequence and returns three rows.
4. Each call to `CatalogRowParser.parse` uses `split(",", -1)`. The negative limit preserves trailing empty fields, which matters for delimited data even though these sample rows are complete.
5. `strip()` removes padding around each field. `replace("_", " ")` returns a readable description, and `Integer.valueOf(...)` parses threshold text into an `Integer` object.
6. The parser constructs a `CatalogProduct`. The record syntax generates accessors such as `sku()` and is developed fully in Unit 15.
7. `format` calls `String.join` to combine four product values with ` | `. The application prints both products and subtracts one header from the row count.

For the first data row, `fields[1]` initially contains `" Mechanical Keyboard "`; after `strip`, `name` refers to `"Mechanical Keyboard"`. The original row remains unchanged.

## Strings and Text Blocks

`String` is an immutable reference type. Operations such as concatenation, `replace`, and `toUpperCase` return a new String; they do not alter the original object. Use `equals` for character content and `==` only when object identity is intended. String literals can be interned, so `==` can appear to work in simple code and still be the wrong comparison.

String indexes are zero-based. `charAt(index)` reads one character, while `substring(start, end)` uses the half-open range `[start, end)`. `indexOf` returns the first matching index or `-1`. Tests such as `startsWith`, `endsWith`, and `contains` answer questions without changing the String. `replace` replaces matching characters or sequences, and `repeat` creates repeated text; both return new Strings.

`split` interprets its argument as a regular expression and returns an array. By default it discards trailing empty strings, so delimiters and empty fields require deliberate handling. `String.join` performs the complementary task for already-separated character sequences, but it does not reverse every possible regular-expression split.

A text block begins with `"""` followed by a physical line break and ends with another delimiter. It is useful for structured text such as JSON and SQL. Java removes incidental indentation based on the least-indented content or closing delimiter, but a line break before the closing delimiter remains part of the value. Within a text block, `\s` preserves one space and a backslash immediately before a physical line ending suppresses that newline. `strip` removes leading and trailing Unicode whitespace. `indent(n)` adjusts every line's indentation and normalizes line termination.

## Wrapper Types

Each primitive except `void` has a wrapper: `Integer`, `Double`, `Boolean`, and so on. Boxing converts a primitive to a wrapper; unboxing converts the wrapper back. The compiler can insert both conversions, but unboxing a null reference throws `NullPointerException`. Parsing, such as `Integer.parseInt("21")`, produces a primitive; `Integer.valueOf("21")` produces a wrapper and can throw `NumberFormatException`.

## Compare Text and Numeric Operations

| Operation | Result | Changes receiver? | Boundary behavior |
| --- | --- | --- | --- |
| `text.charAt(index)` | One `char` | No | Throws when index is outside `[0, length)`. |
| `text.substring(start, end)` | A String over `[start, end)` | No | Throws for invalid order or bounds. |
| `text.indexOf(target)` | First index or `-1` | No | Missing text is not exceptional. |
| `text.replace(old, new)` | A replaced String | No | Returns the original value when nothing matches. |
| `text.split(regex, -1)` | A String array | No | Preserves trailing empty results. |
| `String.join(delimiter, values)` | One combined String | Not applicable | Inserts the delimiter only between values. |

| Conversion | Input | Result type | Failure |
| --- | --- | --- | --- |
| `Integer.parseInt("21")` | String | `int` | `NumberFormatException` for invalid integer text. |
| `Integer.valueOf("21")` | String | `Integer` | `NumberFormatException` for invalid integer text. |
| `Integer.valueOf(21)` | `int` | `Integer` | Boxing itself does not fail. |
| `wrapper.intValue()` | `Integer` | `int` | Calling it through null throws `NullPointerException`. |

Do not use `==` for String or wrapper content. It compares references. `equals` compares String content and wrapper values, but calling `value.equals(...)` still fails when `value` is null. A null-safe pattern for known text is `"ACTIVE".equals(status)`.

## Boundary and Failure Cases

Indexes satisfy `0 <= index < length()`. Substring ranges satisfy `0 <= start <= end <= length()`, so an empty substring is legal when `start == end`. `indexOf` returns `-1` for absence; passing that result directly to `substring` turns a normal missing value into `StringIndexOutOfBoundsException`.

`split` accepts a regular expression. `"a.b".split(".")` does not mean split on a literal period because `.` is a regex metacharacter. Use `split("\\.")`. The one-argument form drops trailing empty results; `"sku,name,".split(",", -1)` preserves the missing final field.

The current parser trusts exactly four comma-separated fields and valid threshold text. A short row can cause `ArrayIndexOutOfBoundsException`; nonnumeric threshold text causes `NumberFormatException`; a null row causes `NullPointerException`. Validation and exception translation become explicit storefront features in Units 05 and 16.

Text blocks normalize incidental indentation but do not parse formats such as CSV or JSON. This unit's rows deliberately contain no quoted commas. Production CSV requires a format-aware parser because splitting on every comma cannot handle escaping and quoted fields correctly.

An `Integer` can be null, but `CatalogImportApplication.format` calls `toString()` on the threshold. A null threshold therefore fails during execution. Nullable fields require an explicit policy rather than accidental unboxing or dereferencing.

## Exam-Level Combinations

When String and wrapper rules appear together, trace them in this order:

1. Resolve escape sequences and text-block indentation to determine the actual String.
2. Write indexes under the resulting characters.
3. Evaluate method calls from left to right, remembering that each String result is separate.
4. For `split`, interpret the regex and limit before counting elements.
5. Distinguish parsing, boxing, reference comparison, and unboxing.

Consider `Integer count = Integer.valueOf("12"); String label = "  stock  "; System.out.println(label.strip().substring(0, 5) + count);`. `strip` returns `"stock"`, `substring(0, 5)` returns the whole word, and concatenation with the wrapper produces `stock12`. The original `label` still contains spaces.

Wrapper caching makes identity questions deceptive. `Integer.valueOf(100) == Integer.valueOf(100)` is guaranteed true for the required cache range, while the same expression with `1000` is not guaranteed true. Value-oriented code uses `equals`, not cache behavior.

## Practical Design Tradeoffs

`CatalogRowParser` centralizes text-to-domain conversion so the application does not scatter field indexes and parsing rules. Its methods still accept trusted input because robust validation and error reporting need later control-flow and exception concepts.

The import payload is a text block because a small fixture should remain readable beside the example. Real catalog data would normally come from a file, database, or service. Text blocks improve source representation; they do not replace an interchange parser.

`CatalogProduct` uses `Integer` for a threshold that may eventually be absent. If absence is not valid, primitive `int` is clearer and prevents null. If absence is valid, the system needs defined display and calculation behavior before null values are accepted. Keep raw imported text at the boundary and expose normalized values to later search and inventory features.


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

[Read more](#strings-and-text-blocks)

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

[Read more](#strings-and-text-blocks)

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

[Read more](#wrapper-types)

</details>

<br>

4. What is the length of `"A,B,".split(",", -1)`?

   - [ ] A. `2`
   - [ ] B. `3`
   - [ ] C. `4`
   - [ ] D. It throws an exception.

<details>
<summary>Show answer</summary>

B. The negative limit preserves the trailing empty field, producing `"A"`, `"B"`, and `""`.

[Read more](#boundary-and-failure-cases)

</details>

<br>

5. What is printed?

```java
String name = "  Keyboard  ";
name.strip();
System.out.println("[" + name + "]");
```

   - [ ] A. `[Keyboard]`
   - [ ] B. `[  Keyboard  ]`
   - [ ] C. `[null]`
   - [ ] D. It does not compile.

<details>
<summary>Show answer</summary>

B. `strip()` returns a new String, and the returned reference was not assigned.

[Read more](#strings-and-text-blocks)

</details>

<br>

6. Which expression splits `"catalog.csv"` around the literal period?

   - [ ] A. `split(".")`
   - [ ] B. `split("\\.")`
   - [ ] C. `split("[a-z]")`
   - [ ] D. `split("*")`

<details>
<summary>Show answer</summary>

B. The Java String `"\\."` supplies the regex `\.`; the backslash makes the period literal.

[Read more](#boundary-and-failure-cases)

</details>

<br>

7. Which expression returns a primitive `int`?

   - [ ] A. `Integer.valueOf("12")`
   - [ ] B. `Integer.parseInt("12")`
   - [ ] C. `new Integer(12)`
   - [ ] D. `"12".valueOf()`

<details>
<summary>Show answer</summary>

B. `parseInt` returns `int`; `valueOf(String)` returns an `Integer` wrapper.

[Read more](#wrapper-types)

</details>

<br>

8. What does `"mouse".substring(2, 2)` return?

   - [ ] A. `"u"`
   - [ ] B. `""`
   - [ ] C. `"se"`
   - [ ] D. It throws because the indexes are equal.

<details>
<summary>Show answer</summary>

B. A half-open range with equal valid endpoints contains no characters.

[Read more](#boundary-and-failure-cases)

</details>

<br>

9. Which comparison checks a possibly null `status` against the text `"ACTIVE"` without throwing?

   - [ ] A. `status == "ACTIVE"`
   - [ ] B. `status.equals("ACTIVE")`
   - [ ] C. `"ACTIVE".equals(status)`
   - [ ] D. `status.compareTo("ACTIVE") == 0`

<details>
<summary>Show answer</summary>

C. The known non-null literal receives the content comparison, so a null argument simply produces false.

[Read more](#compare-text-and-numeric-operations)

</details>

<br>

10. What is printed?

```java
String row = " KB-21,12 ";
String[] fields = row.strip().split(",");
Integer threshold = Integer.valueOf(fields[1]);
System.out.println(fields[0] + ":" + (threshold + 1));
```

   - [ ] A. ` KB-21:121`
   - [ ] B. `KB-21:13`
   - [ ] C. `KB-21:121`
   - [ ] D. It throws `NumberFormatException`.

<details>
<summary>Show answer</summary>

B. The outer `strip` removes surrounding row whitespace, `split` produces `"KB-21"` and `"12"`, parsing creates an `Integer`, and arithmetic unboxes it before adding one.

[Read more](#exam-level-combinations)

</details>

## Debugging

When a catalog import fails, preserve the raw row and diagnose one transformation at a time. Render spaces as `_`, print array lengths, and put brackets around fields so empty and padded values are visible.

For a text range failure, write indexes under the actual String and check `0 <= start <= end <= length()`. For a split failure, inspect both the regular expression and limit. For `NumberFormatException`, print the bracketed source text before parsing. For `NullPointerException`, distinguish calling a method on null from automatic unboxing of a null wrapper.

Classify these cases before repairing them: a three-field row fails during array access, `twelve` fails during parsing, a null threshold fails when `toString()` is called, and `indexOf` returning `-1` is not itself a failure. Make the smallest correction at the boundary where malformed data first becomes known.

## Practice Lab

**Challenge:** Extend the catalog import with a `CatalogTextFormatter.java` service rather than adding more logic to the application.

1. Move product formatting out of `CatalogImportApplication` into the new service.
2. Add a method that creates a URL segment from a product name by applying `strip`, replacing spaces with hyphens, and converting to lowercase.
3. Add a method that returns the SKU prefix before `-` using `indexOf` and `substring`.
4. Add a multiline catalog summary using a text block, `indent`, and `strip`.
5. Demonstrate the difference between `split(",")` and `split(",", -1)` with a trailing empty description.
6. Trigger and classify invalid threshold text and a null `Integer` without leaving the final application broken.

**Deliverable:** The existing catalog import plus `CatalogTextFormatter.java`, with labeled output for every added behavior and a short index/whitespace trace.

**Completion check:** Explain every half-open range, the regular-expression and limit roles in `split`, retained or removed newlines, String immutability, parsing, and null-wrapper failure.

**Requirements:**
- Keep parsing in `CatalogRowParser`, formatting in `CatalogTextFormatter`, data in `CatalogProduct`, and orchestration in `CatalogImportApplication`.
- Make the requested behavior observable through output, a returned value, or a deliberate compiler/runtime result.
- Compile all Unit 03 source files after each change and keep the feature independently runnable.

**Verify:** Re-run the unit from its own directory and explain the result in terms of this unit's core rule.
