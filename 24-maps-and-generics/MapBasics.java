import java.util.LinkedHashMap;
import java.util.Map;

/** Stores, reads and removes key-value pairs. */
public class MapBasics {
    public static void main(String[] args) {
        Map<String, Integer> stock = new LinkedHashMap<>();
        System.out.println(stock.put("KB-21", 10) + " " + stock.put("MS-10", 4) + " " + stock.put("KB-21", 12)
                + " " + stock);
        System.out.println(stock.get("KB-21") + " " + stock.get("none") + " " + stock.getOrDefault("none", 0)
                + " " + stock.size());
        System.out.println(stock.containsKey("MS-10") + " " + stock.containsValue(12) + " "
                + stock.containsKey("ms-10"));
        System.out.println(stock.remove("MS-10") + " " + stock.remove("MS-10") + " " + stock + " "
                + stock.isEmpty());

        stock.put("CB-7", null);
        System.out.println(stock.get("CB-7") + " " + stock.containsKey("CB-7") + " "
                + stock.getOrDefault("CB-7", 0) + " " + stock.size());

        Map<String, Integer> other = new LinkedHashMap<>();
        other.put("HD-5", 1);
        other.put("KB-21", 99);
        stock.putAll(other);
        System.out.println(stock);
    }
}
