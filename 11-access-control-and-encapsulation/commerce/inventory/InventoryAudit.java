package commerce.inventory;

/** Formats package-owned inventory audit messages. */
final class InventoryAudit {
    private InventoryAudit() {
    }

    static String rejection(String message) {
        return "Rejected: " + message;
    }
}