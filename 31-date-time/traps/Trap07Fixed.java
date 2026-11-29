// expect: output
// > 2026-02-28 2026-01-31
import java.time.LocalDate;

public class Trap07Fixed {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 1, 31);
        LocalDate nextMonth = date.plusMonths(1);
        System.out.println(nextMonth + " " + date);
    }
}
