package kz.amixady.boarbin.auth.port.model;

import kz.amixady.boarbin.user.domain.Role;

public record AccessTokenClaims(
        Long userId,
        Long sessionId,
        String email,
        Role role
) {
}