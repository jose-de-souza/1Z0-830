// expect: does not compile
// message: LocalDate(int,int,int) has private access in LocalDate
import java.time.LocalDate;

public class Trap01 {
    public static void main(String[] args) {
        LocalDate date = new LocalDate(2026, 3, 5);
        System.out.println(date);
    }
}
