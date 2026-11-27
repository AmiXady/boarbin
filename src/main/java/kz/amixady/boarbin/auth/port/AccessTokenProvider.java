package kz.amixady.boarbin.auth.port;

import kz.amixady.boarbin.auth.port.model.AccessTokenClaims;
import kz.amixady.boarbin.user.domain.User;

public interface AccessTokenProvider {
    String generate(User user, Long sessionId);

    AccessTokenClaims parseAndValidate(String token);
}