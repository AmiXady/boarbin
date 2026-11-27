package kz.amixady.boarbin.auth.infrastructure.redis;

import kz.amixady.boarbin.auth.port.RevokedSessionStore;
import kz.amixady.boarbin.auth.port.exception.SessionStoreUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Objects;

@Repository
@RequiredArgsConstructor
public class RedisRevokedSessionStore implements RevokedSessionStore {

    private static final String KEY_PREFIX = "auth:revoked:session:";
    private static final String REVOKED_VALUE = "1";

    private final StringRedisTemplate redisTemplate;

    @Override
    public void revoke(Long sessionId, Duration ttl) {
        validateTtl(ttl);
        String key = buildKey(sessionId);

        try {
            redisTemplate.opsForValue().set(key, REVOKED_VALUE, ttl);
        } catch (DataAccessException ex) {
            throw new SessionStoreUnavailableException(ex);
        }
    }

    @Override
    public boolean isRevoked(Long sessionId) {
        String key = buildKey(sessionId);

        try {
            return Objects.requireNonNull(
                    redisTemplate.hasKey(key),
                    "Unexpected null response from Redis"
            );
        } catch (DataAccessException ex) {
            throw new SessionStoreUnavailableException(ex);
        }
    }

    private String buildKey(Long sessionId) {
        return KEY_PREFIX + Objects.requireNonNull(sessionId, "Session ID must not be null");
    }

    private void validateTtl(Duration ttl) {
        Objects.requireNonNull(ttl, "TTL must not be null");

        if (ttl.isNegative() || ttl.isZero()) {
            throw new IllegalArgumentException("TTL must be positive");
        }
    }
}