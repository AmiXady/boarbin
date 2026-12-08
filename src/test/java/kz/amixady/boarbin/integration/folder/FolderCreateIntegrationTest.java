package kz.amixady.boarbin.integration.folder;

import kz.amixady.boarbin.folder.domain.Folder;
import kz.amixady.boarbin.folder.domain.exception.DuplicateFolderNameException;
import kz.amixady.boarbin.folder.domain.exception.FolderLimitExceededException;
import kz.amixady.boarbin.folder.repository.FolderRepository;
import kz.amixady.boarbin.folder.service.FolderService;
import kz.amixady.boarbin.folder.web.dto.CreateFolderRequest;
import kz.amixady.boarbin.folder.web.dto.FolderResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.*;

@Testcontainers
@SpringBootTest(properties = {
        "app.slug.pool.scheduler-enabled=false"
})
class FolderCreateIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private FolderService folderService;

    @Autowired
    private FolderRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long userId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM note_tags");
        jdbcTemplate.update("DELETE FROM notes");
        jdbcTemplate.update("DELETE FROM folders");

        userId = jdbcTemplate.queryForObject("""
                INSERT INTO users (
                    email, username, password_hash, role, created_at
                )
                VALUES (
                    'integration@example.com',
                    'integration',
                    'test-password-hash',
                    'USER',
                    NOW()
                )
                ON CONFLICT (email)
                DO UPDATE SET email = EXCLUDED.email
                RETURNING id
                """, Long.class);
    }

    // ==================== CREATION ====================

    @Test
    void shouldCreateFolder() {
        // Given
        CreateFolderRequest request =
                new CreateFolderRequest("Development");

        // When
        FolderResponse response =
                folderService.create(userId, request);

        // Then
        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo("Development");
        assertThat(response.createdAt()).isNotNull();

        Folder folder = repository.findById(response.id())
                .orElseThrow();

        assertThat(folder.getUserId()).isEqualTo(userId);
        assertThat(folder.getName().value())
                .isEqualTo("Development");

        assertThat(repository.countByUserId(userId))
                .isEqualTo(1);
    }

    // ==================== WRITE SKEW ====================

    @Test
    void shouldPreventConcurrentFolderLimitViolation()
            throws Exception {

        // Given
        int existingFolders = 49;
        int concurrentRequests = 10;

        insertExistingFolders(existingFolders);

        ExecutorService executor =
                Executors.newFixedThreadPool(concurrentRequests);

        CountDownLatch ready =
                new CountDownLatch(concurrentRequests);

        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < concurrentRequests; i++) {
                String name = "NewFolder" + i;

                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    try {
                        folderService.create(
                                userId,
                                new CreateFolderRequest(name)
                        );

                        return true;

                    } catch (FolderLimitExceededException e) {
                        return false;
                    }
                }));
            }

            assertThat(ready.await(10, TimeUnit.SECONDS))
                    .isTrue();

            // When
            start.countDown();

            int successful = 0;
            int rejected = 0;

            for (Future<Boolean> future : futures) {
                if (future.get(15, TimeUnit.SECONDS)) {
                    successful++;
                } else {
                    rejected++;
                }
            }

            // Then
            assertThat(successful).isEqualTo(1);
            assertThat(rejected).isEqualTo(9);

            assertThat(repository.countByUserId(userId))
                    .isEqualTo(50);

        } finally {
            executor.shutdownNow();
            executor.awaitTermination(15, TimeUnit.SECONDS);
        }
    }

    // ==================== DUPLICATE NAME ====================

    @Test
    void shouldPreventConcurrentDuplicateFolderNames()
            throws Exception {

        // Given
        int concurrentRequests = 10;
        String folderName = "Development";

        ExecutorService executor =
                Executors.newFixedThreadPool(concurrentRequests);

        CountDownLatch ready =
                new CountDownLatch(concurrentRequests);

        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < concurrentRequests; i++) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();

                    try {
                        folderService.create(
                                userId,
                                new CreateFolderRequest(folderName)
                        );

                        return true;

                    } catch (DuplicateFolderNameException e) {
                        return false;
                    }
                }));
            }

            assertThat(ready.await(10, TimeUnit.SECONDS))
                    .isTrue();

            // When
            start.countDown();

            int successful = 0;
            int rejected = 0;

            for (Future<Boolean> future : futures) {
                if (future.get(15, TimeUnit.SECONDS)) {
                    successful++;
                } else {
                    rejected++;
                }
            }

            // Then
            assertThat(successful).isEqualTo(1);
            assertThat(rejected).isEqualTo(9);

            assertThat(repository.countByUserId(userId))
                    .isEqualTo(1);

        } finally {
            executor.shutdownNow();
            executor.awaitTermination(15, TimeUnit.SECONDS);
        }
    }

    // ==================== CONCURRENT CREATION ====================

    @Test
    void shouldCreateFoldersWithDifferentNamesConcurrently()
            throws Exception {

        // Given
        int total = 30;

        ExecutorService executor =
                Executors.newFixedThreadPool(8);

        CountDownLatch start = new CountDownLatch(1);

        List<Future<FolderResponse>> futures =
                new ArrayList<>();

        try {
            for (int i = 0; i < total; i++) {
                String name = "Folder" + i;

                futures.add(executor.submit(() -> {
                    start.await();

                    return folderService.create(
                            userId,
                            new CreateFolderRequest(name)
                    );
                }));
            }

            // When
            start.countDown();

            List<Long> ids = new ArrayList<>();
            List<String> names = new ArrayList<>();

            for (Future<FolderResponse> future : futures) {
                FolderResponse response =
                        future.get(15, TimeUnit.SECONDS);

                ids.add(response.id());
                names.add(response.name());
            }

            // Then
            assertThat(ids)
                    .hasSize(total)
                    .doesNotContainNull()
                    .doesNotHaveDuplicates();

            assertThat(names)
                    .hasSize(total)
                    .doesNotHaveDuplicates();

            assertThat(repository.countByUserId(userId))
                    .isEqualTo(total);

            assertThat(repository.findAll())
                    .extracting(folder -> folder.getName().value())
                    .containsExactlyInAnyOrderElementsOf(names);

        } finally {
            executor.shutdownNow();
            executor.awaitTermination(15, TimeUnit.SECONDS);
        }
    }

    // ==================== HELPERS ====================

    private void insertExistingFolders(int count) {
        jdbcTemplate.update("""
                INSERT INTO folders (
                    user_id,
                    name,
                    created_at
                )
                SELECT
                    ?,
                    'ExistingFolder' || n,
                    NOW()
                FROM generate_series(1, ?) AS g(n)
                """, userId, count);
    }
}