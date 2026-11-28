// expect: does not compile
// message: local variables referenced from a lambda expression must be final or effectively final
import java.util.List;

public class Trap08 {
    public static void main(String[] args) {
        int total = 0;
        List.of(8, 3, 5).stream().forEach(quantity -> total += quantity);
        System.out.println(total);
    }
}
