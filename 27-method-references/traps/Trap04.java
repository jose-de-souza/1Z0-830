// expect: output
// > 2
import java.util.function.Supplier;

public class Trap04 {
    public static void main(String[] args) {
        String code = "KB";
        Supplier<Integer> length = code::length;
        code = "KB-21-BLACK";
        System.out.println(length.get());
    }
}
