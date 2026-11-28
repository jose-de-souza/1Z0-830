// expect: output
// > 11
import java.util.function.Supplier;

public class Trap04Fixed {
    public static void main(String[] args) {
        String code = "KB";
        code = "KB-21-BLACK";
        Supplier<Integer> length = code::length;
        System.out.println(length.get());
    }
}
