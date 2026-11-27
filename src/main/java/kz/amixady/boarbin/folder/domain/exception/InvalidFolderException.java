package kz.amixady.boarbin.folder.domain.exception;

public class InvalidFolderException extends RuntimeException {

    private InvalidFolderException(String message) {
        super(message);
    }

    public static InvalidFolderException blankName() {
        return new InvalidFolderException(
                "Folder name must not be blank"
        );
    }

    public static InvalidFolderException nameTooLong(int maxLength) {
        return new InvalidFolderException(
                "Folder name must not exceed " + maxLength + " characters"
        );
    }
}