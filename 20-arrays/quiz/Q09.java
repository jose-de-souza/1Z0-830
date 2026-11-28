// expect: output
// > false false false true true true
import java.util.Arrays;

public class Q09 {
    public static void main(String[] args) {
        String[][] a = {{"x"}, {"y", "z"}};
        String[][] b = {{"x"}, {"y", "z"}};
        String[][] c = a.clone();
        System.out.println((a == c) + " " + a.equals(c) + " " + Arrays.equals(a, b) + " " + Arrays.equals(a, c)
                + " " + Arrays.deepEquals(a, b) + " " + (a[1] == c[1]));
    }
}
