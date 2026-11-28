// expect: output
// > 0
import java.util.HashMap;
import java.util.Map;

public class Trap01Fixed {
    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>();
        stock.put("KB-21", 10);
        int quantity = stock.getOrDefault("MS-10", 0);
        System.out.println(quantity);
    }
}
