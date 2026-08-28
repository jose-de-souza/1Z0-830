package release.shipping;

import release.order.OrderSnapshot;

public record ShippingPlan(OrderSnapshot order, int shippingCents) {
    public int totalCents() {
        return Math.addExact(order.subtotalCents(), shippingCents);
    }
}