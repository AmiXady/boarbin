package kz.amixady.boarbin.unit.slug;

import kz.amixady.boarbin.slug.config.SlugPoolProperties;
import kz.amixady.boarbin.slug.repository.SlugRepository;
import kz.amixady.boarbin.slug.service.SlugGenerator;
import kz.amixady.boarbin.slug.service.SlugPoolService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlugPoolServiceTest {

    private static final int CAPACITY = 500;
    private static final int LOW_WATERMARK = 100;
    private static final int MAX_EXTRA_ATTEMPTS = 50;

    private static final Instant NOW =
            Instant.parse("2026-12-08T10:00:00Z");

    @Mock
    private SlugRepository repository;

    @Mock
    private SlugGenerator slugGenerator;

    @Mock
    private Clock clock;

    private SlugPoolService slugPoolService;

    @BeforeEach
    void setUp() {
        SlugPoolProperties properties = new SlugPoolProperties(
                CAPACITY,
                LOW_WATERMARK,
                MAX_EXTRA_ATTEMPTS,
                Duration.ofSeconds(5)
        );

        slugPoolService = new SlugPoolService(
                properties,
                slugGenerator,
                repository,
                clock
        );
    }

    @Test
    void shouldNotRefillWhenAboveLowWatermark() {
        // Given
        when(repository.countByUsedFalse()).thenReturn(101L);

        // When
        slugPoolService.refill();

        // Then
        verify(repository).countByUsedFalse();
        verifyNoInteractions(slugGenerator, clock);

        verify(repository, never())
                .insertIfAbsent(anyString(), any(Instant.class));
    }

    @Test
    void shouldRefillWhenLowWatermarkIsReached() {
        // Given
        when(repository.countByUsedFalse()).thenReturn(100L);

        mockSuccessfulGeneration();

        // When
        slugPoolService.refill();

        // Then
        verify(slugGenerator, times(400)).generate();

        verify(repository, times(400))
                .insertIfAbsent(anyString(), eq(NOW));
    }

    @Test
    void shouldRefillWhenBelowLowWatermark() {
        // Given
        when(repository.countByUsedFalse()).thenReturn(80L);

        mockSuccessfulGeneration();

        // When
        slugPoolService.refill();

        // Then
        verify(slugGenerator, times(420)).generate();

        verify(repository, times(420))
                .insertIfAbsent(anyString(), eq(NOW));
    }

    @Test
    void shouldRefillEmptyPool() {
        // Given
        when(repository.countByUsedFalse()).thenReturn(0L);

        mockSuccessfulGeneration();

        // When
        slugPoolService.refill();

        // Then
        verify(slugGenerator, times(CAPACITY)).generate();

        verify(repository, times(CAPACITY))
                .insertIfAbsent(anyString(), eq(NOW));
    }

    @Test
    void shouldRetryWhenSlugCollisionOccurs() {
        // Given
        when(repository.countByUsedFalse()).thenReturn(100L);
        when(clock.instant()).thenReturn(NOW);

        when(slugGenerator.generate())
                .thenReturn("duplicate", "unique");

        when(repository.insertIfAbsent("duplicate", NOW))
                .thenReturn(0);

        when(repository.insertIfAbsent("unique", NOW))
                .thenReturn(1);

        // When
        slugPoolService.refill();

        // Then
        verify(slugGenerator, times(401)).generate();

        verify(repository, times(401))
                .insertIfAbsent(anyString(), eq(NOW));
    }

    @Test
    void shouldStopWhenMaximumAttemptsAreReached() {
        // Given
        when(repository.countByUsedFalse()).thenReturn(100L);
        when(clock.instant()).thenReturn(NOW);

        when(slugGenerator.generate()).thenReturn("duplicate");

        when(repository.insertIfAbsent("duplicate", NOW))
                .thenReturn(0);

        // When
        slugPoolService.refill();

        // Then
        int expectedAttempts =
                CAPACITY - LOW_WATERMARK + MAX_EXTRA_ATTEMPTS;

        verify(slugGenerator, times(expectedAttempts))
                .generate();

        verify(repository, times(expectedAttempts))
                .insertIfAbsent("duplicate", NOW);
    }

    @Test
    void shouldPropagateDatabaseException() {
        // Given
        when(repository.countByUsedFalse()).thenReturn(0L);
        when(clock.instant()).thenReturn(NOW);
        when(slugGenerator.generate()).thenReturn("testSlug");

        when(repository.insertIfAbsent("testSlug", NOW))
                .thenThrow(new IllegalStateException("Database error"));

        // When & Then
        assertThatThrownBy(() -> slugPoolService.refill())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Database error");

        verify(slugGenerator).generate();
    }

    // ==================== HELPERS ====================

    private void mockSuccessfulGeneration() {
        when(clock.instant()).thenReturn(NOW);

        when(slugGenerator.generate()).thenReturn("testSlug");

        when(repository.insertIfAbsent(anyString(), eq(NOW)))
                .thenReturn(1);
    }
}