/** Carries the customer values needed to classify checkout outcomes. */
public record CustomerRef(String customerId, String tier) {
    public CustomerRef {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("customer id must not be blank");
        }
        if (tier == null || tier.isBlank()) {
            throw new IllegalArgumentException("tier must not be blank");
        }
        tier = tier.toUpperCase();
    }
}