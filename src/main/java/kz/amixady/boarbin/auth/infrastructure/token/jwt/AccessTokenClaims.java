package kz.amixady.boarbin.auth.infrastructure.token.jwt;

import kz.amixady.boarbin.user.domain.Role;

public record AccessTokenClaims(
        Long userId,
        String email,
        Role role
) {
}