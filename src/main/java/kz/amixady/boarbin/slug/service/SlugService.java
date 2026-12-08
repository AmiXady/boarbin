package kz.amixady.boarbin.slug.service;

import kz.amixady.boarbin.slug.api.SlugAllocator;
import kz.amixady.boarbin.slug.domain.Slug;
import kz.amixady.boarbin.slug.domain.exception.SlugPoolExhaustedException;
import kz.amixady.boarbin.slug.repository.SlugRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class SlugService implements SlugAllocator {

    private final SlugRepository slugRepository;
    private final Clock clock;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String allocate() {
        Slug slug = slugRepository.findAvailableForUpdate()
                .orElseThrow(SlugPoolExhaustedException::new);
        slug.markAsUsed(clock.instant());
        return slug.getSlug();
    }
}