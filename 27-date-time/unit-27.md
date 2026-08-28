[Index](../README.md)

# Dates, Times, Instants, and Zones

## Goal

Model fulfillment dates and timeline events with the correct `java.time` types. Distinguish calendar arithmetic from elapsed time, resolve daylight-saving transitions deliberately, and parse and compare temporal values without relying on the machine default zone.

## Run This Unit Independently

Open this directory and compile all source files with Java 21:

```sh
javac --release 21 -Xlint:all -Werror *.java
java FulfillmentTimeApplication
```

Expected output:

```text
Placed local: 2026-03-29T01:30+01:00[Europe/Paris]
Plus one day: 2026-03-30T01:30+02:00[Europe/Paris]
Plus 24 hours: 2026-03-30T02:30+02:00[Europe/Paris]
Calendar-day elapsed hours: 23
Gap offsets: []
Gap resolved: 2026-03-29T03:30+02:00[Europe/Paris]
Overlap offsets: [+02:00, +01:00]
Overlap earlier: 2026-10-25T02:30+02:00[Europe/Paris]
Overlap later: 2026-10-25T02:30+01:00[Europe/Paris]
Month end: 2026-02-28
Promised period: P2M
New York view: 2026-03-28T20:30-04:00[America/New_York]
Same instant: true
Transit hours: 5
```

## Vocabulary and Purpose

A temporal type should contain exactly the time information the business knows.

| Type | Information represented | Example use |
| --- | --- | --- |
| `LocalDate` | date without time or zone | promised delivery date |
| `LocalTime` | time of day without date or zone | warehouse opening time |
| `LocalDateTime` | date and time without zone | requested local pickup time |
| `OffsetDateTime` | date, time, and fixed UTC offset | timestamp received with `+02:00` |
| `ZonedDateTime` | date, time, offset, and region rules | warehouse deadline in Paris |
| `Instant` | one point on the UTC timeline | order placement timestamp |
| `Year` / `YearMonth` / `MonthDay` | partial calendar information | statement month or annual event |

A `ZoneOffset` such as `+02:00` is a fixed difference from UTC. A `ZoneId` such as `Europe/Paris` identifies a rule set whose offset can change over history and during daylight-saving transitions.

Core `java.time` classes are immutable. Methods such as `plusDays` return new values and do not modify the receiver. Their immutability makes the standard temporal value types safe to share between threads.

## Minimal Runnable Example

Convert a stored timeline instant to a warehouse's local date and time:

```java
Instant placedAt = Instant.parse("2026-03-29T00:30:00Z");
ZoneId warehouseZone = ZoneId.of("Europe/Paris");
ZonedDateTime localPlacedAt = placedAt.atZone(warehouseZone);
```

The result is `2026-03-29T01:30+01:00[Europe/Paris]`.

The instant identifies one moment globally. The zone supplies rules for displaying that moment as local fields and an offset. Changing the display zone with `withZoneSameInstant` preserves the instant while changing local date, local time, and offset.

## Reading the Example

`FulfillmentSchedule` stores one order ID, an unambiguous placement `Instant`, a warehouse `ZoneId`, and a zone-free promised `LocalDate`. Each component models a different business fact.

`FulfillmentTimeService` owns temporal calculations:

- `localPlacedTime` views an instant in the warehouse zone.
- `calendarDeadline` adds a date-based `Period`.
- `elapsedDeadline` adds a time-based `Duration`.
- `elapsedBetween` compares timeline instants rather than local clock text.
- `promisedPeriod` calculates calendar distance between dates.
- `resolveLocal` applies zone rules to a local date-time.
- `validOffsets` exposes whether a local date-time is normal, in a gap, or in an overlap.
- `sameInstant` compares the represented moments after zone conversion.

`FulfillmentTimeApplication` uses fixed text inputs and named zones, making its behavior deterministic. It demonstrates spring and autumn daylight-saving transitions, month-end adjustment, date parsing, zone conversion, and elapsed-hour calculations.

