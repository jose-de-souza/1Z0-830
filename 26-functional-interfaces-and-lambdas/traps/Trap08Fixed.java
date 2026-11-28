// expect: output
// > 600
import java.util.function.Function;

public class Trap08Fixed {
    public static void main(String[] args) {
        Function<Integer, Integer> addTax = cents -> cents + 200;
        Function<Integer, Integer> halve = cents -> cents / 2;
        System.out.println(addTax.andThen(halve).apply(1000));
    }
}
