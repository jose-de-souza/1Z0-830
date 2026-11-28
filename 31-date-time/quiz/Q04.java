// expect: output
// > P1Y14M40D P14D P5D P1M1D P-1M-1D 0
import java.time.LocalDate;
import java.time.Period;

public class Q04 {
    public static void main(String[] args) {
        System.out.println(Period.of(1, 14, 40) + " " + Period.ofWeeks(2) + " " + Period.ofMonths(3).ofDays(5)
                + " " + Period.between(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 3, 1)) + " "
                + Period.between(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 1, 31)) + " "
                + Period.ofDays(45).getMonths());
    }
}
