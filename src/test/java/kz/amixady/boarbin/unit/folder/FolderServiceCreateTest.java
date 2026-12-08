package kz.amixady.boarbin.unit.folder;

import kz.amixady.boarbin.common.lock.ResourceLock;
import kz.amixady.boarbin.common.lock.ResourceLockType;
import kz.amixady.boarbin.folder.domain.Folder;
import kz.amixady.boarbin.folder.domain.FolderName;
import kz.amixady.boarbin.folder.domain.exception.DuplicateFolderNameException;
import kz.amixady.boarbin.folder.domain.exception.FolderLimitExceededException;
import kz.amixady.boarbin.folder.mapper.FolderMapper;
import kz.amixady.boarbin.folder.repository.FolderRepository;
import kz.amixady.boarbin.folder.service.FolderPolicy;
import kz.amixady.boarbin.folder.service.FolderService;
import kz.amixady.boarbin.folder.web.dto.CreateFolderRequest;
import kz.amixady.boarbin.folder.web.dto.FolderResponse;
import kz.amixady.boarbin.note.port.NoteFolderPort;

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

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FolderServiceCreateTest {

    private static final Long USER_ID = 1L;
    private static final String NAME = "Development";
    private static final FolderName FOLDER_NAME = new FolderName(NAME);
    private static final Instant NOW =
            Instant.parse("2026-12-08T10:00:00Z");

    @Mock
    private FolderRepository repository;

    @Mock
    private ResourceLock resourceLock;

    @Mock
    private FolderPolicy policy;

    @Mock
    private NoteFolderPort noteFolderPort;

    @Mock
    private Clock clock;

    @Spy
    private FolderMapper mapper = new FolderMapper();

    @InjectMocks
    private FolderService folderService;

    @Test
    void shouldCreateFolder() {
        // Given
        CreateFolderRequest request = new CreateFolderRequest(NAME);

        when(repository.countByUserId(USER_ID))
                .thenReturn(0L);

        mockSuccessfulCreation();

        // When
        FolderResponse response = folderService.create(USER_ID, request);

        // Then
        assertThat(response.name()).isEqualTo(NAME);
        assertThat(response.createdAt()).isEqualTo(NOW);

        ArgumentCaptor<Folder> captor =
                ArgumentCaptor.forClass(Folder.class);

        verify(repository).save(captor.capture());

        Folder saved = captor.getValue();

        assertThat(saved.getUserId()).isEqualTo(USER_ID);
        assertThat(saved.getName()).isEqualTo(FOLDER_NAME);
        assertThat(saved.getCreatedAt()).isEqualTo(NOW);

        verify(resourceLock)
                .lock(ResourceLockType.FOLDER, USER_ID);
    }

    @Test
    void shouldCreateFolderWhenLimitIsNotReached() {
        // Given
        when(repository.countByUserId(USER_ID))
                .thenReturn(49L);

        mockSuccessfulCreation();

        // When
        FolderResponse response = folderService.create(
                USER_ID, new CreateFolderRequest(NAME)
        );

        // Then
        assertThat(response.name()).isEqualTo(NAME);

        verify(repository).save(any(Folder.class));
    }

    @Test
    void shouldRejectCreationWhenFolderLimitIsReached() {
        // Given
        when(repository.countByUserId(USER_ID))
                .thenReturn(50L);

        // When & Then
        assertThatThrownBy(() -> folderService.create(
                USER_ID, new CreateFolderRequest(NAME)
        )).isInstanceOf(FolderLimitExceededException.class);

        verify(resourceLock)
                .lock(ResourceLockType.FOLDER, USER_ID);

        verify(repository, never())
                .existsByUserIdAndName(anyLong(), any(FolderName.class));

        verify(repository, never()).save(any(Folder.class));

        verifyNoInteractions(clock, mapper);
    }

    @Test
    void shouldRejectCreationWhenFolderNameAlreadyExists() {
        // Given
        when(repository.countByUserId(USER_ID))
                .thenReturn(10L);

        when(repository.existsByUserIdAndName(USER_ID, FOLDER_NAME))
                .thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> folderService.create(
                USER_ID, new CreateFolderRequest(NAME)
        )).isInstanceOf(DuplicateFolderNameException.class);

        verify(repository, never()).save(any(Folder.class));

        verifyNoInteractions(clock, mapper);
    }

    @Test
    void shouldAcquireLockBeforeCheckingFolderLimit() {
        // Given
        when(repository.countByUserId(USER_ID))
                .thenReturn(0L);

        mockSuccessfulCreation();

        // When
        folderService.create(USER_ID, new CreateFolderRequest(NAME));

        // Then
        InOrder inOrder = inOrder(resourceLock, repository);

        inOrder.verify(resourceLock)
                .lock(ResourceLockType.FOLDER, USER_ID);

        inOrder.verify(repository)
                .countByUserId(USER_ID);

        inOrder.verify(repository)
                .existsByUserIdAndName(USER_ID, FOLDER_NAME);

        inOrder.verify(repository)
                .save(any(Folder.class));
    }

    // ==================== HELPERS ====================

    private void mockSuccessfulCreation() {
        when(repository.existsByUserIdAndName(USER_ID, FOLDER_NAME))
                .thenReturn(false);

        when(clock.instant()).thenReturn(NOW);

        when(repository.save(any(Folder.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }
}