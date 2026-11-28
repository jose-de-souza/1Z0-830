// expect: output
// > 11 3 12 <a> *a*
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class Q10 {
    static String mark(String text) {
        return "<" + text + ">";
    }

    String mark(String text, String symbol) {
        return symbol + text + symbol;
    }

    public static void main(String[] args) {
        Function<String, Integer> one = Integer::parseInt;
        BiFunction<String, Integer, Integer> two = Integer::parseInt;
        BinaryOperator<Integer> three = Integer::sum;
        UnaryOperator<String> four = Q10::mark;
        BinaryOperator<String> five = new Q10()::mark;
        System.out.println(one.apply("11") + " " + two.apply("11", 2) + " " + three.apply(one.apply("11"), 1) + " "
                + four.apply("a") + " " + five.apply("a", "*"));
    }
}
