package kz.amixady.boarbin.user.web.dto;

import jakarta.validation.constraints.NotNull;
import kz.amixady.boarbin.user.domain.Role;

public record ChangeUserRoleRequest(
        @NotNull
        Role role
) {
}