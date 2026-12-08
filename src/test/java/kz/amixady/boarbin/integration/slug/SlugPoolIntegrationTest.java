package kz.amixady.boarbin.integration.slug;

import kz.amixady.boarbin.slug.domain.Slug;
import kz.amixady.boarbin.slug.repository.SlugRepository;
import kz.amixady.boarbin.slug.service.SlugPoolService;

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

import static org.assertj.core.api.Assertions.*;

@Testcontainers
@SpringBootTest(properties = {
        "app.slug.pool.scheduler-enabled=false",
        "app.slug.pool.capacity=10",
        "app.slug.pool.low-watermark=3",
        "app.slug.pool.max-extra-attempts=5"
})
class SlugPoolIntegrationTest {

    private static final int CAPACITY = 10;
    private static final String SLUG = "testSlug123";

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private SlugRepository repository;

    @Autowired
    private SlugPoolService slugPoolService;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void setUp() {
        repository.deleteAllInBatch();
    }

    // ==================== REFILL ====================

    @Test
    void shouldRefillEmptyPool() {
        // When
        slugPoolService.refill();

        // Then
        assertThat(repository.count()).isEqualTo(CAPACITY);
        assertThat(repository.countByUsedFalse()).isEqualTo(CAPACITY);

        assertThat(repository.findAll())
                .allSatisfy(slug -> {
                    assertThat(slug.isUsed()).isFalse();
                    assertThat(slug.getCreatedAt()).isNotNull();
                    assertThat(slug.getUsedAt()).isNull();
                });
    }

    @Test
    void shouldRefillWhenLowWatermarkIsReached() {
        // Given
        insertSlugs(3);

        // When
        slugPoolService.refill();

        // Then
        assertThat(repository.countByUsedFalse()).isEqualTo(CAPACITY);
        assertThat(repository.count()).isEqualTo(CAPACITY);
    }

    @Test
    void shouldNotRefillWhenAboveLowWatermark() {
        // Given
        insertSlugs(4);

        // When
        slugPoolService.refill();

        // Then
        assertThat(repository.countByUsedFalse()).isEqualTo(4);
        assertThat(repository.count()).isEqualTo(4);
    }

    @Test
    void shouldNotRefillWhenPoolIsFull() {
        // Given
        insertSlugs(CAPACITY);

        // When
        slugPoolService.refill();

        // Then
        assertThat(repository.count()).isEqualTo(CAPACITY);
    }

    @Test
    void shouldIgnoreUsedSlugsWhenRefilling() {
        // Given
        insertSlugs(CAPACITY);

        for (int i = 0; i < 7; i++) {
            markAsUsed("slug" + i);
        }

        assertThat(repository.countByUsedFalse()).isEqualTo(3);

        // When
        slugPoolService.refill();

        // Then
        assertThat(repository.countByUsedFalse()).isEqualTo(CAPACITY);
        assertThat(repository.count()).isEqualTo(17);

        assertThat(repository.findAll())
                .filteredOn(Slug::isUsed)
                .hasSize(7);
    }

    // ==================== COLLISION ====================

    @Test
    void shouldIgnoreDuplicateSlug() {
        // Given
        Instant now = Instant.now();

        int firstInsert = repository.insertIfAbsent(SLUG, now);

        // When
        int secondInsert = repository.insertIfAbsent(SLUG, now);

        // Then
        assertThat(firstInsert).isEqualTo(1);
        assertThat(secondInsert).isZero();
        assertThat(repository.count()).isEqualTo(1);
    }

    @Test
    void shouldNotResetUsedSlugOnCollision() {
        // Given
        repository.insertIfAbsent(SLUG, Instant.now());

        markAsUsed(SLUG);

        Slug before = repository.findById(SLUG).orElseThrow();

        // When
        int inserted = repository.insertIfAbsent(
                SLUG,
                Instant.now()
        );

        // Then
        Slug after = repository.findById(SLUG).orElseThrow();

        assertThat(inserted).isZero();
        assertThat(after.isUsed()).isTrue();

        assertThat(after.getUsedAt())
                .isEqualTo(before.getUsedAt());

        assertThat(after.getCreatedAt())
                .isEqualTo(before.getCreatedAt());

        assertThat(repository.count()).isEqualTo(1);
        assertThat(repository.countByUsedFalse()).isZero();
    }

    // ==================== HELPERS ====================

    private void insertSlugs(int count) {
        for (int i = 0; i < count; i++) {
            int inserted = repository.insertIfAbsent(
                    "slug" + i,
                    Instant.now()
            );

            assertThat(inserted).isEqualTo(1);
        }
    }

    private void markAsUsed(String value) {
        transactionTemplate.executeWithoutResult(status -> {
            Slug slug = repository.findById(value).orElseThrow();

            slug.markAsUsed(Instant.now());
        });
    }
}