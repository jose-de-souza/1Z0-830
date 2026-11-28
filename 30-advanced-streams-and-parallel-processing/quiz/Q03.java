// expect: does not compile
// message: Stream<String> b = IntStream.range(0, 2).map(i -> "x" + i);
// message: IntStream e = DoubleStream.of(1.5).map(x -> x * 2);
// message: Stream<Integer> f = IntStream.range(0, 2);
// message: 3 errors
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class Q03 {
    public static void main(String[] args) {
        IntStream a = Stream.of("a", "bb").mapToInt(String::length);
        Stream<String> b = IntStream.range(0, 2).map(i -> "x" + i);
        Stream<String> c = IntStream.range(0, 2).mapToObj(i -> "x" + i);
        DoubleStream d = IntStream.range(0, 2).asDoubleStream();
        IntStream e = DoubleStream.of(1.5).map(x -> x * 2);
        Stream<Integer> f = IntStream.range(0, 2);
        LongStream g = IntStream.range(0, 2).mapToLong(i -> i);
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
