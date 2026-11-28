// expect: output
// > KB-21
import java.util.function.Function;

public class Trap02Fixed {
    public static void main(String[] args) {
        String sku = "kb-21";
        Function<String, String> upper = text -> text.toUpperCase();
        System.out.println(upper.apply(sku));
    }
}
