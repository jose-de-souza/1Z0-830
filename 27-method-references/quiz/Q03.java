// expect: output
// > 3 3 4
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class Q03 {
    public static void main(String[] args) {
        List<String> items = new ArrayList<>(List.of("a"));
        Supplier<Integer> byReference = items::size;
        List<String> current = items;
        Supplier<Integer> byLambda = () -> current.size();
        items.add("b");
        items = new ArrayList<>(List.of("x", "y", "z", "w"));
        current.add("c");
        System.out.println(byReference.get() + " " + byLambda.get() + " " + items.size());
    }
}
