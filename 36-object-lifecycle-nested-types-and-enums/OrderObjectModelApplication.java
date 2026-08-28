import java.util.List;

/** Demonstrates order references, nested types, enums, and object contracts. */
public final class OrderObjectModelApplication {
    private OrderObjectModelApplication() {
    }

    public static void main(String[] args) {
        Order.Line keyboard = new Order.Line("KB-21", 2, 1_400);
        Order first = new Order("O-1001", "Ada", List.of(keyboard));
        Order alias = first;
        Order sameIdentity = new Order("O-1001", "Grace", List.of(keyboard));

        System.out.println("References: alias=" + (first == alias)
                + " distinct=" + (first == sameIdentity));
        System.out.println("Contracts: equals=" + first.equals(sameIdentity)
                + " hash=" + (first.hashCode() == sameIdentity.hashCode()));

        first.markPaid();
        Order.Summary summary = first.new Summary();
        System.out.println("Nested: line=" + keyboard.subtotalCents()
                + " summary=" + summary.text());
        System.out.println("Enum: " + OrderStatus.valueOf("PAID").code()
                + " cancel=" + OrderStatus.PAID.canCancel()
                + "/" + OrderStatus.SHIPPED.canCancel());

        System.out.println("Local: " + localLabel(first, "CHECKOUT"));
        OrderLabeler labeler = new OrderLabeler() {
            @Override
            public String label(Order order) {
                return order.orderId() + "@" + order.status();
            }
        };
        System.out.println("Anonymous: " + labeler.label(first));

        alias = null;
        System.out.println("Reachable after alias cleared: " + first);
        first = null;
        System.out.println("Reachable through inner object: " + summary.text());
    }

    private static String localLabel(Order order, String prefix) {
        class LocalFormatter {
            String format() {
                return prefix + "-" + order.orderId();
            }
        }
        return new LocalFormatter().format();
    }
}