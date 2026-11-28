[Index](../README.md) | Previous: [02 Values and Primitive Types](../02-values-and-primitive-types/unit-02.md) | Next: [04 Operators, Casting, and Promotion](../04-operators-casting-and-promotion/unit-04.md)

# Strings, Text Blocks, and Wrappers

| | |
| --- | --- |
| Exam objective | Handling Date, Time, Text, Numeric and Boolean Values: manipulate text, including text blocks, with the `String` class; use primitives and wrapper classes. |
| Prerequisites | [Unit 02](../02-values-and-primitive-types/unit-02.md) (primitive types, promotion, `char`). |
| Study time | About 4 hours: 1.5 hours of reading, 1 hour for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can predict the result of any chain of `String` method calls, including the index each call uses and the exception it throws when an index is wrong. You can say when `==` on two strings is `true` and why you still must not rely on it. You can read a text block and say exactly which spaces and line breaks end up in the string. You can convert between text, primitives and wrapper objects, and you know the three places where a wrapper bites: `==`, `null`, and a wrapper of the wrong type.

## First Mental Model

A `String` is a row of numbered boxes, one character in each, with the numbering starting at 0. Once the row is built, nobody can change a box. Every method that seems to change a string builds a new row and hands it back. If you do not keep what it hands back, the work is lost.

A wrapper is a small parcel around one primitive value. `int` is the bare number; `Integer` is the parcel. Java packs and unpacks for you when it needs to. The difference shows in two situations. A variable that should hold a parcel can also hold nothing at all, `null`, and unpacking nothing fails. And comparing two parcels with `==` asks whether they are the same parcel, not whether they contain the same number.

## Vocabulary

| Term | Meaning |
| --- | --- |
| immutable | Cannot change after it is created. Every `String` and every wrapper object is immutable. |
| index | The position of a character in a string, counted from 0. |
| half-open range | A range that includes its start and excludes its end. `substring(2, 5)` takes the characters at 2, 3 and 4. |
| string pool | A store in which the JVM keeps one shared object for each string literal. |
| concatenation | Joining two values into one string with `+`. |
| text block | A string literal over several lines, between `"""` and `"""`. |
| incidental white space | The indentation that only exists to line a text block up with the code around it. The compiler removes it. |
| regular expression | A pattern language for text. `split` takes one. |
| wrapper class | The object type for a primitive: `Integer` for `int`, `Character` for `char`, and so on. |
| boxing | Converting a primitive to its wrapper. Done automatically where needed. |
| unboxing | Converting a wrapper back to its primitive. Done automatically where needed. |
| parsing | Reading a value out of text, as `Integer.parseInt("21")` does. |

## Run This Unit

Open a terminal in this folder. The main example imports a small product catalogue from text: `CatalogImportApplication` holds the text, `CatalogRowParser` turns one row into a `CatalogProduct`.

```sh
javac --release 21 -Xlint:all -Werror CatalogProduct.java CatalogRowParser.java CatalogImportApplication.java
java CatalogImportApplication
```

Expected output:

```text
KB-21 | Mechanical Keyboard | 12 | Quiet switches
MS-10 | Wireless Mouse | 20 | Compact travel mouse
Imported products: 2
```

