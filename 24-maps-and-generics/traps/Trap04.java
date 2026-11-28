// expect: throws java.util.ConcurrentModificationException
import java.util.HashMap;
import java.util.Map;

public class Trap04 {
    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>(Map.of("KB-21", 10, "MS-10", 0, "CB-7", 0));
        for (String sku : stock.keySet()) {
            if (stock.get(sku) == 0) {
                stock.remove(sku);
            }
        }
        System.out.println(stock);
    }
}
