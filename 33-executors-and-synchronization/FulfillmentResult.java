/** The deterministic result returned by one fulfillment task. */
public record FulfillmentResult(String orderId, boolean reserved) {
}