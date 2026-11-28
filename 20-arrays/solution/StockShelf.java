// expect: output
// > [8, 3, 5, 1] [1, 3, 5, 8]
// > [1, 3, 4, 5, 8]
// > [0, 1, 3, 4, 5, 8, 9]
// > 4 -6
// > [[8, 3, 5, 1], null, [3, 5]] 25
// > 80 8 3
import java.util.Arrays;

public class StockShelf {
    static int[] sortedCopy(int[] quantities) {
        int[] copy = quantities.clone();
        Arrays.sort(copy);
        return copy;
    }

    static int[] insert(int[] sorted, int quantity) {
        int found = Arrays.binarySearch(sorted, quantity);
        int position = found >= 0 ? found : -found - 1;
        int[] result = new int[sorted.length + 1];
        System.arraycopy(sorted, 0, result, 0, position);
        result[position] = quantity;
        System.arraycopy(sorted, position, result, position + 1, sorted.length - position);
        return result;
    }

    static int total(int[][] aisles) {
        int total = 0;
        for (int[] aisle : aisles) {
            if (aisle == null) {
                continue;
            }
            for (int quantity : aisle) {
                total += quantity;
            }
        }
        return total;
    }

    public static void main(String[] args) {
        int[] received = {8, 3, 5, 1};
        int[] sorted = sortedCopy(received);
        System.out.println(Arrays.toString(received) + " " + Arrays.toString(sorted));

        int[] withFour = insert(sorted, 4);
        int[] withNine = insert(withFour, 9);
        int[] withZero = insert(withNine, 0);
        System.out.println(Arrays.toString(withFour));
        System.out.println(Arrays.toString(withZero));
        System.out.println(Arrays.binarySearch(withZero, 5) + " " + Arrays.binarySearch(withZero, 6));

        int[][] aisles = new int[3][];
        aisles[0] = received;
        aisles[2] = Arrays.copyOfRange(sorted, 1, 3);
        System.out.println(Arrays.deepToString(aisles) + " " + total(aisles));

        received[0] = 80;
        System.out.println(aisles[0][0] + " " + sorted[3] + " " + Arrays.mismatch(sorted, sortedCopy(received)));
    }
}
