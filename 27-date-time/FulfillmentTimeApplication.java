import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;

/** Runs deterministic calendar, duration, and daylight-saving calculations. */
public final class FulfillmentTimeApplication {
    private FulfillmentTimeApplication() {
    }

    public static void main(String[] args) {
        ZoneId paris = ZoneId.of("Europe/Paris");
        var schedule = new FulfillmentSchedule(
                "O-200",
                Instant.parse("2026-03-29T00:30:00Z"),
                paris,
                LocalDate.parse("2026-03-31"));
        var times = new FulfillmentTimeService();
        var placedLocal = times.localPlacedTime(schedule);
        var nextCalendarDay = times.calendarDeadline(placedLocal, Period.ofDays(1));
        var afterTwentyFourHours = times.elapsedDeadline(placedLocal, Duration.ofHours(24));

        System.out.println("Placed local: " + placedLocal);
        System.out.println("Plus one day: " + nextCalendarDay);
        System.out.println("Plus 24 hours: " + afterTwentyFourHours);
        System.out.println("Calendar-day elapsed hours: "
                + times.elapsedBetween(placedLocal, nextCalendarDay).toHours());

        LocalDateTime gap = LocalDateTime.parse("2026-03-29T02:30");
        System.out.println("Gap offsets: " + times.validOffsets(gap, paris));
        System.out.println("Gap resolved: " + times.resolveLocal(gap, paris));

        LocalDateTime overlap = LocalDateTime.parse("2026-10-25T02:30");
        var earlierOverlap = times.resolveLocal(overlap, paris);
        var laterOverlap = earlierOverlap.withLaterOffsetAtOverlap();
        System.out.println("Overlap offsets: " + times.validOffsets(overlap, paris));
        System.out.println("Overlap earlier: " + earlierOverlap);
        System.out.println("Overlap later: " + laterOverlap);

        LocalDate monthEnd = LocalDate.of(2026, 1, 31).plusMonths(1);
        System.out.println("Month end: " + monthEnd);
        System.out.println("Promised period: "
                + times.promisedPeriod(LocalDate.of(2026, 1, 31), schedule.promisedDate()));

        var newYork = placedLocal.withZoneSameInstant(ZoneId.of("America/New_York"));
        System.out.println("New York view: " + newYork);
        System.out.println("Same instant: " + times.sameInstant(placedLocal, newYork));
        System.out.println("Transit hours: " + times.hoursBetween(
                schedule.placedAt(), Instant.parse("2026-03-29T06:00:00Z")));
    }
}