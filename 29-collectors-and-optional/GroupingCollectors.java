import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Groups stream elements by a key and collects each group with a second collector. */
public class GroupingCollectors {
    record Sale(String category, String sku, int cents) {
    }

    public static void main(String[] args) {
        List<Sale> sales = List.of(new Sale("ACCESSORY", "KB-21", 1400), new Sale("ACCESSORY", "MS-10", 400),
                new Sale("STORAGE", "HD-5", 1800), new Sale("ACCESSORY", "KB-21", 700));

        Map<String, List<Sale>> byCategory = sales.stream().collect(Collectors.groupingBy(Sale::category));
        System.out.println(byCategory.get("ACCESSORY").size() + " " + byCategory.get("STORAGE").size() + " "
                + byCategory.get("SOFTWARE") + " " + byCategory.getClass().getSimpleName());

        Map<String, Long> counts = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new, Collectors.counting()));
        Map<String, Integer> revenue = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new, Collectors.summingInt(Sale::cents)));
        System.out.println(counts + " " + revenue);

        Map<String, List<String>> skus = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new,
                        Collectors.mapping(Sale::sku, Collectors.toList())));
        Map<String, Set<String>> distinctSkus = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new,
                        Collectors.mapping(Sale::sku, Collectors.toCollection(TreeSet::new))));
        System.out.println(skus + " " + distinctSkus);

        Map<String, List<Sale>> filteredFirst = sales.stream()
                .filter(sale -> sale.cents() > 1000)
                .collect(Collectors.groupingBy(Sale::sku, TreeMap::new, Collectors.toList()));
        Map<String, Long> filteredInside = sales.stream()
                .collect(Collectors.groupingBy(Sale::sku, TreeMap::new,
                        Collectors.filtering(sale -> sale.cents() > 1000, Collectors.counting())));
        System.out.println(filteredFirst.keySet() + " " + filteredInside);

        Map<String, Optional<Sale>> largest = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new,
                        Collectors.maxBy((first, second) -> Integer.compare(first.cents(), second.cents()))));
        Map<String, Map<String, Long>> nested = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new,
                        Collectors.groupingBy(Sale::sku, TreeMap::new, Collectors.counting())));
        Map<String, Integer> listSizes = sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new,
                        Collectors.collectingAndThen(Collectors.toList(), List::size)));
        System.out.println(largest.get("ACCESSORY").get().cents() + " " + nested + " " + listSizes);
    }
}
