// expect: output
// > 2
import java.util.List;

public class Trap01 {
    record Order(String id, List<String> skus) {
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(new Order("O-1", List.of("BOOK")), new Order("O-2", List.of("MUG", "LAMP")));
        System.out.println(orders.stream().map(order -> order.skus()).count());
    }
}
