// expect: throws java.lang.ArrayIndexOutOfBoundsException
// > 8
// > 3
// > 5
import java.util.Arrays;

public class Trap03 {
    public static void main(String[] args) {
        int[] quantities = {8, 3, 5};
        for (int index = 0; index <= quantities.length; index++) {
            System.out.println(quantities[index]);
        }
        System.out.println(Arrays.toString(quantities));
    }
}
