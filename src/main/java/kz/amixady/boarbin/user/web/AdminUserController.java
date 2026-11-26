package kz.amixady.boarbin.user.web;

import jakarta.validation.constraints.Positive;
import kz.amixady.boarbin.common.security.AuthenticatedUser;
import kz.amixady.boarbin.common.security.CurrentUser;
import kz.amixady.boarbin.user.service.AdminUserService;
import kz.amixady.boarbin.user.web.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Validated
public class AdminUserController {

    private final AdminUserService adminUserService;

    @PatchMapping("/{userId}/role/promote")
    public UserResponse promoteToAdmin(
            @PathVariable @Positive Long userId,
            @CurrentUser AuthenticatedUser user
    ) {
        return adminUserService.promoteToAdmin(userId, user);
    }
}
