// expect: output
// > [10, 2, A, B1, a10, b2] 3 -5
import java.util.Arrays;

public class Q05 {
    public static void main(String[] args) {
        String[] codes = {"b2", "B1", "a10", "A", "10", "2"};
        Arrays.sort(codes);
        System.out.println(Arrays.toString(codes) + " " + Arrays.binarySearch(codes, "B1")
                + " " + Arrays.binarySearch(codes, "C"));
    }
}
