// expect: does not compile
// message: invalid method reference
// message: unexpected instance method length() found in unbound lookup
import java.util.function.Supplier;

public class Trap06 {
    public static void main(String[] args) {
        Supplier<Integer> length = String::length;
        System.out.println(length.get());
    }
}
