// objective: Working with Streams and Lambda Expressions
// key: A
// expect: output
// > [1, 3, 9, 27] [1, 2] [5, 1, 6] 3
import java.util.List;
import java.util.stream.Stream;

public class Q06 {
    public static void main(String[] args) {
        List<Integer> powers = Stream.iterate(1, n -> n < 40, n -> n * 3).toList();
        List<Integer> taken = Stream.of(1, 2, 5, 1, 6).takeWhile(n -> n < 5).toList();
        List<Integer> dropped = Stream.of(1, 2, 5, 1, 6).dropWhile(n -> n < 5).toList();
        long count = Stream.generate(() -> "x").limit(3).count();
        System.out.println(powers + " " + taken + " " + dropped + " " + count);
    }
}
