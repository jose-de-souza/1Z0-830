/** Immutable input for one blocking shipment lookup. */
public record ShipmentRequest(String orderId, String destination) {
}