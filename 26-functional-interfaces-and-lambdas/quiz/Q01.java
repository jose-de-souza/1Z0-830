// expect: does not compile
// message: Predicate<String> c = s -> { s.isEmpty(); };
// message: Predicate<String> d = (s, t) -> s.isEmpty();
// message: Predicate<String> e = s -> s.length();
// message: 3 errors
import java.util.function.Predicate;

public class Q01 {
    public static void main(String[] args) {
        Predicate<String> a = s -> s.isEmpty();
        Predicate<String> b = (String s) -> { return s.isEmpty(); };
        Predicate<String> c = s -> { s.isEmpty(); };
        Predicate<String> d = (s, t) -> s.isEmpty();
        Predicate<String> e = s -> s.length();
        Predicate<String> f = (var s) -> s.isEmpty();
        System.out.println("" + a + b + c + d + e + f);
    }
}
