// expect: output
// > 2026-01-28
import java.time.LocalDate;

public class Trap07 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 1, 31);
        System.out.println(date.plusMonths(1).minusMonths(1));
    }
}
