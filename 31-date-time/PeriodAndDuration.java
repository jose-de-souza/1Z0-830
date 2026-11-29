import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.temporal.UnsupportedTemporalTypeException;

/** Measures amounts of time: Period in years, months and days, Duration in hours, minutes and seconds. */
public class PeriodAndDuration {
    public static void main(String[] args) {
        System.out.println(Period.ofDays(10) + " " + Period.ofWeeks(2) + " " + Period.ofMonths(14) + " "
                + Period.of(1, 2, 3) + " " + Period.of(0, 0, 0) + " " + Period.of(1, 14, 40) + " "
                + Period.of(1, 14, 40).normalized() + " " + Period.ofYears(1).plusDays(2));

        LocalDate start = LocalDate.of(2026, 1, 31);
        LocalDate end = LocalDate.of(2026, 3, 31);
        Period between = Period.between(start, end);
        System.out.println(between + " " + between.getMonths() + " " + between.getDays() + " "
                + Period.between(end, start) + " " + Period.between(start, LocalDate.of(2027, 3, 2)) + " "
                + between.isNegative());
        System.out.println(start.plus(Period.ofMonths(1)) + " " + start.plus(Period.of(0, 1, 1)) + " "
                + start.minus(Period.ofDays(31)));

        System.out.println(Duration.ofHours(2) + " " + Duration.ofMinutes(90) + " " + Duration.ofSeconds(3661)
                + " " + Duration.ofDays(1) + " " + Duration.ofMillis(1500) + " " + Duration.ZERO + " "
                + Duration.ofHours(1).plusMinutes(30).toMinutes());

        LocalTime open = LocalTime.of(9, 0);
        LocalTime close = LocalTime.of(17, 30);
        Duration shift = Duration.between(open, close);
        System.out.println(shift + " " + shift.toHours() + " " + shift.toMinutes() + " " + shift.toMinutesPart()
                + " " + Duration.between(close, open) + " " + open.plus(Duration.ofMinutes(45)) + " "
                + LocalDateTime.of(start, open).plus(Duration.ofHours(20)));

        try {
            start.plus(Duration.ofDays(1));
        } catch (UnsupportedTemporalTypeException problem) {
            System.out.println("date plus duration: " + problem.getMessage());
        }
        try {
            open.plus(Period.ofDays(1));
        } catch (UnsupportedTemporalTypeException problem) {
            System.out.println("time plus period: " + problem.getMessage());
        }
    }
}
