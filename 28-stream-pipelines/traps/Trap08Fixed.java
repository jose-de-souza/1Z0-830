// expect: output
// > 16
import java.util.List;

public class Trap08Fixed {
    public static void main(String[] args) {
        int total = List.of(8, 3, 5).stream().mapToInt(quantity -> quantity).sum();
        System.out.println(total);
    }
}
