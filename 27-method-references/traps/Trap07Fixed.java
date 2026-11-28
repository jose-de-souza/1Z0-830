// expect: output
// > Order[id=O-1, quantity=2]
import java.util.function.BiFunction;

public class Trap07Fixed {
    record Order(String id, int quantity) {
    }

    public static void main(String[] args) {
        BiFunction<String, Integer, Order> maker = Order::new;
        System.out.println(maker.apply("O-1", 2));
    }
}
