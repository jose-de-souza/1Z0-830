// expect: output
// > kept KB-21
// > done
import java.util.stream.Stream;

public class Trap02Fixed {
    public static void main(String[] args) {
        Stream.of("KB-21", "MS-10")
                .filter(sku -> sku.startsWith("K"))
                .forEach(sku -> System.out.println("kept " + sku));
        System.out.println("done");
    }
}
