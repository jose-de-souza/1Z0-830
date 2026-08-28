/** Runs the first catalog and inventory calculation. */
public class StorefrontApplication {
    public static void main(String[] arguments) {
        var product = new Product("Mechanical keyboard", 12_999L, 8, 0.85, 'A', true);
        int requestedQuantity = 2;

        long stockValue = InventoryCalculator.stockValueInCents(product);
        boolean canFulfill = InventoryCalculator.canFulfill(product, requestedQuantity);
        double shipmentWeight =
                InventoryCalculator.shipmentWeightInKilograms(product, requestedQuantity);

        System.out.println(product.name() + " inventory value: " + stockValue + " cents");
        System.out.println("Can fulfill " + requestedQuantity + ": " + canFulfill);
        System.out.println("Shipment weight: " + shipmentWeight + " kg");
    }
}