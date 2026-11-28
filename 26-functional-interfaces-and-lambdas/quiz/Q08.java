// expect: output
// > baba 8 10 4
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.UnaryOperator;

public class Q08 {
    public static void main(String[] args) {
        BiFunction<String, Integer, Integer> lengthTimes = (text, times) -> text.length() * times;
        BinaryOperator<String> join = (left, right) -> right + left;
        UnaryOperator<String> twice = text -> text + text;
        String joined = join.andThen(twice).apply("a", "b");
        System.out.println(joined + " " + lengthTimes.apply(joined, 2) + " "
                + lengthTimes.andThen(number -> number + 1).apply("abc", 3) + " "
                + twice.andThen(twice).apply("x").length());
    }
}
