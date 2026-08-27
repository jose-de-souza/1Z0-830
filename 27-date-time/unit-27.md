# Dates, Times, and Localization

## Goal

The date-time API is immutable and locale-sensitive formatting is explicit.

## Run This Unit Independently

Open this directory and run only its example:

```sh
javac DatesLocalizationExample.java
java DatesLocalizationExample
```

## Temporal Types and Arithmetic

`LocalDate` has a date but no time or zone. `LocalTime` has a time, `LocalDateTime` has both, and `ZonedDateTime` carries a region-based zone with daylight-saving rules. `Instant` is a point on the UTC timeline. The classes are immutable, so `date.plusDays(1)` returns a new date rather than changing `date`.

Factories such as `LocalDate.of(2026, 1, 1)`, `LocalTime.of(9, 30)`, and `Instant.parse("2026-01-01T00:00:00Z")` create values without public constructors. Core immutable `java.time` value types are thread-safe: operations return new values rather than mutating shared instances. Formatters are also immutable and thread-safe.

`Period` is date-based and holds years, months, and days. `Duration` is time-based and holds seconds and nanoseconds. The example calculates three calendar months between dates and displays the ISO-8601 `Period`. Use types compatible with the temporal data available: duration calculations involving a `LocalDate` lack a time-of-day and can fail with `UnsupportedTemporalTypeException`.

## Zones and Daylight-Saving Transitions

`ZoneId` identifies regional rules such as `Europe/Paris`; `ZoneOffset` is a fixed offset such as `+02:00`. `localDateTime.atZone(zone)` resolves local wall-clock data under a zone's rules, while `instant.atZone(zone)` displays one unambiguous timeline point in that zone. Converting through `Instant` preserves the moment; replacing a zone while retaining local fields can describe a different moment.

At a daylight-saving transition, a local time can fall in a **gap** and not exist, or in an **overlap** and occur twice with different offsets. `ZonedDateTime` resolves these cases according to documented defaults, and methods such as `withEarlierOffsetAtOverlap` and `withLaterOffsetAtOverlap` select an overlap explicitly. Date-based addition and time-based addition can differ across a transition: adding one day preserves the local time when possible, while adding 24 hours preserves elapsed duration.

## Locale and Formatting

`Locale` represents language and region conventions, not a time zone. `NumberFormat.getCurrencyInstance(Locale.US)` formats 12.5 with US currency rules; output can vary when the default locale is used, so certification examples often name a locale. `DateTimeFormatter` formats and parses date-time types. A localized formatter may require a locale. `ResourceBundle` selects locale-specific properties or class bundles, falling back through more general locales and then the configured default when appropriate.

## Reading the Example

The period from `2026-01-01` to three months later is `P3M`, and the US currency formatter renders `12.5` as `$12.50`. Paris advances from `2026-03-29T01:30+01:00` to the next day at `01:30+02:00`, an elapsed duration of 23 hours; the nonexistent local time `02:30` resolves to `03:30+02:00`.

## First Mental Model

Date-time classes describe different kinds of time information. Pick a type that has exactly the parts you know: date, clock time, zone, or timeline instant.

## Glossary

| Word | Meaning in this unit |
| --- | --- |
| Instant | A point on the UTC time line. |
| LocalDate | A date without time or time-zone information. |
| Duration | A time-based amount measured in seconds and nanoseconds. |
| Period | A date-based amount measured in years, months, and days. |

## Exam Traps

- `plusMonths` can adjust to the last valid day of a shorter target month.
- `Period.of(1, 14, 0)` does not automatically normalize to two years and two months.
- Month enum values are 1-based conceptually, while some older calendar APIs are 0-based.
- Locale and `ZoneId` solve different problems.

## Quiz

1. Which type represents a time-line point in UTC? 

   - [ ] A. `LocalDate` 
   - [ ] B. `Instant` 
   - [ ] C. `Period` 
   - [ ] D. `Locale`

<details>
<summary>Show answer</summary>

B.

</details>

<br>

2. Choose two. Java time objects are generally 

   - [ ] A. mutable, 
   - [ ] B. immutable, 
   - [ ] C. thread-safe, 
   - [ ] D. based on `java.util.Date` inheritance

<details>
<summary>Show answer</summary>


B and C.

</details>

<br>

3. What does `Period.between(LocalDate.of(2026,1,1), LocalDate.of(2027,1,1))` represent? 

   - [ ] A. one day 
   - [ ] B. one month 
   - [ ] C. one year 
   - [ ] D. 365 seconds

<details>
<summary>Show answer</summary>

C.

</details>

## Debugging

For date-time errors, write down whether each value is a date, local time, offset value, zoned value, or instant. Parse with a formatter that matches the text exactly and distinguish date-based Period from time-based Duration.

## Practice Lab

**Challenge:** Create a one-year Period and a Duration between LocalDateTime values. **Verify:** explain why the types differ.

**Deliverable:** A modified, independently compiling version of this unit's example that demonstrates the requested behavior.

**Requirements:** Write the expected result first. Make one change at a time, compile after each change, and record the actual output or compiler error.

Add a `ZoneId` and compare `plusDays(1)` with `plusHours(24)` across a daylight-saving transition. Record the local time, offset, and Instant for each result.
