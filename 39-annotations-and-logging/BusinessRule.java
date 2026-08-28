import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Runtime rule metadata that may be repeated on a method. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@Repeatable(BusinessRules.class)
public @interface BusinessRule {
    String value();

    RuleSeverity severity() default RuleSeverity.INFO;
}