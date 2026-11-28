// expect: output
// > target 5: order 0 units for 0 cents
// > target 8: order 0 units for 0 cents
// > target 20: order 12 units for 155988 cents
// > target -1: order 0 units for 0 cents
// > target 200000: order 199992 units for 2599696008 cents
/** Model solution of the practice lab. */
public class ReorderCalculator {
    public static void main(String[] args) {
        int currentStock = 8;
        long priceInCents = 12_999L;

        print(currentStock, 5, priceInCents);
        print(currentStock, 8, priceInCents);
        print(currentStock, 20, priceInCents);
        print(currentStock, -1, priceInCents);
        print(currentStock, 200_000, priceInCents);
    }

    static int unitsToOrder(int currentStock, int targetStock) {
        int missing = targetStock - currentStock;
        return missing > 0 ? missing : 0;
    }

    static long orderValueInCents(int units, long priceInCents) {
        return priceInCents * units;
    }

    private static void print(int currentStock, int targetStock, long priceInCents) {
        int units = unitsToOrder(currentStock, targetStock);
        System.out.println("target " + targetStock + ": order " + units + " units for "
                + orderValueInCents(units, priceInCents) + " cents");
    }
}
