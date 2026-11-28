// expect: does not compile
// message: invalid lambda parameter declaration
// message: cannot mix implicitly-typed and explicitly-typed parameters
import java.util.function.BiFunction;

public class Trap05 {
    public static void main(String[] args) {
        BiFunction<Integer, Integer, Integer> total = (Integer price, quantity) -> price * quantity;
        System.out.println(total.apply(600, 2));
    }
}
