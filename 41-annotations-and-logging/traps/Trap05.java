// expect: does not compile
// message: annotation @Audit is missing a default value for the element 'value'
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class Trap05 {
    @Retention(RetentionPolicy.RUNTIME)
    @interface Audit {
        String value();

        int level() default 1;
    }

    @Audit(level = 2)
    static class Orders {
    }

    public static void main(String[] args) {
        System.out.println(Orders.class.getAnnotation(Audit.class).level());
    }
}
