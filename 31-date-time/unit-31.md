[Index](../README.md) | Previous: [30 Advanced Streams and Parallel Processing](../30-advanced-streams-and-parallel-processing/unit-30.md) | Next: [32 Formatting, Locales, and Resource Bundles](../32-formatting-locales-and-resources/unit-32.md)

# Dates, Times, Instants, and Zones

| | |
| --- | --- |
| Exam objective | Handling date, time, text, numeric and boolean values: manipulate date, time, duration, period, instant and time-zone objects, including daylight saving time, using the Date-Time API. |
| Prerequisites | [Unit 3](../03-strings-text-blocks-and-wrappers/unit-03.md) (immutable objects, as with `String`) and [Unit 18](../18-exception-basics/unit-18.md) (exceptions). |
| Study time | About 4.5 hours: 1.5 hours of reading, 1.5 hours for the quiz, 1.5 hours for the lab. |

## Goal

After this unit you can pick the right type for a date, a time of day, both together, a moment on the world's time line, and an amount of time. You can create objects of each type and say what they print. You can add and subtract, including at the end of a month and across a leap day, and say which additions throw. You can convert a moment between time zones. And you can work out what a clock shows after a calculation that crosses a change between winter and summer time.

## First Mental Model

There are two ways to say when something happens, and the API has types for each.

**What the calendar and the clock on the wall show.** "5 March 2026", "half past nine", "5 March 2026 at half past nine". These are `LocalDate`, `LocalTime` and `LocalDateTime`. "Local" means: without any statement about where. A `LocalDateTime` does not identify a moment. Half past nine on 5 March happens at a different moment in Tokyo than in New York.

**A point on the time line.** One moment, the same for everyone on earth. This is an `Instant`. It has no calendar and no clock face; it is a count of seconds since the start of 1970 in UTC.

A `ZonedDateTime` connects the two. It is a `LocalDateTime` together with a time zone, and the zone's rules say which instant that is. In the other direction, an instant and a zone give a local date and time.

Amounts of time come in the same two kinds. A `Period` is measured on the calendar: years, months, days. A `Duration` is measured on the time line: hours, minutes, seconds. "One day later" on the calendar means the same clock time tomorrow. "24 hours later" means 86,400 seconds on. On two days of the year, in zones with daylight saving time, these are not the same.

Every object of these types is immutable, like a `String`. A method that seems to change one returns a new object.

## Vocabulary

| Term | Meaning |
| --- | --- |
| `LocalDate`, `LocalTime`, `LocalDateTime` | A date, a time of day, or both, without a time zone. |
| `Instant` | A point on the time line, in UTC. |
| UTC | Coordinated Universal Time, the reference from which zone offsets are counted; written `Z` in ISO text. |
| `ZoneId` | A time zone with its rules, such as `Europe/Paris` or `America/New_York`. |
| offset | The difference between local time and UTC at one moment, such as `+01:00`. A zone has different offsets in winter and summer. |
| `ZonedDateTime` | A date and time in a zone. |
| `Period` | An amount of years, months and days. |
| `Duration` | An amount of seconds and nanoseconds, shown in hours, minutes and seconds. |
| daylight saving time | The practice of setting clocks forward in spring and back in autumn; abbreviated DST. |
| gap | The local times that are skipped when clocks go forward. |
| overlap | The local times that occur twice when clocks go back. |
| ISO-8601 | The standard text format the API prints and parses: `2026-03-05`, `09:05`, `2026-03-05T09:05`, `P1M`, `PT2H`. |

## Run This Unit

Open a terminal in this folder. The main example schedules the fulfilment of an order placed in the night in which Paris changes to summer time: `FulfillmentSchedule` holds the inputs, `FulfillmentTimeService` has one method per calculation, and `FulfillmentTimeApplication` prints the results.

