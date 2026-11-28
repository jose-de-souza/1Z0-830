// expect: throws java.lang.NullPointerException
import java.util.HashMap;
import java.util.Map;

public class Trap05 {
    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>();
        stock.compute("KB-21", (sku, quantity) -> quantity + 1);
        System.out.println(stock);
    }
}
