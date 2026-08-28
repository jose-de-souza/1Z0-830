/** A dispatch job with a natural order based on its stable order ID. */
public record DispatchTask(String orderId, int priority, String zone)
        implements Comparable<DispatchTask> {
    @Override
    public int compareTo(DispatchTask other) {
        return orderId.compareTo(other.orderId);
    }
}