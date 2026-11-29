// expect: output
// > 2026-03-06
import java.time.LocalDate;
import java.time.Period;

public class Trap05Fixed {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 3, 5);
        System.out.println(date.plus(Period.ofDays(1)));
    }
}
