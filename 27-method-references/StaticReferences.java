import java.util.ArrayList;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.Supplier;

/** Refers to static methods: the arguments of the interface method become the arguments of the call. */
public class StaticReferences {
    static int priceWithTax(int cents) {
        return cents * 120 / 100;
    }

    public static void main(String[] args) {
        Function<String, Integer> parseLambda = text -> Integer.parseInt(text);
        Function<String, Integer> parse = Integer::parseInt;
        BinaryOperator<Integer> max = Math::max;
        IntBinaryOperator sum = Integer::sum;
        Function<Integer, Integer> tax = StaticReferences::priceWithTax;
        Supplier<List<String>> empty = List::of;
        System.out.println(parseLambda.apply("42") + " " + parse.apply("42") + " " + max.apply(3, 8) + " "
                + sum.applyAsInt(3, 8) + " " + tax.apply(1000) + " " + empty.get());

        List<String> quantities = new ArrayList<>(List.of("3", "12", "7"));
        List<Integer> numbers = new ArrayList<>();
        for (String quantity : quantities) {
            numbers.add(parse.apply(quantity));
        }
        numbers.sort(Integer::compare);
        System.out.println(numbers);
    }
}
