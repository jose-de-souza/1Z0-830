// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: A, B
// expect: output
// > true true false false false
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;

public class Q23 {
    public static void main(String[] args) {
        boolean a = Duration.ofDays(1).equals(Duration.ofHours(24));
        boolean b = Period.ofDays(7).equals(Period.ofWeeks(1));
        boolean c = Period.ofMonths(12).equals(Period.ofYears(1));
        boolean d = LocalDate.of(2025, 1, 1).isBefore(LocalDate.of(2025, 1, 1));
        boolean e = LocalTime.MIDNIGHT.minusMinutes(1).isBefore(LocalTime.MIDNIGHT);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
