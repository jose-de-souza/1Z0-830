// expect: output
// > orders 2
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class Trap06Fixed {
    @Retention(RetentionPolicy.RUNTIME)
    @interface Audit {
        String value();

        int level() default 1;
    }

    @Audit(value = "orders", level = 2)
    static class Orders {
    }

    public static void main(String[] args) {
        Audit audit = Orders.class.getAnnotation(Audit.class);
        System.out.println(audit.value() + " " + audit.level());
    }
}
