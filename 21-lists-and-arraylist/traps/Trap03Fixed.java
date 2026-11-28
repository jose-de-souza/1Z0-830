// expect: output
// > [KB-21, MS-10, CB-7]
import java.util.ArrayList;
import java.util.List;

public class Trap03Fixed {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("KB-21", "MS-10"));
        cart.add("CB-7");
        System.out.println(cart);
    }
}
