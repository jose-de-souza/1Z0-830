// expect: output
// > P1Y6M
import java.time.Period;

public class Trap04Fixed {
    public static void main(String[] args) {
        Period warranty = Period.of(1, 6, 0);
        System.out.println(warranty);
    }
}
