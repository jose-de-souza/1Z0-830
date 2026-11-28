// expect: output
// > [2, 4] [5, 6, 1, 8] [2, 4, 6, 8] 2
import java.util.List;

public class Q04 {
    public static void main(String[] args) {
        List<Integer> numbers = List.of(2, 4, 5, 6, 1, 8);
        System.out.println(numbers.stream().takeWhile(number -> number % 2 == 0).toList() + " "
                + numbers.stream().dropWhile(number -> number % 2 == 0).toList() + " "
                + numbers.stream().filter(number -> number % 2 == 0).toList() + " "
                + numbers.stream().dropWhile(number -> number > 9).takeWhile(number -> number < 5).count());
    }
}
