/** An order request created from imported text or explicit values. */
public record OrderRequest(String orderId, int quantity) {
    public String summary() {
        return orderId + " x" + quantity;
    }

    public boolean hasMinimumQuantity(int minimum) {
        return quantity >= minimum;
    }
}