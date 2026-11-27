package kz.amixady.boarbin.user.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import kz.amixady.boarbin.security.AuthenticatedUser;
import kz.amixady.boarbin.security.CurrentUser;
import kz.amixady.boarbin.user.service.AdminUserService;
import kz.amixady.boarbin.user.web.dto.ChangeUserRoleRequest;
import kz.amixady.boarbin.user.web.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Validated
public class AdminUserController {

    private final AdminUserService adminUserService;

    @PatchMapping("/{userId}/role")
    public UserResponse changeRole(
            @PathVariable @Positive Long userId,
            @Valid @RequestBody ChangeUserRoleRequest request,
            @CurrentUser AuthenticatedUser actor
    ) {
        return adminUserService.changeRole(
                userId,
                actor.id(),
                request.role()
        );
    }
}
