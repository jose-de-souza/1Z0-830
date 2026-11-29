// objective: Working with Arrays and Collections
// key: A, C, E
// expect: output
// > true false true false true
import java.util.Arrays;

public class Q24 {
    public static void main(String[] args) {
        int[] a = {3, 1, 2};
        int[] b = a.clone();
        Arrays.sort(b);
        int[][] grid = new int[2][3];
        boolean first = Arrays.binarySearch(b, 2) == 1;
        boolean second = a == b || a.equals(b) || Arrays.equals(a, b);
        boolean third = Arrays.compare(new int[] {1, 2}, new int[] {1, 3}) < 0;
        boolean fourth = Arrays.mismatch(a, b) == -1;
        boolean fifth = grid.length == 2 && grid[0].length == 3 && grid[1][2] == 0;
        System.out.println(first + " " + second + " " + third + " " + fourth + " " + fifth);
    }
}
