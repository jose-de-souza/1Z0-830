import java.util.Arrays;

/** Provides fixed-size warehouse operations over primitive and reference arrays. */
public final class WarehouseArrayService {
    public String[] sortedSkuCopy(String[] skus) {
        String[] sorted = Arrays.copyOf(skus, skus.length);
        Arrays.sort(sorted);
        return sorted;
    }

    public int insertionPoint(String[] sortedSkus, String sku) {
        int result = Arrays.binarySearch(sortedSkus, sku);
        return result >= 0 ? result : -result - 1;
    }

    public int[] expandQuantities(int[] quantities, int newLength) {
        return Arrays.copyOf(quantities, newLength);
    }

    public int[] reorderThresholds(int slotCount, int threshold) {
        int[] thresholds = new int[slotCount];
        Arrays.fill(thresholds, threshold);
        return thresholds;
    }

    public int totalUnits(int[][] aisleQuantities) {
        int total = 0;
        for (int[] aisle : aisleQuantities) {
            for (int quantity : aisle) {
                total += quantity;
            }
        }
        return total;
    }
}