import java.io.IOException;

/** Runs normal, body-failure, and close-failure export lifecycles. */
public final class OrderResourceApplication {
    private OrderResourceApplication() {
    }

    public static void main(String[] args) throws IOException {
        var service = new OrderExportService();

        service.exportSuccessfully("ORD-170");
        runBodyFailure(service);
        runCloseFailure(service);
    }

    private static void runBodyFailure(OrderExportService service) {
        try {
            service.exportWithBodyFailure("ORD-171");
        } catch (IOException exception) {
            printFailure("body path", exception);
        }
    }

    private static void runCloseFailure(OrderExportService service) {
        try {
            service.exportWithCloseFailure("ORD-172");
        } catch (IOException exception) {
            printFailure("close path", exception);
        }
    }

    private static void printFailure(String path, IOException exception) {
        System.out.println(path + " primary: " + exception.getMessage());
        for (Throwable suppressed : exception.getSuppressed()) {
            System.out.println(path + " suppressed: " + suppressed.getMessage());
        }
    }
}