/** Stores the input needed to reserve inventory for one order. */
public record ReservationRequest(
        String orderId,
        String sku,
        int requestedUnits,
        int availableUnits,
        boolean priority) {
}