// expect: output
// > 2026-03-08
import java.time.LocalDate;

public class Trap02Fixed {
    public static void main(String[] args) {
        LocalDate delivery = LocalDate.of(2026, 3, 5);
        delivery = delivery.plusDays(3);
        System.out.println(delivery);
    }
}
