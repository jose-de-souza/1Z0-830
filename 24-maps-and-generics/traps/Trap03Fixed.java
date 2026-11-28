// expect: output
// > {A=[O-1]}
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Trap03Fixed {
    public static void main(String[] args) {
        Map<String, List<String>> ordersByZone = new HashMap<>();
        ordersByZone.computeIfAbsent("A", zone -> new ArrayList<>()).add("O-1");
        System.out.println(ordersByZone);
    }
}
