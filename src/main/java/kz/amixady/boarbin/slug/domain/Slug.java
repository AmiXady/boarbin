package kz.amixady.boarbin.slug.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "slug_pool")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Slug {

    @Id
    @Column(nullable = false, length = 16, updatable = false)
    private String slug;

    @Column(nullable = false)
    private boolean used;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "used_at")
    private Instant usedAt;

    public static Slug create(String value, Instant now) {
        Slug slug = new Slug();
        slug.slug = value;
        slug.used = false;
        slug.createdAt = now;
        return slug;
    }

    public void markAsUsed(Instant now) {
        if (used) {
            throw new IllegalStateException("Slug is already used");
        }

        this.used = true;
        this.usedAt = now;
    }
}