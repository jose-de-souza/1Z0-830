// expect: output
// > 3
import java.util.ArrayList;
import java.util.List;

public class Trap03Fixed {
    public static void main(String[] args) {
        List<? super Integer> numbers = new ArrayList<Number>(List.of(3));
        Object first = numbers.get(0);
        System.out.println(first);
    }
}