```sh
javac --release 21 -Xlint:all -Werror FulfillmentSchedule.java FulfillmentTimeService.java FulfillmentTimeApplication.java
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

The [Worked Trace](#worked-trace) follows the fourteen lines.

## The Local Types

**Rule: objects of the date and time types are created with static methods, `of`, `parse` and `now`; the constructors are private.**

`LocalTypes.java`:

```java
LocalDate date = LocalDate.of(2026, 3, 5);
LocalDate sameDate = LocalDate.of(2026, Month.MARCH, 5);
LocalDate parsedDate = LocalDate.parse("2026-03-05");
```

The arguments are year, month, day, in that order. Months are numbered from 1; March is 3, or `Month.MARCH`. `parse` reads the ISO form, with two digits for month and day.

```java
LocalTime time = LocalTime.of(9, 5);
LocalTime withSeconds = LocalTime.of(9, 5, 30);
LocalDateTime dateTime = LocalDateTime.of(2026, 3, 5, 9, 5);
LocalDateTime combined = LocalDateTime.of(date, time);
LocalDateTime fromDate = date.atTime(9, 5);
```

What they print:

| Object | Printed |
| --- | --- |
| `LocalDate.of(2026, 3, 5)` | `2026-03-05` |
| `LocalTime.of(9, 5)` | `09:05` |
| `LocalTime.of(9, 5, 30)` | `09:05:30` |
| `LocalTime.of(9, 5, 0)` | `09:05`: seconds that are zero are left out |
| `LocalDateTime.of(2026, 3, 5, 9, 5)` | `2026-03-05T09:05`, with a `T` between date and time |

Hours run from 0 to 23. There is no a.m. and p.m. in these types.

Values that do not exist are rejected with `DateTimeException` when the program runs: 29 February in a year that is not a leap year, 31 April, month 13, hour 24. The compiler sees four `int` values and has no objection.

`now()` reads the clock of the computer. The examples of this course do not use it, because their output would change every day.

The parts are read with getters: `getYear()`, `getMonth()`, which returns the enum `Month`, `getMonthValue()`, which returns the number, `getDayOfMonth()`, `getDayOfWeek()`, `getHour()`, `getMinute()`. A `LocalDateTime` is split with `toLocalDate()` and `toLocalTime()`.

```sh
javac --release 21 -Xlint:all -Werror LocalTypes.java
java LocalTypes
```

Expected output:

```text
2026-03-05 true true
09:05 09:05:30 09:05 18:30 00:00 12:00
2026-03-05T09:05 true true 2026-03-05T00:00
2026 MARCH 3 5 THURSDAY 64 31 false
2026-03-05 09:05 9 5 true FEBRUARY MONDAY
Invalid date 'February 29' as '2026' is not a leap year
Invalid value for HourOfDay (valid values 0 - 23): 24
```

## Calendar Arithmetic

**Rule: `plus...`, `minus...` and `with...` return a new object and leave the original unchanged; adding months or years to a day that the target month does not have gives the last day of that month.**

`CalendarArithmetic.java`:

```java
LocalDate date = LocalDate.of(2026, 1, 31);
date.plusDays(1);
LocalDate next = date.plusDays(1);
System.out.println(date + " " + next);
```

The second line computes a date and throws it away. `date` is still 31 January.

| Calculation | Result | Why |
| --- | --- | --- |
| 31 January `plusMonths(1)` | 28 February | February 2026 has no 31st. |
| the same, then `minusMonths(1)` | 28 January | The day was adjusted to 28 and stays 28. Adding and subtracting a month does not always lead back. |
| 31 January `plusMonths(2)` | 31 March | One step of two months; no adjustment in between. |
| 29 February 2024 `plusYears(1)` | 28 February 2025 | 2025 is not a leap year. |
| 29 February 2024 `plusYears(4)` | 29 February 2028 | |
| 31 January `plusWeeks(1)` | 7 February | Days and weeks are counted exactly; nothing is adjusted. |

Each type has the methods for its own fields only. `LocalDate` has `plusDays`, `plusWeeks`, `plusMonths`, `plusYears` and no `plusHours`. `LocalTime` has `plusHours`, `plusMinutes`, `plusSeconds`, `plusNanos` and no `plusDays`. `LocalDateTime` has all of them. Calling a method that does not exist is a compile error. The general form `plus(2, ChronoUnit.HOURS)` exists on every type and compiles; on a `LocalDate` it throws `UnsupportedTemporalTypeException`.

A `LocalTime` wraps around midnight: 23:30 plus one hour is 00:30, and no date is carried anywhere. A `LocalDateTime` moves to the next day.

`with...` replaces one field: `withDayOfMonth(1)` gives the first of the month.

Dates and times are compared with `isBefore`, `isAfter`, `isEqual` and `equals`. The distance between two of them, in one unit, comes from `ChronoUnit.DAYS.between(start, end)`; it is a `long`, counts complete units only, and is negative when the end is before the start.

```sh
javac --release 21 -Xlint:all -Werror CalendarArithmetic.java
java CalendarArithmetic
```

Expected output:

```text
2026-01-31 2026-02-01
2026-02-28 2026-01-28 2026-03-31 2025-02-28 2028-02-29 2026-02-07 2025-12-31
2026-01-01 2026-02-28 2030-01-31 2026-02-10 2027-03-01
00:30 22:59 2026-02-01T00:30 2026-02-01
true false true -2 43 1 -43 6
Unsupported unit: Hours
```

## Period and Duration

**Rule: a `Period` holds years, months and days and can be added to anything that has a date; a `Duration` holds hours, minutes and seconds and can be added to anything that has a time of day.**

| | `Period` | `Duration` |
| --- | --- | --- |
| Created with | `ofDays`, `ofWeeks`, `ofMonths`, `ofYears`, `of(years, months, days)` | `ofSeconds`, `ofMinutes`, `ofHours`, `ofDays`, `ofMillis`, `ofNanos` |
| Between two values | `Period.between(date1, date2)`, for `LocalDate` only | `Duration.between(a, b)`, for values with a time |
| Prints as | `P1Y2M3D` | `PT1H30M` |
| Can be added to `LocalDate` | yes | no: `UnsupportedTemporalTypeException` |
| Can be added to `LocalTime` | no: `UnsupportedTemporalTypeException` | yes |
| Can be added to `LocalDateTime`, `ZonedDateTime` | yes | yes |

Both failures in the table compile. `plus` accepts any amount of time, and the object finds out when it runs that it cannot use the unit.

How they print, from `PeriodAndDuration.java`:

| Expression | Printed | Note |
| --- | --- | --- |
| `Period.ofDays(10)` | `P10D` | |
| `Period.ofWeeks(2)` | `P14D` | A period has no weeks; they are stored as days. |
| `Period.ofMonths(14)` | `P14M` | Not turned into 1 year and 2 months. |
| `Period.of(1, 14, 40)` | `P1Y14M40D` | Stored as given. `normalized()` converts months to years, never days to months. |
| `Period.of(0, 0, 0)` | `P0D` | |
| `Duration.ofMinutes(90)` | `PT1H30M` | A duration is always shown in hours, minutes and seconds. |
| `Duration.ofSeconds(3661)` | `PT1H1M1S` | |
| `Duration.ofDays(1)` | `PT24H` | A day of a duration is 24 hours, always; there is no `D` in the output. |
| `Duration.ZERO` | `PT0S` | |

`P` starts every such text; `T` separates the date part from the time part, so a `Period` never has a `T` and a `Duration` always has one.

The `of...` methods are static. `Period.ofYears(1).ofMonths(6)` does not make a period of one year and six months. The second call is a static method called through an object, which Java allows; it ignores the object and returns a period of six months. To combine fields, use `Period.of(1, 6, 0)` or `Period.ofYears(1).plusMonths(6)`.

`Period.between(start, end)` gives full months first and then the remaining days: from 31 January to 31 March is `P2M`, and from 31 January 2026 to 2 March 2027 is `P1Y1M2D`. If the end is before the start, the fields are negative.

`Duration.between` needs values that have a time. With two `LocalDate` values it throws; the number of days between two dates comes from `ChronoUnit.DAYS.between` or from `Period.between`.

```sh
javac --release 21 -Xlint:all -Werror PeriodAndDuration.java
java PeriodAndDuration
```

Expected output:

```text
P10D P14D P14M P1Y2M3D P0D P1Y14M40D P2Y2M40D P1Y2D
P2M 2 0 P-2M P1Y1M2D false
2026-02-28 2026-03-01 2025-12-31
PT2H PT1H30M PT1H1M1S PT24H PT1.5S PT0S 90
PT8H30M 8 510 30 PT-8H-30M 09:45 2026-02-01T05:00
date plus duration: Unsupported unit: Seconds
time plus period: Unsupported unit: Days
```

## Instants

**Rule: an `Instant` is a point on the time line in UTC; it can be moved by a `Duration`, and it has no months or years to move by.**

`Instants.java`:

```java
Instant placed = Instant.parse("2026-03-08T06:30:00Z");
Instant shipped = placed.plus(Duration.ofHours(5)).plusSeconds(90);
```

An instant prints in the ISO form with a `Z` at the end, for UTC. `Duration.between(placed, shipped)` measures the time between two instants.

Units up to days can be added, a day counting as exactly 24 hours. Weeks, months and years cannot: `placed.plus(1, ChronoUnit.MONTHS)` throws `UnsupportedTemporalTypeException`. A month is a notion of the calendar, and an instant has no calendar.

To get a calendar date and a clock time for an instant, give it a zone:

```java
ZonedDateTime inNewYork = placed.atZone(ZoneId.of("America/New_York"));
ZonedDateTime inTokyo = placed.atZone(ZoneId.of("Asia/Tokyo"));
```

The same instant is 01:30 in New York and 15:30 in Tokyo. Going back with `toInstant()` gives the same instant from both.

A `LocalDateTime` cannot become an `Instant` by itself. It needs to be told where: `local.toInstant(ZoneOffset.UTC)` or `local.atZone(zone).toInstant()`.

```sh
javac --release 21 -Xlint:all -Werror Instants.java
java Instants
```

Expected output:

```text
2026-03-08T06:30:00Z 2026-03-08T11:31:30Z PT5H1M30S true 1970-01-01T00:00:00Z 1970-01-02T00:00:00Z
2026-03-10T06:30:00Z 2026-03-08T06:00:00Z 1772951400
Unsupported unit: Months
2026-03-08T01:30-05:00[America/New_York] 2026-03-08T15:30+09:00[Asia/Tokyo] true
2026-03-08T06:30:00Z 2026-03-08T04:30:00Z 2026-03-07T21:30:00Z
```

## Zones and Offsets

**Rule: a `ZonedDateTime` is a local date-time plus a zone; `withZoneSameInstant` shows the same moment on another zone's clock, and `withZoneSameLocal` keeps the clock reading and changes the moment.**

`ZonedTimes.java`:

```java
ZonedDateTime inParis = ZonedDateTime.of(local, paris);
ZonedDateTime alsoParis = local.atZone(paris);
```

It prints as `2026-06-15T12:00+02:00[Europe/Paris]`: local date-time, offset from UTC, zone in brackets. In June, Paris is two hours ahead of UTC.

To find the UTC time of a zoned date-time, subtract the offset: 12:00 at `+02:00` is 10:00 UTC. 12:00 at `-05:00` is 17:00 UTC. Questions that compare times in two zones are solved by converting both to UTC.

```java
ZonedDateTime sameInstant = inParis.withZoneSameInstant(tokyo);
ZonedDateTime sameLocal = inParis.withZoneSameLocal(tokyo);
```

| | Clock reading | Instant |
| --- | --- | --- |
| `inParis` | 12:00 in Paris | 10:00 UTC |
| `withZoneSameInstant(tokyo)` | 19:00 in Tokyo | 10:00 UTC: the same moment |
| `withZoneSameLocal(tokyo)` | 12:00 in Tokyo | 03:00 UTC: seven hours earlier |

`equals` on a `ZonedDateTime` compares everything, local date-time, offset and zone, so the Paris object and the Tokyo object for the same moment are not equal. `isEqual`, `isBefore` and `isAfter` compare the instants.

A zone id is a region name, `Continent/City`. `ZoneOffset` is a fixed offset without rules, such as `ZoneOffset.UTC` or `ZoneOffset.ofHours(-5)`. `OffsetDateTime` is a date-time with a fixed offset and no zone.

```sh
javac --release 21 -Xlint:all -Werror ZonedTimes.java
java ZonedTimes
```

Expected output:

```text
2026-06-15T12:00+02:00[Europe/Paris] true true
2026-06-15T19:00+09:00[Asia/Tokyo] 2026-06-15T12:00+09:00[Asia/Tokyo]
2026-06-15T10:00:00Z 2026-06-15T10:00:00Z 2026-06-15T03:00:00Z
false true false true
Europe/Paris +02:00 2026-06-15T12:00 2026-06-15 12
2026-06-15T12:00-05:00 2026-06-15T12:00Z 2026-06-15T17:00:00Z
```

## Daylight Saving Time

**Rule: on a `ZonedDateTime`, adding days, months or years, or a `Period`, keeps the clock reading where possible; adding hours, minutes or seconds, or a `Duration`, moves along the time line by exactly that amount.**

In New York in 2026, clocks go forward on 8 March: at 02:00 it becomes 03:00, and the offset changes from `-05:00` to `-04:00`. They go back on 1 November: at 02:00 it becomes 01:00 again, and the offset returns to `-05:00`.

`DaylightSaving.java` starts half an hour before the spring change:

| Calculation from 8 March, 01:30 `-05:00` | Result | Why |
| --- | --- | --- |
| `plusHours(1)` | 8 March, 03:30 `-04:00` | One hour later on the time line. The clock skipped from 02:00 to 03:00. |
| `plusDays(1)`, or `plus(Period.ofDays(1))` | 9 March, 01:30 `-04:00` | Same clock reading, next day. |
| `plusHours(24)`, or `plus(Duration.ofDays(1))` | 9 March, 02:30 `-04:00` | 24 real hours. That day had only 23, so the clock is one hour further. |

`Duration.ofDays(1)` behaves like 24 hours, because a duration knows nothing of calendars. That is the question to ask of every such calculation: is the amount a calendar amount or a time-line amount?

**Rule: a local time in the gap is moved forward by the length of the gap; a local time in the overlap gets the earlier of its two offsets.**

```java
ZonedDateTime inTheGap = ZonedDateTime.of(LocalDateTime.of(2026, 3, 8, 2, 30), newYork);
```

02:30 on 8 March does not exist in New York. No exception is thrown; the result is 03:30 `-04:00`.

01:30 on 1 November exists twice, first with `-04:00` and an hour later with `-05:00`. `ZonedDateTime.of` chooses the first, the summer-time one. `withLaterOffsetAtOverlap()` gives the second.

The autumn day has 25 hours. From 00:30 `-04:00`, `plusHours(1)` gives 01:30 `-04:00`, and `plusHours(2)` gives 01:30 `-05:00`: the same clock reading, one hour apart.

For the exam, remember the direction and the hour: in spring the clock jumps from 02:00 to 03:00, and the day is one hour short; in autumn the hour from 01:00 to 02:00 runs twice, and the day is one hour long. The dates differ by country; questions state them.

```sh
javac --release 21 -Xlint:all -Werror DaylightSaving.java
java DaylightSaving
```

Expected output:

```text
start:        2026-03-08T01:30-05:00[America/New_York]
plus 1 hour:  2026-03-08T03:30-04:00[America/New_York]
plus 1 day:   2026-03-09T01:30-04:00[America/New_York]
plus 24 hours: 2026-03-09T02:30-04:00[America/New_York]
plus Period:  2026-03-09T01:30-04:00[America/New_York]
plus Duration: 2026-03-09T02:30-04:00[America/New_York]
hours in that day: 23
02:30 does not exist: 2026-03-08T03:30-04:00[America/New_York]
start:        2026-11-01T00:30-04:00[America/New_York]
plus 1 hour:  2026-11-01T01:30-04:00[America/New_York]
plus 2 hours: 2026-11-01T01:30-05:00[America/New_York]
plus 1 day:   2026-11-02T00:30-05:00[America/New_York]
hours in that day: 25
01:30 exists twice: 2026-11-01T01:30-04:00[America/New_York] and 2026-11-01T01:30-05:00[America/New_York]
```

## Exam Traps

Each trap is a file in [`traps/`](traps) that you can run with `java traps/Trap01.java`. The corrected version is next to it, as `Trap01Fixed.java`.

**Trap 1: `new` for a date.**

```java
LocalDate date = new LocalDate(2026, 3, 5);
```

```text
error: LocalDate(int,int,int) has private access in LocalDate
```

Fix: `LocalDate.of(2026, 3, 5)`.

**Trap 2: ignoring the result of `plusDays`.**

```java
LocalDate delivery = LocalDate.of(2026, 3, 5);
delivery.plusDays(3);
System.out.println(delivery);
```

Prints `2026-03-05`. Fix: `delivery = delivery.plusDays(3);`.

**Trap 3: a day that the month does not have.**

```java
LocalDate date = LocalDate.of(2026, 4, 31);
```

Compiles, and throws `DateTimeException`. `of` does not adjust; only arithmetic with months and years does. Fix: compute the last day, for example `LocalDate.of(2026, 4, 1).plusMonths(1).minusDays(1)`.

**Trap 4: chaining `of...` methods of `Period`.**

```java
Period warranty = Period.ofYears(1).ofMonths(6);
```

Prints `P6M`. Fix: `Period.of(1, 6, 0)`.

**Trap 5: a `Duration` added to a `LocalDate`.**

```java
System.out.println(date.plus(Duration.ofDays(1)));
```

Throws `UnsupportedTemporalTypeException` with the message `Unsupported unit: Seconds`: a duration is seconds, whatever method created it. Fix: `Period.ofDays(1)`, or `plusDays(1)`.

**Trap 6: a `Period` added to a `LocalTime`.**

```java
System.out.println(time.plus(Period.ofDays(1)));
```

Throws `UnsupportedTemporalTypeException`. Fix: a `Duration`; 24 hours later the clock shows the same time.

**Trap 7: one month forward and one month back.**

```java
LocalDate date = LocalDate.of(2026, 1, 31);
System.out.println(date.plusMonths(1).minusMonths(1));
```

Prints `2026-01-28`. Fix: keep the original date in a variable instead of computing back to it.

**Trap 8: 24 hours for "the same time tomorrow".**

```java
ZonedDateTime start = ZonedDateTime.of(LocalDateTime.of(2026, 3, 7, 12, 0), ZoneId.of("America/New_York"));
System.out.println(start.plusHours(24).toLocalTime());
```

Prints `13:00`: the night between holds the spring change. Fix: `plusDays(1)`.

**Trap 9: `Duration.between` with dates.**

```java
System.out.println(Duration.between(ordered, delivered).toDays());
```

Throws `UnsupportedTemporalTypeException`. Fix: `ChronoUnit.DAYS.between(ordered, delivered)`.

## Worked Trace

The order is placed at the instant `2026-03-29T00:30:00Z`, and the warehouse is in Paris. In Paris in 2026, clocks go forward on 29 March, from 02:00 to 03:00, and back on 25 October, from 03:00 to 02:00.

| Line of output | Calculation | Why |
| --- | --- | --- |
| `Placed local: 2026-03-29T01:30+01:00[Europe/Paris]` | `placedAt().atZone(paris)` | 00:30 UTC is 01:30 in Paris, still winter time. |
| `Plus one day: 2026-03-30T01:30+02:00[Europe/Paris]` | `plus(Period.ofDays(1))` | Same clock reading on the next day, now with the summer offset. |
| `Plus 24 hours: 2026-03-30T02:30+02:00[Europe/Paris]` | `plus(Duration.ofHours(24))` | 24 hours on the time line. |
| `Calendar-day elapsed hours: 23` | `Duration.between` of the first two | The calendar day that contains the change has 23 hours. |
| `Gap offsets: []` | `getValidOffsets` for 02:30 on 29 March | The zone rules know of no offset for a time that does not exist. |
| `Gap resolved: 2026-03-29T03:30+02:00[Europe/Paris]` | `atZone` for the same local time | Moved forward by the hour of the gap. |
| `Overlap offsets: [+02:00, +01:00]` | `getValidOffsets` for 02:30 on 25 October | That time occurs twice. |
| `Overlap earlier: 2026-10-25T02:30+02:00[Europe/Paris]` | `atZone` | The earlier offset is chosen. |
| `Overlap later: 2026-10-25T02:30+01:00[Europe/Paris]` | `withLaterOffsetAtOverlap()` | The second occurrence. |
| `Month end: 2026-02-28` | 31 January `plusMonths(1)` | Adjusted to the last day of February. |
| `Promised period: P2M` | `Period.between` 31 January and 31 March | Two full months, no days over. |
| `New York view: 2026-03-28T20:30-04:00[America/New_York]` | `withZoneSameInstant` | 00:30 UTC is 20:30 on the previous day in New York, which changed to summer time three weeks before Paris. |
| `Same instant: true` | `toInstant()` of both | Two clock readings, one moment. |
| `Transit hours: 5` | `Duration.between` two instants, `toHours()` | From 00:30 to 06:00 UTC is five and a half hours; `toHours()` gives the complete hours. |

## Quiz

Every question has a file in [`quiz/`](quiz). Decide on your answer first, then run the file, for example `java quiz/Q01.java`.

1. What does this code print? (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;

public class Q01 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, Month.JULY, 4);
        LocalTime time = LocalTime.of(7, 0, 0);
        LocalDateTime dateTime = LocalDateTime.of(date, time.plusSeconds(5));
        System.out.println(date + " " + time + " " + dateTime + " " + date.getMonthValue() + date.getDayOfMonth()
                + " " + date.atStartOfDay());
    }
}
```

