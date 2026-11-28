// expect: output
// > 2
import java.util.ArrayList;
import java.util.List;

public class Trap01Fixed {
    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(1, 2));
        List<? extends Number> numbers = integers;
        System.out.println(numbers.size());
    }
}
