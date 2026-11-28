// expect: output
// > 1
import java.util.stream.Stream;

public class Trap03 {
    public static void main(String[] args) {
        int[] quantities = {8, 3, 5};
        System.out.println(Stream.of(quantities).count());
    }
}
