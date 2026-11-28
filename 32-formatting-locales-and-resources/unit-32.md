[Index](../README.md) | Previous: [31 Dates, Times, Instants, and Zones](../31-date-time/unit-31.md) | Next: [33 Paths, Files, Attributes, and Traversal](../33-paths-and-files/unit-33.md)

# Formatting, Locales, and Resource Bundles

| | |
| --- | --- |
| Exam objective | Implementing Localization: implement localization using locales and resource bundles; parse and format messages, dates, times, and numbers, including currency and percentage values. |
| Prerequisites | [Unit 31](../31-date-time/unit-31.md) (the date and time types) and [Unit 18](../18-exception-basics/unit-18.md) (checked exceptions). |
| Study time | About 4.5 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can create a `Locale` and say what it prints. You can give the text that a number, a percentage or an amount of money becomes for a locale, and the number that a text is parsed into. You can read a `DecimalFormat` pattern and a `DateTimeFormatter` pattern, letter by letter. You can fill a message template. And for any set of resource bundle files, any requested locale and any default locale, you can say from which file each text is taken.

## First Mental Model

A program that is used in several countries has to do two things differently for each of them.

It has to **write values the way people there write them**. The number that an American writes as 1,234.5 is 1.234,5 for a German. 5 June is 6/5/26 in the United States and 05.06.26 in Germany. The program holds one `double` or one `LocalDate`; the text depends on who reads it. A formatter object does that translation, and it is always created for a locale.

And it has to **speak the language**. The texts of the program, "Total", "Thank you", are taken out of the code and put into files, one file per language, all with the same keys. A resource bundle is the object that finds the right file for a locale and looks up keys in it. When the best file lacks a key, the bundle looks in more general files.

A `Locale` is the small object that names "who reads it": a language, usually with a country.

One fact causes most surprises in this unit: when a program does not say which locale it means, Java uses the default locale of the computer it runs on. The same program then prints different things on different machines. The examples here always name the locale or set the default at their start, and they replace the two kinds of non-breaking space that formatters insert by `~`, and the euro sign by `EUR`, so that the output looks the same on every console.

## Vocabulary

| Term | Meaning |
| --- | --- |
| locale | A language, optionally with a country: `fr`, `fr_CA`, `en_US`. |
| default locale | The locale the JVM uses when none is given; taken from the operating system, changed with `Locale.setDefault`. |
| to format | To turn a value into text. |
| to parse | To turn text into a value. |
| pattern | A text of letters and symbols that describes a format, such as `#,##0.00` or `dd/MM/yyyy`. |
| resource bundle | A set of texts with keys, in versions for different locales; one `.properties` file per version. |
| base name | The common first part of the file names of a bundle: `Labels` for `Labels.properties` and `Labels_fr.properties`. |
| base bundle | The file without a locale in its name; the last resort. |
| message template | A text with numbered placeholders, `{0}`, `{1}`, that `MessageFormat` fills in. |

## Run This Unit

Open a terminal in this folder. The main example prints a checkout receipt for English and for French Canada. `CheckoutReceipt` holds the values, `LocalizedReceiptService` formats them, `LocalizedReceiptApplication` prints, and the three `Messages` files hold the texts.

```sh
javac --release 21 -Xlint:all -Werror CheckoutReceipt.java LocalizedReceiptService.java LocalizedReceiptApplication.java
java LocalizedReceiptApplication
```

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

