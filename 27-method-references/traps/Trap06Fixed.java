// expect: output
// > 5
import java.util.function.Supplier;

public class Trap06Fixed {
    public static void main(String[] args) {
        Supplier<Integer> length = "KB-21"::length;
        System.out.println(length.get());
    }
}
