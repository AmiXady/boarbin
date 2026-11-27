package kz.amixady.boarbin.note.domain;

import kz.amixady.boarbin.note.domain.exception.InvalidNoteException;

import java.util.Locale;

public record NoteTag(String value) {

    public static final int MAX_LENGTH = 50;

    public NoteTag {
        value = normalize(value);
        validate(value);
    }

    private static String normalize(String value) {
        return value == null ? null : value.strip().toLowerCase(Locale.ROOT);
    }

    private static void validate(String value) {
        if (value == null || value.isBlank()) {
            throw InvalidNoteException.blankTag();
        }
        if (value.length() > MAX_LENGTH) {
            throw InvalidNoteException.tagTooLong(MAX_LENGTH);
        }
    }
}