// expect: output
// > {A=7} {A=7, B=0} {A=[kb, cb, kb], B=[ms]}
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Q10 {
    record Sale(String zone, String sku, int quantity) {
    }

    public static void main(String[] args) {
        List<Sale> sales = List.of(new Sale("A", "kb", 5), new Sale("B", "ms", 1), new Sale("A", "cb", 1),
                new Sale("A", "kb", 2));
        Map<String, Integer> first = sales.stream()
                .filter(sale -> sale.quantity() > 1)
                .collect(Collectors.groupingBy(Sale::zone, TreeMap::new, Collectors.summingInt(Sale::quantity)));
        Map<String, Integer> second = sales.stream()
                .collect(Collectors.groupingBy(Sale::zone, TreeMap::new,
                        Collectors.filtering(sale -> sale.quantity() > 1, Collectors.summingInt(Sale::quantity))));
        Map<String, List<String>> third = sales.stream()
                .collect(Collectors.groupingBy(Sale::zone, TreeMap::new,
                        Collectors.mapping(Sale::sku, Collectors.toList())));
        System.out.println(first + " " + second + " " + third);
    }
}