## Step-by-Step Execution Trace

The placement instant is `2026-03-29T00:30:00Z`. Paris still uses offset `+01:00` at that moment, so the local placed time is `01:30`.

Two deadline rules then diverge:

| Rule | Operation | Result | Elapsed time |
| --- | --- | --- | ---: |
| same local time next calendar day | `plus(Period.ofDays(1))` | `2026-03-30T01:30+02:00` | 23 hours |
| exactly 24 elapsed hours later | `plus(Duration.ofHours(24))` | `2026-03-30T02:30+02:00` | 24 hours |

Paris advances its clock from `02:00` to `03:00` during that interval. The calendar rule preserves `01:30` on the following date when possible. The duration rule preserves elapsed timeline seconds.

For the gap input `2026-03-29T02:30`, `getValidOffsets` returns an empty list because that wall-clock time does not exist. `atZone` moves it forward by the one-hour gap to `03:30+02:00`.

For the overlap input `2026-10-25T02:30`, two offsets are valid: `+02:00` and `+01:00`. Default resolution chooses the earlier offset. `withLaterOffsetAtOverlap()` selects the second occurrence of the same local clock time.

## Language and API Mechanics

### Factories and Parsing

The main temporal classes use static factories rather than public constructors:

```java
LocalDate.of(2026, 3, 31);
LocalTime.of(9, 30);
LocalDateTime.of(2026, 3, 31, 9, 30);
ZoneId.of("Europe/Paris");
ZoneOffset.of("+02:00");
Instant.ofEpochSecond(1_000);
```

ISO text can often be parsed directly:

```java
LocalDate.parse("2026-03-31");
LocalDateTime.parse("2026-03-31T09:30");
OffsetDateTime.parse("2026-03-31T09:30+02:00");
Instant.parse("2026-03-31T07:30:00Z");
```

The text must contain the information required by the target type. `Instant.parse("2026-03-31T09:30")` fails because the text has no offset or UTC marker.

### Calendar Arithmetic

Temporal objects are immutable:

```java
LocalDate original = LocalDate.of(2026, 1, 31);
original.plusMonths(1);
System.out.println(original); // 2026-01-31
```

Store the returned value to retain the calculation. Date arithmetic resolves invalid target dates to the last valid day when documented. January 31 plus one month in 2026 becomes February 28.

Chained operations execute left to right and may not be interchangeable:

```java
LocalDate date = LocalDate.of(2024, 3, 31);
date.minusMonths(1).minusDays(1); // 2024-02-28
date.minusDays(1).minusMonths(1); // 2024-02-29
```

The intermediate date affects the second operation.

### Period and Duration

`Period` stores years, months, and days. It is date-based:

```java
Period.ofYears(1);
Period.of(1, 2, 3);
Period.between(startDate, endDate);
```

`Duration` stores seconds and nanoseconds. It is time-based:

```java
Duration.ofHours(24);
Duration.between(startInstant, endInstant);
```

`Period.of(1, 14, 0)` retains one year and fourteen months; it does not normalize automatically. Calling `normalized()` changes it to two years and two months.

A `Period` generally works with date-capable temporals. A `Duration` needs time-based units. Adding `Duration.ofHours(1)` to a `LocalDate` throws `UnsupportedTemporalTypeException` because a date has no hour field.

### Comparing and Measuring

Temporal values commonly support `isBefore`, `isAfter`, `isEqual`, and `compareTo`, but their semantics follow their types.

Two `ZonedDateTime` values can show different local fields while representing the same instant. Compare their instants when timeline identity is the business question:

```java
first.toInstant().equals(second.toInstant())
```

`Duration.between` measures elapsed time for compatible time-based values. `Period.between` measures date components between `LocalDate` values. These are not substitutes for each other.

`ChronoUnit` can measure in a selected unit:

```java
long days = ChronoUnit.DAYS.between(startDate, endDate);
long hours = ChronoUnit.HOURS.between(startInstant, endInstant);
```

