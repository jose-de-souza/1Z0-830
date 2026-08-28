/** Translates an integration failure while preserving its original cause. */
public final class OrderSubmissionException extends Exception {
    private static final long serialVersionUID = 1L;

    public OrderSubmissionException(String message, Throwable cause) {
        super(message, cause);
    }
}