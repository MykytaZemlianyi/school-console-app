package ua.foxminded.zemlianyi.mykyta.school.console.app;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import ua.foxminded.zemlianyi.mykyta.school.console.app.config.ApplicationContextProperties;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(
                ApplicationContextProperties.class);

        DbService dbService = context.getBean("dbService", DbService.class);

        if (dbService.isEmpty()) {
            dbService.fillDBwithGeneratedData();
        }

        Screen screen = context.getBean("screen", Screen.class);

        screen.start();

        context.close();
    }
}
