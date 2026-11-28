// expect: output
// > 99
public class Trap06 {
    static final class Order {
        private final int[] quantities;

        Order(int[] quantities) {
            this.quantities = quantities.clone();
        }

        int[] quantities() {
            return quantities;
        }
    }

    public static void main(String[] args) {
        Order order = new Order(new int[] {1, 2});
        order.quantities()[0] = 99;
        System.out.println(order.quantities()[0]);
    }
}
