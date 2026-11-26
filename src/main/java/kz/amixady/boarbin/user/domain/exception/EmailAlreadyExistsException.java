package kz.amixady.boarbin.user.domain.exception;

import kz.amixady.boarbin.user.domain.EmailAddress;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(EmailAddress email) {
        super("Email is already registered: " + email);
    }
}
