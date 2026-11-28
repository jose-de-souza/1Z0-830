// expect: does not compile
// message: local variables referenced from a lambda expression must be final or effectively final
import java.util.function.IntSupplier;

public class Trap01 {
    public static void main(String[] args) {
        int discount = 10;
        IntSupplier price = () -> 1000 - discount;
        discount = 20;
        System.out.println(price.getAsInt());
    }
}
