package kz.amixady.boarbin.folder.domain.exception;

public class DuplicateFolderNameException extends RuntimeException {

    public DuplicateFolderNameException(String name) {
        super("Folder already exists: " + name);
    }
}
