package kz.amixady.boarbin.integration.note;

import kz.amixady.boarbin.note.domain.Note;
import kz.amixady.boarbin.note.domain.exception.NoteLimitExceededException;
import kz.amixady.boarbin.note.repository.NoteRepository;
import kz.amixady.boarbin.note.service.NoteService;
import kz.amixady.boarbin.note.web.dto.CreateNoteRequest;
import kz.amixady.boarbin.note.web.dto.NoteResponse;
import kz.amixady.boarbin.slug.domain.Slug;
import kz.amixady.boarbin.slug.repository.SlugRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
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
class NoteCreateIntegrationTest {

    private static final String SLUG = "testSlug123";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private NoteService noteService;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private SlugRepository slugRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long authorId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM note_tags");
        jdbcTemplate.update("DELETE FROM notes");

        slugRepository.deleteAllInBatch();

        authorId = jdbcTemplate.queryForObject("""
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
    void shouldCreateAnonymousNoteAndConsumeSlug() {
        // Given
        insertSlug(SLUG);

        // When
        NoteResponse response = noteService.create(request());

        // Then
        assertThat(response.slug()).isEqualTo(SLUG);

        Note note = noteRepository.findBySlug(SLUG)
                .orElseThrow();

        assertThat(note.getAuthorId()).isNull();
        assertThat(note.getContent()).isEqualTo("Hello Boarbin");

        Slug slug = slugRepository.findById(SLUG)
                .orElseThrow();

        assertThat(slug.isUsed()).isTrue();
        assertThat(slug.getUsedAt()).isNotNull();

        assertThat(noteRepository.count()).isEqualTo(1);
        assertThat(slugRepository.countByUsedFalse()).isZero();
    }

    @Test
    void shouldCreateAuthoredNoteAndConsumeSlug() {
        // Given
        insertSlug(SLUG);

        // When
        NoteResponse response =
                noteService.create(request(), authorId);

        // Then
        Note note = noteRepository.findBySlug(response.slug())
                .orElseThrow();

        assertThat(note.getAuthorId()).isEqualTo(authorId);
        assertThat(note.getSlug()).isEqualTo(SLUG);

        assertThat(noteRepository.countByAuthorId(authorId))
                .isEqualTo(1);

        Slug slug = slugRepository.findById(SLUG)
                .orElseThrow();

        assertThat(slug.isUsed()).isTrue();
        assertThat(slug.getUsedAt()).isNotNull();
    }

    // ==================== ROLLBACK ====================

    @Test
    void shouldRollbackNoteCreationAndReleaseSlug() {
        // Given
        insertSlug(SLUG);

        // When
        transactionTemplate.executeWithoutResult(status -> {
            NoteResponse response = noteService.create(request());

            assertThat(response.slug()).isEqualTo(SLUG);

            noteRepository.flush();

            assertThat(noteRepository.findBySlug(SLUG))
                    .isPresent();

            assertThat(slugRepository.findById(SLUG)
                    .orElseThrow().isUsed()).isTrue();

            status.setRollbackOnly();
        });

        // Then
        assertThat(noteRepository.findBySlug(SLUG))
                .isEmpty();

        Slug slug = slugRepository.findById(SLUG)
                .orElseThrow();

        assertThat(slug.isUsed()).isFalse();
        assertThat(slug.getUsedAt()).isNull();

        assertThat(noteRepository.count()).isZero();
        assertThat(slugRepository.countByUsedFalse()).isEqualTo(1);

        // The released slug can be allocated again
        NoteResponse response = noteService.create(request());

        assertThat(response.slug()).isEqualTo(SLUG);
    }

    // ==================== CONCURRENCY ====================

    @Test
    void shouldCreateNotesWithUniqueSlugsConcurrently()
            throws Exception {

        // Given
        int total = 100;

        for (int i = 0; i < total; i++) {
            insertSlug("slug" + i);
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(8);

        CountDownLatch start = new CountDownLatch(1);

        List<Future<NoteResponse>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < total; i++) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return noteService.create(request());
                }));
            }

            // When
            start.countDown();

            List<String> slugs = new ArrayList<>();

            for (Future<NoteResponse> future : futures) {
                NoteResponse response =
                        future.get(15, TimeUnit.SECONDS);

                slugs.add(response.slug());
            }

            // Then
            assertThat(slugs)
                    .hasSize(total)
                    .doesNotHaveDuplicates();

            assertThat(noteRepository.count())
                    .isEqualTo(total);

            assertThat(slugRepository.countByUsedFalse())
                    .isZero();

            assertThat(noteRepository.findAll())
                    .extracting(Note::getSlug)
                    .containsExactlyInAnyOrderElementsOf(slugs);

        } finally {
            executor.shutdownNow();
            executor.awaitTermination(15, TimeUnit.SECONDS);
        }
    }

    // ==================== WRITE SKEW ====================

    @Test
    void shouldPreventConcurrentNoteLimitViolation()
            throws Exception {

        // Given
        int existingNotes = 999;
        int concurrentRequests = 10;

        insertExistingNotes(existingNotes);

        for (int i = 0; i < concurrentRequests; i++) {
            insertSlug("available" + i);
        }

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
                        noteService.create(request(), authorId);
                        return true;

                    } catch (NoteLimitExceededException e) {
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

            assertThat(noteRepository.countByAuthorId(authorId))
                    .isEqualTo(1000);

            assertThat(slugRepository.countByUsedFalse())
                    .isEqualTo(9);

        } finally {
            executor.shutdownNow();
            executor.awaitTermination(15, TimeUnit.SECONDS);
        }
    }

    // ==================== HELPERS ====================

    private CreateNoteRequest request() {
        return new CreateNoteRequest(
                "Integration test",
                "Hello Boarbin",
                "plaintext",
                null,
                List.of(),
                null,
                null,
                false
        );
    }

    private void insertSlug(String slug) {
        int inserted = slugRepository.insertIfAbsent(
                slug,
                Instant.now()
        );

        assertThat(inserted).isEqualTo(1);
    }

    private void insertExistingNotes(int count) {
        transactionTemplate.executeWithoutResult(status -> {
            jdbcTemplate.update("""
                    INSERT INTO slug_pool (
                        slug, used, created_at, used_at
                    )
                    SELECT
                        'existing' || n,
                        TRUE,
                        NOW(),
                        NOW()
                    FROM generate_series(1, ?) AS g(n)
                    """, count);

            jdbcTemplate.update("""
                    INSERT INTO notes (
                        slug,
                        author_id,
                        title,
                        content,
                        syntax,
                        created_at
                    )
                    SELECT
                        'existing' || n,
                        ?,
                        'Existing note',
                        'Content',
                        'plaintext',
                        NOW()
                    FROM generate_series(1, ?) AS g(n)
                    """, authorId, count);
        });
    }
}