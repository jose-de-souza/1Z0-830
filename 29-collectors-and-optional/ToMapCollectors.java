import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Collects stream elements into a map, with and without a rule for duplicate keys. */
public class ToMapCollectors {
    record Sale(String orderId, String sku, int cents) {
    }

    public static void main(String[] args) {
        List<Sale> sales = List.of(new Sale("O-100", "KB-21", 1400), new Sale("O-100", "MS-10", 400),
                new Sale("O-101", "HD-5", 1800));

        Map<String, Integer> centsBySku = sales.stream().collect(Collectors.toMap(Sale::sku, Sale::cents));
        Map<String, Sale> saleBySku = sales.stream().collect(Collectors.toMap(Sale::sku, Function.identity()));
        System.out.println(new TreeMap<>(centsBySku) + " " + saleBySku.get("HD-5").orderId());

        try {
            sales.stream().collect(Collectors.toMap(Sale::orderId, Sale::cents));
        } catch (IllegalStateException problem) {
            System.out.println(problem.getMessage());
        }

        Map<String, Integer> totalByOrder = sales.stream()
                .collect(Collectors.toMap(Sale::orderId, Sale::cents, Integer::sum));
        Map<String, String> skusByOrder = sales.stream()
                .collect(Collectors.toMap(Sale::orderId, Sale::sku, (first, second) -> first + "+" + second,
                        LinkedHashMap::new));
        Map<String, Integer> firstWins = sales.stream()
                .collect(Collectors.toMap(Sale::orderId, Sale::cents, (first, second) -> first, TreeMap::new));
        System.out.println(new TreeMap<>(totalByOrder) + " " + skusByOrder + " " + firstWins);
    }
}
