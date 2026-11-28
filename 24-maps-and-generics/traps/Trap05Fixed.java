// expect: output
// > {KB-21=1}
import java.util.HashMap;
import java.util.Map;

public class Trap05Fixed {
    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>();
        stock.merge("KB-21", 1, Integer::sum);
        System.out.println(stock);
    }
}
