// objective: Working with Arrays and Collections
// key: C
// expect: output
// > {HD=3, MS=5} -1
import java.util.Map;
import java.util.TreeMap;

public class Q17 {
    public static void main(String[] args) {
        Map<String, Integer> stock = new TreeMap<>();
        stock.put("KB", 2);
        stock.put("MS", null);
        stock.putIfAbsent("MS", 5);
        stock.merge("KB", 3, Integer::sum);
        stock.merge("HD", 3, Integer::sum);
        stock.computeIfPresent("XX", (key, value) -> value + 1);
        stock.compute("KB", (key, value) -> value > 4 ? null : value);
        System.out.println(stock + " " + stock.getOrDefault("KB", -1));
    }
}
