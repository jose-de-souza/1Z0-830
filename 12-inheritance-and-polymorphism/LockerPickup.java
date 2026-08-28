/** Specializes fulfillment for customer collection from a locker. */
public final class LockerPickup extends FulfillmentMethod {
    private final String lockerCode;

    public LockerPickup(String orderId, String lockerCode) {
        super(orderId);
        this.lockerCode = lockerCode;
        recordConstruction("LockerPickup");
    }

    @Override
    public String route() {
        return super.route() + " -> locker " + lockerCode;
    }
}