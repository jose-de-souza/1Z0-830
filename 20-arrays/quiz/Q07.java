// expect: output
// > [[9, 2], [3, 4]] [20, 30, 0, 0]
import java.util.Arrays;

public class Q07 {
    public static void main(String[] args) {
        int[][] original = {{1, 2}, {3, 4}};
        int[][] copy = original.clone();
        copy[0][0] = 9;
        copy[1] = new int[] {7, 8};
        int[] part = Arrays.copyOfRange(new int[] {10, 20, 30}, 1, 5);
        System.out.println(Arrays.deepToString(original) + " " + Arrays.toString(part));
    }
}