The [Worked Trace](#worked-trace) follows one row through this program. Two things in it belong to later units: the `record` (Unit 17) and the arrays that `split` returns (Unit 20). An array is a numbered row of values; `rows[1]` is its second element and `rows.length` is the number of elements.

## A String Never Changes

**Rule: no method changes the string it is called on; a method that produces different text returns a new string.**

`StringMethods.java`:

```java
String name = "  Mechanical Keyboard ";
String clean = name.strip();

System.out.println("[" + name + "] has length " + name.length());
System.out.println("[" + clean + "] has length " + clean.length());
```

`strip()` returned a new string without the surrounding white space. `name` still has its three spaces. The last two lines of the same file make the point again:

```java
clean.toLowerCase();
System.out.println(clean);
```

The lower-case string was created and thrown away, because nothing received it. `clean` prints unchanged.

A variable is not the string. `name = name.strip();` does not change a string either: it makes the variable refer to a different one.

## Indexes and the Methods That Use Them

**Rule: indexes run from 0 to `length() - 1`, and a range is given as a start that is included and an end that is not.**

```java
System.out.println(clean.charAt(0) + " " + clean.charAt(clean.length() - 1));
System.out.println(clean.indexOf("Key") + " " + clean.indexOf('e') + " " + clean.indexOf("Mouse"));
System.out.println(clean.substring(11) + " " + clean.substring(0, 10) + " [" + clean.substring(3, 3) + "]");
```

In `Mechanical Keyboard`, `M` is at index 0, the space at index 10 and `K` at index 11.

| Method | Returns | When the index is wrong |
| --- | --- | --- |
| `length()` | The number of characters. It is a method: `length()`, with parentheses. | |
| `charAt(i)` | The `char` at index `i`. | Throws `StringIndexOutOfBoundsException` unless 0 ≤ `i` < `length()`. |
| `indexOf(text)`, `indexOf(text, from)` | The index of the first match, or -1. | Never throws. A missing match is the answer -1. |
| `lastIndexOf(text)` | The index of the last match, or -1. | Never throws. |
| `substring(start)` | The characters from `start` to the end. | Throws unless 0 ≤ `start` ≤ `length()`. |
| `substring(start, end)` | The characters from `start` up to, not including, `end`. | Throws unless 0 ≤ `start` ≤ `end` ≤ `length()`. |

Two edge cases are legal and worth remembering. `substring(3, 3)` is the empty string, because start and end may be equal. `substring(length())` is the empty string too, although `charAt(length())` throws.

The remaining lines of the file show methods without indexes:

```java
System.out.println(clean.toUpperCase().replace(' ', '-') + " " + clean.contains("board"));
System.out.println("ab".repeat(3) + " " + "".isEmpty() + " " + "  ".isEmpty() + " " + "  ".isBlank());
System.out.println("apple".compareTo("banana") + " " + "b".compareTo("a") + " " + "Key".equalsIgnoreCase("KEY"));
```

| Method | Meaning |
| --- | --- |
| `strip()`, `stripLeading()`, `stripTrailing()` | Remove white space at both ends, the start, or the end. `trim()` is the older method and removes fewer kinds of white space. |
| `toUpperCase()`, `toLowerCase()` | A copy in the other case. |
| `replace(old, new)` | A copy in which every occurrence is replaced. Takes two `char` values or two strings. |
| `contains(text)`, `startsWith(text)`, `endsWith(text)` | A `boolean`. Case matters. |
| `isEmpty()` | `true` when the length is 0. |
| `isBlank()` | `true` when the string is empty or holds only white space. |
| `repeat(n)` | The string `n` times in a row. |
| `equals(other)`, `equalsIgnoreCase(other)` | `true` when the characters are the same. |
| `compareTo(other)` | Negative, zero or positive when this string sorts before, equal to or after the other. |
| `concat(text)` | The same as `+` with a string. |

Because each method returns a string, calls can be chained. A chain is read from left to right, and each call works on the result of the one before it.

```sh
javac --release 21 -Xlint:all -Werror StringMethods.java
java StringMethods
```

Expected output:

```text
[  Mechanical Keyboard ] has length 22
[Mechanical Keyboard] has length 19
M d
11 1 -1
Keyboard Mechanical []
MECHANICAL-KEYBOARD true
ababab true false true
-1 1 true
Mechanical Keyboard
```

## Equal Text Is Not the Same Object

**Rule: `equals` compares the characters; `==` compares whether two variables refer to the same object.**

The JVM keeps every string literal in the string pool and uses the same object each time the same literal appears. That is why `==` sometimes seems to work. `StringEquality.java` shows where it stops working:

```java
String literal = "KB-21";
String sameLiteral = "KB-21";
String constant = "KB-" + 21;
String prefix = "KB-";
String built = prefix + 21;
String created = new String("KB-21");
```

```sh
javac --release 21 -Xlint:all -Werror StringEquality.java
java StringEquality
```

Expected output:

```text
two literals: true
constant expression: true
built at run time: false
new String: false
equals: true true
intern: true
```

- Two equal literals are one object in the pool.
- `"KB-" + 21` is made of constants only. The compiler works it out and puts `"KB-21"` into the class file, so it is the same literal again. A `final` variable initialised with a literal counts as a constant too.
- `prefix + 21` uses an ordinary variable. It is calculated while the program runs and gives a new object.
- `new String(...)` always creates a new object.
- `intern()` returns the pool's object for that text.

For the exam you must be able to work this out. In your own code, compare strings with `equals`.

## What + Does with a String

**Rule: `+` is evaluated from left to right, and it concatenates as soon as one of its two operands is a string; until then it adds numbers.**

`Concatenation.java`:

```java
System.out.println(1 + 2 + "3");
System.out.println("1" + 2 + 3);
System.out.println("1" + (2 + 3));
System.out.println('a' + 'b' + "c");
System.out.println("c" + 'a' + 'b');
System.out.println("value: " + missing + " " + true + " " + 1.0);
```

In the first line, `1 + 2` has no string yet, so it is the number 3; then `3 + "3"` is `"33"`. In the fourth line, `'a' + 'b'` is `char` arithmetic from Unit 02: 97 + 98 = 195. A `null` reference is concatenated as the text `null`; it does not throw.

`+=` follows the same rule, and the right side is calculated first:

```java
String sku = "KB";
sku += 21;
sku += '-' + 1;
```

`'-' + 1` is the number 46, so the last line appends `46`, not `-1`.

```sh
javac --release 21 -Xlint:all -Werror Concatenation.java
java Concatenation
```

Expected output:

```text
33
123
15
195c
cab
value: null true 1.0
KB2146
```

## Splitting and Joining

**Rule: `split` takes a regular expression, not plain text, and drops empty strings at the end of its result unless you pass a negative limit.**

`CatalogRowParser.java`:

```java
String[] fields = row.split(",", -1);
```

In a regular expression some characters have a special meaning. The dot means "any character", so `"21.0.2".split(".")` treats every character as a separator and returns an array of length 0. To split at a real dot, write `split("\\.")`. A comma has no special meaning and can be used as it is.

The second argument is the limit:

| Call on `"KB-21,,12,,"` | Result | Length |
| --- | --- | ---: |
| `split(",")` | `KB-21`, empty, `12` | 3 |
| `split(",", -1)` | `KB-21`, empty, `12`, empty, empty | 5 |
| `split(",", 2)` | `KB-21`, `,12,,` | 2 |

Without a limit, empty strings at the end are dropped; an empty string in the middle is kept. With a negative limit everything is kept. With a positive limit `n`, the result has at most `n` parts and the last part holds the rest of the text.

`String.join` does the opposite for plain text. `CatalogImportApplication.java`:

```java
return String.join(" | ",
        product.sku(),
        product.name(),
        product.reorderThreshold().toString(),
        product.description());
```

## Text Blocks

*Since Java 15.*

**Rule: a text block starts after the line break that follows the opening `"""`; the compiler removes the indentation that all lines share, and the position of the closing `"""` counts as a line.**

`TextBlocks.java` declares four blocks and prints each with a dot for every space and a `$` at every line break:

```java
String closedBelow = """
        sku,name
          KB-21,Keyboard
        """;
String closedOnLastLine = """
        sku,name
        KB-21,Keyboard""";
String shiftedLeft = """
        sku
        name
    """;
```

- The opening `"""` must be followed by a line break. Text on the same line does not compile.
- The compiler finds the line that is indented least, counting the line with the closing `"""`, and removes that much indentation from every line. In `closedBelow` the least is 8 spaces, so `KB-21` keeps the 2 spaces it has beyond that.
- A closing `"""` on its own line means the text ends with a line break. On the last line of text, as in `closedOnLastLine`, there is no final line break.
- In `shiftedLeft`, the closing `"""` is indented 4 spaces less than the text. It is now the least-indented line, so every line keeps 4 spaces.
- Spaces at the end of a line are always removed.

Three escapes are specific to text blocks:

```java
String escapes = """
        one \
        line, "quoted", two spaces kept:\s\s
        three quotes: \"""
        """;
```

A backslash at the end of a line joins the line with the next one. `\s` is a space that is not removed at the end of a line. A double quote needs no escape; only three in a row do.

```sh
javac --release 21 -Xlint:all -Werror TextBlocks.java
java TextBlocks
```

Expected output:

```text
closed below: 26 characters, 2 lines
sku,name$
..KB-21,Keyboard$

closed on last line: 23 characters, 2 lines
sku,name$
KB-21,Keyboard
delimiter shifted left: 17 characters, 2 lines
....sku$
....name$

escapes: 57 characters, 2 lines
one.line,."quoted",.two.spaces.kept:..$
three.quotes:."""$

```

A text block is an ordinary `String`. Every method of this unit works on it, and `"""` creates nothing that `"` with `\n` could not.

## Wrappers: Parsing, Boxing and Unboxing

**Rule: every primitive type has a wrapper class; `parseXxx` turns text into a primitive, `valueOf` turns text or a primitive into a wrapper, and Java boxes and unboxes automatically in between.**

| Primitive | Wrapper | Text to primitive | Text to wrapper |
| --- | --- | --- | --- |
| `byte` | `Byte` | `Byte.parseByte("1")` | `Byte.valueOf("1")` |
| `short` | `Short` | `Short.parseShort("1")` | `Short.valueOf("1")` |
| `int` | `Integer` | `Integer.parseInt("1")` | `Integer.valueOf("1")` |
| `long` | `Long` | `Long.parseLong("1")` | `Long.valueOf("1")` |
| `float` | `Float` | `Float.parseFloat("1.5")` | `Float.valueOf("1.5")` |
| `double` | `Double` | `Double.parseDouble("1.5")` | `Double.valueOf("1.5")` |
| `boolean` | `Boolean` | `Boolean.parseBoolean("true")` | `Boolean.valueOf("true")` |
| `char` | `Character` | none | none |

Only two names are irregular: `Integer` and `Character`.

`Wrappers.java`:

```java
int parsed = Integer.parseInt("21");
Integer wrapped = Integer.valueOf("21");
Integer boxed = parsed;
int unboxed = wrapped;
```

Text that is not a number makes the numeric methods throw `NumberFormatException` while the program runs. That includes text with a space: `Integer.parseInt("12 ")` throws. `Boolean.parseBoolean` never throws: it returns `true` for the word `true` in any mix of upper and lower case, and `false` for everything else.

## Where Wrappers Bite

**Rule: `==` on two wrappers compares references; unboxing `null` throws `NullPointerException`; and boxing never changes the type on the way.**

```java
Integer small = 127;
Integer sameSmall = 127;
Integer large = 128;
Integer sameLarge = 128;
System.out.println("127 == 127: " + (small == sameSmall));
System.out.println("128 == 128: " + (large == sameLarge));
System.out.println("128 equals 128: " + large.equals(sameLarge));
System.out.println("Integer 128 == int 128: " + (large == 128));
```

Boxing reuses one object for each value from -128 to 127. Outside that range it may create a new object each time, and then `==` is `false` for equal numbers. When one side of `==` is a primitive, the wrapper is unboxed and the numbers are compared.

```java
Long count = 21L;
System.out.println("Long 21 equals Integer 21: " + count.equals(21));
System.out.println("Long 21 equals long 21: " + count.equals(21L));
```

`equals` on a wrapper first checks the type. `21` is boxed to an `Integer`, and an `Integer` is never equal to a `Long`.

The same strictness applies to assignment. Java either widens a primitive or boxes it, never both in one step. `Long total = 21;` does not compile, because 21 is an `int` and would need widening to `long` and then boxing. `Long total = 21L;` compiles. In the other direction both steps are allowed: `long total = wrapped;` unboxes the `Integer` and then widens the `int`.

```java
Integer threshold = null;
try {
    int value = threshold;
```

A wrapper variable can hold `null`. Unboxing calls a method on the object, here `intValue()`, and with `null` there is no object. The `try` block belongs to Unit 18.

```sh
javac --release 21 -Xlint:all -Werror Wrappers.java
java Wrappers
```

Expected output:

```text
21 21 21 21
127 == 127: true
128 == 128: false
128 equals 128: true
Integer 128 == int 128: true
Long 21 equals Integer 21: false
Long 21 equals long 21: true
true false
2.5 -7 255
2147483647 11111111 21.0
unboxing null threw NullPointerException
parsing "12 " threw NumberFormatException
```

The ninth and tenth lines show a few more members: `parseInt("ff", 16)` reads text in another number system, `Integer.toString(255, 2)` writes one, `Integer.MAX_VALUE` is the largest `int`, and every numeric wrapper has methods such as `doubleValue()` to get its value as another primitive type.

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `==` on a string built at run time.**

```java
String prefix = "KB-";
String sku = prefix + 21;
System.out.println(sku == "KB-21");
```

Prints `false`. Fix: `sku.equals("KB-21")` prints `true`.

**Trap 2: calling a method and ignoring what it returns.**

```java
String name = "  keyboard ";
name.strip();
name.toUpperCase();
System.out.println("[" + name + "]");
```

Prints `[  keyboard ]`. Fix: `name = name.strip().toUpperCase();` prints `[KEYBOARD]`.

**Trap 3: passing the -1 of `indexOf` on to `substring`.**

```java
String sku = "KB21";
String prefix = sku.substring(0, sku.indexOf("-"));
```

Throws `java.lang.StringIndexOutOfBoundsException`. `indexOf` itself did not fail; it answered -1. Fix: test the result before using it.

**Trap 4: `split(".")`.**

```java
String version = "21.0.2";
System.out.println(version.split(".").length);
```

Prints `0`. Fix: `version.split("\\.")` gives 3 parts.

**Trap 5: text on the line of the opening `"""`.**

```java
String header = """sku,name
        """;
```

```text
error: illegal text block open delimiter sequence, missing line terminator
```

Fix: start the text on the next line.

**Trap 6: `==` on two wrappers.**

```java
Integer ordered = 500;
Integer delivered = 500;
System.out.println(ordered == delivered);
```

Prints `false`. The same code with 100 prints `true`, which is what makes the trap work. Fix: `ordered.equals(delivered)`.

**Trap 7: unboxing `null`.**

```java
Integer threshold = null;
int limit = threshold;
```

Compiles, and throws `java.lang.NullPointerException` when it runs. Fix: decide what `null` means before unboxing, as in `threshold == null ? 0 : threshold`.

**Trap 8: `+` stops adding after the first string.**

```java
int boxes = 2;
int loose = 3;
System.out.println(boxes + loose + " items, " + boxes + loose + " labels");
```

Prints `5 items, 23 labels`. Fix: parentheses, `(boxes + loose)`.

**Trap 9: boxing does not widen.**

```java
Long total = 21;
```

```text
error: incompatible types: int cannot be converted to Long
```

Fix: `Long total = 21L;`.

## Worked Trace

Follow the first product row through the catalogue import. The text block in `CatalogImportApplication.java`:

```java
String catalogText = """
        sku,name,reorderThreshold,description
        KB-21, Mechanical Keyboard ,12,Quiet_switches
        MS-10, Wireless Mouse,20,Compact_travel_mouse
        """;

String normalizedCatalog = catalogText.strip();
String[] rows = normalizedCatalog.split("\\R");
CatalogProduct keyboard = CatalogRowParser.parse(rows[1]);
```

And the parser:

```java
String[] fields = row.split(",", -1);
String sku = fields[0].strip();
String name = fields[1].strip();
Integer reorderThreshold = Integer.valueOf(fields[2].strip());
String description = fields[3].strip().replace("_", " ");
```

| Step | Expression | Value |
| --- | --- | --- |
| 1 | `catalogText` | Three lines without indentation, ending with a line break, because the closing `"""` is on its own line and indented like the text. |
| 2 | `catalogText.strip()` | The same text without the final line break. `catalogText` itself is unchanged. |
| 3 | `split("\\R")` | An array of 3 strings. `\\R` is the regular expression for a line break of any kind. |
| 4 | `rows[1]` | `KB-21, Mechanical Keyboard ,12,Quiet_switches` |
| 5 | `row.split(",", -1)` | 4 strings: `KB-21`, ` Mechanical Keyboard ` with a space on each side, `12`, `Quiet_switches` |
| 6 | `fields[1].strip()` | `Mechanical Keyboard`. `fields[1]` still has its spaces. |
| 7 | `Integer.valueOf(fields[2].strip())` | The `Integer` 12, parsed from the text `12`. |
| 8 | `fields[3].strip().replace("_", " ")` | `Quiet switches`. The chain runs left to right: first `strip`, then `replace` on its result. |
| 9 | `product.reorderThreshold().toString()` | The text `12` again, for `String.join`. |
| 10 | `rows.length - 1` | 3 - 1 = 2 imported products. |

Three failures are waiting in this parser, and you can now name each one. A row with fewer than four fields fails at `fields[3]`. A threshold such as `twelve` fails in `Integer.valueOf` with `NumberFormatException`. And if a product were created with a `null` threshold, step 9 would throw `NullPointerException`, because it calls a method on `null`. Units 06 and 18 add the checks.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q01 {
    public static void main(String[] args) {
        String sku = " kb-21 ";
        sku.strip();
        String code = sku.toUpperCase().replace("-", "");
        sku = sku.strip().concat("!");
        System.out.println("[" + sku + "][" + code + "]" + code.length());
    }
}
```

- [ ] A. `[kb-21!][KB21]4`
- [ ] B. `[kb-21!][ KB21 ]6`
- [ ] C. `[ kb-21 !][ KB21 ]6`
- [ ] D. `[KB21!][KB21]4`
- [ ] E. `[kb-21!][ KB-21 ]7`

<details><summary>Show answer</summary>

B. The result of the first `strip()` is thrown away, so `code` is built from the string that still has its two spaces: ` KB21 `, six characters. Only the fourth line assigns a new string to `sku`: stripped, with `!` added. A is wrong because `sku` was not yet stripped when `code` was built. C is wrong because the fourth line does strip before it concatenates. D is wrong because `toUpperCase()` and `replace` never changed `sku`. E is wrong because `replace("-", "")` removes the hyphen.

[Read more](#a-string-never-changes)
</details>

<br>

2. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q02 {
    public static void main(String[] args) {
        String row = "KB-21,Keyboard,12";
        int first = row.indexOf(',');
        int second = row.indexOf(',', first + 1);
        String name = row.substring(first + 1, second);
        String rest = row.substring(second);
        char before = row.charAt(first - 1);
        System.out.println(name + " " + rest + " " + before + " " + row.lastIndexOf('1') + " " + row.indexOf("x"));
    }
}
```

- [ ] A. `Keyboard ,12 1 15 -1`
- [ ] B. `Keyboard 12 1 15 -1`
- [ ] C. `,Keyboard ,12 1 15 -1`
- [ ] D. `Keyboard ,12 1 4 -1`
- [ ] E. `Keyboard ,12 1 15`, then a `StringIndexOutOfBoundsException`

<details><summary>Show answer</summary>

A. The first comma is at index 5, the second at index 14. `substring(6, 14)` is `Keyboard`. `substring(14)` starts at the comma itself: `,12`. `charAt(4)` is `1`. The last `1` in the row is at index 15. `indexOf("x")` finds nothing and returns -1. B is wrong because `substring(second)` includes the character at `second`. C is wrong because the range starts at `first + 1`. D is wrong because `lastIndexOf` searches from the end. E is wrong because `indexOf` never throws.

[Read more](#indexes-and-the-methods-that-use-them)
</details>

<br>

3. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q03 {
    public static void main(String[] args) {
        String a = "java";
        String b = "ja" + "va";
        String part = "ja";
        String c = part + "va";
        final String fixedPart = "ja";
        String d = fixedPart + "va";
        String e = new String("java").intern();
        System.out.println((a == b) + " " + (a == c) + " " + (a == d) + " " + (a == e) + " " + a.equals(c));
    }
}
```

- [ ] A. `true true true true true`
- [ ] B. `true false false true true`
- [ ] C. `true false true true true`
- [ ] D. `true false true false true`
- [ ] E. `false false false false true`

<details><summary>Show answer</summary>

C. `"ja" + "va"` is a constant expression, worked out by the compiler, so `b` is the pool's `"java"`. `part` is an ordinary variable, so `c` is built at run time and is a new object. `fixedPart` is `final` and initialised with a literal, which makes it a constant, so `d` is again worked out by the compiler. `intern()` returns the pool's object. A is wrong about `c`. B is wrong about `d`: `final` makes the difference. D is wrong about `intern()`. E is wrong because equal literals share one object.

[Read more](#equal-text-is-not-the-same-object)
</details>

<br>

4. What does this code print, line by line? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q04 {
    public static void main(String[] args) {
        int count = 1;
        char aisle = 'a';
        String note = null;
        System.out.println(count + aisle + "" + count + aisle);
        System.out.println("" + count + aisle + note);
        note += count + aisle;
        System.out.println(note);
    }
}
```

- [ ] A. `1a1a`, then `1anull`, then `null1a`
- [ ] B. `981a`, then `1anull`, then `null98`
- [ ] C. `9898`, then `1anull`, then `null98`
- [ ] D. `981a`, then `1anull`, then `98`
- [ ] E. `981a`, then `1a`, then a `NullPointerException`

<details><summary>Show answer</summary>

B. In the first line, `count + aisle` has no string yet: 1 + 97 = 98. From `""` on, everything is concatenated: `98`, then `1`, then `a`. In the second line the string comes first, so nothing is added. In the third, the right side `count + aisle` is calculated first, 98, and appended to the text `null`. A is wrong because `int + char` is arithmetic. C is wrong because after the first string, `count` and `aisle` are appended one by one. D and E are wrong because a `null` reference is concatenated as the text `null`.

[Read more](#what--does-with-a-string)
</details>

<br>

5. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q05 {
    public static void main(String[] args) {
        String block = """
                name:
                  Keyboard\s
                end\
                """;
        System.out.println(block.lines().count() + " " + block.length() + " " + block.endsWith("end"));
    }
}
```

- [ ] A. `3 21 true`
- [ ] B. `3 22 false`
- [ ] C. `4 22 false`
- [ ] D. `3 20 true`
- [ ] E. `3 19 true`

<details><summary>Show answer</summary>

A. The first line is `name:` plus a line break: 6 characters. The second keeps 2 spaces of indentation, `Keyboard`, and the space written as `\s`, plus a line break: 12 characters. The backslash after `end` removes the line break that would follow, so the text ends with `end`: 3 characters. 6 + 12 + 3 = 21. B and C are wrong because the backslash at the end of the line suppresses the final line break. D is wrong because `\s` is a space that is kept. E is wrong because the indentation beyond the least-indented line is kept.

[Read more](#text-blocks)
</details>

<br>

6. What does this code print, line by line? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q06 {
    public static void main(String[] args) {
        String row = "KB-21,,12,,";
        String version = "21.0.2";
        System.out.println(row.split(",").length + " " + row.split(",", -1).length + " " + row.split(",", 2).length);
        System.out.println(version.split(".").length + " " + version.split("\\.").length);
        System.out.println(String.join("|", row.split(",")));
    }
}
```

- [ ] A. `5 5 2`, then `3 3`, then `KB-21||12||`
- [ ] B. `3 5 2`, then `0 3`, then `KB-21||12`
- [ ] C. `2 5 2`, then `0 3`, then `KB-21|12`
- [ ] D. `3 5 2`, then `1 3`, then `KB-21||12`
- [ ] E. `3 5 3`, then `0 3`, then `KB-21||12`

<details><summary>Show answer</summary>

B. Without a limit, the two empty strings at the end are dropped and the empty string in the middle is kept: 3 parts. With -1, all 5 are kept. With a limit of 2, there are 2 parts. `"."` as a regular expression matches every character, so only empty strings remain and all are dropped: length 0. `"\\."` is a real dot. `join` puts the separator between the 3 parts, and the empty middle part gives `||`. A is wrong about the dropped empty strings. C is wrong because only empty strings at the end are dropped. D is wrong about `split(".")`. E is wrong because the limit is an upper bound for the number of parts.

[Read more](#splitting-and-joining)
</details>

<br>

7. What does this code print? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q07 {
    public static void main(String[] args) {
        Integer a = 100;
        Integer b = 100;
        Integer c = 1000;
        Integer d = 1000;
        int e = 1000;
        Long f = 1000L;
        System.out.println((a == b) + " " + (c == d) + " " + (c == e) + " " + c.equals(d)
                + " " + f.equals(1000) + " " + (f == e));
    }
}
```

- [ ] A. `true true true true true true`
- [ ] B. `true false true true true true`
- [ ] C. `true false true true false true`
- [ ] D. `true false false true false false`
- [ ] E. It does not compile, because a `Long` cannot be compared with an `int`.

<details><summary>Show answer</summary>

C. 100 is inside the range -128 to 127 for which boxing reuses one object, so `a == b` is `true`. 1000 is outside it: two objects, `false`. In `c == e` one side is a primitive, so `c` is unboxed and the numbers are compared. `equals` compares the values of two `Integer` objects. `f.equals(1000)` boxes 1000 to an `Integer`, which is never equal to a `Long`. In `f == e`, `f` is unboxed to `long`, `e` is widened to `long`, and the numbers are equal. A is wrong about `c == d`. B is wrong about `f.equals(1000)`. D is wrong because a comparison with a primitive compares numbers. E is wrong for the same reason.

[Read more](#where-wrappers-bite)
</details>

<br>

8. Choose three. Which lines do not compile? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q08 {
    public static void main(String[] args) {
        Integer a = 10;
        Long b = 10;
        Double c = 10;
        Double d = 10.0;
        long e = a;
        Long f = a;
        Object g = 10;
        Character h = 'x';
        Byte i = 10;
        System.out.println("" + a + b + c + d + e + f + g + h + i);
    }
}
```

- [ ] A. `Long b = 10;`
- [ ] B. `Double c = 10;`
- [ ] C. `long e = a;`
- [ ] D. `Long f = a;`
- [ ] E. `Object g = 10;`
- [ ] F. `Byte i = 10;`

<details><summary>Show answer</summary>

A, B and D. Java does not widen and then box. 10 is an `int`; it can be boxed to `Integer` but not turned into a `Long` or a `Double`. An `Integer` object is not a `Long` object either, so D fails. C compiles: `a` is unboxed to `int` and then widened to `long`, and that order is allowed. E compiles: 10 is boxed to `Integer`, and every object is an `Object`. F compiles: the constant 10 fits into a `byte`, and for `Byte`, `Short` and `Character` the constant rule of Unit 02 applies before boxing.

[Read more](#where-wrappers-bite)
</details>

<br>

9. What is the result? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q09 {
    static Integer threshold(String text) {
        return text.isBlank() ? null : Integer.valueOf(text.strip());
    }

    public static void main(String[] args) {
        Integer first = threshold(" 12 ");
        Integer second = threshold("  ");
        System.out.println(first + 1);
        System.out.println(second);
        System.out.println(second + 1);
        System.out.println("done");
    }
}
```

- [ ] A. A `NumberFormatException`, and nothing is printed
- [ ] B. `13`, then `null`, then `null1`, then `done`
- [ ] C. `13`, then `null`, then a `NullPointerException`
- [ ] D. `13`, then a `NullPointerException`
- [ ] E. `121`, then `null`, then a `NullPointerException`

<details><summary>Show answer</summary>

C. `" 12 "` is not blank, and `strip()` removes the spaces before `valueOf` parses it. `first + 1` unboxes 12 and adds 1. Printing `second` prints the text `null`; no unboxing is needed for that. `second + 1` has to unbox `null` and throws. A is wrong because of `strip()`; without it, `valueOf(" 12 ")` would throw. B is wrong because `second` is an `Integer`, not a `String`, so `+ 1` is arithmetic. D is wrong because printing a `null` reference is harmless. E is wrong because `first` is a number, not text.

[Read more](#where-wrappers-bite)
</details>

<br>

10. What is the result? (Objective: Handling Date, Time, Text, Numeric and Boolean Values)

```java
public class Q10 {
    public static void main(String[] args) {
        String word = "storefront";
        System.out.println(word.substring(5).charAt(0) + word.substring(0, 5).length() + word.indexOf("front"));
        System.out.println(word.substring(10).isEmpty());
        System.out.println(word.charAt(10));
        System.out.println("done");
    }
}
```

- [ ] A. `f55`, then `true`, then a `StringIndexOutOfBoundsException`
- [ ] B. `112`, then `true`, then a `StringIndexOutOfBoundsException`
- [ ] C. `112`, then a `StringIndexOutOfBoundsException`
- [ ] D. `112`, then `true`, then an empty line, then `done`
- [ ] E. `112`, then `false`, then `t`, then `done`

<details><summary>Show answer</summary>

B. `substring(5)` is `front`, and its first character is the `char` `f`, which is 102. No operand in the first line is a string, so `+` adds: 102 + 5 + 5 = 112. `word` has 10 characters. `substring(10)` is allowed and gives the empty string. `charAt(10)` is not allowed: the last index is 9. A is wrong because a `char` plus an `int` is a number. C is wrong because a start equal to the length is legal for `substring`. D and E are wrong because `charAt` throws for index 10.

[Read more](#indexes-and-the-methods-that-use-them)
</details>

## Practice Lab

Write `CatalogTextTools.java` in a folder of your own: one class with a `main` method and four static methods.

1. `static String urlSegment(String name)` returns the name without surrounding white space, in lower case, with every space replaced by a hyphen. ` Mechanical Keyboard ` becomes `mechanical-keyboard`.
2. `static String skuPrefix(String sku)` returns the part before the first hyphen, or the whole text when there is no hyphen. Use `indexOf` and `substring`.
3. `static Integer threshold(String text)` returns `null` for text that is empty after stripping, and the parsed number otherwise.
4. `static String describe(String row)` takes a row of three comma-separated fields (SKU, name, threshold) and returns three lines: the name with the SKU prefix in parentheses, the page `/products/` followed by the URL segment, and either `reorder below` with the number or `no threshold`. Indent the second and third line by two spaces. Build the result with a text block; the method `formatted` fills in each `%s` in order, as in `"%s (%s)".formatted("a", "b")`.
5. In `main`, print `describe` for `KB-21, Mechanical Keyboard ,12` and for `MS10,Wireless Mouse,`.
6. Print the number of fields that `split(",")` and `split(",", -1)` return for the second row, and explain the difference.
7. Write down the output you expect before you run it with `java CatalogTextTools.java`.

Try it before you open the model solution in [`solution/CatalogTextTools.java`](solution/CatalogTextTools.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 04](../04-operators-casting-and-promotion/unit-04.md) returns to numbers and completes the list of operators, and [Unit 05](../05-math-stringbuilder-and-precedence/unit-05.md) introduces `StringBuilder`, the text type that can change.
