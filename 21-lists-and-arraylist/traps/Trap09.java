// expect: throws java.lang.IndexOutOfBoundsException
import java.util.ArrayList;
import java.util.List;

public class Trap09 {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("KB-21", "MS-10"));
        cart.set(2, "CB-7");
        System.out.println(cart);
    }
}
