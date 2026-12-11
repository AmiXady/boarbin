package kz.amixady.boarbin.note.service;

import kz.amixady.boarbin.common.lock.ResourceLockType;
import kz.amixady.boarbin.common.lock.anatation.ResourceLocked;
import kz.amixady.boarbin.common.retry.anotation.TransactionalRetry;
import kz.amixady.boarbin.folder.port.FolderOwnershipPort;
import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.exception.NoteLimitExceededException;
import kz.amixady.boarbin.note.domain.exception.NoteNotFoundException;
import kz.amixady.boarbin.note.domain.exception.PinnedNoteLimitExceededException;
import kz.amixady.boarbin.note.mapper.NoteMapper;
import kz.amixady.boarbin.note.repository.NoteRepository;
import kz.amixady.boarbin.note.web.dto.AssignNoteFolderRequest;
import kz.amixady.boarbin.note.web.dto.CreateNoteRequest;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import kz.amixady.boarbin.note.web.dto.UpdateNoteRequest;
import kz.amixady.boarbin.security.AuthenticatedUser;
import kz.amixady.boarbin.slug.api.SlugAllocator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NoteService {

    public static final int MAX_NOTES_PER_USER = 1000;
    public static final int MAX_PINNED_NOTES_PER_USER = 5;

    private final NoteRepository repository;
    private final NoteMapper mapper;
    private final NotePolicy policy;
    private final SlugAllocator slugAllocator;
    private final FolderOwnershipPort folderOwnershipPort;
    private final Clock clock;

    @Transactional
    public NoteResponse create(CreateNoteRequest request) {
        policy.assertCanCreateAnonymous(
                request.folderId(),
                request.hasTags()
        );

        String slug = slugAllocator.allocate();
        Instant now = clock.instant();

        Note note = Note.createAnonymous(
                slug,
                request.title(),
                request.content(),
                request.syntax(),
                request.ttlSeconds(),
                request.maxViews(),
                request.burnAfterRead(),
                now
        );

        return mapper.toResponse(repository.save(note));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @ResourceLocked(type = ResourceLockType.NOTE, key = "#userId")
    public NoteResponse create(CreateNoteRequest request, Long userId) {
        assertNoteLimitNotExceeded(userId);

        folderOwnershipPort.assertFolderOwnedByUser(
                request.folderId(),
                userId
        );

        String slug = slugAllocator.allocate();
        Instant now = clock.instant();

        Note note = Note.createAuthored(
                slug,
                userId,
                request.title(),
                request.content(),
                request.syntax(),
                request.folderId(),
                request.tags(),
                request.ttlSeconds(),
                request.maxViews(),
                request.burnAfterRead(),
                now
        );

        return mapper.toResponse(repository.save(note));
    }

    @Transactional
    public NoteResponse open(String slug) {
        Instant now = clock.instant();

        Note note = repository.findAvailableUnlimitedBySlug(slug, now)
                .or(() -> repository.consumeViewBySlug(slug, now))
                .orElseThrow(() -> new NoteNotFoundException(slug));

        return mapper.toResponse(note);
    }

    @Transactional
    public NoteResponse update(
            String slug,
            Long userId,
            UpdateNoteRequest request
    ) {
        Instant now = clock.instant();
        Note note = findBySlug(slug);

        policy.assertCanEdit(note, userId, now);

        note.update(
                request.title(),
                request.content(),
                request.syntax(),
                request.tags(),
                now
        );

        return mapper.toResponse(note);
    }

    @Transactional
    public void archive(String slug, Long userId) {
        Instant now = clock.instant();
        Note note = findBySlug(slug);

        policy.assertCanArchive(note, userId, now);

        note.archive(now);
    }

    @Transactional
    public void unarchive(String slug, Long userId) {
        Note note = findBySlug(slug);

        policy.assertCanUnarchive(note, userId);

        note.unarchive(clock.instant());
    }

    @Transactional
    public void delete(String slug, AuthenticatedUser user) {
        Note note = findBySlug(slug);

        policy.assertCanDelete(note, user);

        repository.delete(note);
    }


    @TransactionalRetry
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void pin(String slug, Long userId) {
        Note note = findBySlug(slug);
        Instant now = clock.instant();

        policy.assertCanPin(note, userId, now);
        if (note.isPinned()) {
            return;
        }

        if (repository.countByUserIdAndPinnedAtIsNotNull(userId) >= MAX_PINNED_NOTES_PER_USER) {
            throw new PinnedNoteLimitExceededException(MAX_PINNED_NOTES_PER_USER);
        }



        note.pin(now);
    }

    @Transactional
    public void unpin(String slug, Long userId) {
        Note note = findBySlug(slug);
        policy.assertCanUnpin(note, userId);
        note.unpin();
    }

    @Transactional
    public NoteResponse assignFolder(
            String slug,
            Long userId,
            AssignNoteFolderRequest request
    ) {
        Instant now = clock.instant();
        Note note = findBySlug(slug);
        Long folderId = request.folderId();

        policy.assertCanEdit(note, userId, now);
        folderOwnershipPort.assertFolderOwnedByUser(folderId, userId);

        if (folderId != null) {
            note.assignFolder(folderId, now);
        } else {
            note.removeFromFolder(now);
        }

        return mapper.toResponse(note);
    }

    private Note findBySlug(String slug) {
        return repository.findBySlug(slug)
                .orElseThrow(() -> new NoteNotFoundException(slug));
    }

    private void assertNoteLimitNotExceeded(Long userId) {
        if (repository.countByUserId(userId) >= MAX_NOTES_PER_USER) {
            throw new NoteLimitExceededException(MAX_NOTES_PER_USER);
        }
    }
}