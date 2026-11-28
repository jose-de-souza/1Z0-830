// expect: output
// > 2026-05-01 2026-04-10 true
import java.time.LocalDate;

public class Q02 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 5, 10);
        date.plusDays(5);
        LocalDate second = date.minusMonths(1);
        date = date.withDayOfMonth(1);
        second.plusYears(1);
        System.out.println(date + " " + second + " " + date.isAfter(second));
    }
}
