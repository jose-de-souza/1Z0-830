// expect: throws java.lang.NullPointerException
import java.util.HashMap;
import java.util.Map;

public class Trap01 {
    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>();
        stock.put("KB-21", 10);
        int quantity = stock.get("MS-10");
        System.out.println(quantity);
    }
}
