// expect: output
// > orders
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public class Trap07Fixed {
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.METHOD, ElementType.TYPE})
    @interface Audit {
        String value();
    }

    @Audit("orders")
    static class Orders {
    }

    public static void main(String[] args) {
        System.out.println(Orders.class.getAnnotation(Audit.class).value());
    }
}
