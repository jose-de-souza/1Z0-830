// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: E
// expect: output
// > 2025-02-28 2024-02-29 true 0
import java.time.LocalDate;
import java.time.Period;

public class Q05 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2024, 2, 29);
        LocalDate next = date.plusYears(1);
        date.plusDays(1);
        Period back = Period.between(next, date);
        System.out.println(next + " " + date + " " + back.isNegative() + " " + back.getYears());
    }
}
