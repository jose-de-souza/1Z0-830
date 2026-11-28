// expect: throws java.lang.UnsupportedOperationException
// > [CB-7, MS-10]
import java.util.Arrays;
import java.util.List;

public class Trap04 {
    public static void main(String[] args) {
        List<String> cart = Arrays.asList("KB-21", "MS-10");
        cart.set(0, "CB-7");
        System.out.println(cart);
        cart.remove(0);
        System.out.println(cart);
    }
}
