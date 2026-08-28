package commerce.storefront;

import commerce.inventory.InventoryItem;
import commerce.inventory.InventoryOperations;
import commerce.inventory.InventoryRestockService;

/** Uses only the inventory package's public boundary. */
public final class InventoryAccessApplication {
    private InventoryAccessApplication() {
    }

    public static void main(String[] args) {
        var keyboard = new InventoryItem("KB-21", 5);
        var restockService = new InventoryRestockService();
        var operations = new InventoryOperations();

        restockService.restock(keyboard, 3);
        System.out.println(keyboard.summary());
        System.out.println(operations.tryReserve(keyboard, 6));
        System.out.println(keyboard.summary());
        System.out.println(operations.tryReserve(keyboard, 4));
        System.out.println(keyboard.summary());
    }
}