The [Worked Trace](#worked-trace) follows the nine lines.

## Locales

**Rule: a locale is a language code in small letters, optionally followed by an underscore and a country code in capitals: `fr`, `fr_CA`.**

`Locales.java` creates the same locale in three ways:

```java
Locale canadianFrench = Locale.of("fr", "CA");
Locale fromTag = Locale.forLanguageTag("fr-CA");
Locale built = new Locale.Builder().setLanguage("fr").setRegion("CA").build();
```

| Way | Notes |
| --- | --- |
| a constant: `Locale.FRENCH`, `Locale.FRANCE`, `Locale.US`, `Locale.GERMANY` | Constants named after a language have no country; those named after a country have both. |
| `Locale.of("fr")`, `Locale.of("fr", "CA")` | Since Java 19. Language first, then country. |
| `new Locale("fr", "CA")` | The old way, deprecated since Java 19 and still found in questions. |
| `Locale.forLanguageTag("fr-CA")` | The tag has a hyphen. |
| `new Locale.Builder()...build()` | Checks its arguments. |

A locale prints with an underscore: `fr_CA`. `toLanguageTag()` gives the form with a hyphen.

`Locale.of` does not check whether its arguments make sense. It corrects the case and accepts anything: `Locale.of("FR", "ca")` is `fr_CA`, and `Locale.of("ca", "FR")` is a valid object for Catalan in France. Swapping language and country is not an error that Java reports.

`Locale.getDefault()` returns the default locale, and `Locale.setDefault(locale)` changes it for the running program. Many methods have a form without a locale that uses the default: `String.format`, `NumberFormat.getInstance()`, `DateTimeFormatter.ofPattern(pattern)`.

```sh
javac --release 21 -Xlint:all -Werror Locales.java
java Locales
```

Expected output:

```text
fr fr_FR fr_CA en_US de_DE en
true true false fr-CA
fr CA true French Canada German (Germany)
fr_CA ca_FR xx_YY
de_DE 1.234,50 1,234.50
en_US 1,234.50
```

## Number Formatting

**Rule: `NumberFormat` has a factory method for each kind of number text, plain, integer, currency, percent and compact, and each takes a locale.**

`NumberFormats.java` formats 1234567.891 and 0.756:

| Factory method | `Locale.US` | `Locale.GERMANY` |
| --- | --- | --- |
| `getNumberInstance(locale)`, or `getInstance(locale)` | `1,234,567.891` | `1.234.567,891` |
| `getIntegerInstance(locale)` | `1,234,568` | `1.234.568` |
| `getCurrencyInstance(locale)` | `$1,234,567.89` | `1.234.567,89 €` |
| `getPercentInstance(locale)` | `76%` | `76 %` |

The plain format shows at most three digits after the decimal separator. The currency format uses the currency of the locale's country, with two digits. The percent format multiplies by 100: 0.756 becomes 76%, and 75 becomes 7,500%.

Rounding is half-even: a value exactly in the middle goes to the even neighbour. `getIntegerInstance` gives 2 for 2.5 and 4 for 3.5.

`setMinimumFractionDigits` and `setMaximumFractionDigits` change the number of digits.

The compact format shortens large numbers:

```java
NumberFormat compact = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
```

| Value | `SHORT` | `LONG` |
| --- | --- | --- |
| 999 | `999` | `999` |
| 1,400 | `1K` | `1 thousand` |
| 1,600 | `2K` | `2 thousand` |
| 12,500 | `12K` | `12 thousand` |
| 7,800,000 | `8M` | `8 million` |

It rounds to a whole number of thousands or millions, again half-even: 12,500 is `12K`.

**Rule: `parse` reads as much of the text as forms a number, ignores the rest, and throws the checked `ParseException` only if the text does not start with a number.**

```java
System.out.println(us.parse("1,234.5") + " " + german.parse("1.234,5") + " " + us.parse("1.234,5") + " "
        + us.parse("42abc") + " " + NumberFormat.getPercentInstance(Locale.US).parse("75%") + " "
```

Parsing follows the locale too. For the US format, `1.234,5` is 1.234: the point is the decimal separator, and the parser stops at the comma that follows three decimals. `42abc` gives 42 without complaint. Parsing with the percent format divides by 100.

`parse` returns a `Number`, a `Long` or a `Double` depending on the text. Because `ParseException` is checked, a method that calls `parse` must catch it or declare it.

```sh
javac --release 21 -Xlint:all -Werror NumberFormats.java
java NumberFormats
```

Expected output:

```text
en_US: 1,234,567.891 | 1,234,568 | $1,234,567.89 | 76%
de_DE: 1.234.567,891 | 1.234.568 | 1.234.567,89~EUR | 76~%
2 4 -2 3
5.00 5.68 0.01
999 1K 2K 12K 8M | 2 thousand | 8 million
1234.5 1234.5 1.234 42 0.75 12.5
Unparseable number: "abc"
```

## DecimalFormat Patterns

**Rule: in a `DecimalFormat` pattern, `0` stands for a digit that is always shown and `#` for a digit that is shown only if it is needed.**

`DecimalPatterns.java` applies nine patterns to three values:

| Pattern | 1234.567 | 0.5 | 5 |
| --- | --- | --- | --- |
| `#` | `1235` | `0` | `5` |
| `#.##` | `1234.57` | `0.5` | `5` |
| `0.00` | `1234.57` | `0.50` | `5.00` |
| `000.0` | `1234.6` | `000.5` | `005.0` |
| `#,###.#` | `1,234.6` | `0.5` | `5` |
| `#,##0.00` | `1,234.57` | `0.50` | `5.00` |
| `$#,##0.00` | `$1,234.57` | `$0.50` | `$5.00` |
| `#%` | `123457%` | `50%` | `500%` |

How to read a pattern:

- Digits before the decimal point are never cut off. `#` shows 1234.567 as 1235; the pattern says how few digits there may be, not how many.
- Digits after the point are rounded to the number of places in the pattern.
- `0` forces a digit: leading zeros before the point, trailing zeros after it.
- With only `#` before the point, a value below 1 has no digit there: `#.00` shows 0.5 as `.50`.
- A comma in the pattern switches on grouping. A point and a comma in a pattern are symbols for "decimal separator" and "grouping separator"; a formatter with German symbols prints them the other way round.
- `%` multiplies by 100. Other characters, such as `$`, are printed as they are.

```sh
javac --release 21 -Xlint:all -Werror DecimalPatterns.java
java DecimalPatterns
```

Expected output:

```text
#          [1235] [0] [5]
0          [1235] [0] [5]
#.##       [1234.57] [0.5] [5]
0.00       [1234.57] [0.50] [5.00]
000.0      [1234.6] [000.5] [005.0]
#,###.#    [1,234.6] [0.5] [5]
#,##0.00   [1,234.57] [0.50] [5.00]
$#,##0.00  [$1,234.57] [$0.50] [$5.00]
#%         [123457%] [50%] [500%]
1.234,57
```

## Date and Time Formatting

**Rule: a `DateTimeFormatter` comes from a constant, from `ofLocalizedDate`, `ofLocalizedTime` or `ofLocalizedDateTime` with a `FormatStyle`, or from `ofPattern`; it can only show fields that the value has.**

Formatting can be written from either side, `date.format(formatter)` or `formatter.format(date)`. Parsing is a static method of the type: `LocalDate.parse(text, formatter)`.

`DateFormats.java` shows 5 June 2026, 14:07:09, in the localised styles:

| | `SHORT` date | `MEDIUM` date | `LONG` date | `SHORT` time |
| --- | --- | --- | --- | --- |
| `Locale.US` | `6/5/26` | `Jun 5, 2026` | `June 5, 2026` | `2:07 PM` |
| `Locale.GERMANY` | `05.06.26` | `05.06.2026` | `5. Juni 2026` | `14:07` |
| `Locale.FRANCE` | `05/06/2026` | `5 juin 2026` | `5 juin 2026` | `14:07` |

The locale is attached with `withLocale(locale)`; without it the default locale is used. There are four styles, `SHORT`, `MEDIUM`, `LONG` and `FULL`. The `LONG` and `FULL` styles for a time include the time zone and throw `DateTimeException` for a value without one.

For a pattern you choose the letters:

| Letter | Meaning | Examples for 5 June 2026, 14:07:09 |
| --- | --- | --- |
| `y` | year | `yyyy` gives `2026`, `yy` gives `26` |
| `M` | month | `M` gives `6`, `MM` gives `06`, `MMM` gives `Jun`, `MMMM` gives `June` |
| `d` | day of the month | `d` gives `5`, `dd` gives `05` |
| `E` | day of the week | `EEE` gives `Fri`, `EEEE` gives `Friday` |
| `H` | hour, 0 to 23 | `HH` gives `14` |
| `h` | hour, 1 to 12 | `h` gives `2`, `hh` gives `02` |
| `m` | minute | `mm` gives `07` |
| `s` | second | `ss` gives `09` |
| `a` | AM or PM | `PM` |
| `'...'` | literal text | `'T'` gives `T`; two quotes give one quote |

The number of letters is the minimum number of digits; three or more `M` or `E` give names. Capital and small letters are different letters: `M` is the month and `m` the minute, `H` the 24-hour clock and `h` the 12-hour clock. A pattern with `h` and without `a` cannot tell morning from afternoon. Letters that are to appear as text must stand in single quotes, or they are taken for pattern letters.

A formatter fails when it is asked for a field the value does not have:

```java
date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
```

A `LocalDate` has no hour: `UnsupportedTemporalTypeException`. The same pattern works on a `LocalDateTime`. In the other direction, a value may have more fields than the pattern uses.

Parsing is strict about the pattern: `dd` wants two digits, and `5/6/2026` does not parse with `dd/MM/yyyy`. The failure is a `DateTimeParseException`, which is unchecked, unlike the `ParseException` of `NumberFormat`.

```sh
javac --release 21 -Xlint:all -Werror DateFormats.java
java DateFormats
```

Expected output:

```text
2026-06-05 14:07:09 2026-06-05T14:07:09
en_US: 6/5/26 | Jun 5, 2026 | June 5, 2026 | 2:07~PM
de_DE: 05.06.26 | 05.06.2026 | 5. Juni 2026 | 14:07
fr_FR: 05/06/2026 | 5 juin 2026 | 5 juin 2026 | 14:07
[2026-06-05] [5/6/26] [05 Jun 2026] [June 5, 2026] [Fri, Friday] [14:07:09] [2:07 PM] [02 o'clock] [2026-06-05T14:07]
2026-06-05 true 14:07
a date has no hour: UnsupportedTemporalTypeException
dd needs two digits: DateTimeParseException
LONG time needs a zone: DateTimeException
```

## Message Templates

**Rule: `MessageFormat.format(template, arguments...)` replaces each `{n}` in the template by the argument with that index, counted from 0.**

A translated sentence may need its values in another order than the English one, so a template refers to its arguments by number. `MessageTemplates.java`:

```java
System.out.println(MessageFormat.format("Order {0} has {1} items", "O-300", 3));
System.out.println(MessageFormat.format("{1} items in order {0}; again: {0}", "O-300", 3));
```

| Template and arguments | Result | Why |
| --- | --- | --- |
| `"{1} items in order {0}; again: {0}"`, `"O-300"`, `3` | `3 items in order O-300; again: O-300` | Any order, any number of uses. |
| `"{0} and {2}, but no value for {1}"`, `"a"` | `a and {2}, but no value for {1}` | A placeholder without an argument stays as it is. No exception. |
| `"Total: {0}"`, `1234567.5` | `Total: 1,234,567.5` | A number is formatted for the locale, with grouping. |
| `"{0,number,#.##}"`, `"{0,number,currency}"` | `1234567.5`, `$1,234,567.50` | A format can be named after the index. |
| `"It's {0}"`, `"lost"` | `Its {0}` | A single quote starts quoted text: the quote disappears and the placeholder is not replaced. |
| `"It''s {0} and '{1}' stays"` | `It's kept and {1} stays` | Two quotes give one quote. Braces in quotes are plain text. |

The static `MessageFormat.format` uses the default locale. For another locale, create an object: `new MessageFormat(template, locale)` and call `format(new Object[] {...})` on it.

`String.format` is the other way to fill a template, with `%s`, `%d` and `%.1f`. Its placeholders are taken in order and it throws when an argument is missing.

```sh
javac --release 21 -Xlint:all -Werror MessageTemplates.java
java MessageTemplates
```

Expected output:

```text
Order O-300 has 3 items
3 items in order O-300; again: O-300
a and {2}, but no value for {1}
Total: 1,234,567.5
Total: 1234567.5 or $1,234,567.50
Its {0}
It's kept and {1} stays
Summe: 1.234.567,5
Order O-300 has 3 items, 2.3 kg
```

## Resource Bundle Lookup

**Rule: `ResourceBundle.getBundle(baseName, locale)` looks for a file for the requested locale, from the most specific to the least; then the same for the default locale; then the base file. The first file that exists is the bundle.**

A bundle is a set of properties files with one base name. This unit's folder has four for the base name `Labels`:

| File | Content |
| --- | --- |
| `Labels.properties` | `greeting=Hello`, `total=Total`, `help=Help desk`, `items={0} has {1} items` |
| `Labels_fr.properties` | `greeting=Bonjour`, `total=Total (fr)` |
| `Labels_fr_CA.properties` | `total=Total (fr_CA)` |
| `Labels_de.properties` | `greeting=Hallo` |

A properties file has one `key=value` per line. The base name in `getBundle` is given without the locale part and without `.properties`.

For the requested locale `fr_CA` and the default locale `en_US`, the candidates are tried in this order:

1. `Labels_fr_CA.properties`
2. `Labels_fr.properties`
3. `Labels_en_US.properties`
4. `Labels_en.properties`
5. `Labels.properties`

If none exists, `getBundle` throws `MissingResourceException`.

**Rule: once a bundle is chosen, a key that it lacks is looked up in its parents only: the same language without the country, then the base file. The default locale plays no part in this step.**

`BundleLookup.java`, with the default locale `en_US`:

| Requested | File chosen | `greeting` | `total` | `help` |
| --- | --- | --- | --- | --- |
| `fr_CA` | `Labels_fr_CA` | `Bonjour`, from `Labels_fr` | `Total (fr_CA)` | `Help desk`, from `Labels` |
| `fr_FR` | `Labels_fr` | `Bonjour` | `Total (fr)` | `Help desk`, from `Labels` |
| `de_DE` | `Labels_de` | `Hallo` | `Total`, from `Labels` | `Help desk`, from `Labels` |
| `ja_JP` | `Labels`, the base | `Hello` | `Total` | `Help desk` |

For Japanese there is no file, nor one for the default locale English, so the base file is the bundle.

Now the same request with the default locale set to `fr_CA`:

| Requested | File chosen | Why |
| --- | --- | --- |
| `ja_JP` | `Labels_fr_CA` | No Japanese file; the default locale's files are tried next, before the base. The Japanese reader gets French. |
| `de_DE` | `Labels_de` | A file for the requested locale exists, so the default is never consulted. `total` comes from the base file, not from a French one. |

These are two separate steps. Choosing the file takes the default locale into account. Finding a key afterwards follows the chain of the chosen file: `Labels_de`, then `Labels`. A key that is in none of them causes `MissingResourceException`, even if the files of the default locale have it.

`getString(key)` returns the text, `keySet()` all keys including inherited ones, `containsKey(key)` tells whether a lookup would succeed. `getBundle(baseName)` without a locale requests the default locale.

```sh
javac --release 21 -Xlint:all -Werror BundleLookup.java
java BundleLookup
```

Expected output:

```text
fr_CA -> bundle 'fr_CA': Bonjour / Total (fr_CA) / Help desk
fr_FR -> bundle 'fr': Bonjour / Total (fr) / Help desk
de_DE -> bundle 'de': Hallo / Total / Help desk
ja_JP -> bundle '': Hello / Total / Help desk
ja_JP -> bundle 'fr_CA': Bonjour / Total (fr_CA) / Help desk
de_DE -> bundle 'de': Hallo / Total / Help desk
Total (fr_CA)
[greeting, help, items, total] true
no such key: missing
no such bundle: Nothing_fr
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java` from this folder. The corrected version is next to it, as `Trap01Fixed.java`. Traps 6 and 7 read the `Labels` files, which is why they must be started from here.

**Trap 1: country and language swapped.**

```java
Locale locale = Locale.of("CA", "fr");
```

Prints `ca_FR Catalan`: a legal locale for a language nobody meant. Fix: `Locale.of("fr", "CA")`.

**Trap 2: a time pattern for a date.**

```java
LocalDate date = LocalDate.of(2026, 6, 5);
System.out.println(date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
```

Throws `UnsupportedTemporalTypeException`: `Unsupported field: HourOfDay`. Fix: a `LocalDateTime`, for example `date.atStartOfDay()`.

**Trap 3: `mm` for the month.**

```java
LocalDateTime shipped = LocalDateTime.of(2026, 6, 5, 14, 7);
System.out.println(shipped.format(DateTimeFormatter.ofPattern("yyyy-mm-dd")));
```

Prints `2026-07-05`: the 07 is the minute. Fix: `yyyy-MM-dd`.

**Trap 4: `parse` without handling its exception.**

```java
Number quantity = NumberFormat.getNumberInstance(Locale.US).parse("12");
```

```text
error: unreported exception ParseException; must be caught or declared to be thrown
```

Fix: `throws ParseException`, or a `try` statement.

**Trap 5: a decimal comma parsed with the US format.**

```java
Number price = NumberFormat.getNumberInstance(Locale.US).parse("12,50");
```

Prints `1250`: for this locale the comma is a grouping separator, and it is skipped. No exception. Fix: parse with the locale the text was written for.

**Trap 6: a key that no file has.**

```java
ResourceBundle labels = ResourceBundle.getBundle("Labels", Locale.FRANCE);
System.out.println(labels.getString("greeting"));
System.out.println(labels.getString("goodbye"));
```

Prints `Bonjour`, then throws `MissingResourceException`. Fix: add the key to the base file, or test with `containsKey`.

**Trap 7: expecting the base file when the default locale has a file.**

```java
Locale.setDefault(Locale.FRANCE);
ResourceBundle labels = ResourceBundle.getBundle("Labels", Locale.ENGLISH);
System.out.println(labels.getString("greeting"));
```

Prints `Bonjour`. There is no `Labels_en` file, so the files of the default locale are tried before the base file, and `Labels_fr` exists. Fix: request `Locale.ROOT` to get the base file, or provide a `Labels_en.properties`.

**Trap 8: only `#` before the decimal point.**

```java
DecimalFormat price = new DecimalFormat("##.00", DecimalFormatSymbols.getInstance(Locale.US));
System.out.println(price.format(0.5) + " " + price.format(1234.5));
```

Prints `.50 1234.50`. Fix: `#,##0.00`, which gives `0.50 1,234.50`.

**Trap 9: a whole number given to the percent format.**

```java
int completed = 75;
System.out.println(NumberFormat.getPercentInstance(Locale.US).format(completed));
```

Prints `7,500%`. Fix: `format(completed / 100.0)`.

## Worked Trace

`LocalizedReceiptService.format` builds one line from four formatted values:

```java
ResourceBundle messages = ResourceBundle.getBundle("Messages", locale);
NumberFormat currency = NumberFormat.getCurrencyInstance(locale);
currency.setCurrency(Currency.getInstance("CAD"));
NumberFormat percent = NumberFormat.getPercentInstance(locale);
DateTimeFormatter date = DateTimeFormatter
        .ofLocalizedDate(FormatStyle.LONG)
        .withLocale(locale);
MessageFormat template = new MessageFormat(messages.getString("receipt"), locale);
```

The bundle files are `Messages.properties` with four keys, `Messages_fr.properties` with `receipt` and `status`, and `Messages_fr_CA.properties` with `currencyLabel` alone.

| Line of output | What happens |
| --- | --- |
| `English: Order O-300: total $1,234.50, completion 75%, delivery June 15, 2026` | The locale is `en_CA`. There is no `Messages_en_CA` or `Messages_en`; the next candidates are those of the default locale, and then the base file, which supplies the English template. The values are formatted for English Canada. |
| `French: Commande O-300<NBSP>: total 1<NBSP>234,50<NBSP>$, ...` | The locale is `fr_CA`. `Messages_fr_CA` is the bundle; it has no `receipt`, so its parent `Messages_fr` supplies the template. French uses a non-breaking space as grouping separator and before `$` and `%`; the application makes those spaces visible. |
| `French status: Pr<U+00EA>te` | `status` also comes from `Messages_fr`. |
| `Base fallback: Customer support` | `support` is in neither French file; the base file has it. |
| `Regional key: Dollars canadiens` | `currencyLabel` is in `Messages_fr_CA` itself. |
| `Compact default: 12K` | The compact format rounds 12,500 half-even to 12 thousand. |
| `Compact fraction: 12.5K` | With `setMaximumFractionDigits(1)` one decimal is kept. |
| `Parsed French: 1234.5` | For a French locale the comma is the decimal separator. |
| `Rejected partial: INVALID` | `parse` alone would accept `1234,5x` and ignore the `x`. The service uses a `ParsePosition` to see how far parsing got, and rejects a text that was not read to its end. |

The first line depends on the machine in one respect: if the computer's default locale were French, the English Canadian request would fall to the French files before the base file. The example's output assumes a default locale for which no `Messages` file exists.

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file from this folder, for example `java quiz/Q01.java`. Questions 9 and 10 read the `Labels` files shown above.

1. What does this code print? (Objective: Implementing Localization)

```java
import java.util.Locale;

public class Q01 {
    public static void main(String[] args) {
        Locale a = Locale.of("pt", "BR");
        Locale b = Locale.forLanguageTag("pt-BR");
        Locale c = Locale.of("pt");
        Locale d = Locale.of("BR", "pt");
        System.out.println(a + " " + a.equals(b) + " " + c + " " + c.equals(a) + " " + d + " " + a.toLanguageTag()
                + " " + a.getCountry() + a.getLanguage());
    }
}
```

- [ ] A. `pt_BR true pt false br_PT pt-BR BRpt`
- [ ] B. `pt-BR true pt false br_PT pt-BR BRpt`
- [ ] C. `pt_BR true pt true pt_BR pt-BR BRpt`
- [ ] D. `pt_BR true pt false BR_pt pt-BR BRpt`
- [ ] E. `pt_BR false pt false br_PT pt_BR BRpt`

<details><summary>Show answer</summary>

A. A locale prints with an underscore; the tag form has a hyphen. The locale from the tag equals the one from `of`. Portuguese without a country is a different locale from Brazilian Portuguese. With the arguments swapped, the case is corrected and the nonsense kept: language `br`, country `PT`. B prints the tag form from `toString`. C treats the language alone as equal and repairs the swapped arguments. D keeps the case as written. E makes the two creation methods differ.

[Read more](#locales)
</details>

<br>

2. What does this code print? (Objective: Implementing Localization)

```java
import java.text.NumberFormat;
import java.util.Locale;

public class Q02 {
    public static void main(String[] args) {
        NumberFormat number = NumberFormat.getNumberInstance(Locale.US);
        NumberFormat integer = NumberFormat.getIntegerInstance(Locale.US);
        NumberFormat percent = NumberFormat.getPercentInstance(Locale.US);
        NumberFormat german = NumberFormat.getNumberInstance(Locale.GERMANY);
        System.out.println(number.format(9876.54321) + " " + integer.format(0.5) + integer.format(1.5) + " "
                + percent.format(0.085) + " " + percent.format(2) + " " + german.format(9876.5));
    }
}
```

- [ ] A. `9,876.543 02 8% 200% 9.876,5`
- [ ] B. `9,876.54321 12 9% 2% 9.876,5`
- [ ] C. `9,876.543 12 9% 200% 9,876.5`
- [ ] D. `9876.543 02 8% 200% 9876,5`
- [ ] E. `9,876.543 02 8.5% 200% 9.876,5`

<details><summary>Show answer</summary>

A. The plain format keeps three decimals. The integer format rounds half-even: 0.5 to 0 and 1.5 to 2, printed side by side. 0.085 is 8.5 percent, which rounds half-even to 8. The percent format multiplies 2 by 100. German uses a point for grouping and a comma for decimals. B keeps all decimals, rounds halves up and does not multiply. C rounds halves up and uses US symbols for Germany. D leaves out the grouping. E keeps a decimal in the percentage.

[Read more](#number-formatting)
</details>

<br>

3. What does this code print? (Objective: Implementing Localization)

```java
import java.text.NumberFormat;
import java.util.Locale;

public class Q03 {
    public static void main(String[] args) {
        NumberFormat shortForm = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
        NumberFormat longForm = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.LONG);
        System.out.println(shortForm.format(950) + " " + shortForm.format(1_499) + " " + shortForm.format(1_500)
                + " " + shortForm.format(2_500) + " " + shortForm.format(3_200_000) + " "
                + longForm.format(3_200_000));
    }
}
```

- [ ] A. `950 1K 2K 2K 3M 3 million`
- [ ] B. `1K 1K 2K 3K 3M 3 million`
- [ ] C. `950 1.5K 1.5K 2.5K 3.2M 3.2 million`
- [ ] D. `950 1K 1K 2K 3M 3 million`
- [ ] E. `950 1K 2K 3K 3M 3M`

<details><summary>Show answer</summary>

A. Below 1,000 nothing is shortened. 1,499 rounds to 1 thousand. 1,500 and 2,500 are exactly in the middle and go to the even neighbour, 2 in both cases. 3,200,000 is 3 million, as `3M` in the short style and in words in the long one. B shortens 950 and rounds halves up. C keeps decimals, which the default does not. D rounds 1,500 down. E rounds 2,500 up and ignores the long style.

[Read more](#number-formatting)
</details>

<br>

4. What does this code print? (Objective: Implementing Localization)

```java
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Q04 {
    public static void main(String[] args) {
        DecimalFormatSymbols us = DecimalFormatSymbols.getInstance(Locale.US);
        System.out.println(new DecimalFormat("#.#", us).format(7.0) + " " + new DecimalFormat("0.0", us).format(7.0)
                + " " + new DecimalFormat("000", us).format(7.6) + " " + new DecimalFormat("#,###", us).format(1234567)
                + " " + new DecimalFormat("#.00", us).format(0.126) + " " + new DecimalFormat("#", us).format(0.4));
    }
}
```

- [ ] A. `7 7.0 008 1,234,567 .13 0`
- [ ] B. `7.0 7.0 008 1,234,567 0.13 0`
- [ ] C. `7 7.0 007 1,234,567 .13 0`
- [ ] D. `7 7.0 008 1,234 .13 0`
- [ ] E. `7 7.0 008 1,234,567 .12 0`

<details><summary>Show answer</summary>

A. `#.#` shows no decimal that is zero. `0.0` forces one. `000` pads to three digits and rounds 7.6 to 8. One comma in the pattern groups all the digits in threes. `#.00` has no forced digit before the point, so 0.126 is `.13`. `#` shows 0.4 as `0`. B forces digits that `#` does not force. C cuts off instead of rounding. D lets the pattern limit the digits before the point. E cuts off the third decimal.

[Read more](#decimalformat-patterns)
</details>

<br>

5. What does this code print? (Objective: Implementing Localization)

```java
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class Q05 {
    public static void main(String[] args) {
        NumberFormat us = NumberFormat.getNumberInstance(Locale.US);
        NumberFormat german = NumberFormat.getNumberInstance(Locale.GERMANY);
        String[] texts = {"3.75", "3,75", "37x5", "x375"};
        for (String text : texts) {
            try {
                System.out.print(us.parse(text) + "/" + german.parse(text) + " ");
            } catch (ParseException problem) {
                System.out.print("ParseException ");
            }
        }
        System.out.println();
    }
}
```

- [ ] A. `3.75/375 375/3.75 37/37 ParseException`
- [ ] B. `3.75/3.75 3.75/3.75 ParseException ParseException`
- [ ] C. `3.75/375 375/3.75 ParseException ParseException`
- [ ] D. `3.75/3 3/3.75 37/37 ParseException`
- [ ] E. `3.75/375 375/3.75 375/375 375/375`

<details><summary>Show answer</summary>

A. Each format takes its own decimal separator and skips the other symbol as a grouping separator: `3.75` is 375 for the German format, and `3,75` is 375 for the US one. `37x5` is read up to the `x`: 37 for both. `x375` does not start with a number, and `parse` throws. B makes the formats guess. C rejects a text with something after the number. D stops at the grouping separator. E skips letters.

[Read more](#number-formatting)
</details>

<br>

6. What does this code print? (Objective: Implementing Localization)

```java
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q06 {
    public static void main(String[] args) {
        LocalDateTime moment = LocalDateTime.of(2026, 2, 3, 16, 5, 9);
        String[] patterns = {"dd/MM/yy", "M/d/yyyy", "MMM d", "hh:mm a", "H:m:s", "yyyy'y' EEEE"};
        StringBuilder line = new StringBuilder();
        for (String pattern : patterns) {
            line.append(moment.format(DateTimeFormatter.ofPattern(pattern, Locale.US))).append(" | ");
        }
        System.out.println(line.substring(0, line.length() - 3));
    }
}
```

- [ ] A. `03/02/26 | 2/3/2026 | Feb 3 | 04:05 PM | 16:5:9 | 2026y Tuesday`
- [ ] B. `03/02/26 | 2/3/2026 | Feb 3 | 16:05 PM | 16:5:9 | 2026y Tuesday`
- [ ] C. `03/05/26 | 5/3/2026 | Feb 3 | 04:05 PM | 16:5:9 | 2026y Tuesday`
- [ ] D. `03/02/26 | 02/03/2026 | February 3 | 04:05 PM | 16:05:09 | 2026y Tuesday`
- [ ] E. `03/02/26 | 2/3/2026 | Feb 3 | 04:05 PM | 16:5:9 | 20262026 Tue`

<details><summary>Show answer</summary>

A. `dd/MM/yy`: day, month and a two-digit year. `M/d/yyyy`: no padding. `MMM` is the short month name. `hh` is the 12-hour clock with two digits, and `a` adds `PM`. Single letters `H:m:s` do not pad. The quoted `y` is plain text, and `EEEE` is the full name of the day. B uses the 24-hour clock for `h`. C reads `MM` as minutes. D pads single letters and writes the month in full. E treats the quoted letter as a pattern letter and shortens the day name.

[Read more](#date-and-time-formatting)
</details>

<br>

7. What does this code print? (Objective: Implementing Localization)

```java
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public class Q07 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 6, 5);
        LocalTime time = LocalTime.of(14, 7);
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> date.format(DateTimeFormatter.ofPattern("HH:mm"));
                    case 2 -> time.format(DateTimeFormatter.ofPattern("yyyy"));
                    case 3 -> LocalDateTime.of(date, time).format(DateTimeFormatter.ofPattern("yyyy HH"));
                    case 4 -> LocalDate.parse("05/06/2026");
                    case 5 -> LocalDate.parse("05/06/2026", DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    default -> time.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(Locale.US));
                };
                System.out.print(attempt + ":" + result + " ");
            } catch (DateTimeException problem) {
                System.out.print(attempt + ":fails ");
            }
        }
        System.out.println();
    }
}
```

- [ ] A. `1:fails 2:fails 3:2026 14 4:fails 5:2026-06-05 6:fails`
- [ ] B. `1:00:00 2:fails 3:2026 14 4:fails 5:2026-06-05 6:fails`
- [ ] C. `1:fails 2:fails 3:2026 14 4:2026-06-05 5:2026-06-05 6:fails`
- [ ] D. `1:fails 2:fails 3:fails 4:fails 5:2026-06-05 6:fails`
- [ ] E. `1:fails 2:fails 3:2026 14 4:fails 5:05/06/2026 6:fails`

<details><summary>Show answer</summary>

A. A date has no hour and a time has no year, so attempts 1 and 2 fail. A date-time has everything the pattern of attempt 3 asks for. `LocalDate.parse` without a formatter expects the ISO form. With the fitting pattern the text is parsed, and the resulting date prints in ISO form. A time cannot be shown by a formatter for dates. B invents a midnight for a date. C lets the default parser guess the format. D demands that a pattern use every field of the value. E thinks a parsed date remembers how it was written.

[Read more](#date-and-time-formatting)
</details>

<br>

8. What does this code print? (Objective: Implementing Localization)

```java
import java.text.MessageFormat;
import java.util.Locale;

public class Q08 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        System.out.println(MessageFormat.format("{1}-{0}-{1}", "a", "b") + " "
                + MessageFormat.format("{0} of {1}", 3) + " " + MessageFormat.format("'{0}' is {0}", "x") + " "
                + MessageFormat.format("{0}", 12345) + " " + MessageFormat.format("{0,number,#}", 12345));
    }
}
```

- [ ] A. `b-a-b 3 of {1} {0} is x 12,345 12345`
- [ ] B. `a-b-a 3 of {1} {0} is x 12,345 12345`
- [ ] C. `b-a-b 3 of null 'x' is x 12,345 12345`
- [ ] D. `b-a-b 3 of {1} {0} is x 12345 12345`
- [ ] E. An exception, because `{1}` has no argument

<details><summary>Show answer</summary>

A. `{1}` is the second argument and can be used twice. A placeholder without an argument is printed as it stands. Text in single quotes is literal: the quotes go, and the `{0}` inside is not replaced. A number is formatted with grouping unless a pattern such as `#` says otherwise. B counts from 1. C prints `null` and keeps the quotes. D prints the number plainly. E expects an exception; `String.format` would throw, `MessageFormat` does not.

[Read more](#message-templates)
</details>

<br>

9. What does this code print? (Objective: Implementing Localization)

```java
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Q09 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        ResourceBundle canada = ResourceBundle.getBundle("Labels", Locale.of("fr", "CA"));
        ResourceBundle belgium = ResourceBundle.getBundle("Labels", Locale.of("fr", "BE"));
        ResourceBundle austria = ResourceBundle.getBundle("Labels", Locale.of("de", "AT"));
        System.out.println(canada.getString("total") + " | " + canada.getString("greeting") + " | "
                + canada.getString("help") + " | " + belgium.getString("total") + " | " + austria.getString("greeting")
                + " | " + austria.getString("total"));
    }
}
```

- [ ] A. `Total (fr_CA) | Bonjour | Help desk | Total (fr) | Hallo | Total`
- [ ] B. `Total (fr_CA) | Hello | Help desk | Total (fr) | Hallo | Total`
- [ ] C. `Total (fr_CA) | Bonjour | Help desk | Total | Hallo | Total`
- [ ] D. `Total (fr_CA) | Bonjour | Help desk | Total (fr_CA) | Hallo | Total`
- [ ] E. A `MissingResourceException`

<details><summary>Show answer</summary>

A. For `fr_CA` the bundle is `Labels_fr_CA`: `total` is its own, `greeting` comes from the parent `Labels_fr`, `help` from the base. For `fr_BE` there is no file with that country, so `Labels_fr` is the bundle. For `de_AT`, `Labels_de` is the bundle: its `greeting`, and `total` from the base. B skips the middle file. C sends Belgium to the base. D gives Belgium the Canadian file. E expects a failure although every key is found somewhere in each chain.

[Read more](#resource-bundle-lookup)
</details>

<br>

10. What is the result? (Objective: Implementing Localization)

```java
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Q10 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.GERMANY);
        ResourceBundle italian = ResourceBundle.getBundle("Labels", Locale.ITALY);
        ResourceBundle root = ResourceBundle.getBundle("Labels", Locale.ROOT);
        System.out.println(italian.getString("greeting") + " " + italian.getString("total") + " "
                + root.getString("greeting") + " " + italian.getLocale());
        System.out.println(italian.getString("farewell"));
    }
}
```

- [ ] A. `Hallo Total Hello de`, then a `MissingResourceException`
- [ ] B. `Hello Total Hello `, then a `MissingResourceException`
- [ ] C. `Hallo Total Hello de`, then `null`
- [ ] D. A `MissingResourceException`, and nothing is printed
- [ ] E. `Hallo Total Hallo de`, then a `MissingResourceException`

<details><summary>Show answer</summary>

A. There is no Italian file. Before the base file, the files of the default locale are tried, and `Labels_de` exists: the Italian request gets the German bundle, with `total` inherited from the base. `Locale.ROOT` requests the base file itself. No file in the chain has `farewell`, and `getString` throws. B goes straight to the base. C returns `null` for a missing key. D lets `getBundle` fail. E gives the German bundle for `Locale.ROOT` as well.

[Read more](#resource-bundle-lookup)
</details>

## Practice Lab

Write `ReceiptPrinter.java` in a folder of your own, with two properties files next to it.

1. Create `Receipt.properties` with the keys `title=Receipt`, `line=Order {0}: {1} due on {2}`, `paid=Paid: {0}` and `thanks=Thank you`.
2. Create `Receipt_de.properties` with `title=Quittung`, `line=Bestellung {0}: {1} zahlbar am {2}` and `paid=Bezahlt: {0}`. It has no `thanks`.
3. Write a helper `ascii(String)` that replaces the characters ` ` and ` ` by `~` and the euro sign `€` by `EUR`.
4. Write `static void print(String orderId, double amount, double paidShare, LocalDate due, Locale locale)`. It gets the bundle for the locale, a currency format, a percent format and a date formatter in the `MEDIUM` style, all for that locale.
5. `print` writes three lines: the title followed by the locale of the bundle in brackets; the `line` template filled with the order id, the formatted amount and the formatted date; and the `paid` template filled with the formatted share, followed by ` - ` and the `thanks` text. Pass the second and third line through `ascii`.
6. In `main`, set the default locale to `Locale.US` first. Call `print` for order `O-300`, 1234.5, a paid share of 0.25 and the date 5 June 2026, for `Locale.US`, `Locale.GERMANY` and `Locale.of("de", "AT")`.
7. Before running, decide for each of the three calls which file is the bundle, and where `thanks` comes from.
8. Print one more line: the date with the pattern `EEEE, d MMMM yyyy` for `Locale.US`; the date with the pattern `dd.MM.yy`; and whether parsing `05.06.2026` with a fitting pattern gives the same date.
9. Write down the ten lines you expect, then run it with `java ReceiptPrinter.java`. The currency line for Austria may surprise you.
10. Change the default locale to `Locale.GERMANY` and predict which lines change. Then delete the key `thanks` from the base file and run again.

Try it before you open the model solution in [`solution/ReceiptPrinter.java`](solution/ReceiptPrinter.java). Its two properties files are `Receipt.properties` and `Receipt_de.properties` in this unit's folder, so run it from here with `java solution/ReceiptPrinter.java`. The expected output is written in the comment at the top of the file.

## What Next

[Unit 33](../33-paths-and-files/unit-33.md) starts the part on input and output, with paths and the operations on files and folders.
