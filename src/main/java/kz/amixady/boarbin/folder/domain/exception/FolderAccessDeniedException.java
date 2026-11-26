package kz.amixady.boarbin.folder.domain.exception;

public class FolderAccessDeniedException extends RuntimeException {

    public FolderAccessDeniedException(Long folderId) {
        super("Access denied to folder: " + folderId);
    }
}
