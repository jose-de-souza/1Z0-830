// expect: does not compile
// message: invalid constructor reference
// message: constructor Order in record Order cannot be applied to given types
import java.util.function.Supplier;

public class Trap07 {
    record Order(String id, int quantity) {
    }

    public static void main(String[] args) {
        Supplier<Order> maker = Order::new;
        System.out.println(maker.get());
    }
}
