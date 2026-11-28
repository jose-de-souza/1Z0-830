// expect: output
// > {KB-21=10}
import java.util.HashMap;
import java.util.Map;

public class Trap04Fixed {
    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>(Map.of("KB-21", 10, "MS-10", 0, "CB-7", 0));
        stock.values().removeIf(quantity -> quantity == 0);
        System.out.println(stock);
    }
}
