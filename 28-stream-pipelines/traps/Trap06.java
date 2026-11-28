// expect: output
// > 3
import java.util.List;

public class Trap06 {
    public static void main(String[] args) {
        long count = List.of("KB-21", "MS-10", "CB-7").stream()
                .peek(sku -> System.out.println("counting " + sku))
                .count();
        System.out.println(count);
    }
}
