// expect: does not compile
// message: invalid method reference
// message: unexpected instance method concat(String) found in unbound lookup
import java.util.function.Function;

public class Trap05 {
    public static void main(String[] args) {
        Function<String, String> addSuffix = String::concat;
        System.out.println(addSuffix.apply("KB"));
    }
}
