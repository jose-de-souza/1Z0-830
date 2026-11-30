// expect: output
// > sold wrapped: quantity 0
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class Q15 {
    public static void checkout(int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity " + quantity);
        }
        System.out.print("sold ");
    }

    public static void main(String[] args) throws Exception {
        Method method = Q15.class.getMethod("checkout", int.class);
        try {
            method.invoke(null, 2);
            method.invoke(null, 0);
            System.out.print("done ");
        } catch (IllegalArgumentException exception) {
            System.out.println("refused: " + exception.getMessage());
        } catch (InvocationTargetException exception) {
            System.out.println("wrapped: " + exception.getCause().getMessage());
        }
    }
}
