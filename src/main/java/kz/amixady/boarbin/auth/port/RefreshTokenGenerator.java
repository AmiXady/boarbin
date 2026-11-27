package kz.amixady.boarbin.auth.port;

import kz.amixady.boarbin.auth.domain.RawRefreshToken;
import kz.amixady.boarbin.auth.port.model.GeneratedRefreshToken;

public interface RefreshTokenGenerator {

    GeneratedRefreshToken generate();

    String hash(RawRefreshToken token);
}
