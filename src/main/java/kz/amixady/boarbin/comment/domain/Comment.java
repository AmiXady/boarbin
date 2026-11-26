package kz.amixady.boarbin.comment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "comments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "note_id", nullable = false, updatable = false)
    private Long noteId;

    @Column(name = "author_id", nullable = false, updatable = false)
    private Long authorId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private Comment(Long noteId, Long authorId, String content, Instant createdAt) {
        this.noteId = Objects.requireNonNull(noteId, "noteId must not be null");
        this.authorId = Objects.requireNonNull(authorId, "authorId must not be null");
        this.content = Objects.requireNonNull(content, "content must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static Comment create(Long noteId, Long authorId, String content, Instant createdAt) {
        return new Comment(noteId, authorId, content, createdAt);
    }

    public boolean isOwnedBy(Long userId) {
        return userId != null && userId.equals(this.authorId);
    }
    public boolean belongsToNote(Long noteId) {
        return noteId != null && noteId.equals(this.noteId);
    }
}
