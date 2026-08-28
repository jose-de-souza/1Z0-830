/** Represents a shipment event with a carrier tracking code. */
public final class ShipmentCreated extends OrderEvent {
    private final String trackingCode;

    public ShipmentCreated(String orderId, String trackingCode) {
        super(orderId);
        if (trackingCode == null || trackingCode.isBlank()) {
            throw new IllegalArgumentException("tracking code must not be blank");
        }
        this.trackingCode = trackingCode;
    }

    public String trackingCode() {
        return trackingCode;
    }

    @Override
    public String eventName() {
        return "shipment created";
    }
}