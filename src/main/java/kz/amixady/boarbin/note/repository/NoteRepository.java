package kz.amixady.boarbin.note.repository;

import kz.amixady.boarbin.note.domain.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {
    Optional<Note> findBySlug(String slug);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Note n SET n.folderId = null WHERE n.folderId = :folderId")
    int clearFolderId(@Param("folderId") Long folderId);

}
