// objective: Working with Streams and Lambda Expressions
// key: A, D
// expect: does not compile
// message: 3 errors
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Q09 {
    public static void main(String[] args) {
        BiFunction<String, String, Integer> a = String::compareTo;
        BiFunction<String, String, Integer> b = String::length;
        Predicate<String> c = String::length;
        Function<String, Integer> d = Integer::parseInt;
        Supplier<String> e = String::toUpperCase;
        System.out.println(a.apply("a", "b") + d.apply("4"));
    }
}
