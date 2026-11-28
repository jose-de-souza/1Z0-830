import java.util.Arrays;

/** Builds arrays of arrays, with rows of equal and of different length. */
public class JaggedArrays {
    public static void main(String[] args) {
        int[][] grid = new int[2][3];
        grid[1][2] = 9;
        System.out.println(Arrays.deepToString(grid) + " " + grid.length + " " + grid[0].length);

        int[][] aisles = {{8, 3}, {5}, {4, 2, 1}};
        System.out.println(aisles.length + " " + aisles[0].length + " " + aisles[1].length + " " + aisles[2].length);

        int[][] rows = new int[3][];
        System.out.println(Arrays.toString(rows));
        rows[0] = new int[2];
        rows[2] = new int[] {7, 7, 7};
        System.out.println(Arrays.deepToString(rows));

        int total = 0;
        for (int[] aisle : aisles) {
            for (int quantity : aisle) {
                total += quantity;
            }
        }
        System.out.println(total);

        int[] firstRow = aisles[0];
        firstRow[0] = 80;
        aisles[1] = firstRow;
        System.out.println(Arrays.deepToString(aisles));

        try {
            System.out.println(rows[1][0]);
        } catch (NullPointerException problem) {
            System.out.println("NullPointerException: row 1 was never created");
        }
    }
}
