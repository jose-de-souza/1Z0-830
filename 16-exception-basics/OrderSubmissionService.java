import java.io.IOException;

/** Submits orders and makes distinct failure contracts explicit. */
public final class OrderSubmissionService {
    public String submit(String orderId, String scenario)
            throws InventoryUnavailableException, PaymentDeclinedException, IOException {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("order id must not be blank");
        }

        return switch (scenario) {
            case "inventory" -> throw new InventoryUnavailableException("keyboard is unavailable");
            case "payment" -> throw new PaymentDeclinedException("card was declined");
            case "gateway" -> throw new IOException("payment gateway unavailable");
            default -> "Submitted: " + orderId;
        };
    }

    public String submitWithTranslation(String orderId, String scenario)
            throws InventoryUnavailableException, PaymentDeclinedException, OrderSubmissionException {
        try {
            return submit(orderId, scenario);
        } catch (IOException exception) {
            throw new OrderSubmissionException("submission integration failed", exception);
        }
    }
}