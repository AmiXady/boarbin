package kz.amixady.boarbin.slug.service;

import kz.amixady.boarbin.slug.config.SlugPoolProperties;
import kz.amixady.boarbin.slug.repository.SlugRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class SlugPoolService {

    private final SlugPoolProperties properties;
    private final SlugGenerator slugGenerator;
    private final SlugRepository repository;
    private final Clock clock;

    public synchronized void initialize() {
        log.info("Initializing slug pool: capacity={}", properties.capacity());
        replenish(repository.countByUsedFalse());
    }

    public synchronized void refill() {
        long availableCount = repository.countByUsedFalse();

        if (availableCount <= properties.lowWatermark()) {
            log.info("Slug pool reached low watermark: available={}, threshold={}",
                    availableCount, properties.lowWatermark());
            replenish(availableCount);
        }
    }

    private void replenish(long availableCount) {
        if (availableCount >= properties.capacity()) {
            log.debug("Slug pool is already full: available={}", availableCount);
            return;
        }

        int missingCount = properties.capacity() - (int) availableCount;
        int insertedCount = populate(missingCount);

        if (insertedCount < missingCount) {
            log.warn("Slug pool partially replenished: requested={}, inserted={}",
                    missingCount, insertedCount);
        } else {
            log.info("Slug pool successfully replenished: created={}, capacity={}",
                    insertedCount, properties.capacity());
        }
    }

    private int populate(int requestedCount) {
        Instant now = clock.instant();

        int insertedCount = 0;
        int attempts = 0;
        int maxAttempts = requestedCount + properties.maxExtraAttempts();

        while (insertedCount < requestedCount && attempts < maxAttempts) {
            attempts++;

            String slug = slugGenerator.generate();

            if (repository.insertIfAbsent(slug, now) == 1) {
                insertedCount++;
            }
        }

        return insertedCount;
    }
}