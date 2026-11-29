// expect: throws java.lang.NullPointerException
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Trap06 {
    public static void main(String[] args) throws Exception {
        Map<String, String> zones = new ConcurrentHashMap<>();
        zones.put("KB-21", "A");
        zones.put("MS-10", null);
        System.out.println(zones.size());
    }
}
