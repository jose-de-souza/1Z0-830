package release.order;

import java.util.Objects;

public record OrderSnapshot(
        String orderId, int subtotalCents, DeliveryZone deliveryZone) {
    public OrderSnapshot {
        Objects.requireNonNull(orderId);
        Objects.requireNonNull(deliveryZone);
        if (orderId.isBlank()) {
            throw new IllegalArgumentException("orderId must not be blank");
        }
        if (subtotalCents < 0) {
            throw new IllegalArgumentException("subtotalCents must not be negative");
        }
    }
}