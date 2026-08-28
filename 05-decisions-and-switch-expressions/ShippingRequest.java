/** Stores the order facts used to select a shipping policy. */
public record ShippingRequest(
        long subtotalInCents,
        int itemCount,
        DestinationZone destinationZone,
        CustomerTier customerTier,
        boolean addressVerified) {
}