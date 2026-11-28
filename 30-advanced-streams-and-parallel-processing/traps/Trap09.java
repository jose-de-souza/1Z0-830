// expect: does not compile
// message: method collect in interface IntStream cannot be applied to given types
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Trap09 {
    public static void main(String[] args) {
        List<Integer> numbers = IntStream.range(0, 3).collect(Collectors.toList());
        System.out.println(numbers);
    }
}
