import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Runs ordered and resizable shopping-cart operations. */
public final class ShoppingCartApplication {
    private ShoppingCartApplication() {
    }

    public static void main(String[] args) {
        var cart = new ShoppingCartService(List.of("KB-21", "MS-10", "KB-21"));
        cart.insert(1, "CB-7");
        String replaced = cart.replace(2, "HD-5");
        boolean removedByValue = cart.removeSku("KB-21");
        String removedByIndex = cart.removeLine(1);
        System.out.println("Replaced: " + replaced);
        System.out.println("Removed value/index: " + removedByValue + "/" + removedByIndex);
        System.out.println("Cart: " + cart.view());

        int discontinued = cart.removeDiscontinued(List.of("KB-21", "OLD-1"));
        System.out.println("Discontinued removed: " + discontinued + " -> " + cart.view());

        String[] source = {"A", "B"};
        List<String> arrayBacked = Arrays.asList(source);
        arrayBacked.set(0, "X");
        source[1] = "Y";
        System.out.println("Array-backed: " + arrayBacked);

        List<String> stock = new ArrayList<>(List.of("A", "B", "C", "D"));
        List<String> middle = stock.subList(1, 3);
        middle.clear();
        System.out.println("Sublist cleared: " + stock);

        try {
            List.of("fixed").add("blocked");
        } catch (UnsupportedOperationException exception) {
            System.out.println("List.of mutation rejected");
        }
    }
}