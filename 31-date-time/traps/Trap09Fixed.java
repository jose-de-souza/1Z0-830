// expect: output
// > 4
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Trap09Fixed {
    public static void main(String[] args) {
        LocalDate ordered = LocalDate.of(2026, 3, 5);
        LocalDate delivered = LocalDate.of(2026, 3, 9);
        System.out.println(ChronoUnit.DAYS.between(ordered, delivered));
    }
}
