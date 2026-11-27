package kz.amixady.boarbin.folder.domain;

import kz.amixady.boarbin.folder.domain.exception.InvalidFolderException;

public record FolderName(String value) {

    public static final int MAX_LENGTH = 64;

    public FolderName {
        value = normalize(value);
        validate(value);
    }

    private static String normalize(String value) {
        return value == null ? null : value.strip();
    }

    private static void validate(String value) {
        if (value == null || value.isBlank()) {
            throw InvalidFolderException.blankName();
        }

        if (value.length() > MAX_LENGTH) {
            throw InvalidFolderException.nameTooLong(MAX_LENGTH);
        }
    }
}