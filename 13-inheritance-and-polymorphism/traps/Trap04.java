// expect: does not compile
// message: overridden method is final
public class Trap04 {
    static class Method {
        final String orderId() {
            return "ORD-1";
        }
    }

    static class Delivery extends Method {
        String orderId() {
            return "ORD-2";
        }
    }

    public static void main(String[] args) {
        System.out.println(new Delivery().orderId());
    }
}
