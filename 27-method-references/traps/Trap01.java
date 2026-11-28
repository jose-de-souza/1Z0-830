// expect: does not compile
// message: invalid method reference
// message: reference to toString is ambiguous
import java.util.function.Function;

public class Trap01 {
    public static void main(String[] args) {
        Function<Integer, String> text = Integer::toString;
        System.out.println(text.apply(42));
    }
}
