// expect: output
// > 2
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Trap01Fixed {
    public static void main(String[] args) {
        List<String> skus = List.of("KB-21", "MS-10", "KB-22");
        Map<String, String> byPrefix = skus.stream()
                .collect(Collectors.toMap(sku -> sku.substring(0, 2), sku -> sku, (first, second) -> first));
        System.out.println(byPrefix.size());
    }
}
