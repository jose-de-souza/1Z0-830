/** Runs one repeatable warehouse batch. */
public class WarehouseApplication {
    public static void main(String[] arguments) {
        ShipmentTask[] tasks = {
            new ShipmentTask("ORD-101", 2, true),
            new ShipmentTask("ORD-102", 4, false),
            new ShipmentTask("ORD-103", 1, true)
        };
        boolean[] scanResults = {false, false, true};

        int readyUnits = FulfillmentBatchProcessor.totalReadyUnits(tasks);
        String pendingOrder = FulfillmentBatchProcessor.firstPendingOrder(tasks);
        int attempts = FulfillmentBatchProcessor.scanAttempts(scanResults);
        int inspectedBins = FulfillmentBatchProcessor.inspectedBins(3, 3, 2, 2);

        assert readyUnits >= 0 : "Ready units cannot be negative";
        assert inspectedBins <= 9 : "Inspected more bins than the configured grid";

        System.out.println("Ready units: " + readyUnits);
        System.out.println("First pending order: " + pendingOrder);
        System.out.println("Scan attempts: " + attempts);
        System.out.println("Inspected bins: " + inspectedBins);
    }
}