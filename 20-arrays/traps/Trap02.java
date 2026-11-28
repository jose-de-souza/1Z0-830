// expect: does not compile
// message: cannot find symbol
// message: method length()
import java.util.Arrays;

public class Trap02 {
    public static void main(String[] args) {
        int[] quantities = {8, 3, 5};
        System.out.println(quantities.length() + Arrays.toString(quantities));
    }
}
