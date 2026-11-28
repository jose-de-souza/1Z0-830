// expect: output
// > 8 KB-21 xba pq
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q01 {
    public static void main(String[] args) {
        Function<String, Integer> a = Integer::valueOf;
        Supplier<String> b = "kb-21"::toUpperCase;
        Function<String, String> c = String::trim;
        Function<String, StringBuilder> d = StringBuilder::new;
        BiFunction<String, String, String> e = String::concat;
        System.out.println(a.apply("7") + 1 + " " + b.get() + " " + c.apply(" x ") + d.apply("ab").reverse() + " "
                + e.apply("p", "q"));
    }
}
