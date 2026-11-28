import java.util.function.BooleanSupplier;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.ToIntFunction;

/** Uses the interfaces that work on int, long and double without boxing. */
public class PrimitiveShapes {
    public static void main(String[] args) {
        IntSupplier stock = () -> 12;
        BooleanSupplier open = () -> true;
        IntPredicate even = number -> number % 2 == 0;
        IntUnaryOperator tenPercentOff = cents -> cents * 90 / 100;
        IntBinaryOperator sum = (first, second) -> first + second;
        IntFunction<String> label = number -> "#" + number;
        ToIntFunction<String> length = text -> text.length();
        IntToDoubleFunction half = number -> number / 2.0;
        DoubleUnaryOperator withTax = price -> price * 1.2;
        ObjIntConsumer<String> show = (sku, quantity) -> System.out.println(sku + " x " + quantity);

        System.out.println(stock.getAsInt() + " " + open.getAsBoolean() + " " + even.test(7) + " "
                + tenPercentOff.applyAsInt(1000) + " " + sum.applyAsInt(3, 4));
        System.out.println(label.apply(5) + " " + length.applyAsInt("kb-21") + " " + half.applyAsDouble(5) + " "
                + withTax.applyAsDouble(10));
        show.accept("KB-21", 2);
        System.out.println(tenPercentOff.andThen(cents -> cents + 1).applyAsInt(1000) + " "
                + even.negate().test(7));
    }
}
