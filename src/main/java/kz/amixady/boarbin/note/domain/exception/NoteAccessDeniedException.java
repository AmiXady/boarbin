package kz.amixady.boarbin.note.domain.exception;

public class NoteAccessDeniedException extends RuntimeException {

    public NoteAccessDeniedException(String slug) {
        super("Access denied to note: " + slug);
    }

    private NoteAccessDeniedException(String message, boolean raw) {
        super(message);
    }

    public static NoteAccessDeniedException anonymousFolderAssignment() {
        return new NoteAccessDeniedException("Anonymous note cannot be assigned to a folder", true);
    }
}
