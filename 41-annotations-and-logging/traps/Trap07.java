// expect: does not compile
// message: annotation interface not applicable to this kind of declaration
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public class Trap07 {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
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
