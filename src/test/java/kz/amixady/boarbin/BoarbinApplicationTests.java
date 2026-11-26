package kz.amixady.boarbin;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BoarbinApplicationTests {

    @Test
    @Disabled("Enable after PostgreSQL container and initial Flyway migration are configured")
    void contextLoads() {
    }
}
