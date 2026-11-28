// expect: output
// > true false false true true
import java.util.List;
import java.util.function.BinaryOperator;

public class Q06 {
    static boolean same(List<Integer> numbers, int identity, BinaryOperator<Integer> operator) {
        int sequential = numbers.stream().reduce(identity, operator);
        int parallel = numbers.parallelStream().reduce(identity, operator);
        return sequential == parallel;
    }

    public static void main(String[] args) {
        List<Integer> numbers = List.of(1, 2, 3, 4);
        System.out.println(same(numbers, 0, Integer::sum) + " " + same(numbers, 1, Integer::sum) + " "
                + same(numbers, 0, (left, right) -> left - right) + " "
                + same(numbers, 1, (left, right) -> left * right) + " "
                + same(numbers, Integer.MIN_VALUE, Integer::max));
    }
}
