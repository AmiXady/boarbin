package kz.amixady.boarbin.folder.domain.exception;

import kz.amixady.boarbin.folder.domain.FolderName;

public class DuplicateFolderNameException extends RuntimeException {

    public DuplicateFolderNameException(FolderName name) {
        super("Folder already exists: " + name.value());
    }
}
