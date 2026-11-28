// expect: output
// > FRIDAY 2026-11-02 MONDAY 3
// > 2027-02-27 2025-02-27 P2M3D
// > PT8H30M 2026-11-01T03:00 05:30
// > 22:00 21:00 25 -05:00
// > 2026-11-01T01:30 -04:00 01:15
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class DeliveryPlanner {
    static LocalDate nextWorkingDay(LocalDate date) {
        LocalDate next = date.plusDays(1);
        while (next.getDayOfWeek() == DayOfWeek.SATURDAY || next.getDayOfWeek() == DayOfWeek.SUNDAY) {
            next = next.plusDays(1);
        }
        return next;
    }

    static LocalDate warrantyEnd(LocalDate delivered, Period warranty) {
        return delivered.plus(warranty).minusDays(1);
    }

    static Duration transit(ZonedDateTime departure, ZonedDateTime arrival) {
        return Duration.between(departure, arrival);
    }

    public static void main(String[] args) {
        LocalDate ordered = LocalDate.of(2026, 10, 30);
        LocalDate shipped = nextWorkingDay(ordered);
        System.out.println(ordered.getDayOfWeek() + " " + shipped + " " + shipped.getDayOfWeek() + " "
                + ChronoUnit.DAYS.between(ordered, shipped));

        System.out.println(warrantyEnd(LocalDate.of(2026, 8, 31), Period.ofMonths(6)) + " "
                + warrantyEnd(LocalDate.of(2024, 2, 29), Period.ofYears(1)) + " "
                + Period.between(ordered, LocalDate.of(2027, 1, 2)));

        ZoneId newYork = ZoneId.of("America/New_York");
        ZoneId paris = ZoneId.of("Europe/Paris");
        ZonedDateTime departure = ZonedDateTime.of(LocalDateTime.of(2026, 10, 31, 22, 0), newYork);
        ZonedDateTime arrival = ZonedDateTime.of(LocalDate.of(2026, 11, 1), LocalTime.of(11, 30), paris);
        System.out.println(transit(departure, arrival) + " " + departure.withZoneSameInstant(paris).toLocalDateTime()
                + " " + arrival.withZoneSameInstant(newYork).toLocalTime());

        ZonedDateTime pickup = departure.plusDays(1);
        ZonedDateTime pickupByHours = departure.plusHours(24);
        System.out.println(pickup.toLocalTime() + " " + pickupByHours.toLocalTime() + " "
                + Duration.between(departure, pickup).toHours() + " " + pickup.getOffset());

        Instant scanned = Instant.parse("2026-11-01T05:30:00Z");
        System.out.println(scanned.atZone(newYork).toLocalDateTime() + " " + scanned.atZone(newYork).getOffset()
                + " " + scanned.plus(Duration.ofMinutes(45)).atZone(newYork).toLocalTime());
    }
}
