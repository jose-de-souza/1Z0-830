// expect: output
// > {ACCESSORY=2500, STORAGE=1800} {ACCESSORY=[KB-21, MS-10], STORAGE=[HD-5]}
// > {O-100=1800, O-101=1800, O-102=700} {false=2, true=2}
// > [O-100, O-101, O-102] 1075.0
// > KB-21 none false 18
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class SalesBoard {
    record Sale(String orderId, String category, String sku, int quantity, int cents) {
        int subtotal() {
            return quantity * cents;
        }
    }

    static Map<String, Integer> revenueByCategory(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new, Collectors.summingInt(Sale::subtotal)));
    }

    static Map<String, Set<String>> skusByCategory(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.groupingBy(Sale::category, TreeMap::new,
                        Collectors.mapping(Sale::sku, Collectors.toCollection(TreeSet::new))));
    }

    static Map<String, Integer> totalByOrder(List<Sale> sales) {
        return sales.stream()
                .collect(Collectors.toMap(Sale::orderId, Sale::subtotal, Integer::sum, TreeMap::new));
    }

    static Optional<Sale> largest(List<Sale> sales, String category) {
        return sales.stream()
                .filter(sale -> sale.category().equals(category))
                .max(Comparator.comparingInt(Sale::subtotal));
    }

    public static void main(String[] args) {
        List<Sale> sales = List.of(new Sale("O-100", "ACCESSORY", "KB-21", 2, 700),
                new Sale("O-100", "ACCESSORY", "MS-10", 1, 400), new Sale("O-101", "STORAGE", "HD-5", 3, 600),
                new Sale("O-102", "ACCESSORY", "KB-21", 1, 700));

        System.out.println(revenueByCategory(sales) + " " + skusByCategory(sales));
        System.out.println(totalByOrder(sales) + " "
                + sales.stream().collect(Collectors.partitioningBy(sale -> sale.subtotal() >= 1000,
                        Collectors.counting())));
        System.out.println(sales.stream().map(Sale::orderId).distinct().collect(Collectors.joining(", ", "[", "]"))
                + " " + sales.stream().collect(Collectors.averagingInt(Sale::subtotal)));

        System.out.println(largest(sales, "ACCESSORY").map(Sale::sku).orElse("none") + " "
                + largest(sales, "SOFTWARE").map(Sale::sku).orElse("none") + " "
                + largest(sales, "STORAGE").filter(sale -> sale.quantity() > 5).isPresent() + " "
                + largest(sales, "STORAGE").map(Sale::subtotal).map(cents -> cents / 100).orElseThrow());
    }
}
