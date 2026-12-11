package kz.amixady.boarbin.common.retry.anotation;

import java.lang.annotation.*;

@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface TransactionalRetry {
    int maxAttempts() default 3;
}
