// expect: does not compile
// message: incompatible types: Object cannot be converted to String
import java.util.ArrayList;

public class Trap08 {
    public static void main(String[] args) {
        var cart = new ArrayList<>();
        cart.add("KB-21");
        String first = cart.get(0);
        System.out.println(first);
    }
}
