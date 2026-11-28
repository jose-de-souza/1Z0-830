// expect: output
// > 42
import java.util.function.Function;

public class Trap01Fixed {
    public static void main(String[] args) {
        Function<Integer, String> text = number -> number.toString();
        System.out.println(text.apply(42));
    }
}
