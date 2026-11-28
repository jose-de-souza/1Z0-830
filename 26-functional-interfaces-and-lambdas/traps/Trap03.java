// expect: does not compile
// message: not a statement
import java.util.function.Function;

public class Trap03 {
    public static void main(String[] args) {
        Function<Integer, Integer> doubled = number -> { number * 2; };
        System.out.println(doubled.apply(21));
    }
}
