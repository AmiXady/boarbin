package kz.amixady.boarbin.common.lock.aspect;


import kz.amixady.boarbin.common.lock.ResourceLock;
import kz.amixady.boarbin.common.lock.ResourceLockType;
import kz.amixady.boarbin.common.lock.anatation.ResourceLocked;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;


@Aspect
@Component
@Order(200)
@Slf4j
@RequiredArgsConstructor
public class ResourceLockAspect {

    private final ResourceLock resourceLock;
    private final ExpressionParser parser = new SpelExpressionParser();

    @Before("@annotation(resourceLocked)")
    public void acquireLock(
            JoinPoint joinPoint,
            ResourceLocked resourceLocked
    ) {
        Long key = extractKey(joinPoint, resourceLocked.key());
        resourceLock.lock(resourceLocked.type(), key);
        log.debug("Resource lock acquired: type={}, key={}", resourceLocked.type(), key);
    }

    private Long extractKey(JoinPoint joinPoint, String expression) {
        MethodSignature signature =
                (MethodSignature) joinPoint.getSignature();

        String[] names = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        if (names == null) {
            throw new IllegalStateException("Parameter names are unavailable");
        }

        StandardEvaluationContext context = new StandardEvaluationContext();

        for (int i = 0; i < names.length; i++) {
            context.setVariable(names[i], args[i]);
        }

        return parser.parseExpression(expression)
                .getValue(context, Long.class);
    }
}