### Zone Conversion Versus Reinterpretation

These methods answer different questions:

```java
parisTime.withZoneSameInstant(newYork)
parisTime.withZoneSameLocal(newYork)
```

`withZoneSameInstant` preserves the global moment and changes the local display. `withZoneSameLocal` preserves local date and time, then applies the target zone, usually producing a different instant.

For a local value:

```java
localDateTime.atZone(zone)
```

Java must resolve that local wall-clock value under the zone's rules. A normal local time has one valid offset, a gap has none, and an overlap has two.

### Adjusters and Queries

`TemporalAdjusters` expresses common calendar rules:

```java
LocalDate lastDay = date.with(TemporalAdjusters.lastDayOfMonth());
LocalDate nextMonday = date.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
```

Methods such as `getDayOfWeek`, `getMonth`, and `isLeapYear` query temporal values without mutation. `Year.isLeap(year)` checks leap-year rules without creating a `LocalDate`.

## Comparison Tables

### `Period` Versus `Duration`

| Question | `Period` | `Duration` |
| --- | --- | --- |
| Basis | calendar years, months, days | seconds and nanoseconds |
| Typical input | `LocalDate` | `Instant`, time, or date-time |
| One day across DST | preserves calendar-day intent | preserves 24 elapsed hours |
| Parsing example | `Period.parse("P2M")` | `Duration.parse("PT24H")` |
| Normalization | years/months via `normalized()` | seconds/nanos already normalized |

### Zone-Aware Types

| Type | Region rules? | Fixed offset? | Unique instant? |
| --- | --- | --- | --- |
| `LocalDateTime` | no | no | no |
| `OffsetDateTime` | no | yes | yes |
| `ZonedDateTime` | yes | includes resolved offset | yes |
| `Instant` | no local representation | UTC timeline | yes |

### Common Conversions

| Starting value | Operation | Result |
| --- | --- | --- |
| `Instant` | `atZone(zone)` | `ZonedDateTime` |
| `LocalDateTime` | `atZone(zone)` | resolved `ZonedDateTime` |
| `ZonedDateTime` | `toInstant()` | `Instant` |
| `ZonedDateTime` | `toLocalDateTime()` | local fields, zone discarded |
| `LocalDate` | `atStartOfDay(zone)` | resolved zoned start of day |
| `OffsetDateTime` | `toZonedDateTime()` | zoned value using offset as zone |

Discarding zone or offset information is lossy. Make that loss explicit in the code and business model.

## Boundary and Failure Cases

Invalid calendar fields throw `DateTimeException`, such as February 29 in a non-leap year. Malformed or incompatible parsed text throws `DateTimeParseException`.

Month arithmetic may adjust the day. It does not promise to restore the original day when operations are reversed: January 31 plus one month gives February 28, and subtracting one month from that gives January 28.

A local date-time in a DST gap has no valid offset. Default `atZone` shifts it forward by the gap length. In an overlap, default resolution normally chooses the earlier offset; use overlap methods when the distinction matters.

A fixed `ZoneOffset` cannot model future daylight-saving changes. Use a region `ZoneId` for a real warehouse whose civil-time rules matter.

The system default zone can differ across machines and deployments. Avoid `ZoneId.systemDefault()` when the business location or input contract supplies a specific zone.

`Duration.toHours()` returns complete hours and discards remaining minutes. It is not a decimal-hour conversion. Negative durations and periods are valid; inspect `isNegative()` when direction matters.

`LocalDate.atStartOfDay(zone)` does not always mean midnight. If a transition makes midnight invalid, Java returns the earliest valid time on that date.

## Exam-Level Combinations

Predict the unchanged value:

```java
LocalDate date = LocalDate.of(2026, 1, 31);
date.plusMonths(1);
System.out.println(date);
```

The output is `2026-01-31` because the result was ignored.

Predict operation order:

```java
LocalDate result = LocalDate.of(2024, 3, 31)
        .minusMonths(1)
        .minusDays(1);
```

