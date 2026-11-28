// expect: output
// > [2, 4, 6] 10 4812 [11, 12]
import java.util.List;
import java.util.stream.IntStream;

public class Q07 {
    public static void main(String[] args) {
        List<Integer> numbers = IntStream.rangeClosed(1, 12).boxed().toList();
        StringBuilder ordered = new StringBuilder();
        numbers.parallelStream().filter(number -> number % 4 == 0).forEachOrdered(ordered::append);
        System.out.println(numbers.parallelStream().map(number -> number * 2).limit(3).toList() + " "
                + numbers.parallelStream().filter(number -> number > 9).findFirst().get() + " " + ordered + " "
                + numbers.parallelStream().skip(10).toList());
    }
}
