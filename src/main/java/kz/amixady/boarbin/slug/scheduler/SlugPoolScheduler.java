package kz.amixady.boarbin.slug.scheduler;


import kz.amixady.boarbin.slug.service.SlugPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.slug.pool",
        name = "scheduler-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class SlugPoolScheduler {

    private final SlugPoolService slugPoolService;

    @Scheduled(fixedDelayString = "${app.slug.pool.refill-interval}")
    public void refill() {
        slugPoolService.refill();
    }

}
