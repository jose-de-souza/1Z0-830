import java.util.Arrays;

/** Runs fixed-size warehouse indexing and layout operations. */
public final class WarehouseArrayApplication {
    private WarehouseArrayApplication() {
    }

    public static void main(String[] args) {
        var service = new WarehouseArrayService();
        String[] receivingSkus = {"MS-10", "KB-21", "CB-7", "KB-21"};
        String[] sortedSkus = service.sortedSkuCopy(receivingSkus);

        System.out.println("Receiving: " + Arrays.toString(receivingSkus));
        System.out.println("Sorted copy: " + Arrays.toString(sortedSkus));
        System.out.println("Search KB-21: " + Arrays.binarySearch(sortedSkus, "KB-21"));
        System.out.println("Insert HD-5 at: " + service.insertionPoint(sortedSkus, "HD-5"));

        int[] quantities = {8, 3, 5};
        System.out.println("Expanded: " + Arrays.toString(service.expandQuantities(quantities, 5)));
        System.out.println("Thresholds: " + Arrays.toString(service.reorderThresholds(4, 2)));

        int[][] aisles = {{8, 3}, {5}, {4, 2, 1}};
        int[][] shallowCopy = Arrays.copyOf(aisles, aisles.length);
        int[][] sameContents = {{8, 3}, {5}, {4, 2, 1}};
        System.out.println("Aisles: " + Arrays.deepToString(aisles));
        System.out.println("Total units: " + service.totalUnits(aisles));
        System.out.println("Shallow row shared: " + (aisles[0] == shallowCopy[0]));
        System.out.println("Nested equals/deep: " + Arrays.equals(aisles, sameContents)
                + "/" + Arrays.deepEquals(aisles, sameContents));

        try {
            Object[] labels = new String[1];
            labels[0] = Integer.valueOf(7);
        } catch (ArrayStoreException exception) {
            System.out.println("Rejected store: Integer into String[]");
        }

        try {
            System.out.println(quantities[quantities.length]);
        } catch (ArrayIndexOutOfBoundsException exception) {
            System.out.println("Rejected index: " + quantities.length);
        }
    }
}