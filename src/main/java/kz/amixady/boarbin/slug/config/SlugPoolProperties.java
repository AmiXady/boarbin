package kz.amixady.boarbin.slug.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.slug.pool")
public record SlugPoolProperties(
        int capacity,
        int lowWatermark,
        int maxExtraAttempts,
        Duration refillInterval
) {
}