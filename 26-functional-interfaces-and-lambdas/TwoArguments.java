import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;

/** Uses the interfaces with two parameters and the operators. */
public class TwoArguments {
    public static void main(String[] args) {
        BiFunction<String, Integer, String> repeat = (text, times) -> text.repeat(times);
        BiPredicate<String, Integer> longerThan = (text, limit) -> text.length() > limit;
        BiConsumer<String, Integer> show = (sku, quantity) -> System.out.println(sku + " x " + quantity);
        System.out.println(repeat.apply("ab", 3) + " " + longerThan.test("kb-21", 4));
        show.accept("KB-21", 2);

        UnaryOperator<String> shout = text -> text.toUpperCase() + "!";
        BinaryOperator<Integer> larger = (first, second) -> first >= second ? first : second;
        System.out.println(shout.apply("sale") + " " + larger.apply(3, 8) + " "
                + BinaryOperator.minBy(Integer::compare).apply(3, 8));

        Map<String, Integer> stock = new HashMap<>(Map.of("KB-21", 10));
        stock.merge("KB-21", 5, larger);
        stock.forEach(show);
        stock.replaceAll((sku, quantity) -> quantity * 2);
        System.out.println(stock + " " + repeat.andThen(text -> text.length()).apply("ab", 3));
    }
}
