import java.util.SequencedCollection;
import java.util.SequencedMap;

/** Demonstrates collection-family contracts in an order workflow. */
public final class FulfillmentCollectionsApplication {
    private FulfillmentCollectionsApplication() {
    }

    public static void main(String[] args) {
        var fulfillment = new FulfillmentCollections();
        fulfillment.accept("O-100", "KB-21");
        fulfillment.accept("O-101", "MS-10");
        fulfillment.accept("O-102", "KB-21");

        System.out.println("Lines: " + fulfillment.orderLines());
        System.out.println("Distinct SKUs: " + fulfillment.distinctSkus().size());
        System.out.println("Queue: " + fulfillment.queuedOrders());
        System.out.println("State O-101: " + fulfillment.orderStates().get("O-101"));
        System.out.println("Packed: " + fulfillment.packNext());
        System.out.println("Queue after pack: " + fulfillment.queuedOrders());

        SequencedCollection<String> reversedLines = fulfillment.mutableOrderLines().reversed();
        reversedLines.addFirst("CB-7");
        System.out.println("Forward/reversed: " + fulfillment.orderLines() + "/" + reversedLines);

        SequencedMap<String, String> reversedStates = fulfillment.mutableOrderStates().reversed();
        System.out.println("State endpoints: " + fulfillment.mutableOrderStates().firstEntry()
                + "/" + reversedStates.firstEntry());
    }
}