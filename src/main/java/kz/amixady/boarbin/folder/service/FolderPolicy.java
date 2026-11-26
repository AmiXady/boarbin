package kz.amixady.boarbin.folder.service;

import kz.amixady.boarbin.common.security.AuthenticatedUser;
import kz.amixady.boarbin.folder.domain.Folder;
import kz.amixady.boarbin.folder.domain.exception.FolderAccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class FolderPolicy {

    public void assertOwnedBy(Folder folder, Long userId) {
        if (userId == null || !folder.isOwnedBy(userId)) {
            throw new FolderAccessDeniedException(folder.getId());
        }
    }

    public void assertCanRename(Folder folder, Long userId) {
        assertOwnedBy(folder, userId);
    }

    public void assertCanDelete(Folder folder, AuthenticatedUser user) {
        if (user == null) {
            throw new FolderAccessDeniedException(folder.getId());
        }
        if (!user.isAdmin() && !folder.isOwnedBy(user.id())) {
            throw new FolderAccessDeniedException(folder.getId());
        }
    }
}