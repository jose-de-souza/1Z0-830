// expect: output
// > [x, y, c] [x, y, c] [a, b, z]
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Q04 {
    public static void main(String[] args) {
        String[] array = {"a", "b", "c"};
        List<String> backed = Arrays.asList(array);
        List<String> copy = new ArrayList<>(backed);
        array[0] = "x";
        backed.set(1, "y");
        copy.set(2, "z");
        System.out.println(Arrays.toString(array) + " " + backed + " " + copy);
    }
}
