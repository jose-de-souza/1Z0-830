// expect: does not compile
// message: incompatible types: int[] cannot be converted to int
import java.util.Arrays;

public class Trap07 {
    public static void main(String[] args) {
        int quantities[], reserved;
        quantities = new int[2];
        reserved = new int[2];
        System.out.println(Arrays.toString(quantities) + Arrays.toString(reserved));
    }
}
