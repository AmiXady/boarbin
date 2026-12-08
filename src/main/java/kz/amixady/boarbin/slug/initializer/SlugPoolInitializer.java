package kz.amixady.boarbin.slug.initializer;

import kz.amixady.boarbin.slug.service.SlugPoolService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.slug.pool",
        name = "initializer-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class SlugPoolInitializer implements ApplicationRunner {

    private final SlugPoolService slugPoolService;

    @Override
    public void run(ApplicationArguments args) {
        slugPoolService.initialize();
    }
}