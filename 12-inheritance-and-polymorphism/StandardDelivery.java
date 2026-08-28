/** Specializes fulfillment for tracked doorstep delivery. */
public final class StandardDelivery extends FulfillmentMethod {
    private final String trackingCode;

    public StandardDelivery(String orderId, String trackingCode) {
        super(orderId);
        this.trackingCode = trackingCode;
        recordConstruction("StandardDelivery");
    }

    @Override
    public String route() {
        return super.route() + " -> doorstep";
    }

    @Override
    public long feeCents() {
        return 799;
    }

    public String trackingCode() {
        return trackingCode;
    }

    public static String channel() {
        return "carrier network";
    }
}