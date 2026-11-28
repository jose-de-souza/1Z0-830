// expect: throws java.lang.NullPointerException
import java.util.HashMap;
import java.util.Map;

public class Trap02 {
    public static void main(String[] args) {
        Map<String, String> zones = new HashMap<>();
        zones.put("KB-21", null);
        System.out.println(zones.getOrDefault("KB-21", "UNKNOWN").length());
    }
}
