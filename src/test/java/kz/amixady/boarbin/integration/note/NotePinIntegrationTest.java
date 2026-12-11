package kz.amixady.boarbin.integration.note;

import kz.amixady.boarbin.note.repository.NoteRepository;
import kz.amixady.boarbin.note.service.NoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;

@Testcontainers
@SpringBootTest(properties = {
        "app.slug.pool.scheduler-enabled=false",
        "app.slug.pool.initializer-enabled=false"
})
class NotePinIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private NoteService noteService;

    @MockitoSpyBean
    private NoteRepository noteRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private final AtomicInteger attempts = new AtomicInteger();

    private final Set<Long> transactionIds =
            ConcurrentHashMap.newKeySet();

    private Long userId;

    @BeforeEach
    void setUp() {
        attempts.set(0);
        transactionIds.clear();

        jdbcTemplate.update("DELETE FROM note_tags");
        jdbcTemplate.update("DELETE FROM notes");
        jdbcTemplate.update("DELETE FROM slug_pool");

        userId = jdbcTemplate.queryForObject("""
                INSERT INTO users (
                    email,
                    username,
                    password_hash,
                    role,
                    created_at
                )
                VALUES (
                    'pin@example.com',
                    'pin-user',
                    'test-password-hash',
                    'USER',
                    NOW()
                )
                ON CONFLICT (email)
                DO UPDATE SET email = EXCLUDED.email
                RETURNING id
                """, Long.class);
    }

    // ==================== TESTS ====================

    @Test
    void shouldRetryConcurrentPinSuccessfully() throws Exception {
        // Given
        insertNotes(2);
        prepareConcurrentConflict();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // When
            Future<?> first = executor.submit(() ->
                    noteService.pin("note5", userId)
            );

            Future<?> second = executor.submit(() ->
                    noteService.pin("note6", userId)
            );

            first.get(15, TimeUnit.SECONDS);
            second.get(15, TimeUnit.SECONDS);

            // Then
            assertThat(countPinnedNotes()).isEqualTo(4);
            assertThat(attempts.get()).isEqualTo(3);
            assertThat(transactionIds).hasSize(3);

        } finally {
            shutdown(executor);
        }
    }

    @Test
    void shouldRejectPinAfterRetryWhenLimitReached()
            throws Exception {

        // Given
        insertNotes(4);
        prepareConcurrentConflict();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // When
            Future<String> first = executor.submit(() ->
                    tryPin("note5")
            );

            Future<String> second = executor.submit(() ->
                    tryPin("note6")
            );

            String firstResult = first.get(15, TimeUnit.SECONDS);
            String secondResult = second.get(15, TimeUnit.SECONDS);

            // Then
            assertThat(List.of(firstResult, secondResult))
                    .containsExactlyInAnyOrder(
                            "SUCCESS",
                            "PIN_LIMIT_EXCEEDED"
                    );

            assertThat(countPinnedNotes()).isEqualTo(5);
            assertThat(attempts.get()).isEqualTo(3);
            assertThat(transactionIds).hasSize(3);

        } finally {
            shutdown(executor);
        }
    }

    // ==================== CONCURRENCY ====================

    private void prepareConcurrentConflict() {
        CyclicBarrier barrier = new CyclicBarrier(2);

        doAnswer(invocation -> {
            Long count = countPinnedNotes();

            Long transactionId = jdbcTemplate.queryForObject(
                    "SELECT txid_current()",
                    Long.class
            );

            transactionIds.add(transactionId);

            int attempt = attempts.incrementAndGet();

            System.out.printf(
                    "Thread=%s, attempt=%d, txId=%d, pinnedCount=%d%n",
                    Thread.currentThread().getName(),
                    attempt,
                    transactionId,
                    count
            );

            if (attempt <= 2) {
                awaitBarrier(barrier);
            }

            return count;

        }).when(noteRepository)
                .countByUserIdAndPinnedAtIsNotNull(userId);
    }

    private String tryPin(String slug) {
        try {
            noteService.pin(slug, userId);
            return "SUCCESS";

        } catch (RuntimeException ex) {
            if (ex.getClass().getSimpleName()
                    .equals("PinnedNoteLimitExceededException")) {
                return "PIN_LIMIT_EXCEEDED";
            }

            throw ex;
        }
    }

    private static void awaitBarrier(CyclicBarrier barrier) {
        try {
            barrier.await(10, TimeUnit.SECONDS);

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(ex);

        } catch (BrokenBarrierException | TimeoutException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void shutdown(ExecutorService executor)
            throws InterruptedException {

        executor.shutdownNow();
        executor.awaitTermination(15, TimeUnit.SECONDS);
    }

    // ==================== DATABASE ====================

    private Long countPinnedNotes() {
        return jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM notes
                WHERE user_id = ?
                  AND pinned_at IS NOT NULL
                """, Long.class, userId);
    }

    private void insertNotes(int pinnedCount) {
        transactionTemplate.executeWithoutResult(status -> {
            jdbcTemplate.update("""
                    INSERT INTO slug_pool (
                        slug,
                        used,
                        created_at,
                        used_at
                    )
                    SELECT
                        'note' || n,
                        TRUE,
                        NOW(),
                        NOW()
                    FROM generate_series(1, 6) AS g(n)
                    """);

            jdbcTemplate.update("""
                    INSERT INTO notes (
                        slug,
                        user_id,
                        title,
                        content,
                        syntax,
                        pinned_at,
                        created_at
                    )
                    SELECT
                        'note' || n,
                        ?,
                        'Test note',
                        'Content',
                        'plaintext',
                        CASE WHEN n <= ? THEN NOW() ELSE NULL END,
                        NOW()
                    FROM generate_series(1, 6) AS g(n)
                    """, userId, pinnedCount);
        });
    }
}