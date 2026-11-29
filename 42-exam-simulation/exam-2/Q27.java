// objective: Working with Streams and Lambda Expressions
// key: A, D
// expect: does not compile
// message: 3 errors
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Q27 {
    public static void main(String[] args) {
        BiFunction<Integer, Integer, Integer> a = (x, y) -> x + y;
        Function<String, Integer> b = s -> { s.length(); };
        Supplier<String> c = () -> "x".length();
        Runnable d = () -> "x".length();
        Predicate<String> e = s -> s.length();
        d.run();
        System.out.println(a.apply(1, 2));
    }
}
