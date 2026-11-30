// objective: Working with Streams and Lambda Expressions
// key: B
// expect: output
// > A12:2
import java.util.stream.Stream;

public class Q37 {
    public static void main(String[] args) {
        Stream<Integer> stream = Stream.of(3, 1, 2, 1)
                .distinct()
                .sorted()
                .peek(System.out::print);
        System.out.print("A");
        long count = stream.limit(2).count();
        System.out.println(":" + count);
    }
}
