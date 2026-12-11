package kz.amixady.boarbin.common.retry.aspect;

import kz.amixady.boarbin.common.retry.anotation.TransactionalRetry;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.sql.SQLException;

@Slf4j
@Aspect
@Component
@Order(50)
public class TransactionalRetryAspect {

    private static final String SERIALIZATION_FAILURE = "40001";

    @Around("@annotation(transactionalRetry)")
    public Object retry(
            ProceedingJoinPoint joinPoint,
            TransactionalRetry transactionalRetry
    ) throws Throwable {

        int maxAttempts = transactionalRetry.maxAttempts();

        if (maxAttempts < 1) {
            throw new IllegalArgumentException("Max attempts must be positive");
        }

        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Transactional retry requires no active transaction");
        }

        for (int attempt = 1; ; attempt++) {
            try {
                return joinPoint.proceed();

            } catch (Throwable ex) {
                if (!isSerializationFailure(ex) || attempt >= maxAttempts) {
                    throw ex;
                }

                log.warn(
                        "Serialization failure: method={}, attempt={}/{}",
                        joinPoint.getSignature().toShortString(),
                        attempt,
                        maxAttempts
                );
            }
        }
    }

    private static boolean isSerializationFailure(Throwable ex) {
        Throwable cause = ex;

        while (cause != null) {
            if (cause instanceof SQLException sqlException
                    && SERIALIZATION_FAILURE.equals(sqlException.getSQLState())) {
                return true;
            }

            cause = cause.getCause();
        }

        return false;
    }
}