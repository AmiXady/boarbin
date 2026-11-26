package kz.amixady.boarbin.auth.infrastructure;

import kz.amixady.boarbin.auth.infrastructure.token.jwt.AccessTokenClaims;
import kz.amixady.boarbin.user.domain.User;

public interface AccessTokenProvider {
    String generate(User user);

    AccessTokenClaims parseAndValidate(String token);
}