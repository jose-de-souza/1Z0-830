// expect: output
// > 3
import java.util.Arrays;

public class Trap03Fixed {
    public static void main(String[] args) {
        int[] quantities = {8, 3, 5};
        System.out.println(Arrays.stream(quantities).count());
    }
}
