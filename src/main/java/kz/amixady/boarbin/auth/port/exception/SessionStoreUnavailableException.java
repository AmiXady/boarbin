package kz.amixady.boarbin.auth.port.exception;

public class SessionStoreUnavailableException extends RuntimeException {
    public SessionStoreUnavailableException(Throwable cause) {
        super("Revoked session store is unavailable", cause);
    }
}