After subtracting one month, the value adjusts to leap-year February 29. Subtracting one day gives February 28.

Distinguish timeline and local equality:

```java
ZonedDateTime paris = Instant.parse("2026-03-29T00:30:00Z")
        .atZone(ZoneId.of("Europe/Paris"));
ZonedDateTime newYork = paris.withZoneSameInstant(ZoneId.of("America/New_York"));
```

The local date-times differ, but `paris.toInstant().equals(newYork.toInstant())` is true.

Watch compatible units:

```java
LocalDate.of(2026, 1, 1).plus(Duration.ofDays(1));
```

This compiles because `LocalDate` implements `Temporal`, but throws `UnsupportedTemporalTypeException` at runtime because `Duration` adds seconds.

A `Period` can contain mixed signs because components are stored separately:

```java
Period period = Period.of(1, -2, 3);
```

Do not infer negativity from only one component. `isNegative()` returns true if any component is negative.

## Practical Design Tradeoffs

Store events that represent global moments as `Instant` and retain the relevant `ZoneId` separately when local presentation or civil-time rules matter. Store date-only promises as `LocalDate`; inventing midnight and a zone adds assumptions that the business did not provide.

Ask whether a deadline means "same local time tomorrow" or "exactly 24 elapsed hours." Use `Period` for the first and `Duration` for the second. The difference becomes observable at daylight-saving transitions.

Accept a `Clock` in services that need the current time. Calling `Instant.now()` throughout domain logic makes tests timing-dependent. A fixed clock gives deterministic tests while preserving the production API.

Preserve original offset or zone information when audit requirements need to reconstruct what a user saw. An instant alone identifies the moment but not the civil-time context in which it was entered.

Validate local appointments against zone rules when gaps or overlaps require user choice. Default resolution is convenient, but silently shifting or selecting an occurrence may violate a scheduling contract.

## Quiz

1. Which type represents one unambiguous point on the UTC timeline?

   - [ ] A. `LocalDateTime`
   - [ ] B. `LocalDate`
   - [ ] C. `Instant`
   - [ ] D. `Period`

<details>
<summary>Show answer</summary>

C. An Instant identifies one global timeline point without local calendar fields.

