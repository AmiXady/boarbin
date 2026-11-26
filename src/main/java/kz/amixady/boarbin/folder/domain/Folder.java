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

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String name;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    private Folder(Long userId, String name, Instant createdAt) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
    }

    public static Folder create(Long userId, String normalizedName, Instant createdAt) {
        return new Folder(userId, normalizedName, createdAt);
    }

    public boolean isOwnedBy(Long targetUserId) {
        return targetUserId != null && targetUserId.equals(this.userId);
    }

    public void rename(String normalizedName, Instant now) {
        this.updatedAt = now;
        this.name = Objects.requireNonNull(normalizedName, "name must not be null");
    }

    public boolean sameName(String newName){
        return this.name.equals(newName);
    }
}
