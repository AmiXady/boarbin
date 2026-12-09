package kz.amixady.boarbin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@EnableScheduling
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableTransactionManagement(order = 100)
public class BoarbinApplication {

    public static void main(String[] args) {
        SpringApplication.run(BoarbinApplication.class, args);
    }
}
