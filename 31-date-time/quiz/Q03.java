// expect: output
// > 2025-02-28 2026-02-28 2026-10-30 2026-10-31 2027-01-01
import java.time.LocalDate;

public class Q03 {
    public static void main(String[] args) {
        System.out.println(LocalDate.of(2024, 2, 29).plusYears(1) + " " + LocalDate.of(2026, 3, 31).minusMonths(1)
                + " " + LocalDate.of(2026, 8, 31).plusMonths(1).plusMonths(1) + " "
                + LocalDate.of(2026, 8, 31).plusMonths(2) + " " + LocalDate.of(2026, 12, 31).plusDays(1));
    }
}
