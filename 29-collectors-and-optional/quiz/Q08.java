// expect: output
// > a c d xxCD
import java.util.Optional;

public class Q08 {
    static String make(String label) {
        System.out.print(label + " ");
        return label.toUpperCase();
    }

    public static void main(String[] args) {
        Optional<String> full = Optional.of("x");
        Optional<String> empty = Optional.empty();
        String a = full.orElse(make("a"));
        String b = full.orElseGet(() -> make("b"));
        String c = empty.orElse(make("c"));
        String d = empty.orElseGet(() -> make("d"));
        System.out.println(a + b + c + d);
    }
}
