[Index](../README.md)

# Formatting, Locales, and Resource Bundles

## Goal

Present checkout values for an explicit language and region, parse localized numbers completely, compose localized messages, and predict how Java selects resource bundles from regional, language, and base candidates.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
java LocalizedReceiptApplication
```

Keep all three `Messages*.properties` files beside the compiled classes on the classpath.

Expected output:

```text
English: Order O-300: total $1,234.50, completion 75%, delivery June 15, 2026
French: Commande O-300<NBSP>: total 1<NBSP>234,50<NBSP>$, progression 75<NBSP>%, livraison 15 juin 2026
French status: Pr<U+00EA>te
Base fallback: Customer support
Regional key: Dollars canadiens
Compact default: 12K
Compact fraction: 12.5K
Parsed French: 1234.5
Rejected partial: INVALID
```

The application replaces nonbreaking spaces and one accented character with visible labels so invisible typography and console encoding cannot hide the result.

## Vocabulary and Purpose

A value and its presentation are different concerns. `1234.5` is a number; `$1,234.50` and `1 234,50 $` are locale-sensitive text representations of a monetary value.

A `Locale` identifies language and optional regional conventions. It does not identify a time zone or currency amount. `fr-CA` means French as used in Canada; `en-CA` means English as used in Canada.

A **formatter** converts a value to text. A **parser** converts text to a value. Formatting may be lossy because rounding or abbreviated output can omit precision.

A `ResourceBundle` selects locale-specific resources, commonly messages. A **base name** such as `Messages` identifies related bundle files. A **candidate locale** is one step Java checks during lookup, such as `fr_CA`, then `fr`, then the base bundle.

`MessageFormat` inserts arguments into a message pattern. It is locale-sensitive and uses numbered placeholders such as `{0}` and `{1}`.

## Minimal Runnable Example

Create two locales explicitly and format the same amount differently:

```java
Locale englishCanada = Locale.CANADA;
Locale frenchCanada = Locale.forLanguageTag("fr-CA");

NumberFormat english = NumberFormat.getCurrencyInstance(englishCanada);
NumberFormat french = NumberFormat.getCurrencyInstance(frenchCanada);
```

A formatter is configured when it is created. It does not consult a later locale variable change. `NumberFormat` is mutable and is not generally safe for unsynchronized sharing between threads.

Load a localized message:

```java
ResourceBundle messages = ResourceBundle.getBundle("Messages", frenchCanada);
String pattern = messages.getString("receipt");
String result = new MessageFormat(pattern, frenchCanada)
        .format(new Object[] { orderId, total, progress, delivery });
