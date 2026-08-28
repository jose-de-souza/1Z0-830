/** Selects shipping outcomes from a request without changing it. */
public final class ShippingDecisionService {
    private ShippingDecisionService() {
    }

    public static String decision(ShippingRequest request) {
        if (request.itemCount() <= 0) {
            return "EMPTY_ORDER";
        } else if (!request.addressVerified()) {
            return "ADDRESS_REVIEW";
        }
        return "APPROVED";
    }

    public static String serviceLevel(DestinationZone zone) {
        return switch (zone) {
            case null -> "UNASSIGNED";
            case LOCAL -> "SAME_DAY";
            case DOMESTIC -> "GROUND";
            case INTERNATIONAL -> "TRACKED_AIR";
        };
    }

    public static long shippingFeeInCents(ShippingRequest request) {
        return switch (request.destinationZone()) {
            case null -> 0;
            case LOCAL -> request.subtotalInCents() >= 10_000 ? 0 : 499;
            case DOMESTIC -> {
                long standardFee = 899;
                yield request.customerTier() == CustomerTier.PREMIUM
                        ? standardFee / 2
                        : standardFee;
            }
            case INTERNATIONAL -> 2_499;
        };
    }

    @SuppressWarnings("fallthrough")
    public static int requiredChecks(DestinationZone zone) {
        int checks = 0;
        switch (zone) {
            case INTERNATIONAL:
                checks++;
            case DOMESTIC:
                checks++;
            case LOCAL:
                checks++;
                break;
        }
        return checks;
    }
}