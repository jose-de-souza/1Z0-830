// expect: throws java.time.temporal.UnsupportedTemporalTypeException
import java.time.Duration;
import java.time.LocalDate;

public class Trap09 {
    public static void main(String[] args) {
        LocalDate ordered = LocalDate.of(2026, 3, 5);
        LocalDate delivered = LocalDate.of(2026, 3, 9);
        System.out.println(Duration.between(ordered, delivered).toDays());
    }
}
