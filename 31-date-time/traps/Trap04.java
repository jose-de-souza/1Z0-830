// expect: output
// > P6M
import java.time.Period;

public class Trap04 {
    public static void main(String[] args) {
        Period warranty = Period.ofYears(1).ofMonths(6);
        System.out.println(warranty);
    }
}
