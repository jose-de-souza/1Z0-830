// expect: output
// > false true true 6
import java.util.function.Predicate;

public class Q10 {
    static int calls = 0;

    static Predicate<Integer> counting(Predicate<Integer> inner) {
        return number -> {
            calls++;
            return inner.test(number);
        };
    }

    public static void main(String[] args) {
        Predicate<Integer> positive = counting(n -> n > 0);
        Predicate<Integer> small = counting(n -> n < 10);
        Predicate<Integer> even = counting(n -> n % 2 == 0);
        boolean first = positive.and(small).and(even).test(-4);
        boolean second = positive.or(small).or(even).test(-4);
        boolean third = positive.and(small).or(even).test(12);
        System.out.println(first + " " + second + " " + third + " " + calls);
    }
}
