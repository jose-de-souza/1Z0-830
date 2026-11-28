import java.time.Duration;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

/** Crosses the two clock changes of a year in New York. */
public class DaylightSaving {
    public static void main(String[] args) {
        ZoneId newYork = ZoneId.of("America/New_York");

        ZonedDateTime beforeSpring = ZonedDateTime.of(LocalDateTime.of(2026, 3, 8, 1, 30), newYork);
        System.out.println("start:        " + beforeSpring);
        System.out.println("plus 1 hour:  " + beforeSpring.plusHours(1));
        System.out.println("plus 1 day:   " + beforeSpring.plusDays(1));
        System.out.println("plus 24 hours: " + beforeSpring.plusHours(24));
        System.out.println("plus Period:  " + beforeSpring.plus(Period.ofDays(1)));
        System.out.println("plus Duration: " + beforeSpring.plus(Duration.ofDays(1)));
        System.out.println("hours in that day: "
                + ChronoUnit.HOURS.between(beforeSpring, beforeSpring.plusDays(1)));

        ZonedDateTime inTheGap = ZonedDateTime.of(LocalDateTime.of(2026, 3, 8, 2, 30), newYork);
        System.out.println("02:30 does not exist: " + inTheGap);

        ZonedDateTime beforeAutumn = ZonedDateTime.of(LocalDateTime.of(2026, 11, 1, 0, 30), newYork);
        System.out.println("start:        " + beforeAutumn);
        System.out.println("plus 1 hour:  " + beforeAutumn.plusHours(1));
        System.out.println("plus 2 hours: " + beforeAutumn.plusHours(2));
        System.out.println("plus 1 day:   " + beforeAutumn.plusDays(1));
        System.out.println("hours in that day: "
                + ChronoUnit.HOURS.between(beforeAutumn, beforeAutumn.plusDays(1)));

        ZonedDateTime twice = ZonedDateTime.of(LocalDateTime.of(2026, 11, 1, 1, 30), newYork);
        System.out.println("01:30 exists twice: " + twice + " and " + twice.withLaterOffsetAtOverlap());
    }
}
