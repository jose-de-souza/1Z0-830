// expect: output
// > 2 -1 1 false 21
import java.util.function.BiFunction;
import java.util.function.BiPredicate;

public class Q04 {
    public static void main(String[] args) {
        BiFunction<String, String, Integer> a = String::indexOf;
        BiFunction<String, String, Integer> b = String::compareTo;
        BiPredicate<String, String> c = String::contains;
        BiFunction<String, Integer, String> d = String::substring;
        System.out.println(a.apply("order", "d") + " " + a.apply("d", "order") + " " + b.apply("b", "a") + " "
                + c.test("kb", "kb-21") + " " + d.apply("kb-21", 3));
    }
}
