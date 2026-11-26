package kz.amixady.boarbin.auth.infrastructure;

import kz.amixady.boarbin.auth.infrastructure.token.refresh.GeneratedRefreshToken;

public interface RefreshTokenGenerator {

    GeneratedRefreshToken generate();

    String hash(String rawToken);
}
