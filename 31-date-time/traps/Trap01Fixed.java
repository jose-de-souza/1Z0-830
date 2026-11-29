// expect: output
// > 2026-03-05
import java.time.LocalDate;

public class Trap01Fixed {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 3, 5);
        System.out.println(date);
    }
}
