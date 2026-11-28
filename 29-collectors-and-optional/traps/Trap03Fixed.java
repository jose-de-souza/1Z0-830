// expect: output
// > no such sku
import java.util.List;
import java.util.Optional;

public class Trap03Fixed {
    public static void main(String[] args) {
        Optional<String> first = List.of("KB-21", "MS-10").stream().filter(sku -> sku.startsWith("HD")).findFirst();
        System.out.println(first.orElse("no such sku"));
    }
}
