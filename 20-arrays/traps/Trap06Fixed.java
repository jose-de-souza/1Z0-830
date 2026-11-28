// expect: output
// > 2
import java.util.Arrays;

public class Trap06Fixed {
    public static void main(String[] args) {
        int[] quantities = {30, 10, 20};
        Arrays.sort(quantities);
        System.out.println(Arrays.binarySearch(quantities, 30));
    }
}
