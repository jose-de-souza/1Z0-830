// expect: output
// > 2026-03-05
import java.time.LocalDate;

public class Trap02 {
    public static void main(String[] args) {
        LocalDate delivery = LocalDate.of(2026, 3, 5);
        delivery.plusDays(3);
        System.out.println(delivery);
    }
}
