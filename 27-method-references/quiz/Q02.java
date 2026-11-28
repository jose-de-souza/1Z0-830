// expect: does not compile
// message: Supplier<Integer> b = String::length;
// message: Function<String, String> d = String::concat;
// message: Function<Integer, String> e = Integer::toString;
// message: 3 errors
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q02 {
    public static void main(String[] args) {
        Function<String, Integer> a = String::length;
        Supplier<Integer> b = String::length;
        BiFunction<String, String, Boolean> c = String::equals;
        Function<String, String> d = String::concat;
        Function<Integer, String> e = Integer::toString;
        Supplier<List<String>> f = ArrayList::new;
        System.out.println("" + a + b + c + d + e + f);
    }
}
