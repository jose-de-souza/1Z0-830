// expect: output
// > [KB-21, MS-10]
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Trap06Fixed {
    public static void main(String[] args) {
        List<String> cart = new ArrayList<>(List.of("OLD-1", "KB-21", "MS-10"));
        Iterator<String> iterator = cart.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().startsWith("OLD")) {
                iterator.remove();
            }
        }
        System.out.println(cart);
    }
}
