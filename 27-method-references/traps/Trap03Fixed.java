// expect: output
// > the lambda was created
// > 0
import java.util.function.Supplier;

public class Trap03Fixed {
    public static void main(String[] args) {
        String missing = null;
        Supplier<Integer> length = () -> missing == null ? 0 : missing.length();
        System.out.println("the lambda was created");
        System.out.println(length.get());
    }
}
