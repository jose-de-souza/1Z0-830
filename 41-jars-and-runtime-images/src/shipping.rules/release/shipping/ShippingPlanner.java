package release.shipping;

import java.util.logging.Logger;
import release.order.DeliveryZone;
import release.order.OrderSnapshot;

public final class ShippingPlanner {
    private static final Logger LOGGER = Logger.getLogger(ShippingPlanner.class.getName());
    private static final int FREE_SHIPPING_THRESHOLD_CENTS = 10_000;

    public ShippingPlanner() {
    }

    public ShippingPlan plan(OrderSnapshot order) {
        int shippingCents;
        if (order.subtotalCents() >= FREE_SHIPPING_THRESHOLD_CENTS) {
            shippingCents = 0;
        } else if (order.deliveryZone() == DeliveryZone.LOCAL) {
            shippingCents = 500;
        } else {
            shippingCents = 1_200;
        }
        LOGGER.fine(() -> "Planned shipping for " + order.orderId());
        return new ShippingPlan(order, shippingCents);
    }
}