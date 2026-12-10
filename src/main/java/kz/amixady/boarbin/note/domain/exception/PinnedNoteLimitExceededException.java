package kz.amixady.boarbin.note.domain.exception;

public class PinnedNoteLimitExceededException extends RuntimeException {

    public PinnedNoteLimitExceededException(int maxPinnedNotes) {
        super("Maximum pinned note limit exceeded: " + maxPinnedNotes);
    }
}