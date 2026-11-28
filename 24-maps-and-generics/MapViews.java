import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Walks through a map by keys, by values and by entries, and changes it through those views. */
public class MapViews {
    public static void main(String[] args) {
        Map<String, Integer> stock = new LinkedHashMap<>();
        stock.put("KB-21", 10);
        stock.put("MS-10", 0);
        stock.put("CB-7", 3);
        stock.put("HD-5", 0);

        Set<String> keys = stock.keySet();
        Collection<Integer> values = stock.values();
        System.out.println(keys + " " + values);

        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            if (entry.getValue() > 0) {
                entry.setValue(entry.getValue() * 2);
            }
        }
        System.out.println(stock);

        keys.remove("CB-7");
        values.remove(0);
        System.out.println(stock + " " + keys.size());

        try {
            keys.add("NEW-1");
        } catch (UnsupportedOperationException problem) {
            System.out.println("a key cannot be added without a value");
        }

        stock.replaceAll((key, value) -> value + key.length());
        stock.forEach((key, value) -> System.out.print(key + ":" + value + " "));
        System.out.println();

        stock.values().removeIf(value -> value < 10);
        System.out.println(stock);
    }
}
