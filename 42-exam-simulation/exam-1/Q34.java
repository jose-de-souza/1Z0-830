// objective: Working with Streams and Lambda Expressions
// key: E
// expect: output
// > 9 {false=[1, 2, 3, 4, 5], true=[]} -1.0
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q34 {
    public static void main(String[] args) {
        int lengths = Stream.of("kb", "mouse", "hd").reduce(0, (sum, word) -> sum + word.length(), Integer::sum);
        Map<Boolean, List<Integer>> parts = IntStream.rangeClosed(1, 5).boxed()
                .collect(Collectors.partitioningBy(number -> number > 5));
        double average = IntStream.of().average().orElse(-1);
        System.out.println(lengths + " " + parts + " " + average);
    }
}
