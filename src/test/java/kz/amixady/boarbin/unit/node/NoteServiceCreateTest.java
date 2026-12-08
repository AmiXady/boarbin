package kz.amixady.boarbin.unit.node;

import kz.amixady.boarbin.common.lock.ResourceLock;
import kz.amixady.boarbin.common.lock.ResourceLockType;
import kz.amixady.boarbin.folder.port.FolderOwnershipPort;
import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.exception.NoteAccessDeniedException;
import kz.amixady.boarbin.note.domain.exception.NoteLimitExceededException;
import kz.amixady.boarbin.note.mapper.NoteMapper;
import kz.amixady.boarbin.note.repository.NoteRepository;
import kz.amixady.boarbin.note.service.NotePolicy;
import kz.amixady.boarbin.note.service.NoteService;
import kz.amixady.boarbin.note.web.dto.CreateNoteRequest;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import kz.amixady.boarbin.slug.api.SlugAllocator;
import kz.amixady.boarbin.slug.domain.exception.SlugPoolExhaustedException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NoteServiceCreateTest {

    private static final Long AUTHOR_ID = 1L;
    private static final Long FOLDER_ID = 10L;
    private static final String SLUG = "abc123def456xyz7";

    private static final Instant NOW =
            Instant.parse("2026-12-08T10:00:00Z");

    @Mock
    private NoteRepository repository;

    @Mock
    private SlugAllocator slugAllocator;

    @Mock
    private ResourceLock resourceLock;

    @Mock
    private FolderOwnershipPort folderOwnershipPort;

    @Mock
    private Clock clock;

    @Spy
    private NotePolicy policy = new NotePolicy();

    @Spy
    private NoteMapper mapper = new NoteMapper();

    @InjectMocks
    private NoteService noteService;

    // ==================== ANONYMOUS ====================

    @Test
    void shouldCreateAnonymousNote() {
        // Given
        CreateNoteRequest request = anonymousRequest();

        mockSuccessfulCreation();

        // When
        NoteResponse response = noteService.create(request);

        // Then
        assertThat(response.slug()).isEqualTo(SLUG);
        assertThat(response.title()).isEqualTo(request.title());
        assertThat(response.content()).isEqualTo(request.content());
        assertThat(response.syntax()).isEqualTo(request.syntax());
        assertThat(response.createdAt()).isEqualTo(NOW);
        assertThat(response.folderId()).isNull();
        assertThat(response.tags()).isEmpty();

        ArgumentCaptor<Note> captor =
                ArgumentCaptor.forClass(Note.class);

        verify(repository).save(captor.capture());

        Note saved = captor.getValue();

        assertThat(saved.getAuthorId()).isNull();
        assertThat(saved.getSlug()).isEqualTo(SLUG);

        verify(slugAllocator).allocate();
        verifyNoInteractions(resourceLock, folderOwnershipPort);
    }

    @Test
    void shouldRejectAnonymousNoteWithFolder() {
        // Given
        CreateNoteRequest request = new CreateNoteRequest(
                "Test",
                "Content",
                "java",
                FOLDER_ID,
                List.of(),
                null,
                null,
                false
        );

        // When & Then
        assertThatThrownBy(() -> noteService.create(request))
                .isInstanceOf(NoteAccessDeniedException.class);

        verifyNoInteractions(
                slugAllocator,
                repository,
                resourceLock
        );
    }

    @Test
    void shouldRejectAnonymousNoteWithTags() {
        // Given
        CreateNoteRequest request = new CreateNoteRequest(
                "Test",
                "Content",
                "java",
                null,
                List.of("java"),
                null,
                null,
                false
        );

        // When & Then
        assertThatThrownBy(() -> noteService.create(request))
                .isInstanceOf(NoteAccessDeniedException.class);

        verifyNoInteractions(
                slugAllocator,
                repository,
                resourceLock
        );
    }

    @Test
    void shouldRejectAnonymousCreationWhenSlugPoolIsExhausted() {
        // Given
        when(slugAllocator.allocate())
                .thenThrow(new SlugPoolExhaustedException());

        // When & Then
        assertThatThrownBy(() ->
                noteService.create(anonymousRequest()))
                .isInstanceOf(SlugPoolExhaustedException.class);

        verifyNoInteractions(repository);
    }

    // ==================== AUTHORED ====================

    @Test
    void shouldCreateAuthoredNote() {
        // Given
        CreateNoteRequest request = authoredRequest();

        when(repository.countByAuthorId(AUTHOR_ID))
                .thenReturn(0L);

        mockSuccessfulCreation();

        // When
        NoteResponse response =
                noteService.create(request, AUTHOR_ID);

        // Then
        assertThat(response.slug()).isEqualTo(SLUG);
        assertThat(response.folderId()).isEqualTo(FOLDER_ID);
        assertThat(response.tags())
                .containsExactlyInAnyOrder("java", "spring");

        assertThat(response.viewsLeft()).isEqualTo(5);
        assertThat(response.expiresAt())
                .isEqualTo(NOW.plusSeconds(3600));

        ArgumentCaptor<Note> captor =
                ArgumentCaptor.forClass(Note.class);

        verify(repository).save(captor.capture());

        assertThat(captor.getValue().getAuthorId())
                .isEqualTo(AUTHOR_ID);

        verify(resourceLock)
                .lock(ResourceLockType.NOTE, AUTHOR_ID);

        verify(folderOwnershipPort)
                .assertFolderOwnedByUser(FOLDER_ID, AUTHOR_ID);

        verify(slugAllocator).allocate();
    }

    @Test
    void shouldCreateNoteWhenLimitIsNotReached() {
        // Given
        when(repository.countByAuthorId(AUTHOR_ID))
                .thenReturn(999L);

        mockSuccessfulCreation();

        // When
        NoteResponse response =
                noteService.create(authoredRequest(), AUTHOR_ID);

        // Then
        assertThat(response.slug()).isEqualTo(SLUG);

        verify(repository).save(any(Note.class));
    }

    @Test
    void shouldRejectCreationWhenNoteLimitIsReached() {
        // Given
        when(repository.countByAuthorId(AUTHOR_ID))
                .thenReturn(1000L);

        // When & Then
        assertThatThrownBy(() ->
                noteService.create(authoredRequest(), AUTHOR_ID))
                .isInstanceOf(NoteLimitExceededException.class);

        verify(resourceLock)
                .lock(ResourceLockType.NOTE, AUTHOR_ID);

        verify(repository).countByAuthorId(AUTHOR_ID);

        verify(repository, never()).save(any(Note.class));
        verifyNoInteractions(slugAllocator, folderOwnershipPort);
    }

    @Test
    void shouldRejectCreationWhenAuthorIdIsNull() {
        assertThatThrownBy(() ->
                noteService.create(authoredRequest(), null))
                .isInstanceOf(NullPointerException.class);

        verifyNoInteractions(
                resourceLock,
                repository,
                slugAllocator,
                folderOwnershipPort
        );
    }

    @Test
    void shouldRejectCreationWhenFolderOwnershipCheckFails() {
        // Given
        when(repository.countByAuthorId(AUTHOR_ID))
                .thenReturn(0L);

        doThrow(new SecurityException("Access denied"))
                .when(folderOwnershipPort)
                .assertFolderOwnedByUser(FOLDER_ID, AUTHOR_ID);

        // When & Then
        assertThatThrownBy(() ->
                noteService.create(authoredRequest(), AUTHOR_ID))
                .isInstanceOf(SecurityException.class);

        verify(repository, never()).save(any(Note.class));
        verifyNoInteractions(slugAllocator);
    }

    @Test
    void shouldRejectAuthoredCreationWhenSlugPoolIsExhausted() {
        // Given
        when(repository.countByAuthorId(AUTHOR_ID))
                .thenReturn(0L);

        when(slugAllocator.allocate())
                .thenThrow(new SlugPoolExhaustedException());

        // When & Then
        assertThatThrownBy(() ->
                noteService.create(authoredRequest(), AUTHOR_ID))
                .isInstanceOf(SlugPoolExhaustedException.class);

        verify(repository, never()).save(any(Note.class));
    }

    @Test
    void shouldAcquireLockBeforeCheckingLimitAndAllocatingSlug() {
        // Given
        when(repository.countByAuthorId(AUTHOR_ID))
                .thenReturn(0L);

        mockSuccessfulCreation();

        // When
        noteService.create(authoredRequest(), AUTHOR_ID);

        // Then
        InOrder inOrder = inOrder(
                resourceLock,
                repository,
                folderOwnershipPort,
                slugAllocator
        );

        inOrder.verify(resourceLock)
                .lock(ResourceLockType.NOTE, AUTHOR_ID);

        inOrder.verify(repository)
                .countByAuthorId(AUTHOR_ID);

        inOrder.verify(folderOwnershipPort)
                .assertFolderOwnedByUser(FOLDER_ID, AUTHOR_ID);

        inOrder.verify(slugAllocator)
                .allocate();

        inOrder.verify(repository)
                .save(any(Note.class));
    }

    // ==================== HELPERS ====================

    private void mockSuccessfulCreation() {
        when(slugAllocator.allocate()).thenReturn(SLUG);
        when(clock.instant()).thenReturn(NOW);

        when(repository.save(any(Note.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private CreateNoteRequest anonymousRequest() {
        return new CreateNoteRequest(
                "Anonymous note",
                "Hello Boarbin",
                "plaintext",
                null,
                List.of(),
                null,
                null,
                false
        );
    }

    private CreateNoteRequest authoredRequest() {
        return new CreateNoteRequest(
                "Authored note",
                "Hello Boarbin",
                "java",
                FOLDER_ID,
                List.of("java", "spring"),
                3600L,
                5,
                false
        );
    }
}