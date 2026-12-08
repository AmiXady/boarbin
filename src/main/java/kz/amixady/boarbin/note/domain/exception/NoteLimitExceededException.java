package kz.amixady.boarbin.note.domain.exception;

public class NoteLimitExceededException extends RuntimeException {

    public NoteLimitExceededException(int maxNotes) {
        super("Maximum note limit exceeded: " + maxNotes);
    }
}