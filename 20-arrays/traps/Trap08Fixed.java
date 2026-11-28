// expect: output
// > true
import java.util.Arrays;

public class Trap08Fixed {
    public static void main(String[] args) {
        int[][] first = {{8, 3}, {5}};
        int[][] second = {{8, 3}, {5}};
        System.out.println(Arrays.deepEquals(first, second));
    }
}