[Read more](#vocabulary-and-purpose)

</details>

<br>

2. What happens when `plusDays(1)` is called without assigning its result?

   - [ ] A. The original temporal object changes.
   - [ ] B. A new value is returned and then discarded.
   - [ ] C. The code does not compile.
   - [ ] D. The object changes only in a leap year.

<details>
<summary>Show answer</summary>

B. Standard java.time value types are immutable.

[Read more](#calendar-arithmetic)

</details>

<br>

3. Which type expresses exactly 24 elapsed hours?

   - [ ] A. `Period.ofDays(1)`
   - [ ] B. `Duration.ofHours(24)`
   - [ ] C. `LocalDate.ofEpochDay(1)`
   - [ ] D. `MonthDay.of(1, 1)`

<details>
<summary>Show answer</summary>

B. Duration is time-based and represents elapsed seconds and nanoseconds.

[Read more](#period-and-duration)

</details>

<br>

4. What is `LocalDate.of(2026, 1, 31).plusMonths(1)`?

   - [ ] A. `2026-02-31`
   - [ ] B. `2026-03-03`
   - [ ] C. `2026-02-28`
   - [ ] D. It always throws an exception.

<details>
<summary>Show answer</summary>

C. The result adjusts to the last valid day of the target month.

[Read more](#calendar-arithmetic)

</details>

<br>

5. Choose two. Which values identify a unique instant?

   - [ ] A. `LocalDateTime`
   - [ ] B. `OffsetDateTime`
   - [ ] C. `ZonedDateTime`
   - [ ] D. `LocalTime`

<details>
<summary>Show answer</summary>

B and C. Each includes an offset that maps its local fields to the timeline.

[Read more](#zone-aware-types)

</details>

<br>

6. What does an empty result from `zone.getRules().getValidOffsets(local)` mean?

   - [ ] A. The zone ID is invalid.
   - [ ] B. The local date-time lies in a gap.
   - [ ] C. The local date-time lies in an overlap.
   - [ ] D. The instant is UTC.

<details>
<summary>Show answer</summary>

B. No offset can represent a local clock time skipped by a forward transition.

[Read more](#zone-conversion-versus-reinterpretation)

</details>

<br>

7. Which method changes zones while preserving the represented instant?

   - [ ] A. `withZoneSameLocal`
   - [ ] B. `withZoneSameInstant`
   - [ ] C. `toLocalDateTime`
   - [ ] D. `withLaterOffsetAtOverlap`

<details>
<summary>Show answer</summary>

B. Local fields and offset may change, but the timeline point remains the same.

[Read more](#zone-conversion-versus-reinterpretation)

</details>

<br>

8. What does `Period.of(1, 14, 0).normalized()` produce?

   - [ ] A. `P1Y14M`
   - [ ] B. `P2Y2M`
   - [ ] C. `P14Y1M`
   - [ ] D. `PT26H`

<details>
<summary>Show answer</summary>

B. Normalization converts the total months into two years and two months.

[Read more](#period-and-duration)

</details>

<br>

9. What happens when adding `Duration.ofHours(1)` to a `LocalDate`?

   - [ ] A. It advances to the next date.
   - [ ] B. It is ignored.
   - [ ] C. It throws `UnsupportedTemporalTypeException` at runtime.
   - [ ] D. It returns a `LocalDateTime`.

<details>
<summary>Show answer</summary>

C. LocalDate has no time-of-day field for the duration's seconds.

[Read more](#period-and-duration)

</details>

<br>

10. During an overlap, what does `withLaterOffsetAtOverlap()` select?

   - [ ] A. The later local date
   - [ ] B. The second occurrence of the same local date-time
   - [ ] C. The next daylight-saving gap
   - [ ] D. UTC regardless of zone

<details>
<summary>Show answer</summary>

B. The same local clock fields are retained with the later of the two valid offsets.

[Read more](#step-by-step-execution-trace)

</details>

## Debugging

When a temporal calculation is wrong, label every value as local date, local time, local date-time, offset date-time, zoned date-time, or instant. Then state whether the rule is calendar-based or elapsed-time-based.

For parsing failures, compare the text fields with the target type. Check separators, offset information, and whether the parser expects a date, time, or both.

For zone surprises, print the local date-time, resolved offset, zone ID, and instant. Query `getValidOffsets` to distinguish normal time, a gap, and an overlap. Avoid debugging only from formatted local clock text because two overlap occurrences can look identical without their offsets.

For arithmetic errors, store every immutable result and trace chained operations left to right. Test month-end, leap-day, DST transition, negative amount, and reversed-range cases.

## Practice Lab

Extend the fulfillment scheduler with pickup windows and transit guarantees.

1. Add a pickup request containing a local date-time and warehouse zone.
2. Validate whether the requested local time has zero, one, or two valid offsets.
3. Require an explicit policy for gaps and overlaps rather than silently accepting defaults.
4. Compare a "same local time tomorrow" deadline with an "exactly 24 hours later" deadline across both spring and autumn transitions.
5. Calculate promised calendar distance with `Period` and transit elapsed time with `Duration` or `ChronoUnit`.
6. Demonstrate month-end adjustment and show why adding then subtracting one month need not restore the original date.
7. Parse one valid date, one valid instant, and one incompatible temporal string; label the parse failure.
8. Convert one instant into at least three named zones and prove that all views retain the same instant.
9. Add a `Clock` parameter to a service that needs the current instant and test it with `Clock.fixed`.
10. Test normal, gap, overlap, leap-day, month-end, and negative-duration boundaries.

Keep immutable temporal values separate from the service that applies business rules. Compile with `javac --release 21 -Xlint:all -Werror *.java`, write exact expected output before running, and include offsets and zone IDs wherever daylight-saving behavior is relevant.
