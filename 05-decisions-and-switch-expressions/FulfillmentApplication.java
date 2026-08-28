/** Displays shipping decisions for one international order. */
public class FulfillmentApplication {
    public static void main(String[] arguments) {
        ShippingRequest request = new ShippingRequest(
                25_998L,
                2,
                DestinationZone.INTERNATIONAL,
                CustomerTier.PLUS,
                true);
        ShippingRequest premiumDomestic = new ShippingRequest(
                8_000L,
                1,
                DestinationZone.DOMESTIC,
                CustomerTier.PREMIUM,
                true);
        ShippingRequest emptyOrder = new ShippingRequest(
                0,
                0,
                DestinationZone.LOCAL,
                CustomerTier.STANDARD,
                true);
        ShippingRequest unverifiedAddress = new ShippingRequest(
                5_000L,
                1,
                DestinationZone.LOCAL,
                CustomerTier.STANDARD,
                false);

        System.out.println("Decision: " + ShippingDecisionService.decision(request));
        System.out.println("Service: "
                + ShippingDecisionService.serviceLevel(request.destinationZone()));
        System.out.println("Fee: "
                + ShippingDecisionService.shippingFeeInCents(request) + " cents");
        System.out.println("Required checks: "
                + ShippingDecisionService.requiredChecks(request.destinationZone()));
        System.out.println("Premium domestic fee: "
                + ShippingDecisionService.shippingFeeInCents(premiumDomestic) + " cents");
        System.out.println("Empty order: " + ShippingDecisionService.decision(emptyOrder));
        System.out.println("Unverified address: "
                + ShippingDecisionService.decision(unverifiedAddress));
        System.out.println("Missing zone: " + ShippingDecisionService.serviceLevel(null));
    }
}