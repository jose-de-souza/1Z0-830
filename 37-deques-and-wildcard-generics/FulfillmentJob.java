/** Immutable fulfillment work ordered by priority and then order ID. */
public record FulfillmentJob(String orderId, int priority)
        implements Comparable<FulfillmentJob> {
    @Override
    public int compareTo(FulfillmentJob other) {
        int byPriority = Integer.compare(priority, other.priority);
        return byPriority != 0 ? byPriority : orderId.compareTo(other.orderId);
    }
}