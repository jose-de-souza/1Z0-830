/** Stores one order's current fulfillment work. */
public record ShipmentTask(String orderId, int units, boolean ready) {
}