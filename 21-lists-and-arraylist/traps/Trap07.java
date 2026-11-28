// expect: does not compile
// message: array required, but List<String> found
import java.util.ArrayList;
import java.util.List;

public class Trap07 {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("KB-21", "MS-10"));
        System.out.println(cart[0] + " " + cart.size());
    }
}
