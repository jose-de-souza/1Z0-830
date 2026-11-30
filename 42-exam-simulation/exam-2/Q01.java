// objective: Working with Streams and Lambda Expressions
// key: C
// expect: output
// > 10 3 false 4.0 [1, 3]
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q01 {
    public static void main(String[] args) {
        int sum = IntStream.range(1, 5).sum();
        long odd = IntStream.rangeClosed(1, 5).filter(n -> n % 2 == 1).count();
        OptionalDouble average = IntStream.empty().average();
        double total = Stream.of("a", "bbb").mapToInt(String::length).asDoubleStream().sum();
        List<Integer> boxed = IntStream.of(3, 1).boxed().sorted().toList();
        System.out.println(sum + " " + odd + " " + average.isPresent() + " " + total + " " + boxed);
    }
}
