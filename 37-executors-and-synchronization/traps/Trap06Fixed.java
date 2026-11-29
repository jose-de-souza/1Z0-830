// expect: output
// > 2
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Trap06Fixed {
    public static void main(String[] args) throws Exception {
        Map<String, String> zones = new ConcurrentHashMap<>();
        zones.put("KB-21", "A");
        zones.put("MS-10", "none");
        System.out.println(zones.size());
    }
}
