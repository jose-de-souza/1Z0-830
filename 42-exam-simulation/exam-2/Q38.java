// objective: Working with Streams and Lambda Expressions
// key: E
// expect: output
// > [c-b] 31
import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q38 {
    public static void main(String[] args) {
        String text = Stream.of("b,a", "d", "c,a")
                .flatMap(part -> Arrays.stream(part.split(",")))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(1)
                .limit(2)
                .collect(Collectors.joining("-", "[", "]"));
        int sum = Stream.iterate(1, n -> n * 2).limit(5).reduce(0, Integer::sum);
        System.out.println(text + " " + sum);
    }
}
