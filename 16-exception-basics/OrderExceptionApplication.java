import java.io.IOException;

/** Runs successful, handled, translated, and unchecked submission paths. */
public final class OrderExceptionApplication {
    private OrderExceptionApplication() {
    }

    public static void main(String[] args) {
        var service = new OrderSubmissionService();

        runDirect(service, "ORD-160", "success");
        runDirect(service, "ORD-161", "inventory");
        runDirect(service, "ORD-162", "payment");
        runTranslated(service, "ORD-163", "gateway");

        try {
            service.submitWithTranslation(" ", "success");
        } catch (IllegalArgumentException exception) {
            System.out.println("Rejected argument: " + exception.getMessage());
        } catch (InventoryUnavailableException | PaymentDeclinedException
                | OrderSubmissionException exception) {
            throw new IllegalStateException("unexpected checked failure", exception);
        }
    }

    private static void runDirect(OrderSubmissionService service, String orderId, String scenario) {
        try {
            System.out.println(service.submit(orderId, scenario));
        } catch (InventoryUnavailableException | PaymentDeclinedException exception) {
            System.out.println("Handled " + exception.getClass().getSimpleName()
                    + ": " + exception.getMessage());
        } catch (IOException exception) {
            System.out.println("Handled IOException: " + exception.getMessage());
        } finally {
            System.out.println("Attempt complete: " + orderId);
        }
    }

    private static void runTranslated(
            OrderSubmissionService service, String orderId, String scenario) {
        try {
            System.out.println(service.submitWithTranslation(orderId, scenario));
        } catch (OrderSubmissionException exception) {
            System.out.println("Translated " + exception.getClass().getSimpleName()
                    + ": " + exception.getMessage());
            Throwable cause = exception.getCause();
            System.out.println("Cause: " + cause.getClass().getSimpleName()
                    + ": " + cause.getMessage());
        } catch (InventoryUnavailableException | PaymentDeclinedException exception) {
            System.out.println("Handled business failure: " + exception.getMessage());
        }
    }
}