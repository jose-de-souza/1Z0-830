import java.util.LinkedHashMap;
import java.util.Map;

/** Updates a map only when a condition on the key or on the value holds. */
public class ConditionalUpdates {
    public static void main(String[] args) {
        Map<String, Integer> stock = new LinkedHashMap<>();
        stock.put("KB-21", 10);
        stock.put("CB-7", null);

        System.out.println(stock.putIfAbsent("KB-21", 99) + " " + stock.putIfAbsent("MS-10", 4) + " "
                + stock.putIfAbsent("CB-7", 7) + " " + stock);

        System.out.println(stock.replace("KB-21", 11) + " " + stock.replace("HD-5", 1) + " " + stock);

        System.out.println(stock.replace("KB-21", 10, 50) + " " + stock.replace("KB-21", 11, 50) + " " + stock);

        System.out.println(stock.remove("MS-10", 5) + " " + stock.remove("MS-10", 4) + " " + stock);
    }
}
