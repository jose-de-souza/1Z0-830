// expect: output
// > ORD-1 | warehouse | 0
// > ORD-2 | warehouse -> door | 700
// > ORD-3 | warehouse -> door | 1400
// > ORD-4 | warehouse -> locker L-17 | 0
// > total 2100
/** Model solution of the practice lab. */
public class ShippingMethods {
    static class Method {
        private final String orderId;

        Method(String orderId) {
            this.orderId = orderId;
        }

        final String orderId() {
            return orderId;
        }

        String route() {
            return "warehouse";
        }

        long feeCents() {
            return 0;
        }

        final String summary() {
            return orderId + " | " + route() + " | " + feeCents();
        }
    }

    static class Courier extends Method {
        private final int kilometres;

        Courier(String orderId, int kilometres) {
            super(orderId);
            this.kilometres = kilometres;
        }

        @Override
        String route() {
            return super.route() + " -> door";
        }

        @Override
        long feeCents() {
            return 500 + 20L * kilometres;
        }
    }

    static final class NightCourier extends Courier {
        NightCourier(String orderId, int kilometres) {
            super(orderId, kilometres);
        }

        @Override
        long feeCents() {
            return super.feeCents() * 2;
        }
    }

    static class Pickup extends Method {
        private final String locker;

        Pickup(String orderId, String locker) {
            super(orderId);
            this.locker = locker;
        }

        @Override
        String route() {
            return super.route() + " -> locker " + locker;
        }
    }

    public static void main(String[] args) {
        Method[] methods = {
            new Method("ORD-1"),
            new Courier("ORD-2", 10),
            new NightCourier("ORD-3", 10),
            new Pickup("ORD-4", "L-17")
        };
        long total = 0;
        for (Method method : methods) {
            System.out.println(method.summary());
            total += method.feeCents();
        }
        System.out.println("total " + total);
    }
}
