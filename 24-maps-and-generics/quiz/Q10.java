// expect: output
// > {b=4, c=3, a=5} {a=5, b=4, c=3} true false true null
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public class Q10 {
    public static void main(String[] args) {
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("b", 1);
        linked.put("a", 2);
        linked.put("c", 3);
        linked.put("b", 4);
        linked.remove("a");
        linked.put("a", 5);
        Map<String, Integer> sorted = new TreeMap<>(linked);
        Map<String, Integer> hashed = new HashMap<>(sorted);
        hashed.put("d", null);
        System.out.println(linked + " " + sorted + " " + linked.equals(sorted) + " " + hashed.equals(sorted) + " "
                + hashed.containsKey("d") + " " + hashed.get("d"));
    }
}
