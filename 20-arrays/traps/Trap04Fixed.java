// expect: output
// > true [8, 3, 5]
import java.util.Arrays;

public class Trap04Fixed {
    public static void main(String[] args) {
        int[] first = {8, 3, 5};
        int[] second = {8, 3, 5};
        System.out.println(Arrays.equals(first, second) + " " + Arrays.toString(first));
    }
}
