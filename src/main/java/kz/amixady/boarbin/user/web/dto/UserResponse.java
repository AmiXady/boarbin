package kz.amixady.boarbin.user.web.dto;

import kz.amixady.boarbin.user.domain.EmailAddress;
import kz.amixady.boarbin.user.domain.Role;

public record UserResponse(
        Long id,
        EmailAddress email,
        String username,
        Role role
) {
}
