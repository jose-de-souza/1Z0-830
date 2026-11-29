// objective: Working with Arrays and Collections
// key: E
// expect: output
// > 2 [0, 0, 2, 3] [[1, 2, 3], [7, 7]] refused
import java.util.Arrays;

public class Q18 {
    public static void main(String[] args) {
        int[][] grid = new int[2][];
        grid[0] = new int[] {1, 2, 3};
        grid[1] = new int[2];
        Arrays.fill(grid[1], 7);
        int[] copy = new int[4];
        System.arraycopy(grid[0], 1, copy, 2, 2);
        Object[] objects = new String[1];
        String result;
        try {
            objects[0] = 1;
            result = "stored";
        } catch (ArrayStoreException e) {
            result = "refused";
        }
        System.out.println(grid[1].length + " " + Arrays.toString(copy) + " " + Arrays.deepToString(grid) + " " + result);
    }
}
