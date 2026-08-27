import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

/** Assigns a lambda to a Predicate and sends input through its test method. */
public class LambdasExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        Predicate<String> isLong = text -> text.length() >= 4;
        Predicate<String> startsWithJ = text -> text.startsWith("J");
        UnaryOperator<String> normalize = String::trim;
        ToIntFunction<String> length = String::length;
        BiFunction<String, Integer, String> repeat = String::repeat;
        BinaryOperator<Integer> add = Integer::sum;
        IntPredicate isEven = value -> value % 2 == 0;
        Supplier<String> label = () -> "Java";
        Consumer<String> print = System.out::println;

        String value = normalize.apply(" Java ");
        print.accept("matches=" + isLong.and(startsWithJ).test(value));
        print.accept("length=" + length.applyAsInt(value));
        print.accept("repeat=" + repeat.apply(label.get(), 2));
        print.accept("sum-even=" + isEven.test(add.apply(2, 4)));
    }
}