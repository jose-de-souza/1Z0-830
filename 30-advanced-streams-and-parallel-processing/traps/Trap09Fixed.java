// expect: output
// > [0, 1, 2]
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Trap09Fixed {
    public static void main(String[] args) {
        List<Integer> numbers = IntStream.range(0, 3).boxed().collect(Collectors.toList());
        System.out.println(numbers);
    }
}
