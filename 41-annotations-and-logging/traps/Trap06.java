// expect: does not compile
// message: annotation values must be of the form 'name=value'
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class Trap06 {
    @Retention(RetentionPolicy.RUNTIME)
    @interface Audit {
        String value();

        int level() default 1;
    }

    @Audit("orders", level = 2)
    static class Orders {
    }

    public static void main(String[] args) {
        System.out.println(Orders.class.getAnnotation(Audit.class).level());
    }
}
