// expect: output
// > 1 null null null false true {a=1, b=6}
import java.util.LinkedHashMap;
import java.util.Map;

public class Q02 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", null);
        System.out.println(map.putIfAbsent("a", 5) + " " + map.putIfAbsent("b", 6) + " " + map.putIfAbsent("c", 7)
                + " " + map.replace("d", 8) + " " + map.replace("a", 5, 9) + " " + map.remove("c", 7) + " " + map);
    }
}
