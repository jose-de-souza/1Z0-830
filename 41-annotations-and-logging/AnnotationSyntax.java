import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Arrays;

public class AnnotationSyntax {
    enum Risk { LOW, HIGH }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.TYPE, ElementType.METHOD})
    @interface Audit {
        String value();

        int level() default 1;

        String[] tags() default {};

        Risk risk() default Risk.LOW;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Slow {
    }

    @Audit("orders")
    static class Orders {
        @Audit(value = "cancel", level = 3, tags = {"money", "mail"}, risk = Risk.HIGH)
        void cancel() {
        }

        @Slow
        @Audit(value = "export", tags = "files")
        void export() {
        }

        void list() {
        }
    }

    static String describe(Audit audit) {
        return audit.value() + " level=" + audit.level() + " tags=" + Arrays.toString(audit.tags()) + " risk="
                + audit.risk();
    }

    public static void main(String[] args) throws NoSuchMethodException {
        System.out.println(describe(Orders.class.getAnnotation(Audit.class)));
        System.out.println(describe(Orders.class.getDeclaredMethod("cancel").getAnnotation(Audit.class)));
        System.out.println(describe(Orders.class.getDeclaredMethod("export").getAnnotation(Audit.class)));
        System.out.println(Orders.class.getDeclaredMethod("export").isAnnotationPresent(Slow.class) + " "
                + Orders.class.getDeclaredMethod("list").isAnnotationPresent(Audit.class) + " "
                + Orders.class.getDeclaredMethod("list").getAnnotation(Audit.class));
    }
}
