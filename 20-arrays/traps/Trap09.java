// expect: does not compile
// message: illegal start of expression
import java.util.Arrays;

public class Trap09 {
    public static void main(String[] args) {
        int[] quantities;
        quantities = {8, 3, 5};
        System.out.println(Arrays.toString(quantities));
    }
}
