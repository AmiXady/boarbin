package kz.amixady.boarbin.note.domain.exception;

public class InvalidNoteException extends RuntimeException {

    private InvalidNoteException(String message) {
        super(message);
    }

    public static InvalidNoteException tooManyTags(int maxTags) {
        return new InvalidNoteException(
                "Maximum " + maxTags + " tags are allowed"
        );
    }

    public static InvalidNoteException blankTag() {
        return new InvalidNoteException(
                "Tag must not be blank"
        );
    }

    public static InvalidNoteException tagTooLong(int maxLength) {
        return new InvalidNoteException(
                "Tag must not exceed " + maxLength + " characters"
        );
    }
}