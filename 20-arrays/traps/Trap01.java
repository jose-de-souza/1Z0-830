// expect: does not compile
// message: array creation with both dimension expression and initialization is illegal
import java.util.Arrays;

public class Trap01 {
    public static void main(String[] args) {
        int[] quantities = new int[3] {8, 3, 5};
        System.out.println(Arrays.toString(quantities));
    }
}
