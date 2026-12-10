package kz.amixady.boarbin.note.domain;

import jakarta.persistence.*;
import kz.amixady.boarbin.note.domain.exception.InvalidNoteException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "notes")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Note {

    public static final int MAX_TAGS = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 16)
    private String slug;

    @Column(name = "user_id")
    private Long userId;

    @Column(length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false, length = 32)
    private String syntax;

    @Column(name = "folder_id")
    private Long folderId;

    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "note_tags",
            joinColumns = @JoinColumn(name = "note_id")
    )
    @Column(name = "tag", nullable = false, length = NoteTag.MAX_LENGTH)
    private Set<NoteTag> tags = new HashSet<>();

    @Column(name = "views_left")
    private Integer viewsLeft;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "archived_at")
    private Instant archivedAt;

    @Column(name = "pinned_at")
    private Instant pinnedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private Note(
            String slug,
            Long userId,
            String title,
            String content,
            String syntax,
            Long folderId,
            Set<NoteTag> tags,
            Integer viewsLeft,
            Instant expiresAt,
            Instant createdAt
    ) {
        this.slug = slug;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.syntax = syntax;
        this.folderId = folderId;
        this.tags = new HashSet<>(tags);
        this.viewsLeft = viewsLeft;
        this.expiresAt = expiresAt;
        this.pinnedAt = null;
        this.createdAt = createdAt;
    }

    // -- FACTORY METHODS --

    public static Note createAnonymous(
            String slug,
            String title,
            String content,
            String syntax,
            Long ttlSeconds,
            Integer maxViews,
            Boolean burnAfterRead,
            Instant now
    ) {
        return create(slug, null, title, content, syntax, null, List.of(),
                ttlSeconds, maxViews, burnAfterRead, now);
    }

    public static Note createAuthored(
            String slug,
            Long userId,
            String title,
            String content,
            String syntax,
            Long folderId,
            List<String> tags,
            Long ttlSeconds,
            Integer maxViews,
            Boolean burnAfterRead,
            Instant now
    ) {
        Objects.requireNonNull(userId, "User ID must not be null");

        return create(slug, userId, title, content, syntax, folderId, tags,
                ttlSeconds, maxViews, burnAfterRead, now);
    }

    private static Note create(
            String slug,
            Long userId,
            String title,
            String content,
            String syntax,
            Long folderId,
            List<String> tags,
            Long ttlSeconds,
            Integer maxViews,
            Boolean burnAfterRead,
            Instant now
    ) {
        Integer resolvedViews = Boolean.TRUE.equals(burnAfterRead)
                ? Integer.valueOf(1) : maxViews;

        Instant resolvedExpiresAt = (ttlSeconds != null && ttlSeconds > 0)
                ? now.plusSeconds(ttlSeconds) : null;

        String resolvedSyntax = (syntax == null || syntax.isBlank())
                ? "plaintext" : syntax;

        return new Note(slug, userId, title, content, resolvedSyntax, folderId,
                resolveTags(tags), resolvedViews, resolvedExpiresAt, now);
    }

    // -- CHECKERS --

    public boolean isExpired(Instant now) {
        return expiresAt != null && !expiresAt.isAfter(now);
    }

    public boolean hasNoViewLimit() {
        return viewsLeft == null;
    }

    public boolean hasViewsLeft() {
        return hasNoViewLimit() || viewsLeft > 0;
    }

    public boolean isOwnedBy(Long userId) {
        return userId != null && userId.equals(this.userId);
    }

    public boolean isArchived() {
        return archivedAt != null;
    }

    public boolean isAvailable(Instant now) {
        return !isArchived() && !isExpired(now) && hasViewsLeft();
    }

    public Set<NoteTag> getTags() {
        return Set.copyOf(tags);
    }

    public boolean isPinned() {
        return this.pinnedAt != null;
    }

    // -- COMMANDS --

    public void update(
            String title,
            String content,
            String syntax,
            List<String> tags,
            Instant now
    ) {
        Set<NoteTag> resolvedTags = resolveTags(tags);

        this.title = title;
        this.content = content;
        this.syntax = syntax;
        this.tags.clear();
        this.tags.addAll(resolvedTags);
        this.updatedAt = now;
    }

    public void archive(Instant now) {
        if (!isArchived()) {
            this.archivedAt = now;
            this.updatedAt = now;
            unpin();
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

    public void pin(Instant now) {
        if (!isPinned()) {
            this.pinnedAt = Objects.requireNonNull(now);
        }
    }

    public void unpin() {
        this.pinnedAt = null;
    }

    // -- HELPERS --

    private static Set<NoteTag> resolveTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return Set.of();
        }

        if (tags.size() > MAX_TAGS) {
            throw InvalidNoteException.tooManyTags(MAX_TAGS);
        }

        return tags.stream()
                .map(NoteTag::new)
                .collect(Collectors.toSet());
    }
}