package kz.amixady.boarbin.folder.service;

import kz.amixady.boarbin.common.lock.ResourceLockType;
import kz.amixady.boarbin.common.lock.anatation.ResourceLocked;
import kz.amixady.boarbin.folder.domain.FolderName;
import kz.amixady.boarbin.security.AuthenticatedUser;
import kz.amixady.boarbin.folder.domain.Folder;
import kz.amixady.boarbin.folder.domain.exception.DuplicateFolderNameException;
import kz.amixady.boarbin.folder.domain.exception.FolderLimitExceededException;
import kz.amixady.boarbin.folder.domain.exception.FolderNotFoundException;
import kz.amixady.boarbin.folder.mapper.FolderMapper;
import kz.amixady.boarbin.folder.repository.FolderRepository;
import kz.amixady.boarbin.folder.web.dto.CreateFolderRequest;
import kz.amixady.boarbin.folder.web.dto.FolderResponse;
import kz.amixady.boarbin.folder.web.dto.RenameFolderRequest;
import kz.amixady.boarbin.note.port.NoteFolderPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FolderService {
    public static final int MAX_FOLDERS_PER_USER = 50;

    private final FolderRepository repository;
    private final FolderMapper mapper;
    private final FolderPolicy policy;
    private final NoteFolderPort noteFolderPort;
    private final Clock clock;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @ResourceLocked(type = ResourceLockType.FOLDER, key = "#userId")
    public FolderResponse create(Long userId, CreateFolderRequest request) {
        FolderName folderName = new FolderName(request.name());

        if (repository.countByUserId(userId) >= MAX_FOLDERS_PER_USER) {
            throw new FolderLimitExceededException(MAX_FOLDERS_PER_USER);
        }

        if (repository.existsByUserIdAndName(userId, folderName)) {
            throw new DuplicateFolderNameException(folderName);
        }

        Instant now = clock.instant();
        Folder folder = Folder.create(userId, folderName, now);
        return mapper.toResponse(repository.save(folder));
    }

    @Transactional
    @ResourceLocked(type = ResourceLockType.FOLDER, key = "#userId")
    public FolderResponse rename(Long id, Long userId, RenameFolderRequest request) {
        FolderName name = new FolderName(request.name());

        Folder folder = getFolder(id);
        policy.assertCanRename(folder, userId);

        if (folder.hasName(name)) {
            return mapper.toResponse(folder);
        }

        if (repository.existsByUserIdAndName(userId, name)) {
            throw new DuplicateFolderNameException(name);
        }

        folder.rename(name, clock.instant());
        return mapper.toResponse(folder);
    }

    @Transactional(readOnly = true)
    public List<FolderResponse> getMyFolders(Long userId) {
        List<Folder> folders = repository.findAllByUserIdOrderByCreatedAtDescIdDesc(userId);
        return mapper.toResponses(folders);
    }

    @Transactional
    public void delete(Long id, AuthenticatedUser user) {
        Folder folder = getFolder(id);
        policy.assertCanDelete(folder, user);

        noteFolderPort.detachFolder(id);
        repository.delete(folder);
    }

    private Folder getFolder(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new FolderNotFoundException(id));
    }
}