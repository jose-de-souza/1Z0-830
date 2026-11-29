import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.UnsupportedTemporalTypeException;

/** Adds to and subtracts from dates and times, and compares them. */
public class CalendarArithmetic {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 1, 31);
        date.plusDays(1);
        LocalDate next = date.plusDays(1);
        System.out.println(date + " " + next);

        System.out.println(date.plusMonths(1) + " " + date.plusMonths(1).minusMonths(1) + " "
                + date.plusMonths(2) + " " + LocalDate.of(2024, 2, 29).plusYears(1) + " "
                + LocalDate.of(2024, 2, 29).plusYears(4) + " " + date.plusWeeks(1) + " " + date.minusDays(31));

        System.out.println(date.withDayOfMonth(1) + " " + date.withMonth(2) + " " + date.withYear(2030) + " "
                + date.plus(10, ChronoUnit.DAYS) + " " + date.plusYears(1).plusMonths(1).plusDays(1));

        LocalTime time = LocalTime.of(23, 30);
        LocalDateTime dateTime = LocalDateTime.of(date, time);
        System.out.println(time.plusHours(1) + " " + time.minusMinutes(31) + " " + dateTime.plusHours(1) + " "
                + dateTime.plusMinutes(45).toLocalDate());

        LocalDate later = LocalDate.of(2026, 3, 15);
        System.out.println(date.isBefore(later) + " " + date.isAfter(later) + " " + date.isEqual(date) + " "
                + date.compareTo(later) + " " + ChronoUnit.DAYS.between(date, later) + " "
                + ChronoUnit.MONTHS.between(date, later) + " " + ChronoUnit.DAYS.between(later, date) + " "
                + date.until(later, ChronoUnit.WEEKS));

        try {
            date.plus(2, ChronoUnit.HOURS);
        } catch (UnsupportedTemporalTypeException problem) {
            System.out.println(problem.getMessage());
        }
    }
}
