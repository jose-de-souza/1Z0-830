// expect: throws java.util.NoSuchElementException
import java.util.List;
import java.util.Optional;

public class Trap03 {
    public static void main(String[] args) {
        Optional<String> first = List.of("KB-21", "MS-10").stream().filter(sku -> sku.startsWith("HD")).findFirst();
        System.out.println(first.get());
    }
}
