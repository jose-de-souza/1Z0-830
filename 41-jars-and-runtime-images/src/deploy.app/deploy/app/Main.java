package deploy.app;

import java.util.List;
import release.order.DeliveryZone;
import release.order.OrderSnapshot;
import release.shipping.ShippingPlan;
import release.shipping.ShippingPlanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] arguments) {
    ReleaseMetadata metadata = ReleaseMetadata.load();
    List<OrderSnapshot> orders = List.of(
        new OrderSnapshot("O-4101", 8_900, DeliveryZone.LOCAL),
        new OrderSnapshot("O-4102", 5_600, DeliveryZone.NATIONAL));
    ShippingPlanner planner = new ShippingPlanner();
    List<ShippingPlan> plans = orders.stream().map(planner::plan).toList();

    int subtotalCents = orders.stream()
        .mapToInt(OrderSnapshot::subtotalCents)
        .sum();
    int shippingCents = plans.stream()
        .mapToInt(ShippingPlan::shippingCents)
        .sum();
    System.out.printf(
        "release=%s channel=%s modules=%d%n",
        metadata.version(), metadata.channel(),
        ModuleLayer.boot().modules().size());
    System.out.printf(
        "orders=%d subtotal=%d shipping=%d total=%d%n",
        orders.size(), subtotalCents, shippingCents,
        Math.addExact(subtotalCents, shippingCents));
    plans.forEach(plan -> System.out.printf(
        "%s zone=%s shipping=%d total=%d%n",
        plan.order().orderId(), plan.order().deliveryZone(),
        plan.shippingCents(), plan.totalCents()));
    }
}