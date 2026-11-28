// expect: output
// > {KB-21=7, MS-10=0, CB-7=6, HD-5=2}
// > {A=[KB-21, CB-7], B=[MS-10, KB-21], C=[HD-5]}
// > {KB-21=7, CB-7=6, HD-5=2} false 0
// > 7 true null {KB-21=7, HD-5=20}
// > HD-5=20 y null
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class StockLedger {
    record Movement(String sku, String zone, int quantity) {
    }

    record Pair<A, B>(A first, B second) {
    }

    static <K, V extends Comparable<V>> Pair<K, V> largest(Map<K, V> map) {
        Pair<K, V> best = null;
        for (Map.Entry<K, V> entry : map.entrySet()) {
            if (best == null || entry.getValue().compareTo(best.second()) > 0) {
                best = new Pair<>(entry.getKey(), entry.getValue());
            }
        }
        return best;
    }

    public static void main(String[] args) {
        List<Movement> movements = List.of(new Movement("KB-21", "A", 10), new Movement("MS-10", "B", 4),
                new Movement("KB-21", "B", -3), new Movement("CB-7", "A", 6), new Movement("MS-10", "B", -4),
                new Movement("HD-5", "C", 2));

        Map<String, Integer> stock = new LinkedHashMap<>();
        Map<String, List<String>> skusByZone = new TreeMap<>();
        for (Movement movement : movements) {
            stock.merge(movement.sku(), movement.quantity(), Integer::sum);
            List<String> skus = skusByZone.computeIfAbsent(movement.zone(), zone -> new ArrayList<>());
            if (!skus.contains(movement.sku())) {
                skus.add(movement.sku());
            }
        }
        System.out.println(stock);
        System.out.println(skusByZone);

        stock.values().removeIf(quantity -> quantity == 0);
        System.out.println(stock + " " + stock.containsKey("MS-10") + " " + stock.getOrDefault("MS-10", 0));

        System.out.println(stock.putIfAbsent("KB-21", 99) + " " + stock.replace("HD-5", 2, 20) + " "
                + stock.computeIfPresent("CB-7", (sku, quantity) -> quantity - 6 == 0 ? null : quantity - 6) + " "
                + stock);

        Pair<String, Integer> top = largest(stock);
        Pair<String, String> lastWord = largest(Map.of("x", "pear", "y", "plum"));
        System.out.println(top.first() + "=" + top.second() + " " + lastWord.first() + " "
                + largest(new TreeMap<String, Integer>()));
    }
}