```

The bundle chooses text; the number and date formatters choose how values appear.

## Reading the Example

`CheckoutReceipt` stores an order ID, exact decimal total, completion ratio, and delivery date. It contains values rather than preformatted text.

`LocalizedReceiptService` owns presentation rules:

- `format` loads messages, formats Canadian currency, percentage, and date, then inserts them into a localized receipt pattern.
- `status`, `supportLabel`, and `regionalCurrencyLabel` expose language, base, and regional bundle lookup.
- `compact` demonstrates mutable compact-number precision.
- `parseCompletely` uses `ParsePosition` to reject trailing unparsed text.

The bundle hierarchy contains:

| File | Selected content |
| --- | --- |
| `Messages.properties` | English base receipt, status, support, and currency label |
| `Messages_fr.properties` | French receipt and status overrides |
| `Messages_fr_CA.properties` | Canadian French currency-label override |

For locale `fr-CA`, `currencyLabel` comes from the regional file, `status` comes from the French file, and `support` falls back to the base file.

The properties file uses escapes such as `\u00EA` for portability. At runtime that escape becomes the character with code point U+00EA.

## Step-by-Step Execution Trace

Trace the French Canadian receipt:

1. `ResourceBundle.getBundle("Messages", fr-CA)` constructs a logical bundle from matching candidates.
2. `receipt` is found in `Messages_fr.properties` because the regional bundle does not define it.
3. The currency formatter uses French Canadian separators and the explicitly selected CAD currency.
4. The percentage formatter turns ratio `0.75` into `75 %` with locale spacing.
5. The localized date formatter turns `2026-06-15` into French month text.
6. `MessageFormat` substitutes four already formatted strings into the receipt pattern.
7. `visibleSpaces` reveals nonbreaking spaces as `<NBSP>` and the accented status character as `<U+00EA>`.

Trace complete parsing of `1234,5`:

| Step | State |
| --- | --- |
| parser starts | index `0` |
| French decimal comma is consumed | value `1234.5` |
| parse ends | index equals text length |
| service result | present Optional containing `1234.5` |

For `1234,5x`, `NumberFormat` can parse the numeric prefix but stops before `x`. The service compares the final index with text length and returns an empty Optional.

## Language and API Mechanics

### Constructing Locales

Common construction forms include:

```java
Locale.US;
Locale.CANADA_FRENCH;
Locale.forLanguageTag("fr-CA");
new Locale.Builder().setLanguage("fr").setRegion("CA").build();
```

Language codes are normally lowercase and region codes uppercase in conventional display, but use APIs instead of manually splitting tags. `toLanguageTag()` emits a language tag such as `fr-CA`.

`Locale.getDefault()` is environment-dependent. Java also has category-specific defaults for display and formatting. Explicit locales make business behavior and tests deterministic.

### Number Formatting

`NumberFormat` factories include:

```java
NumberFormat.getNumberInstance(locale);
NumberFormat.getIntegerInstance(locale);
NumberFormat.getCurrencyInstance(locale);
NumberFormat.getPercentInstance(locale);
NumberFormat.getCompactNumberInstance(locale, NumberFormat.Style.SHORT);
```

Percent formatting treats `0.75` as 75 percent. Passing `75` normally formats as 7,500 percent.

Currency formatters have a currency, fraction-digit settings, grouping behavior, and rounding mode. A locale supplies defaults, but `setCurrency` can select another currency explicitly. Locale and currency are related presentation inputs, not the same concept.

Compact formatting is rounded display text. With US short style and zero maximum fraction digits, `12_500` becomes `12K`; allowing one fractional digit produces `12.5K`.

### Parsing Numbers

`parse(String)` can accept a valid prefix and ignore trailing characters. To validate the complete input, use `ParsePosition`:

```java
ParsePosition position = new ParsePosition(0);
Number value = formatter.parse(text, position);
boolean complete = value != null && position.getIndex() == text.length();
```

Also inspect `getErrorIndex()` when diagnosing failures. Locale-specific grouping characters may be ordinary spaces, nonbreaking spaces, or narrow nonbreaking spaces. Visually similar input is not necessarily the same sequence of code points.

`NumberFormat.parse` returns `Number`. The concrete result may be `Long` or `Double` depending on text and formatter settings. Do not assume one subtype without checking the API configuration.

### Date and Time Formatting

`DateTimeFormatter` is immutable and thread-safe. It supports predefined ISO formatters, localized styles, and custom patterns:

```java
DateTimeFormatter.ISO_LOCAL_DATE;
DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale);
DateTimeFormatter.ofPattern("uuuu-MM-dd", locale);
```

Pattern letters are case-sensitive. `M` means month; `m` means minute. `d` is day of month; `D` is day of year. `u` is proleptic year and is generally preferable for strict calendar-year parsing; `y` is year of era.

A formatter must be compatible with the temporal value. A date-only value cannot supply an hour field required by a pattern.

### MessageFormat

Patterns use numbered arguments:

```properties
receipt=Order {0}: total {1}, completion {2}, delivery {3}
```

`MessageFormat` can format raw numbers and dates using pattern subformats, but this example formats domain values explicitly before substitution so each policy remains visible.

Apostrophes quote literal text in `MessageFormat` patterns. To produce one literal apostrophe, use two apostrophes. Braces also have pattern meaning and require careful quoting when intended literally.

`MessageFormat` is mutable and not generally thread-safe. Create it per operation or protect shared access.

### Resource Bundle Lookup

For base name `Messages` and requested locale `fr-CA`, property candidates begin with:

```text
Messages_fr_CA.properties
Messages_fr.properties
Messages.properties
```

The most specific available bundle becomes the main bundle, with less-specific bundles acting as parents for missing keys. A missing exact file does not by itself mean lookup fails.

If no candidate chain can provide a bundle, `getBundle` throws `MissingResourceException`. If a bundle exists but no parent supplies a requested key, `getString` throws `MissingResourceException`.

The default locale can participate in fallback when the requested candidate search finds no bundle. This can surprise applications. Always include a complete base bundle and test with controlled defaults.

Class-based bundles extend `ListResourceBundle` and can coexist with properties bundles. Candidate naming and precedence rules still matter; class bundles can contain typed objects, while properties values are strings.

## Comparison Tables

### Locale Versus Related Concepts

| Concept | Represents | Example |
| --- | --- | --- |
| `Locale` | language and regional conventions | `fr-CA` |
| `ZoneId` | civil-time rules for a region | `America/Toronto` |
| `Currency` | monetary unit metadata | `CAD` |
| `Charset` | byte-to-character encoding | UTF-8 |

Choosing one does not automatically choose the others.

### Formatter Characteristics

| API | Mutable? | Thread-safe? | Main purpose |
| --- | --- | --- | --- |
| `NumberFormat` | yes | generally no | localized numbers, currency, percentages |
| `DateTimeFormatter` | no | yes | date-time formatting and parsing |
| `MessageFormat` | yes | generally no | parameterized localized messages |
| `ResourceBundle` | treated as shared lookup data | implementations support normal shared lookup | locale-specific resources |

### Bundle Sources

| Source | Value type | Typical strength |
| --- | --- | --- |
| `.properties` bundle | strings | translator-friendly text resources |
| `ListResourceBundle` | objects | typed Java resources |
| base bundle | fallback defaults | complete key set |
| language bundle | language overrides | shared French text |
| language-region bundle | regional overrides | Canadian French wording |

## Boundary and Failure Cases

Relying on default locale makes output differ by machine. Pass an explicit locale for stored reports, APIs, tests, and user-selected presentation.

Formatting can round. Do not parse formatted compact text to recover an original exact value. Keep the domain value separately.

`NumberFormat.parse` may stop early without throwing. Validate the consumed index when the entire input must be valid.

A localized grouping separator can be an invisible Unicode space. Normalize input only under a documented policy; replacing every space can accept malformed data or change meaning.

Missing bundle files and missing keys throw `MissingResourceException`. Keep the base bundle complete so regional bundles need only overrides.

Changing the process default locale during tests affects global state and can make parallel tests interfere. Prefer explicit locale parameters. If a test must change a default, restore it in `finally`.

Properties files support Unicode escapes. Modern Java reads resource-bundle properties as UTF-8, but explicit escapes remain useful when source artifacts must remain ASCII.

`MessageFormat` apostrophes are pattern syntax. A translation containing an unmatched apostrophe may suppress substitutions or produce surprising output without a compilation error.

## Exam-Level Combinations

Predict percent output conceptually:

```java
NumberFormat percent = NumberFormat.getPercentInstance(Locale.US);
System.out.println(percent.format(0.25));
System.out.println(percent.format(25));
```

The results are `25%` and `2,500%`. The input is a ratio, not an already scaled percentage.

Recognize partial parsing:

```java
NumberFormat number = NumberFormat.getNumberInstance(Locale.US);
Number value = number.parse("12.5xyz");
```

The one-argument parse may return `12.5` rather than reject the suffix. Use `ParsePosition` for complete validation.

Distinguish pattern letters:

```java
DateTimeFormatter.ofPattern("MM/dd/uuuu");
DateTimeFormatter.ofPattern("mm/dd/uuuu");
```

The first requests month; the second requests minute and cannot format a `LocalDate` successfully because that value has no minute field.

Trace bundle inheritance for `fr-CA`:

- A regional key comes from `Messages_fr_CA`.
- A missing regional key may come from `Messages_fr`.
- A key absent there may come from base `Messages`.
- A key absent from the complete parent chain throws.

Watch MessageFormat quoting:

```java
new MessageFormat("L''article {0}", Locale.FRENCH).format(new Object[] { "A" })
```

The doubled apostrophe emits one literal apostrophe while `{0}` remains a placeholder.

## Practical Design Tradeoffs

Keep domain values unformatted until the presentation boundary. Storing localized currency or date text makes sorting, calculation, validation, and reformatting harder.

Pass Locale as an explicit dependency when output belongs to a customer, document, or request. A machine default describes the runtime environment, not necessarily the user.

Keep a complete base bundle and place only genuine overrides in language and regional bundles. Duplicate keys across every file increase translation drift.

Choose whether parsing should be lenient or strict. Interactive entry may allow normalization and corrective feedback; imports and financial boundaries usually need complete, auditable validation.

Cache immutable `DateTimeFormatter` instances safely. Treat mutable `NumberFormat` and `MessageFormat` differently: create them for each operation, use thread confinement, or synchronize deliberate shared use.

Test semantic content as well as exact typography. Locale data can vary between JDK releases, especially names and spacing. Tests for business behavior should avoid asserting incidental platform text unless the application contract requires it.

## Quiz

1. What does a `Locale` primarily represent?

   - [ ] A. A time zone
   - [ ] B. Language and regional conventions
   - [ ] C. A character encoding
   - [ ] D. A currency amount

<details>
<summary>Show answer</summary>

B. A Locale identifies language and optional regional conventions, not a zone or value.

[Read more](#vocabulary-and-purpose)

</details>

<br>

2. What does a US percent formatter normally produce for `0.75`?

   - [ ] A. `0.75%`
   - [ ] B. `7.5%`
   - [ ] C. `75%`
   - [ ] D. `750%`

<details>
<summary>Show answer</summary>

C. Percent formatting treats the input as a ratio and scales it for display.

[Read more](#number-formatting)

</details>

<br>

3. Why can `NumberFormat.parse("12x")` be dangerous for validation?

   - [ ] A. It always throws an IOException.
   - [ ] B. It may parse the numeric prefix and ignore trailing text.
   - [ ] C. It changes the default locale.
   - [ ] D. It returns only BigDecimal.

<details>
<summary>Show answer</summary>

B. Use ParsePosition and verify that parsing consumed the entire input.

[Read more](#parsing-numbers)

</details>

<br>

4. Which formatter is immutable and thread-safe?

   - [ ] A. `NumberFormat`
   - [ ] B. `MessageFormat`
   - [ ] C. `DateTimeFormatter`
   - [ ] D. All three are mutable.

<details>
<summary>Show answer</summary>

C. DateTimeFormatter is immutable; NumberFormat and MessageFormat are mutable.

[Read more](#formatter-characteristics)

</details>

<br>

5. In a date-time pattern, what is the distinction between `M` and `m`?

   - [ ] A. `M` is minute and `m` is month.
   - [ ] B. `M` is month and `m` is minute.
   - [ ] C. Both mean month.
   - [ ] D. Both mean millisecond.

<details>
<summary>Show answer</summary>

B. Pattern letters are case-sensitive.

[Read more](#date-and-time-formatting)

</details>

<br>

6. For requested locale `fr-CA`, which properties candidate is most specific?

   - [ ] A. `Messages.properties`
   - [ ] B. `Messages_CA.properties`
   - [ ] C. `Messages_fr.properties`
   - [ ] D. `Messages_fr_CA.properties`

<details>
<summary>Show answer</summary>

D. Language plus region is checked before language-only and base candidates.

[Read more](#resource-bundle-lookup)

</details>

<br>

7. Where can a missing key in `Messages_fr_CA.properties` be found?

   - [ ] A. Only in the same file
   - [ ] B. In parent candidates such as French and base bundles
   - [ ] C. Only in environment variables
   - [ ] D. In a ZoneId

<details>
<summary>Show answer</summary>

B. Less-specific matching bundles act as parents for missing keys.

[Read more](#resource-bundle-lookup)

</details>

<br>

8. What does a doubled apostrophe mean in a `MessageFormat` pattern?

   - [ ] A. Start a comment.
   - [ ] B. Emit one literal apostrophe.
   - [ ] C. Escape every following placeholder.
   - [ ] D. Select the default locale.

<details>
<summary>Show answer</summary>

B. Apostrophes quote pattern text, and two apostrophes produce one literal apostrophe.

[Read more](#messageformat)

</details>

<br>

9. What does setting a maximum of one fraction digit on a compact US formatter allow for `12_500`?

   - [ ] A. `12.5K`
   - [ ] B. `12500K`
   - [ ] C. `$12.50`
   - [ ] D. `0.125K`

<details>
<summary>Show answer</summary>

A. The compact formatter may retain one fractional digit instead of rounding to `12K`.

[Read more](#number-formatting)

</details>

<br>

10. What happens when an existing bundle chain cannot supply a requested key?

   - [ ] A. `getString` returns null.
   - [ ] B. The key itself is returned.
   - [ ] C. `MissingResourceException` is thrown.
   - [ ] D. Java creates a new base bundle.

<details>
<summary>Show answer</summary>

C. Missing bundle resources are reported with MissingResourceException.

[Read more](#resource-bundle-lookup)

</details>

## Debugging

When localized output is wrong, print the locale's language tag, the formatter type, the raw domain value, and the formatted text. Reveal invisible characters by printing their Unicode code points or replacing them with labels.

For number parsing, inspect the parsed value, final `ParsePosition` index, error index, and input length. Confirm decimal and grouping separators for the exact locale.

For date formatting, compare every pattern letter with the fields available on the temporal value. Remember that uppercase and lowercase letters differ.

For bundle failures, list candidate names from most specific to base, confirm files are on the runtime classpath, then check whether the missing item is the bundle itself or one key. Inspect apostrophes and braces when `MessageFormat` output loses placeholders.

## Practice Lab

Extend the checkout localization feature for another language and region.

1. Add language and language-region bundles while keeping the base bundle complete.
2. Demonstrate one regional override, one language fallback, and one base fallback.
3. Format the same exact decimal amount as number and currency in three locales.
4. Format the same ratio as a percentage and explain the scaling.
5. Compare default and configured compact-number rounding.
6. Format and parse a `LocalDate` with localized and custom formatters, including one wrong-case pattern failure.
7. Parse valid, partial, malformed, and locale-mismatched number text with `ParsePosition`.
8. Add a `MessageFormat` pattern containing a literal apostrophe and multiple placeholders.
9. Label invisible grouping and spacing characters by Unicode code point.
10. Test missing bundles, missing keys, explicit locales, and a temporarily changed default locale that is restored in `finally`.

Keep raw checkout values separate from localized output, and keep localization policy in a dedicated service. Compile with `javac --release 21 -Xlint:all -Werror *.java`, keep bundle files on the classpath, and write exact expected output before running the application.
