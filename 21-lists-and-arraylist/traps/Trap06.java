// expect: throws java.util.ConcurrentModificationException
import java.util.ArrayList;
import java.util.List;

public class Trap06 {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("OLD-1", "KB-21", "MS-10"));
        for (String sku : cart) {
            if (sku.startsWith("OLD")) {
                cart.remove(sku);
            }
        }
        System.out.println(cart);
    }
}
