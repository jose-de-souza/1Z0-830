/** Runs the order initialization example. */
public final class OrderInitializationApplication {
    private OrderInitializationApplication() {
    }

    public static void main(String[] args) {
        System.out.println("Channel constant: " + PurchaseOrder.CHANNEL_CODE);
        System.out.println("Before first order");

        var firstOrder = new PurchaseOrder("Amina");
        var secondOrder = new PurchaseOrder("Mateo");

        System.out.println(firstOrder.summary());
        System.out.println(firstOrder.initializationTrace());
        System.out.println(secondOrder.summary());
        System.out.println(secondOrder.initializationTrace());
        System.out.println("Created orders: " + PurchaseOrder.createdCount());
        System.out.println("Issued numbers: " + OrderNumberSequence.issuedCount());
    }
}