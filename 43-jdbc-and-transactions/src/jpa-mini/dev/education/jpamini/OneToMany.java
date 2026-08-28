package dev.education.jpamini;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.RECORD_COMPONENT)
public @interface OneToMany {
    Class<?> targetEntity();

    String mappedBy();

    CascadeType[] cascade() default {};

    boolean orphanRemoval() default false;

    FetchType fetch() default FetchType.LAZY;
}