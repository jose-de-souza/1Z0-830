// expect: throws java.lang.IllegalStateException
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Trap01 {
    public static void main(String[] args) {
        List<String> skus = List.of("KB-21", "MS-10", "KB-22");
        Map<String, String> byPrefix = skus.stream()
                .collect(Collectors.toMap(sku -> sku.substring(0, 2), sku -> sku));
        System.out.println(byPrefix.size());
    }
}
