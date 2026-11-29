// objective: Working with Arrays and Collections
// key: C
// expect: output
// > {b=20} fixed true
import java.util.Map;
import java.util.TreeMap;

public class Q16 {
    public static void main(String[] args) {
        Map<String, Integer> map = new TreeMap<>(Map.of("a", 1, "b", 2, "c", 3));
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            entry.setValue(entry.getValue() * 10);
        }
        map.keySet().remove("a");
        map.values().removeIf(value -> value > 25);
        String result;
        try {
            Map.of("k", 1).put("k", 2);
            result = "changed";
        } catch (UnsupportedOperationException e) {
            result = "fixed";
        }
        System.out.println(map + " " + result + " " + map.containsValue(20));
    }
}
