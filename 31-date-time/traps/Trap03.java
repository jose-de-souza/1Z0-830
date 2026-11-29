// expect: throws java.time.DateTimeException
import java.time.LocalDate;

public class Trap03 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 4, 31);
        System.out.println(date);
    }
}
