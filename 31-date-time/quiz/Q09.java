// expect: does not compile
// message: LocalDate a = new LocalDate(2026, 1, 1);
// message: LocalDate c = LocalDate.of(2026, 1, 1).plusHours(2);
// message: LocalTime d = LocalTime.of(10, 0).plusDays(1);
// message: 3 errors
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;

public class Q09 {
    public static void main(String[] args) {
        LocalDate a = new LocalDate(2026, 1, 1);
        LocalDate b = LocalDate.of(2026, 1, 1);
        LocalDate c = LocalDate.of(2026, 1, 1).plusHours(2);
        LocalTime d = LocalTime.of(10, 0).plusDays(1);
        LocalDateTime e = LocalDate.of(2026, 1, 1).atTime(10, 0);
        Period f = Period.ofDays(1);
        System.out.println("" + a + b + c + d + e + f);
    }
}
