// expect: output
// > 980
import java.util.function.IntSupplier;

public class Trap01Fixed {
    public static void main(String[] args) {
        int discount = 10;
        int finalDiscount = discount + 10;
        IntSupplier price = () -> 1000 - finalDiscount;
        System.out.println(price.getAsInt());
    }
}
