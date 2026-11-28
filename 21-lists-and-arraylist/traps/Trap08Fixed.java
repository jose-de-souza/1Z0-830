// expect: output
// > KB-21
import java.util.ArrayList;

public class Trap08Fixed {
    public static void main(String[] args) {
        var cart = new ArrayList<String>();
        cart.add("KB-21");
        String first = cart.get(0);
        System.out.println(first);
    }
}
