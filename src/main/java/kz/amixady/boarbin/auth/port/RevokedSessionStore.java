package kz.amixady.boarbin.auth.port;

import java.time.Duration;

public interface RevokedSessionStore {

    void revoke(Long sessionId, Duration ttl);

    boolean isRevoked(Long sessionId);
}