// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: C
// expect: output
// > PT2H30M 2 P1Y2M40D 02:00 -28
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;

public class Q30 {
    public static void main(String[] args) {
        Duration duration = Duration.ofMinutes(150);
        Period period = Period.ofMonths(14).plusDays(40);
        LocalTime late = LocalTime.of(23, 30).plus(duration);
        long days = ChronoUnit.DAYS.between(LocalDate.of(2025, 3, 1), LocalDate.of(2025, 2, 1));
        System.out.println(duration + " " + duration.toHours() + " " + period.normalized() + " " + late + " " + days);
    }
}
