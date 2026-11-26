package kz.amixady.boarbin.note.domain.exception;

public class NoteNotFoundException extends RuntimeException {
    public NoteNotFoundException(String slug) {
        super("Note not found or no longer available: " + slug);
    }
}
