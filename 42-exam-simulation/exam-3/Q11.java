// objective: Working with Streams and Lambda Expressions
// key: A, C
// expect: output
// > true false true false false
import java.util.Optional;

public class Q11 {
    public static void main(String[] args) {
        String missing = null;
        boolean a = Optional.ofNullable(missing).isEmpty();
        boolean b = Optional.of("x").map(text -> missing).isPresent();
        boolean c = Optional.<String>empty().orElseGet(() -> "d").equals("d");
        boolean d = Optional.of("x").filter(String::isEmpty).isPresent();
        boolean e = Optional.of("a").flatMap(text -> Optional.<String>empty()).isPresent();
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
