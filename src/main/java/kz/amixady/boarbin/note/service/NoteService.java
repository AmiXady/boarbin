package kz.amixady.boarbin.note.service;

import kz.amixady.boarbin.common.lock.ResourceLock;
import kz.amixady.boarbin.common.lock.ResourceLockType;
import kz.amixady.boarbin.folder.port.FolderOwnershipPort;
import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.exception.NoteLimitExceededException;
import kz.amixady.boarbin.note.domain.exception.NoteNotFoundException;
import kz.amixady.boarbin.slug.api.SlugAllocator;
import kz.amixady.boarbin.note.mapper.NoteMapper;
import kz.amixady.boarbin.note.repository.NoteRepository;
import kz.amixady.boarbin.note.web.dto.AssignNoteFolderRequest;
import kz.amixady.boarbin.note.web.dto.CreateNoteRequest;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import kz.amixady.boarbin.note.web.dto.UpdateNoteRequest;
import kz.amixady.boarbin.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NoteService {
    public static final int MAX_NOTES_PER_USER = 1000;

    private final NoteRepository repository;
    private final NoteMapper mapper;
    private final NotePolicy policy;
    private final SlugAllocator slugAllocator;
    private final FolderOwnershipPort folderOwnershipPort;
    private final ResourceLock resourceLock;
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

    @Transactional
    public NoteResponse create(CreateNoteRequest request, Long authorId) {
        Objects.requireNonNull(authorId, "Author ID must not be null");

        resourceLock.lock(ResourceLockType.NOTE, authorId);
        assertNoteLimitNotExceeded(authorId);

        folderOwnershipPort.assertFolderOwnedByUser(
                request.folderId(),
                authorId
        );

        String slug = slugAllocator.allocate();
        Instant now = clock.instant();

        Note note = Note.createAuthored(
                slug,
                authorId,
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
    public NoteResponse update(String slug, Long authorId, UpdateNoteRequest request) {
        Instant now = clock.instant();
        Note note = findBySlug(slug);
        policy.assertCanEdit(note, authorId, now);
        note.update(request.title(), request.content(), request.syntax(), request.tags(), now);
        return mapper.toResponse(note);
    }

    @Transactional
    public void archive(String slug, Long authorId) {
        Instant now = clock.instant();
        Note note = findBySlug(slug);
        policy.assertCanArchive(note, authorId, now);
        note.archive(now);
    }

    @Transactional
    public void unarchive(String slug, Long authorId) {
        Note note = findBySlug(slug);
        policy.assertCanUnarchive(note, authorId);
        note.unarchive(clock.instant());
    }

    @Transactional
    public void delete(String slug, AuthenticatedUser user) {
        Note note = findBySlug(slug);
        policy.assertCanDelete(note, user);
        repository.delete(note);
    }

    @Transactional
    public NoteResponse assignFolder(String slug, Long authorId, AssignNoteFolderRequest request) {
        Instant now = clock.instant();
        Note note = findBySlug(slug);
        Long folderId = request.folderId();

        policy.assertCanEdit(note, authorId, now);
        folderOwnershipPort.assertFolderOwnedByUser(folderId, authorId);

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

    private void assertNoteLimitNotExceeded(Long authorId) {
        if (repository.countByAuthorId(authorId) >= MAX_NOTES_PER_USER) {
            throw new NoteLimitExceededException(MAX_NOTES_PER_USER);
        }
    }
}