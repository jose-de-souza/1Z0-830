// expect: output
// > counting KB-21
// > counting MS-10
// > counting CB-7
// > 3
import java.util.List;

public class Trap06Fixed {
    public static void main(String[] args) {
        long count = List.of("KB-21", "MS-10", "CB-7").stream()
                .peek(sku -> System.out.println("counting " + sku))
                .filter(sku -> true)
                .count();
        System.out.println(count);
    }
}
