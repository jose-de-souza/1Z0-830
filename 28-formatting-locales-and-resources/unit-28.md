# Formatting, Locales, and Resources

## Goal

Localization separates a value from how a region presents it.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac FormattingExample.java
java FormattingExample
```

Keep `Messages.properties` and `Messages_fr.properties` in the same directory as the compiled class so `ResourceBundle` can load them from the classpath.

## Mechanics and Example

`Locale` describes language and regional conventions; it is not a time zone. `NumberFormat` formats or parses numbers using a supplied locale. A US short compact formatter uses zero fractional digits by default, so it rounds 12,500 to `12K`. Calling `setMaximumFractionDigits(1)` on a separate formatter permits `12.5K`. `ResourceBundle` loads locale-specific messages and falls back through more general locale candidates when an exact bundle is absent.

`NumberFormat.getCurrencyInstance(locale)` and `getPercentInstance(locale)` apply locale-specific symbols and separators. Parsing returns a `Number` and can stop before the end of malformed text, so production validation should check how much input was consumed. `DateTimeFormatter.ofLocalizedDate(...)` formats or parses temporal values using a locale; pattern letters are case-sensitive.

`MessageFormat` inserts values into a localized message pattern. Apostrophes quote pattern text and therefore require care. A properties-backed bundle named `Messages_fr_CA.properties` is considered before `Messages_fr.properties` and the base `Messages.properties`; after locale candidates, lookup may involve the default locale. Missing keys throw `MissingResourceException`.

## Reading the Example

The default US compact formatter renders `12_500` as `12K`; the separately configured formatter renders it as `12.5K`. The French Canadian resource bundle formats the amount, percentage, and date using `fr-CA` conventions, and `MessageFormat` inserts those localized values into the bundle's `summary` message.

## First Mental Model

A value and its display text are different things. A locale tells Java how a particular language and region expects numbers, dates, and messages to look.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| Locale | Language and regional formatting conventions. |
| NumberFormat | A locale-sensitive number formatter and parser. |
| ResourceBundle | A provider of locale-specific resources. |
| fallback | The search from a specific locale toward more general bundles. |

## Exam Traps

Default locale output can vary by machine, so exam code often specifies a locale. A `ZoneId` solves time-zone conversion, not language or currency formatting.
`Locale` controls language and regional formatting; `ResourceBundle` selects localized messages.

## Quiz

1. What does a `Locale` represent?

	- [ ] A. A time zone
	- [ ] B. Language and regional conventions
	- [ ] C. A filesystem location
	- [ ] D. A database connection

<details>
<summary>Show answer</summary>

B. Locale affects display conventions such as number, currency, and message formatting.

</details>

<br>

2. Choose two. What can `NumberFormat` do?

	- [ ] A. Format numbers as text
	- [ ] B. Parse text into numbers
	- [ ] C. Create threads
	- [ ] D. Replace a locale with a time zone

<details>
<summary>Show answer</summary>


A and B. A locale can configure a formatter, but formatting is not concurrency management.

</details>

<br>

3. What does a newly created US short compact formatter produce for `12500` with its default fraction-digit settings?

	- [ ] A. `12K`
	- [ ] B. `12500K`
	- [ ] C. `12.5K`
	- [ ] D. `$12.50`

<details>
<summary>Show answer</summary>

A. The default formatter uses zero fractional digits. Configuring one fractional digit changes this particular value to `12.5K`.

</details>

## Debugging

When formatted output varies by machine, supply an explicit Locale instead of relying on the default. For a missing resource, trace the ResourceBundle candidate names from most specific to least specific.

## Practice Lab

**Challenge:** Format one amount with both a default US compact formatter and a second formatter configured for one fractional digit. Also format currency and percentage, add base and language-specific `Messages.properties` bundles, load one message, and insert values with `MessageFormat`. **Verify:** explain the rounding difference, bundle fallback path, and value versus display text.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.
