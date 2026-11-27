package kz.amixady.boarbin.security;

import kz.amixady.boarbin.user.domain.Role;

public record AuthenticatedUser(
        Long id,
        String email,
        Role role
) {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}