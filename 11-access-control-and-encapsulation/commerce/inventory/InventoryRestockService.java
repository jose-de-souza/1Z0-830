package commerce.inventory;

/** Exposes restocking while keeping the item's low-level receive operation package-private. */
public final class InventoryRestockService {
    public void restock(InventoryItem item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("item must not be null");
        }
        item.receive(quantity);
    }
}