// expect: output
// > -4
import java.util.Arrays;

public class Trap06 {
    public static void main(String[] args) {
        int[] quantities = {30, 10, 20};
        System.out.println(Arrays.binarySearch(quantities, 30));
    }
}
