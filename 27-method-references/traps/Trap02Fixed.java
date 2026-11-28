// expect: output
// > 5
import java.util.function.ToIntFunction;

public class Trap02Fixed {
    public static void main(String[] args) {
        ToIntFunction<String> length = String::length;
        System.out.println(length.applyAsInt("kb-21"));
    }
}
