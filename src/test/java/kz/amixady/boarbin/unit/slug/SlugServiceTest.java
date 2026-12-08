package kz.amixady.boarbin.unit.slug;

import kz.amixady.boarbin.slug.domain.Slug;
import kz.amixady.boarbin.slug.domain.exception.SlugPoolExhaustedException;
import kz.amixady.boarbin.slug.repository.SlugRepository;
import kz.amixady.boarbin.slug.service.SlugService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlugServiceTest {

    private static final String SLUG = "abc123def456xyz7";

    private static final Instant NOW =
            Instant.parse("2026-12-08T10:00:00Z");

    @Mock
    private SlugRepository repository;

    @Mock
    private Clock clock;

    @InjectMocks
    private SlugService slugService;

    @Test
    void shouldAllocateAvailableSlug() {
        // Given
        Slug slug = Slug.create(SLUG, NOW.minusSeconds(60));

        when(repository.findAvailableForUpdate())
                .thenReturn(Optional.of(slug));

        when(clock.instant()).thenReturn(NOW);

        // When
        String result = slugService.allocate();

        // Then
        assertThat(result).isEqualTo(SLUG);
        assertThat(slug.isUsed()).isTrue();
        assertThat(slug.getUsedAt()).isEqualTo(NOW);

        verify(repository).findAvailableForUpdate();
    }

    @Test
    void shouldThrowWhenSlugPoolIsExhausted() {
        // Given
        when(repository.findAvailableForUpdate())
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> slugService.allocate())
                .isInstanceOf(SlugPoolExhaustedException.class);

        verify(repository).findAvailableForUpdate();
        verifyNoInteractions(clock);
    }

    @Test
    void shouldNotExplicitlySaveAllocatedSlug() {
        // Given
        Slug slug = Slug.create(SLUG, NOW);

        when(repository.findAvailableForUpdate())
                .thenReturn(Optional.of(slug));

        when(clock.instant()).thenReturn(NOW);

        // When
        slugService.allocate();

        // Then
        assertThat(slug.isUsed()).isTrue();

        verify(repository).findAvailableForUpdate();
        verify(repository, never()).save(any(Slug.class));
    }
}