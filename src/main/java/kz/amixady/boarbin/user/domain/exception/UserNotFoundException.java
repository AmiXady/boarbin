package kz.amixady.boarbin.user.domain.exception;

import kz.amixady.boarbin.user.domain.EmailAddress;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(EmailAddress email) {
        super("User not found with email: " + email);
    }
    public UserNotFoundException(Long userId) {
        super("User not found: " + userId);
    }
}

