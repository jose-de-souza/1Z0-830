import java.util.ArrayList;
import java.util.List;

/** Shows the two remove methods and how the compiler chooses between them. */
public class RemoveOverloads {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("KB-21", "MS-10", "KB-21", "CB-7"));
        System.out.println(cart.remove("KB-21") + " " + cart.remove("none") + " " + cart);
        System.out.println(cart.remove(0) + " " + cart);

        List<Integer> quantities = new ArrayList<>(List.of(30, 10, 2, 1));
        quantities.remove(1);
        System.out.println(quantities);
        quantities.remove(Integer.valueOf(1));
        System.out.println(quantities);
        Integer boxed = 2;
        quantities.remove(boxed);
        System.out.println(quantities);

        List<String> codes = new ArrayList<>(List.of("a", "b", "c", "b", "d"));
        codes.removeAll(List.of("b", "x"));
        System.out.println(codes);
        codes.retainAll(List.of("c", "d", "e"));
        System.out.println(codes);
        codes.clear();
        System.out.println(codes + " " + codes.isEmpty());
    }
}
