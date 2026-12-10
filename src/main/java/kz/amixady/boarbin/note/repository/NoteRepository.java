package kz.amixady.boarbin.note.repository;

import kz.amixady.boarbin.note.domain.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    Optional<Note> findBySlug(String slug);

    long countByUserId(Long userId);

    long countByUserIdAndPinnedAtIsNotNull(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Note n SET n.folderId = null WHERE n.folderId = :folderId")
    int clearFolderId(@Param("folderId") Long folderId);

    @Query("""
            SELECT n FROM Note n
            WHERE n.slug = :slug
              AND n.viewsLeft IS NULL
              AND n.archivedAt IS NULL
              AND (n.expiresAt IS NULL OR n.expiresAt > :now)
            """)
    Optional<Note> findAvailableUnlimitedBySlug(
            @Param("slug") String slug,
            @Param("now") Instant now
    );

    @Query(value = """
            UPDATE notes
            SET views_left = views_left - 1
            WHERE slug = :slug
              AND views_left > 0
              AND archived_at IS NULL
              AND (expires_at IS NULL OR expires_at > :now)
            RETURNING *
            """, nativeQuery = true)
    Optional<Note> consumeViewBySlug(
            @Param("slug") String slug,
            @Param("now") Instant now
    );
}
