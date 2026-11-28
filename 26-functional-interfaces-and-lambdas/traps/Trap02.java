// expect: does not compile
// message: variable sku is already defined in method main(String[])
import java.util.function.Function;

public class Trap02 {
    public static void main(String[] args) {
        String sku = "kb-21";
        Function<String, String> upper = sku -> sku.toUpperCase();
        System.out.println(upper.apply(sku));
    }
}
