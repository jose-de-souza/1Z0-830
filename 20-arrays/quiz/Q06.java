// expect: output
// > -1 1 0 3 1 -1
import java.util.Arrays;

public class Q06 {
    public static void main(String[] args) {
        int[] a = {1, 2, 3};
        int[] b = {1, 2, 3, 0};
        int[] c = {1, 3};
        System.out.println(Arrays.compare(a, b) + " " + Arrays.compare(c, a) + " " + Arrays.compare(a, a.clone())
                + " " + Arrays.mismatch(a, b) + " " + Arrays.mismatch(a, c) + " " + Arrays.mismatch(a, a));
    }
}
