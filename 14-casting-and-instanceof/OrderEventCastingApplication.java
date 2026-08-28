/** Runs safe and failing reference narrowing for incoming order events. */
public final class OrderEventCastingApplication {
    private OrderEventCastingApplication() {
    }

    public static void main(String[] args) {
        var inspector = new OrderEventInspector();
        Object shipment = new ShipmentCreated("ORD-140", "TRK-1400");
        Object payment = new PaymentCaptured("ORD-141", 7_500);

        System.out.println(inspector.inspect(shipment));
        System.out.println(inspector.inspect(payment));
        System.out.println(inspector.inspect("catalog refresh"));
        System.out.println(inspector.inspect(null));

        OrderEvent event = (OrderEvent) shipment;
        System.out.println("Safe cast: " + event.eventName());

        try {
            PaymentCaptured invalidPayment = (PaymentCaptured) event;
            System.out.println(invalidPayment.amountCents());
        } catch (ClassCastException exception) {
            System.out.println("Rejected cast: shipment is not a PaymentCaptured");
        }
    }
}