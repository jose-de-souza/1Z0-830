// expect: output
// > {a=101, c=30, f=100}
import java.util.LinkedHashMap;
import java.util.Map;

public class Q03 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.computeIfAbsent("a", key -> 10);
        map.computeIfAbsent("c", key -> 30);
        map.computeIfAbsent("d", key -> null);
        map.computeIfPresent("b", (key, value) -> null);
        map.computeIfPresent("e", (key, value) -> 50);
        map.compute("a", (key, value) -> value == null ? 100 : value + 100);
        map.compute("f", (key, value) -> value == null ? 100 : value + 100);
        System.out.println(map);
    }
}
