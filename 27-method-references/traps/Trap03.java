// expect: throws java.lang.NullPointerException
import java.util.function.Supplier;

public class Trap03 {
    public static void main(String[] args) {
        String missing = null;
        Supplier<Integer> length = missing::length;
        System.out.println("the reference was created");
        System.out.println(length.get());
    }
}
