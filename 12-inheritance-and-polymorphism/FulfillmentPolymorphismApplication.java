/** Runs concrete fulfillment methods through superclass references. */
public final class FulfillmentPolymorphismApplication {
    private FulfillmentPolymorphismApplication() {
    }

    public static void main(String[] args) {
        FulfillmentMethod delivery = new StandardDelivery("ORD-120", "TRK-8842");
        FulfillmentMethod pickup = new LockerPickup("ORD-121", "L-17");

        System.out.println(delivery.summary());
        System.out.println(delivery.constructionTrace());
        System.out.println(pickup.summary());
        System.out.println(pickup.constructionTrace());

        if (delivery instanceof StandardDelivery standardDelivery) {
            System.out.println("Tracking: " + standardDelivery.trackingCode());
        }

        System.out.println("Channels: " + FulfillmentMethod.channel()
                + " / " + StandardDelivery.channel());

        try {
            StandardDelivery invalidDelivery = (StandardDelivery) pickup;
            System.out.println(invalidDelivery.trackingCode());
        } catch (ClassCastException exception) {
            System.out.println("Rejected cast: pickup is not a StandardDelivery");
        }
    }
}