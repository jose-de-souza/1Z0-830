/** Narrows broad input only after runtime type checks succeed. */
public final class OrderEventInspector {
    public String inspect(Object candidate) {
        if (!(candidate instanceof OrderEvent event)) {
            return "Ignored: " + (candidate == null ? "null" : candidate.getClass().getSimpleName());
        }

        if (event instanceof ShipmentCreated shipment && !shipment.trackingCode().isBlank()) {
            return event.orderId() + " | " + event.eventName() + " | " + shipment.trackingCode();
        }

        if (event instanceof PaymentCaptured payment) {
            return event.orderId() + " | " + event.eventName() + " | " + payment.amountCents() + " cents";
        }

        return event.orderId() + " | " + event.eventName();
    }
}