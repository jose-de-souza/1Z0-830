// objective: Working with Streams and Lambda Expressions
// key: A, C, E
// expect: output
// > true false true false true
import java.util.Comparator;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public class Q48 {
    public static void main(String[] args) {
        Function<Integer, Integer> twice = n -> n * 2;
        Function<Integer, Integer> plus = n -> n + 3;
        Predicate<String> empty = String::isEmpty;
        boolean a = twice.andThen(plus).apply(5) == 13;
        boolean b = twice.compose(plus).apply(5) == 13;
        boolean c = empty.negate().and(text -> text.length() < 3).test("ab");
        boolean d = BinaryOperator.minBy(Comparator.<Integer>naturalOrder()).apply(4, 2) == 4;
        boolean e = UnaryOperator.<Integer>identity().andThen(twice).apply(4) == 8;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
