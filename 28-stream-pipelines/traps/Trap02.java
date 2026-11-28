// expect: output
// > done
import java.util.stream.Stream;

public class Trap02 {
    public static void main(String[] args) {
        Stream.of("KB-21", "MS-10")
                .filter(sku -> sku.startsWith("K"))
                .peek(sku -> System.out.println("kept " + sku));
        System.out.println("done");
    }
}
