package kz.amixady.boarbin.note.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "notes")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 16)
    private String slug;

    @Column(name = "author_id")
    private Long authorId;

    @Column(length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 32)
    private String syntax;

    @Column(name = "folder_id")
    private Long folderId;

    @Column(name = "views_left")
    private Integer viewsLeft;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private Note(
            String slug,
            Long authorId,
            String title,
            String content,
            String syntax,
            Long folderId,
            Integer viewsLeft,
            Instant expiresAt,
            Instant createdAt
    ) {
        this.slug = slug;
        this.authorId = authorId;
        this.title = title;
        this.content = content;
        this.syntax = syntax;
        this.folderId = folderId;
        this.viewsLeft = viewsLeft;
        this.expiresAt = expiresAt;
        this.createdAt = createdAt;
    }

    public static Note create(
            String slug,
            Long authorId,
            String title,
            String content,
            String syntax,
            Long folderId,
            Long ttlSeconds,
            Integer maxViews,
            Boolean burnAfterRead,
            Instant now
    ) {
        Integer resolvedViews = Boolean.TRUE.equals(burnAfterRead)
                ? Integer.valueOf(1)
                : maxViews;

        Instant resolvedExpiresAt = (ttlSeconds != null && ttlSeconds > 0)
                ? now.plusSeconds(ttlSeconds)
                : null;

        String resolvedSyntax = (syntax == null || syntax.isBlank())
                ? "plaintext"
                : syntax;

        return new Note(
                slug,
                authorId,
                title,
                content,
                resolvedSyntax,
                folderId,
                resolvedViews,
                resolvedExpiresAt,
                now
        );
    }


    // -- CHECKERS --
    public boolean isExpired(Instant now) {
        return expiresAt != null && !expiresAt.isAfter(now);
    }

    public boolean hasNoViewLimit() {
        return this.viewsLeft == null;
    }


    public boolean hasViewsLeft() {
        return hasNoViewLimit() || viewsLeft > 0;
    }

    public boolean isOwnedBy(Long userId) {
        return userId != null && userId.equals(this.authorId);
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public boolean isAvailable(Instant now) {
        return !isArchived() && !isExpired(now) && hasViewsLeft();
    }


    // -- COMMANDS --
    public void decrementViews() {
        if (viewsLeft != null && viewsLeft > 0) {
            this.viewsLeft--;
        }
    }

    public void update(String title, String content, String syntax, Instant now) {
        this.title = title;
        this.content = content;
        this.syntax = syntax;
        this.updatedAt = now;
    }

    public void archive(Instant now) {
        if (this.archivedAt == null) {
            this.archivedAt = now;
            this.updatedAt = now;
        }
    }

    public void unarchive(Instant now) {
        if (isArchived()) {
            this.archivedAt = null;
            this.updatedAt = now;
        }
    }

    public void assignFolder(Long folderId, Instant now) {
        this.folderId = folderId;
        this.updatedAt = now;
    }

    public void removeFromFolder(Instant now) {
        this.folderId = null;
        this.updatedAt = now;
    }
}
