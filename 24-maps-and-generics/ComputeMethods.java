import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Computes new values from old ones with computeIfAbsent, computeIfPresent and compute. */
public class ComputeMethods {
    public static void main(String[] args) {
        Map<String, Integer> stock = new LinkedHashMap<>();
        stock.put("KB-21", 10);

        System.out.println(stock.computeIfAbsent("KB-21", key -> 99) + " "
                + stock.computeIfAbsent("MS-10", key -> key.length()) + " "
                + stock.computeIfAbsent("none", key -> null) + " " + stock);

        System.out.println(stock.computeIfPresent("KB-21", (key, value) -> value - 3) + " "
                + stock.computeIfPresent("HD-5", (key, value) -> value - 3) + " "
                + stock.computeIfPresent("MS-10", (key, value) -> null) + " " + stock);

        System.out.println(stock.compute("KB-21", (key, value) -> value == null ? 1 : value + 1) + " "
                + stock.compute("CB-7", (key, value) -> value == null ? 1 : value + 1) + " "
                + stock.compute("KB-21", (key, value) -> null) + " " + stock);

        Map<String, List<String>> ordersByZone = new LinkedHashMap<>();
        ordersByZone.computeIfAbsent("A", zone -> new ArrayList<>()).add("O-1");
        ordersByZone.computeIfAbsent("B", zone -> new ArrayList<>()).add("O-2");
        ordersByZone.computeIfAbsent("A", zone -> new ArrayList<>()).add("O-3");
        System.out.println(ordersByZone);
    }
}
