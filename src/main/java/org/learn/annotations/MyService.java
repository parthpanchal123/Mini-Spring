package org.learn.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation used to define a class as a MiniSpring managed bean.
 */
@Retention(value = RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface MyService {
    /**
     * Defines the lifecycle scope of the bean (singleton or prototype).
     */
    String scope() default "singleton";
}
