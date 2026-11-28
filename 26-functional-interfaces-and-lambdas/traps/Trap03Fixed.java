// expect: output
// > 42
import java.util.function.Function;

public class Trap03Fixed {
    public static void main(String[] args) {
        Function<Integer, Integer> doubled = number -> { return number * 2; };
        System.out.println(doubled.apply(21));
    }
}
