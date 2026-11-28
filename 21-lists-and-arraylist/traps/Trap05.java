// expect: throws java.lang.NullPointerException
import java.util.List;

public class Trap05 {
    public static void main(String[] args) {
        String missing = null;
        List<String> cart = List.of("KB-21", missing);
        System.out.println(cart);
    }
}
