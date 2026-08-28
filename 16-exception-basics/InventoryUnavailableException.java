/** Reports a recoverable failure to reserve stock for an order. */
public final class InventoryUnavailableException extends Exception {
    private static final long serialVersionUID = 1L;

    public InventoryUnavailableException(String message) {
        super(message);
    }
}