- [ ] A. `2026-07-04 07:00 2026-07-04T07:00:05 74 2026-07-04T00:00`
- [ ] B. `2026-07-04 07:00:00 2026-07-04T07:00:05 74 2026-07-04T00:00`
- [ ] C. `2026-7-4 7:00 2026-7-4T7:00:05 74 2026-7-4T0:00`
- [ ] D. `2026-07-04 07:00 2026-07-04 07:00:05 11 2026-07-04T00:00`
- [ ] E. `2026-07-04 07:00 2026-07-04T07:00 74 2026-07-04T00:00`

<details><summary>Show answer</summary>

A. Month and day print with two digits. A time with zero seconds prints without them. `time.plusSeconds(5)` is a new time with seconds, and a date-time has a `T` in the middle. The month number 7 and the day 4 are joined as text, since a string stands before them. B prints zero seconds. C drops leading zeros. D uses a space for the `T` and adds the two numbers. E loses the five seconds.

[Read more](#the-local-types)
</details>

<br>

2. What does this code print? (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.LocalDate;

public class Q02 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 5, 10);
        date.plusDays(5);
        LocalDate second = date.minusMonths(1);
        date = date.withDayOfMonth(1);
        second.plusYears(1);
        System.out.println(date + " " + second + " " + date.isAfter(second));
    }
}
```

- [ ] A. `2026-05-01 2026-04-10 true`
- [ ] B. `2026-05-01 2027-04-15 false`
- [ ] C. `2026-05-15 2026-04-15 true`
- [ ] D. `2026-05-01 2027-04-10 false`
- [ ] E. `2026-05-10 2026-04-10 true`

<details><summary>Show answer</summary>

A. `date.plusDays(5)` and `second.plusYears(1)` compute values that are not stored. `second` is one month before 10 May. `date` is then replaced by the first of May, which is after 10 April. B and C apply the discarded additions. D applies one of them. E discards the `withDayOfMonth` as well, although its result is assigned.

[Read more](#calendar-arithmetic)
</details>

<br>

3. What does this code print? (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.LocalDate;

public class Q03 {
    public static void main(String[] args) {
        System.out.println(LocalDate.of(2024, 2, 29).plusYears(1) + " " + LocalDate.of(2026, 3, 31).minusMonths(1)
                + " " + LocalDate.of(2026, 8, 31).plusMonths(1).plusMonths(1) + " "
                + LocalDate.of(2026, 8, 31).plusMonths(2) + " " + LocalDate.of(2026, 12, 31).plusDays(1));
    }
}
```

