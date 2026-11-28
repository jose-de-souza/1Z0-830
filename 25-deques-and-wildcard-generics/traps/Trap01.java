// expect: does not compile
// message: incompatible types: List<Integer> cannot be converted to List<Number>
import java.util.ArrayList;
import java.util.List;

public class Trap01 {
    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(1, 2));
        List<Number> numbers = integers;
        System.out.println(numbers.size());
    }
}
