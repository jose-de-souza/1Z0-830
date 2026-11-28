// expect: output
// > [8, 14, 16]
import java.util.List;

public class Q03 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(7, 2, 9, 2, 4, 7, 1, 8);
        System.out.println(numbers.stream()
                .filter(number -> number > 1)
                .distinct()
                .sorted()
                .skip(1)
                .limit(3)
                .map(number -> number * 2)
                .toList());
    }
}
