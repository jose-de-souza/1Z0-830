/** Describes why a checkout could not complete. */
public record RejectionReason(String code, String message) {
    public RejectionReason {
        if (code == null || code.isBlank() || message == null || message.isBlank()) {
            throw new IllegalArgumentException("rejection reason must be complete");
        }
        code = code.toUpperCase();
    }
}