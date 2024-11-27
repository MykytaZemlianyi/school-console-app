package ua.foxminded.zemlianyi.mykyta.school.console.app.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EnableJpaRepositories(basePackages = "ua.foxminded.zemlianyi.mykyta.school.console.app.dao")
@SpringBootApplication(scanBasePackages = "ua.foxminded.zemlianyi.mykyta.school.console.app")
@EntityScan(basePackages = "ua.foxminded.zemlianyi.mykyta.school.console.app.dto")
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class);
    }
}
