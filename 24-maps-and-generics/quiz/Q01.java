// expect: output
// > null null 1 null 2 null 9 {a=3}
import java.util.LinkedHashMap;
import java.util.Map;

public class Q01 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        System.out.println(map.put("a", 1) + " " + map.put("b", 2) + " " + map.put("a", 3) + " " + map.get("c")
                + " " + map.remove("b") + " " + map.remove("b") + " " + map.getOrDefault("b", 9) + " " + map);
    }
}
