import java.util.ArrayList;
import java.util.List;

/** Adds, reads and replaces elements by position. */
public class ListEditing {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>();
        System.out.println(cart.add("KB-21") + " " + cart.add("MS-10") + " " + cart.add("KB-21"));
        cart.add(1, "CB-7");
        cart.add(cart.size(), "HD-5");
        System.out.println(cart);

        String old = cart.set(2, "USB-3");
        System.out.println(old + " " + cart + " " + cart.size());

        System.out.println(cart.get(0) + " " + cart.contains("CB-7") + " " + cart.indexOf("KB-21")
                + " " + cart.lastIndexOf("KB-21") + " " + cart.indexOf("MS-10"));

        System.out.println(cart.getFirst() + " " + cart.getLast() + " " + cart.reversed());
        cart.addFirst("A-1");
        System.out.println(cart.removeLast() + " " + cart);

        try {
            cart.get(cart.size());
        } catch (IndexOutOfBoundsException problem) {
            System.out.println(problem.getMessage());
        }
        try {
            cart.set(cart.size(), "late");
        } catch (IndexOutOfBoundsException problem) {
            System.out.println(problem.getMessage());
        }
    }
}
