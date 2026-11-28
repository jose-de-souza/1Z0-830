// expect: does not compile
// message: IntSupplier second = () -> local + sold;
// message: IntSupplier third = () -> ++local;
// message: 2 errors
import java.util.function.IntSupplier;

public class Q05 {
    private int sold = 0;

    IntSupplier seller() {
        int local = 0;
        IntSupplier first = () -> ++sold;
        IntSupplier second = () -> local + sold;
        IntSupplier third = () -> ++local;
        return () -> first.getAsInt() + second.getAsInt() + third.getAsInt();
    }

    public static void main(String[] args) {
        System.out.println(new Q05().seller().getAsInt());
    }
}
