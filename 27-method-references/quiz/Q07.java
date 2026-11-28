// expect: throws java.lang.NullPointerException
// > one
import java.util.function.Supplier;

public class Q07 {
    public static void main(String[] args) {
        String text = null;
        Supplier<Integer> lambda = () -> text.length();
        System.out.println("one");
        Supplier<Integer> reference = text::length;
        System.out.println("two");
        System.out.println(lambda.get());
    }
}
