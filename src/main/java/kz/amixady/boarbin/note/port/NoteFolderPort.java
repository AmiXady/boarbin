package kz.amixady.boarbin.note.port;

/**
 * Port exposed by the note module to detach notes when a folder is deleted.
 */
public interface NoteFolderPort {

    /**
     * Unlinks all notes assigned to the given folder so they remain without a folder.
     *
     * @param folderId identifier of the deleted folder
     */
    void detachFolder(Long folderId);


}
