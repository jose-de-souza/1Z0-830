// expect: output
// > 1200
import java.util.function.BiFunction;

public class Trap05Fixed {
    public static void main(String[] args) {
        BiFunction<Integer, Integer, Integer> total = (Integer price, Integer quantity) -> price * quantity;
        System.out.println(total.apply(600, 2));
    }
}
