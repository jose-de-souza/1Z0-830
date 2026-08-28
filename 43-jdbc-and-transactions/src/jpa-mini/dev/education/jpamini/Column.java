package dev.education.jpamini;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.RECORD_COMPONENT)
public @interface Column {
    String name() default "";

    String columnDefinition() default "";

    int length() default 255;

    boolean nullable() default false;

    boolean unique() default false;
}