package kz.amixady.boarbin.user.service;

import kz.amixady.boarbin.user.domain.Role;
import kz.amixady.boarbin.user.domain.User;
import kz.amixady.boarbin.user.domain.exception.SelfRoleChangeException;
import kz.amixady.boarbin.user.domain.exception.UserNotFoundException;
import kz.amixady.boarbin.user.repository.UserRepository;
import kz.amixady.boarbin.user.web.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository repository;

    @Transactional
    public UserResponse changeRole(
            Long targetUserId,
            Long actorUserId,
            Role newRole
    ) {
        if (Objects.equals(actorUserId, targetUserId)) {
            throw new SelfRoleChangeException(targetUserId);
        }

        User user = repository.findById(targetUserId)
                .orElseThrow(() -> new UserNotFoundException(targetUserId));

        user.changeRole(newRole);

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getRole()
        );
    }
}