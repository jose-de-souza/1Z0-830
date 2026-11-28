// expect: output
// > 0
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class Trap05Fixed {
    public static void main(String[] args) {
        Map<String, Integer> stock = new HashMap<>();
        Collection<String> codes = stock.keySet();
        System.out.println(codes.size());
    }
}
