package kz.amixady.boarbin.folder.domain.exception;

public class FolderLimitExceededException extends RuntimeException {

    public FolderLimitExceededException(int maxFolders) {
        super("Maximum folder limit exceeded: " + maxFolders);
    }
}
