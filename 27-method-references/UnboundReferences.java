import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/** Refers to an instance method without saying on which object: the first argument becomes the object. */
public class UnboundReferences {
    record Order(String id, int quantity) {
        boolean atLeast(int minimum) {
            return quantity >= minimum;
        }
    }

    public static void main(String[] args) {
        Function<String, Integer> lengthLambda = text -> text.length();
        Function<String, Integer> length = String::length;
        UnaryOperator<String> upper = String::toUpperCase;
        Predicate<String> empty = String::isEmpty;
        System.out.println(lengthLambda.apply("kb-21") + " " + length.apply("kb-21") + " " + upper.apply("kb-21")
                + " " + empty.test(""));

        BiFunction<String, String, Boolean> startsLambda = (text, prefix) -> text.startsWith(prefix);
        BiPredicate<String, String> starts = String::startsWith;
        BiFunction<String, String, Integer> compare = String::compareTo;
        BiFunction<String, Integer, Character> charAt = String::charAt;
        System.out.println(startsLambda.apply("kb-21", "kb") + " " + starts.test("kb-21", "ms") + " "
                + compare.apply("a", "c") + " " + charAt.apply("kb-21", 3));

        Function<Order, String> id = Order::id;
        BiPredicate<Order, Integer> atLeast = Order::atLeast;
        Order order = new Order("O-1", 4);
        System.out.println(id.apply(order) + " " + atLeast.test(order, 3) + " " + atLeast.test(order, 5));

        List<String> codes = new ArrayList<>(List.of("kb", "MS", "Cb"));
        codes.replaceAll(String::toLowerCase);
        codes.sort(String::compareTo);
        System.out.println(codes);
    }
}
