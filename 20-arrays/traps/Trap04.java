// expect: output
// > false [8, 3, 5]
import java.util.Arrays;

public class Trap04 {
    public static void main(String[] args) {
        int[] first = {8, 3, 5};
        int[] second = {8, 3, 5};
        System.out.println(first.equals(second) + " " + Arrays.toString(first));
    }
}
