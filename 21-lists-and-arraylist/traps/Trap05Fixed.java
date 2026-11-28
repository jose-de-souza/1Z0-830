// expect: output
// > [KB-21, null]
import java.util.Arrays;
import java.util.List;

public class Trap05Fixed {
    public static void main(String[] args) {
        String missing = null;
        List<String> cart = Arrays.asList("KB-21", missing);
        System.out.println(cart);
    }
}
