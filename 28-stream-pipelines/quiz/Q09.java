// expect: does not compile
// message: Stream<int> b = Stream.of(1, 2);
// message: IntStream c = Stream.of(1, 2);
// message: int e = Stream.of(1).count();
// message: 3 errors
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class Q09 {
    public static void main(String[] args) {
        Stream<String> a = List.of("x").stream();
        Stream<int> b = Stream.of(1, 2);
        IntStream c = Stream.of(1, 2);
        long d = Stream.of(1).count();
        int e = Stream.of(1).count();
        Stream<Integer> f = IntStream.range(0, 2).boxed();
        List<Integer> g = Stream.of(1).toList();
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
