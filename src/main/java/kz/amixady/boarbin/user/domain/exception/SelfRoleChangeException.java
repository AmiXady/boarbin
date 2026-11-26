package kz.amixady.boarbin.user.domain.exception;

public class SelfRoleChangeException extends RuntimeException {

    public SelfRoleChangeException(Long userId) {
        super("Cannot change role of the current user: " + userId);
    }
}
