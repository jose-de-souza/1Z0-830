// expect: does not compile
// message: incompatible types: HashMap<String,Integer> cannot be converted to Collection<String>
import java.util.Collection;
import java.util.HashMap;

public class Trap05 {
    public static void main(String[] args) {
        Collection<String> stock = new HashMap<String, Integer>();
        System.out.println(stock.size());
    }
}
