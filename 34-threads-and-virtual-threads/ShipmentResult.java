/** Immutable shipment result produced by one virtual-thread task. */
public record ShipmentResult(String orderId, String route, boolean virtual) {
}