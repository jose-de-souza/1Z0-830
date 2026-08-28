package commerce.inventory;

/** Coordinates public inventory operations and package-private audit details. */
public final class InventoryOperations {
    public String tryReserve(InventoryItem item, int quantity) {
        try {
            item.reserve(quantity);
            return "Reserved: " + quantity;
        } catch (IllegalArgumentException exception) {
            return InventoryAudit.rejection(exception.getMessage());
        }
    }
}