/** Shows every kind of member an interface can have. */
public class InterfaceMembers {
    interface Shippable {
        int MAX_PARCELS = 10;

        int parcels();

        default String label() {
            return parcels() + " of at most " + MAX_PARCELS + ", " + size();
        }

        static boolean valid(int parcels) {
            return parcels > 0 && parcels <= MAX_PARCELS;
        }

        private String size() {
            return parcels() > 5 ? "large" : "small";
        }
    }

    interface Tracked {
        String trackingCode();
    }

    interface TrackedShippable extends Shippable, Tracked {
    }

    static class Order implements TrackedShippable {
        @Override
        public int parcels() {
            return 7;
        }

        @Override
        public String trackingCode() {
            return "TRK-1";
        }
    }

    public static void main(String[] args) {
        Order order = new Order();
        Shippable shippable = order;
        Tracked tracked = order;

        System.out.println(shippable.label());
        System.out.println(tracked.trackingCode());
        System.out.println(Shippable.valid(order.parcels()) + " " + Shippable.valid(11) + " " + Shippable.MAX_PARCELS);
    }
}
