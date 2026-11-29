import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public class MetaAnnotations {
    @Retention(RetentionPolicy.SOURCE)
    @interface Draft {
    }

    // No @Retention: the default is CLASS. In the class file, not visible to reflection.
    @interface Reviewed {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Released {
    }

    @Inherited
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface Component {
        String value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(Roles.class)
    @interface Role {
        String value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Roles {
        Role[] value();
    }

    @Draft
    @Reviewed
    @Released
    @Component("base")
    static class Base {
    }

    @Role("admin")
    @Role("auditor")
    static class Child extends Base {
    }

    public static void main(String[] args) {
        System.out.println(Base.class.isAnnotationPresent(Draft.class) + " " + Base.class.isAnnotationPresent(Reviewed.class)
                + " " + Base.class.isAnnotationPresent(Released.class));

        System.out.println(Child.class.getAnnotation(Component.class).value() + " "
                + Child.class.isAnnotationPresent(Released.class));

        for (Role role : Child.class.getAnnotationsByType(Role.class)) {
            System.out.println("role " + role.value());
        }
        System.out.println(Child.class.isAnnotationPresent(Role.class) + " " + Child.class.isAnnotationPresent(Roles.class));
    }
}
