// expect: output
// > KB-21 2
import java.util.ArrayList;
import java.util.List;

public class Trap07Fixed {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("KB-21", "MS-10"));
        System.out.println(cart.get(0) + " " + cart.size());
    }
}
