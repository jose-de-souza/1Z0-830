// expect: output
// > 7
import java.util.HashMap;
import java.util.Map;

public class Trap02Fixed {
    public static void main(String[] args) {
        Map<String, String> zones = new HashMap<>();
        zones.put("KB-21", null);
        String zone = zones.get("KB-21");
        System.out.println((zone == null ? "UNKNOWN" : zone).length());
    }
}
