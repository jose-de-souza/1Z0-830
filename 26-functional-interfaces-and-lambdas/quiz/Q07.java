// expect: does not compile
// message: IntSupplier d = () -> 2.5;
// message: IntPredicate e = i -> i;
// message: Supplier<int> f = () -> 1;
// message: 3 errors
import java.util.function.BooleanSupplier;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class Q07 {
    public static void main(String[] args) {
        IntFunction<String> a = i -> "x" + i;
        ToIntFunction<String> b = s -> s.length();
        IntUnaryOperator c = i -> i * 2;
        IntSupplier d = () -> 2.5;
        IntPredicate e = i -> i;
        Supplier<int> f = () -> 1;
        BooleanSupplier g = () -> true;
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
