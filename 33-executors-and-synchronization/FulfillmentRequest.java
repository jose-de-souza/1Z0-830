/** One order line submitted for concurrent fulfillment. */
public record FulfillmentRequest(
        String orderId, String sku, int quantity, int unitPriceCents) {
}