package kz.amixady.boarbin.folder.port;

/**
 * Port for verifying that a folder exists and belongs to the given user
 * before assigning notes to it across module boundaries.
 */
public interface FolderOwnershipPort {

    /**
     * Checks whether the folder with the given ID exists and is owned by {@code userId};
     * throws a domain exception otherwise.
     */
    void assertFolderOwnedByUser(Long folderId, Long userId);
}
