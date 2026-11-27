package kz.amixady.boarbin.note.domain.exception;

public class NoteAccessDeniedException extends RuntimeException {

    private NoteAccessDeniedException(String message) {
        super(message);
    }

    public static NoteAccessDeniedException forNote(String slug) {
        return new NoteAccessDeniedException(
                "Access denied to note: " + slug
        );
    }

    public static NoteAccessDeniedException anonymousFolderAssignment() {
        return new NoteAccessDeniedException(
                "Anonymous note cannot be assigned to a folder"
        );
    }

    public static NoteAccessDeniedException anonymousTagAssignment() {
        return new NoteAccessDeniedException(
                "Anonymous note cannot have tags"
        );
    }
}