package kz.amixady.boarbin.slug.repository;

import kz.amixady.boarbin.slug.domain.Slug;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

public interface SlugRepository extends JpaRepository<Slug, String> {

    long countByUsedFalse();

    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO slug_pool (slug, used, created_at)
            VALUES (:slug, false, :now)
            ON CONFLICT (slug) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(
            @Param("slug") String slug,
            @Param("now") Instant now
    );

    @Query(value = """
            SELECT *
            FROM slug_pool
            WHERE used = false
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Slug> findAvailableForUpdate();
}