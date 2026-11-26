package kz.amixady.boarbin.folder.port;

import kz.amixady.boarbin.folder.domain.Folder;
import kz.amixady.boarbin.folder.domain.exception.FolderNotFoundException;
import kz.amixady.boarbin.folder.repository.FolderRepository;
import kz.amixady.boarbin.folder.service.FolderPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class FolderOwnershipPortImpl implements FolderOwnershipPort {

    private final FolderRepository repository;
    private final FolderPolicy policy;

    @Override
    @Transactional(readOnly = true)
    public void assertFolderOwnedByUser(Long folderId, Long userId) {
        if (folderId == null) {
            return;
        }
        Folder folder = repository.findById(folderId)
                .orElseThrow(() -> new FolderNotFoundException(folderId));
        policy.assertOwnedBy(folder, userId);
    }
}