- [ ] A. `2025-02-28 2026-02-28 2026-10-30 2026-10-31 2027-01-01`
- [ ] B. `2025-03-01 2026-03-03 2026-10-31 2026-10-31 2027-01-01`
- [ ] C. `2025-02-28 2026-02-28 2026-10-31 2026-10-31 2027-01-01`
- [ ] D. `2025-02-28 2026-02-28 2026-10-30 2026-10-30 2027-01-01`
- [ ] E. A `DateTimeException`

<details><summary>Show answer</summary>

A. 2025 has no 29 February: the 28th. February 2026 has no 31st: the 28th. 31 August plus one month is 30 September, and one month more is 30 October; in one step of two months it is 31 October. The day after 31 December is 1 January of the next year. B rolls the missing days over into the next month. C thinks two steps of one month equal one step of two. D adjusts where October has a 31st. E expects an exception from arithmetic; only `of` throws for a date that does not exist.

[Read more](#calendar-arithmetic)
</details>

<br>

4. What does this code print? (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.LocalDate;
import java.time.Period;

public class Q04 {
    public static void main(String[] args) {
        System.out.println(Period.of(1, 14, 40) + " " + Period.ofWeeks(2) + " " + Period.ofMonths(3).ofDays(5)
                + " " + Period.between(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 3, 1)) + " "
                + Period.between(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 1, 31)) + " "
                + Period.ofDays(45).getMonths());
    }
}
```

- [ ] A. `P1Y14M40D P14D P5D P1M1D P-1M-1D 0`
- [ ] B. `P2Y3M10D P2W P3M5D P1M1D P-1M-1D 1`
- [ ] C. `P1Y14M40D P14D P3M5D P1M1D P-1M-1D 0`
- [ ] D. `P1Y14M40D P2W P5D P29D P-29D 1`
- [ ] E. `P1Y14M40D P14D P5D P1M1D P1M1D 0`

<details><summary>Show answer</summary>

A. A period keeps its fields as given. Weeks are stored as days. `ofMonths(3).ofDays(5)` is a static call that returns five days and nothing else. From 31 January, one month leads to 28 February, and one more day to 1 March. In the opposite direction the fields are negative. A period of 45 days has 0 in its months field. B normalises and combines. C combines the chained calls. D counts in days and converts them to months. E drops the sign.

[Read more](#period-and-duration)
</details>

<br>

5. What does this code print? (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.Duration;
import java.time.LocalTime;

public class Q05 {
    public static void main(String[] args) {
        Duration shift = Duration.between(LocalTime.of(22, 0), LocalTime.of(6, 30));
        System.out.println(Duration.ofMinutes(90) + " " + Duration.ofSeconds(3661) + " " + Duration.ofDays(2) + " "
                + shift + " " + Duration.ofMinutes(150).toHours() + " " + LocalTime.of(22, 0).plusHours(8).plusMinutes(30));
    }
}
```

