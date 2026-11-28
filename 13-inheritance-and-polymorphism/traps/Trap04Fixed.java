// expect: output
// > ORD-1-D
public class Trap04Fixed {
    static class Method {
        final String orderId() {
            return "ORD-1";
        }
    }

    static class Delivery extends Method {
        String deliveryId() {
            return orderId() + "-D";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Delivery().deliveryId());
    }
}
