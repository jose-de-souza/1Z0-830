// expect: output
// > 2026-04-30
import java.time.LocalDate;

public class Trap03Fixed {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 4, 1).plusMonths(1).minusDays(1);
        System.out.println(date);
    }
}
