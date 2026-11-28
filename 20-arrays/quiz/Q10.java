// expect: output
// > [7, 1, 3, 4] 2
import java.util.Arrays;

public class Q10 {
    public static void main(String[] args) {
        int[] values = {1, 2, 3, 4};
        for (int value : values) {
            value = value * 10;
        }
        int index = 0;
        values[index++] = values[index] + 5;
        values[index] = index++;
        System.out.println(Arrays.toString(values) + " " + index);
    }
}
