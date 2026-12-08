package kz.amixady.boarbin.common.lock;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;


@Component
@RequiredArgsConstructor
public class PostgresResourceLock implements ResourceLock {
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void lock(ResourceLockType type, Long userId) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(userId);

        long key = generateKey(type, userId);

        jdbcTemplate.query(
                "SELECT pg_advisory_xact_lock(?)",
                rs -> {
                },
                key
        );
    }

    private long generateKey(ResourceLockType type, Long userId) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        return Math.addExact(
                Math.multiplyExact(userId, 256L),
                type.getCode()
        );
    }
}
