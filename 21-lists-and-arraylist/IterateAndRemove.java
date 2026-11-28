import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;

/** Removes elements during a loop: the way that fails and the ways that work. */
public class IterateAndRemove {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("KB-21", "OLD-1", "MS-10", "OLD-2"));
        try {
            for (String sku : cart) {
                if (sku.startsWith("OLD")) {
                    cart.remove(sku);
                }
            }
        } catch (ConcurrentModificationException problem) {
            System.out.println("ConcurrentModificationException, list is now " + cart);
        }

        cart = new ArrayList<>(List.of("KB-21", "OLD-1", "MS-10", "OLD-2"));
        Iterator<String> iterator = cart.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().startsWith("OLD")) {
                iterator.remove();
            }
        }
        System.out.println(cart);

        cart = new ArrayList<>(List.of("KB-21", "OLD-1", "MS-10", "OLD-2"));
        boolean changed = cart.removeIf(sku -> sku.startsWith("OLD"));
        System.out.println(changed + " " + cart);

        cart = new ArrayList<>(List.of("KB-21", "OLD-1", "OLD-2", "MS-10"));
        for (int index = 0; index < cart.size(); index++) {
            if (cart.get(index).startsWith("OLD")) {
                cart.remove(index);
            }
        }
        System.out.println(cart);
    }
}
