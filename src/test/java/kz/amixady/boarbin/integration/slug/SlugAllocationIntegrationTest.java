package kz.amixady.boarbin.integration.slug;

import kz.amixady.boarbin.slug.api.SlugAllocator;
import kz.amixady.boarbin.slug.domain.Slug;
import kz.amixady.boarbin.slug.domain.exception.SlugPoolExhaustedException;
import kz.amixady.boarbin.slug.repository.SlugRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.*;

@Testcontainers
@SpringBootTest(properties = {
        "app.slug.pool.scheduler-enabled=false"
})
class SlugAllocationIntegrationTest {

    private static final String SLUG = "abc123def456xyz7";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private SlugAllocator slugAllocator;

    @Autowired
    private SlugRepository repository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void setUp() {
        repository.deleteAllInBatch();
    }

    // ==================== ALLOCATION ====================

    @Test
    void shouldAllocateSlugAndPersistUsedState() {
        // Given
        insertSlug(SLUG);

        // When
        String allocated = allocate();

        // Then
        assertThat(allocated).isEqualTo(SLUG);

        Slug stored = repository.findById(SLUG).orElseThrow();

        assertThat(stored.isUsed()).isTrue();
        assertThat(stored.getUsedAt()).isNotNull();
        assertThat(repository.countByUsedFalse()).isZero();
    }

    @Test
    void shouldThrowWhenPoolIsEmpty() {
        // When & Then
        assertThatThrownBy(this::allocate)
                .isInstanceOf(SlugPoolExhaustedException.class);
    }

    // ==================== CONCURRENCY ====================
    @Test
    void shouldAllocateUniqueSlugsConcurrently() throws Exception {
        // Given
        int total = 100;

        for (int i = 0; i < total; i++) {
            insertSlug("slug" + i);
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(8);

        CountDownLatch start = new CountDownLatch(1);

        List<Future<String>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < total; i++) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return allocate();
                }));
            }

            // When
            start.countDown();

            List<String> allocated = new ArrayList<>();

            for (Future<String> future : futures) {
                allocated.add(future.get(15, TimeUnit.SECONDS));
            }

            // Then
            assertThat(allocated)
                    .hasSize(total)
                    .doesNotHaveDuplicates();

            assertThat(repository.count()).isEqualTo(total);
            assertThat(repository.countByUsedFalse()).isZero();

        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldRejectSecondTransactionWhenLastSlugIsLocked() {
        // Given
        insertSlug(SLUG);

        try (ExecutorService executor =
                     Executors.newSingleThreadExecutor()) {

            transactionTemplate.executeWithoutResult(status -> {
                // Transaction 1
                String first = slugAllocator.allocate();

                assertThat(first).isEqualTo(SLUG);

                // Transaction 2
                Future<String> second = executor.submit(this::allocate);

                // Then
                assertThatThrownBy(() ->
                        second.get(5, TimeUnit.SECONDS))
                        .isInstanceOf(ExecutionException.class)
                        .hasCauseInstanceOf(
                                SlugPoolExhaustedException.class
                        );

                // Transaction 1 commits after this callback
            });
        }

        assertThat(repository.countByUsedFalse()).isZero();
    }

    @Test
    void shouldSkipLockedSlugAndAllocateAnotherOne() {
        // Given
        insertSlug("firstSlug");
        insertSlug("secondSlug");

        try (ExecutorService executor =
                     Executors.newSingleThreadExecutor()) {

            transactionTemplate.executeWithoutResult(status -> {
                // Transaction 1
                String first = slugAllocator.allocate();

                // Transaction 2
                Future<String> future = executor.submit(this::allocate);

                String second;

                try {
                    second = future.get(5, TimeUnit.SECONDS);
                } catch (Exception e) {
                    throw new AssertionError(
                            "Second transaction failed to allocate slug", e
                    );
                }

                // Then
                assertThat(second).isNotEqualTo(first);

                assertThat(List.of(first, second))
                        .containsExactlyInAnyOrder(
                                "firstSlug",
                                "secondSlug"
                        );
            });
        }

        assertThat(repository.countByUsedFalse()).isZero();
    }

    // ==================== ROLLBACK ====================

    @Test
    void shouldReturnSlugToPoolAfterRollback() {
        // Given
        insertSlug(SLUG);

        // When
        transactionTemplate.executeWithoutResult(status -> {
            String allocated = slugAllocator.allocate();

            assertThat(allocated).isEqualTo(SLUG);

            repository.flush();

            Slug stored = repository.findById(SLUG).orElseThrow();

            assertThat(stored.isUsed()).isTrue();

            status.setRollbackOnly();
        });

        // Then
        Slug stored = repository.findById(SLUG).orElseThrow();

        assertThat(stored.isUsed()).isFalse();
        assertThat(stored.getUsedAt()).isNull();
        assertThat(repository.countByUsedFalse()).isEqualTo(1);

        // The same slug can be allocated again
        assertThat(allocate()).isEqualTo(SLUG);
        assertThat(repository.countByUsedFalse()).isZero();
    }

    // ==================== TRANSACTION ====================

    @Test
    void shouldRequireActiveTransaction() {
        insertSlug(SLUG);

        assertThatThrownBy(slugAllocator::allocate)
                .isInstanceOf(
                        org.springframework.transaction
                                .IllegalTransactionStateException.class
                );

        assertThat(repository.countByUsedFalse()).isEqualTo(1);
    }

    // ==================== HELPERS ====================

    private String allocate() {
        return transactionTemplate.execute(
                status -> slugAllocator.allocate()
        );
    }

    private void insertSlug(String slug) {
        int inserted = repository.insertIfAbsent(
                slug,
                Instant.now()
        );

        assertThat(inserted).isEqualTo(1);
    }
}