- [ ] A. `PT1H30M PT1H1M1S PT48H PT-15H-30M 2 06:30`
- [ ] B. `PT90M PT3661S P2D PT8H30M 2 06:30`
- [ ] C. `PT1H30M PT1H1M1S PT48H PT8H30M 2 06:30`
- [ ] D. `PT1H30M PT1H1M1S P2D PT-15H-30M 2.5 06:30`
- [ ] E. `PT1H30M PT1H1M1S PT48H PT-15H-30M 2 30:30`

<details><summary>Show answer</summary>

A. A duration prints in hours, minutes and seconds; two days are 48 hours. Two `LocalTime` values are on the same unnamed day, so from 22:00 to 06:30 is backwards: minus 15 hours 30 minutes. `toHours()` gives complete hours. A `LocalTime` wraps around midnight. B prints the units used for creation. C assumes the next morning. D prints days and a fraction. E lets the clock run past 24.

[Read more](#period-and-duration)
</details>

<br>

6. What does this code print? (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;

public class Q06 {
    public static void main(String[] args) {
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> LocalDate.of(2026, 1, 1).plus(Duration.ofDays(1));
                    case 2 -> LocalTime.of(10, 0).plus(Period.ofDays(1));
                    case 3 -> LocalDate.of(2025, 2, 29);
                    case 4 -> LocalDateTime.of(2026, 1, 1, 10, 0).plus(Duration.ofHours(20));
                    case 5 -> LocalDate.parse("2026-3-5");
                    default -> LocalDate.of(2026, 1, 1).plus(Period.ofWeeks(1));
                };
                System.out.print(result + " ");
            } catch (DateTimeException problem) {
                System.out.print(problem.getClass().getSimpleName() + " ");
            }
        }
        System.out.println();
    }
}
```

- [ ] A. `UnsupportedTemporalTypeException UnsupportedTemporalTypeException DateTimeException 2026-01-02T06:00 DateTimeParseException 2026-01-08`
- [ ] B. `2026-01-02 10:00 DateTimeException 2026-01-02T06:00 2026-03-05 2026-01-08`
- [ ] C. `UnsupportedTemporalTypeException UnsupportedTemporalTypeException 2025-02-28 2026-01-02T06:00 DateTimeParseException 2026-01-08`
- [ ] D. `UnsupportedTemporalTypeException UnsupportedTemporalTypeException DateTimeException 2026-01-02T06:00 2026-03-05 2026-01-08`
- [ ] E. `UnsupportedTemporalTypeException UnsupportedTemporalTypeException DateTimeException UnsupportedTemporalTypeException DateTimeParseException 2026-01-08`

<details><summary>Show answer</summary>

A. A date takes no duration and a time takes no period. 29 February 2025 does not exist, and `of` throws. A `LocalDateTime` takes a duration: 10:00 plus 20 hours is 06:00 the next day. `parse` wants two digits for month and day. A date takes a period of a week. Both special exceptions are subclasses of `DateTimeException`, which is why one handler catches all. B allows everything. C lets `of` adjust. D lets `parse` accept single digits. E forbids a duration on a date-time.

[Read more](#period-and-duration)
</details>

<br>

7. What does this code print? New York changes to summer time on 8 March 2026 at 02:00. (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q07 {
    public static void main(String[] args) {
        ZonedDateTime start = ZonedDateTime.of(LocalDateTime.of(2026, 3, 8, 1, 0), ZoneId.of("America/New_York"));
        ZonedDateTime oneHour = start.plusHours(1);
        ZonedDateTime oneDay = start.plusDays(1);
        System.out.println(oneHour.toLocalTime() + " " + oneHour.getOffset() + " " + oneDay.toLocalTime() + " "
                + Duration.between(start, oneDay).toHours() + " " + start.plusHours(24).toLocalTime());
    }
}
```

