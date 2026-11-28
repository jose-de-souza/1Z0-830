// expect: throws java.lang.NullPointerException
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Trap03 {
    public static void main(String[] args) {
        Map<String, List<String>> ordersByZone = new HashMap<>();
        ordersByZone.putIfAbsent("A", new ArrayList<>()).add("O-1");
        System.out.println(ordersByZone);
    }
}
