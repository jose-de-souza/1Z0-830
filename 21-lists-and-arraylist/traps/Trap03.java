// expect: throws java.lang.UnsupportedOperationException
import java.util.List;

public class Trap03 {
    public static void main(String[] args) {
        List<String> cart = List.of("KB-21", "MS-10");
        cart.add("CB-7");
        System.out.println(cart);
    }
}
