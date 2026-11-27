package kz.amixady.boarbin.folder.domain;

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
@Table(name = "folders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Folder {

    public static final int MAX_NAME_LENGTH = 64;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(nullable = false, length = FolderName.MAX_LENGTH)
    private FolderName name;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private Folder(Long userId, FolderName name, Instant createdAt) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static Folder create(Long userId, FolderName name, Instant createdAt) {
        return new Folder(userId, name, createdAt);
    }

    public boolean isOwnedBy(Long targetUserId) {
        return targetUserId != null && targetUserId.equals(this.userId);
    }

    public void rename(FolderName name, Instant now) {
        this.updatedAt = now;
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    public boolean hasName(FolderName name) {
        return this.name.equals(name);
    }
}
