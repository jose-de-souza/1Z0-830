// expect: output
// > {c=20, d=40} true false
import java.util.LinkedHashMap;
import java.util.Map;

public class Q05 {
    public static void main(String[] args) {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 2);
        map.put("d", 4);
        map.keySet().remove("a");
        map.values().remove(2);
        for (Map.Entry<String, Integer> entry : map.entrySet()) {
            entry.setValue(entry.getValue() * 10);
        }
        System.out.println(map + " " + map.keySet().contains("c") + " " + map.values().contains(4));
    }
}
