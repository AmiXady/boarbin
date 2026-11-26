package kz.amixady.boarbin.user.service;

import kz.amixady.boarbin.common.security.AuthenticatedUser;
import kz.amixady.boarbin.user.domain.User;
import kz.amixady.boarbin.user.domain.exception.SelfRoleChangeException;
import kz.amixady.boarbin.user.domain.exception.UserNotFoundException;
import kz.amixady.boarbin.user.repository.UserRepository;
import kz.amixady.boarbin.user.web.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository repository;

    @Transactional
    public UserResponse promoteToAdmin(Long targetUserId, AuthenticatedUser actor) {
        assertDifferentUser(actor.id(), targetUserId);

        User user = repository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException(targetUserId));

        if (!user.isAdmin()) {
            user.promoteToAdmin();
        }

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getRole()
        );
    }

    private void assertDifferentUser(Long actorUserId, Long targetUserId) {
        if (actorUserId != null && actorUserId.equals(targetUserId)) {
            throw new SelfRoleChangeException(targetUserId);
        }
    }
}
