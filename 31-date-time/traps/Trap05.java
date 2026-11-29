// expect: throws java.time.temporal.UnsupportedTemporalTypeException
import java.time.Duration;
import java.time.LocalDate;

public class Trap05 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 3, 5);
        System.out.println(date.plus(Duration.ofDays(1)));
    }
}
