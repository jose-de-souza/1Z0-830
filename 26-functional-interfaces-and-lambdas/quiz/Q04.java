// expect: output
// > 18 14 7 true true true
import java.util.function.Function;
import java.util.function.Predicate;

public class Q04 {
    public static void main(String[] args) {
        Function<Integer, Integer> plusTwo = n -> n + 2;
        Function<Integer, Integer> timesThree = n -> n * 3;
        Predicate<Integer> even = n -> n % 2 == 0;
        Predicate<Integer> big = n -> n > 10;
        System.out.println(plusTwo.andThen(timesThree).apply(4) + " " + plusTwo.compose(timesThree).apply(4) + " "
                + plusTwo.andThen(plusTwo).compose(timesThree).apply(1) + " " + even.and(big.negate()).test(8) + " "
                + even.or(big).negate().test(7) + " " + even.negate().and(big).or(even).test(4));
    }
}
