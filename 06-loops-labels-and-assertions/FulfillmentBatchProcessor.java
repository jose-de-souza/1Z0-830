/** Repeats warehouse operations over one fulfillment batch. */
public final class FulfillmentBatchProcessor {
    private FulfillmentBatchProcessor() {
    }

    public static int totalReadyUnits(ShipmentTask[] tasks) {
        int total = 0;
        for (ShipmentTask task : tasks) {
            if (!task.ready()) {
                continue;
            }
            total += task.units();
        }
        return total;
    }

    public static String firstPendingOrder(ShipmentTask[] tasks) {
        int index = 0;
        while (index < tasks.length && tasks[index].ready()) {
            index++;
        }
        return index < tasks.length ? tasks[index].orderId() : "NONE";
    }

    public static int scanAttempts(boolean[] scanResults) {
        int attempts = 0;
        boolean accepted;
        do {
            accepted = scanResults[attempts];
            attempts++;
        } while (!accepted && attempts < scanResults.length);
        return attempts;
    }

    public static int inspectedBins(
            int aisleCount,
            int binsPerAisle,
            int blockedAisle,
            int blockedBin) {
        int inspected = 0;
        aisleLoop:
        for (int aisle = 1; aisle <= aisleCount; aisle++) {
            for (int bin = 1; bin <= binsPerAisle; bin++) {
                if (aisle == blockedAisle && bin == blockedBin) {
                    continue aisleLoop;
                }
                inspected++;
            }
        }
        return inspected;
    }
}