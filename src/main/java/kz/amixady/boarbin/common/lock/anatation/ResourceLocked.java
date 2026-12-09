package kz.amixady.boarbin.common.lock.anatation;

import kz.amixady.boarbin.common.lock.ResourceLockType;

import java.lang.annotation.*;

/**
 * Acquires a transaction-scoped PostgreSQL advisory lock
 * before executing the annotated method.
 * <p>
 * Serializes concurrent operations with the same resource
 * type and key, including across application instances.
 * <p>
 * Requires an active transaction with READ_COMMITTED isolation.
 * The lock is automatically released on commit or rollback.
 * <p>
 * The method must be invoked through a Spring AOP proxy.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ResourceLocked {

    /**
     * Resource type defining the lock namespace.
     */
    ResourceLockType type();

    /**
     * SpEL expression resolving to a non-null user ID.
     * Example: "#userId"
     */
    String key();
}