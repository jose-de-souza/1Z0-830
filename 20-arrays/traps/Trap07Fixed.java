// expect: output
// > [0, 0][0, 0]
import java.util.Arrays;

public class Trap07Fixed {
    public static void main(String[] args) {
        int[] quantities, reserved;
        quantities = new int[2];
        reserved = new int[2];
        System.out.println(Arrays.toString(quantities) + Arrays.toString(reserved));
    }
}
