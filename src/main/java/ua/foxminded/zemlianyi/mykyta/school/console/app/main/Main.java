package ua.foxminded.zemlianyi.mykyta.school.console.app.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "ua.foxminded.zemlianyi.mykyta.school.console.app")
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class);
    }
}
