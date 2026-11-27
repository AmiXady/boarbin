package kz.amixady.boarbin.note.service;

import kz.amixady.boarbin.folder.port.FolderOwnershipPort;
import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.exception.NoteNotFoundException;
import kz.amixady.boarbin.note.domain.exception.SlugGenerationException;
import kz.amixady.boarbin.note.port.SlugGenerator;
import kz.amixady.boarbin.note.mapper.NoteMapper;
import kz.amixady.boarbin.note.repository.NoteRepository;
import kz.amixady.boarbin.note.web.dto.AssignNoteFolderRequest;
import kz.amixady.boarbin.note.web.dto.CreateNoteRequest;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import kz.amixady.boarbin.note.web.dto.UpdateNoteRequest;
import kz.amixady.boarbin.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class NoteService {

    private static final int MAX_RETRIES = 3;

    private final NoteRepository repository;
    private final NoteMapper mapper;
    private final SlugGenerator slugGenerator;
    private final NotePolicy policy;
    private final FolderOwnershipPort folderOwnershipPort;
    private final Clock clock;

    public NoteResponse create(CreateNoteRequest request) {
        policy.assertCanCreateAnonymous(request.folderId(), request.hasTags());
        Instant now = clock.instant();

        Note note = saveWithRetry(slug -> Note.createAnonymous(
                slug,
                request.title(),
                request.content(),
                request.syntax(),
                request.ttlSeconds(),
                request.maxViews(),
                request.burnAfterRead(),
                now
        ));
        return mapper.toResponse(note);
    }

    public NoteResponse create(CreateNoteRequest request, Long authorId) {
        Objects.requireNonNull(authorId, "Author ID must not be null");
        folderOwnershipPort.assertFolderOwnedByUser(request.folderId(), authorId);
        Instant now = clock.instant();

        Note note = saveWithRetry(slug -> Note.createAuthored(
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
        ));
        return mapper.toResponse(note);
    }

    @Transactional
    public NoteResponse open(String slug) {
        Instant now = clock.instant();
        Note note = findBySlug(slug);
        policy.assertAvailable(note, now);
        note.decrementViews();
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

    private Note saveWithRetry(Function<String, Note> noteFactory) {
        DataIntegrityViolationException lastException = null;

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            Note note = noteFactory.apply(slugGenerator.generate());
            try {
                return repository.saveAndFlush(note);
            } catch (DataIntegrityViolationException ex) {
                lastException = ex;
            }
        }

        throw SlugGenerationException.exhaustedAttempts(MAX_RETRIES, lastException);
    }

    private Note findBySlug(String slug) {
        return repository.findBySlug(slug)
                .orElseThrow(() -> new NoteNotFoundException(slug));
    }
}