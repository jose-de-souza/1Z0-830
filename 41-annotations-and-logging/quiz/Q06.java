// expect: does not compile
// message: annotation values must be of the form 'name=value'
// message: annotation @Audit is missing a default value for the element 'value'
// message: incompatible types: String cannot be converted to int
// message: 4 errors
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class Q06 {
    @Retention(RetentionPolicy.RUNTIME)
    @interface Audit {
        String value();

        int level() default 1;

        String[] tags() default {};
    }

    @Audit("a")
    static class One {
    }

    @Audit(value = "b", level = 2)
    static class Two {
    }

    @Audit("c", level = 2)
    static class Three {
    }

    @Audit(level = 2)
    static class Four {
    }

    @Audit(value = "e", tags = "x")
    static class Five {
    }

    @Audit(value = "f", level = "2")
    static class Six {
    }

    public static void main(String[] args) {
        System.out.println(One.class.getAnnotation(Audit.class).value());
    }
}