- [ ] A. `03:00 -04:00 01:00 23 02:00`
- [ ] B. `02:00 -05:00 01:00 24 01:00`
- [ ] C. `03:00 -04:00 02:00 24 02:00`
- [ ] D. `03:00 -05:00 01:00 23 01:00`
- [ ] E. `02:00 -04:00 01:00 23 02:00`

<details><summary>Show answer</summary>

A. One hour after 01:00 the clock would show 02:00, which is the moment it jumps to 03:00, with the summer offset. `plusDays(1)` keeps the clock reading: 01:00 on the 9th. Between the two lie 23 hours. 24 hours after the start it is therefore 02:00. B ignores the change. C makes `plusDays` add 24 hours. D keeps the old offset and treats `plusHours(24)` like a day. E shows a time that does not exist on that day.

[Read more](#daylight-saving-time)
</details>

<br>

8. What does this code print? New York changes back to standard time on 1 November 2026 at 02:00. (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q08 {
    public static void main(String[] args) {
        ZonedDateTime start = ZonedDateTime.of(LocalDateTime.of(2026, 11, 1, 1, 30), ZoneId.of("America/New_York"));
        ZonedDateTime later = start.plusHours(1);
        ZonedDateTime nextDay = start.plusDays(1);
        System.out.println(start.getOffset() + " " + later.toLocalTime() + " " + later.getOffset() + " "
                + Duration.between(start, nextDay).toHours() + " " + start.plusHours(2).toLocalTime());
    }
}
```

- [ ] A. `-04:00 01:30 -05:00 25 02:30`
- [ ] B. `-05:00 02:30 -05:00 24 03:30`
- [ ] C. `-04:00 02:30 -05:00 25 03:30`
- [ ] D. `-04:00 01:30 -04:00 24 02:30`
- [ ] E. `-05:00 01:30 -05:00 25 02:30`

<details><summary>Show answer</summary>

A. 01:30 occurs twice that night, and `ZonedDateTime.of` takes the first occurrence, still in summer time. One hour later the clock shows 01:30 again, in standard time. The same clock reading on the next day is 25 hours away. Two hours after the start it is 02:30. B and E start in standard time. C lets the clock run on to 02:30 after one hour. D ignores the change.

[Read more](#daylight-saving-time)
</details>

<br>

9. Choose three. Which lines do not compile? (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;

public class Q09 {
    public static void main(String[] args) {
        LocalDate a = new LocalDate(2026, 1, 1);
        LocalDate b = LocalDate.of(2026, 1, 1);
        LocalDate c = LocalDate.of(2026, 1, 1).plusHours(2);
        LocalTime d = LocalTime.of(10, 0).plusDays(1);
        LocalDateTime e = LocalDate.of(2026, 1, 1).atTime(10, 0);
        Period f = Period.ofDays(1);
        System.out.println("" + a + b + c + d + e + f);
    }
}
```

- [ ] A. `LocalDate a = new LocalDate(2026, 1, 1);`
- [ ] B. `LocalDate b = LocalDate.of(2026, 1, 1);`
- [ ] C. `LocalDate c = LocalDate.of(2026, 1, 1).plusHours(2);`
- [ ] D. `LocalTime d = LocalTime.of(10, 0).plusDays(1);`
- [ ] E. `LocalDateTime e = LocalDate.of(2026, 1, 1).atTime(10, 0);`
- [ ] F. `Period f = Period.ofDays(1);`

<details><summary>Show answer</summary>

A, C and D. The constructor is private. A `LocalDate` has no method `plusHours`, and a `LocalTime` has no method `plusDays`. B is the factory method. E combines a date with a time. F creates a period.

[Read more](#calendar-arithmetic)
</details>

<br>

10. What does this code print? In January, London is on UTC and Tokyo is nine hours ahead. (Objective: Handling date, time, text, numeric and boolean values)

```java
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q10 {
    public static void main(String[] args) {
        ZonedDateTime london = ZonedDateTime.of(LocalDateTime.of(2026, 1, 15, 12, 0), ZoneId.of("Europe/London"));
        ZonedDateTime tokyo = london.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
        ZonedDateTime tokyoLocal = london.withZoneSameLocal(ZoneId.of("Asia/Tokyo"));
        Instant instant = london.toInstant();
        System.out.println(tokyo.toLocalTime() + " " + tokyoLocal.toLocalTime() + " " + london.equals(tokyo) + " "
                + london.isEqual(tokyo) + " " + tokyoLocal.isBefore(london) + " " + instant + " "
                + instant.equals(tokyo.toInstant()));
    }
}
```

- [ ] A. `21:00 12:00 false true true 2026-01-15T12:00:00Z true`
- [ ] B. `21:00 12:00 true true true 2026-01-15T12:00:00Z true`
- [ ] C. `03:00 12:00 false true false 2026-01-15T12:00:00Z true`
- [ ] D. `21:00 21:00 false true false 2026-01-15T12:00:00Z true`
- [ ] E. `21:00 12:00 false true true 2026-01-15T21:00:00Z false`

<details><summary>Show answer</summary>

A. The same instant is nine hours later on the clock in Tokyo. `withZoneSameLocal` keeps 12:00 and so names a moment nine hours earlier, which is before the London one. `equals` compares zone and local time too and is `false`; `isEqual` compares instants. An instant prints in UTC. B lets `equals` compare instants. C subtracts the nine hours. D makes the two conversions the same. E prints the instant in Tokyo time.

[Read more](#zones-and-offsets)
</details>

## Practice Lab

Write `DeliveryPlanner.java` in a folder of your own: one class with a `main` method and three static methods. Use fixed dates, never `now()`.

1. `nextWorkingDay(LocalDate date)` returns the next day after the given one that is not a Saturday or a Sunday.
2. `warrantyEnd(LocalDate delivered, Period warranty)` returns the last day of the warranty: the delivery date plus the period, minus one day.
3. `transit(ZonedDateTime departure, ZonedDateTime arrival)` returns the time between the two as a `Duration`.
4. An order is placed on 30 October 2026. Print its day of the week, the next working day with its day of the week, and the number of days between the two.
5. Print the warranty end for a delivery on 31 August 2026 with six months, for a delivery on 29 February 2024 with one year, and the period from the order date to 2 January 2027.
6. A parcel leaves New York on 31 October 2026 at 22:00 local time and arrives in Paris on 1 November 2026 at 11:30 local time. Print the transit time, the departure as local date-time in Paris, and the arrival as local time in New York. Before you run it, convert both to UTC by hand; New York is at `-04:00` on 31 October, and Paris is at `+01:00` on 1 November.
7. New York changes back to standard time on 1 November at 02:00. Print the local time one calendar day after the departure, the local time 24 hours after the departure, the hours between the departure and the first of these, and the offset of the first.
8. A scanner records the instant `2026-11-01T05:30:00Z`. Print it as local date-time in New York with its offset, and the local time in New York 45 minutes later.
9. Write down the five lines you expect before you run it with `java DeliveryPlanner.java`.
10. In step 6, replace the departure by `LocalDateTime` values without zones and compute the duration between them. Explain the difference from the first result.

Try it before you open the model solution in [`solution/DeliveryPlanner.java`](solution/DeliveryPlanner.java). The expected output is written in the comment at the top of that file.

## What Next

[Unit 32](../32-formatting-locales-and-resources/unit-32.md) is about showing dates, times and numbers to people: patterns, locales, and texts in several languages.
