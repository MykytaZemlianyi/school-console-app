package ua.foxminded.zemlianyi.mykyta.school.console.app.main;

import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

@Profile("!test")
@Component
public class ApplicationInitializer {
    private Screen screen;
    private DbService dbService;

    public ApplicationInitializer(Screen screen, DbService dbService) {
        this.screen = screen;
        this.dbService = dbService;
    }

    @PostConstruct
    @Order(1)
    public void populateDatabase() {
        if (dbService.isEmpty()) {
            dbService.fillDBwithGeneratedData();
        }
    }

    @PostConstruct
    @Order(2)
    public void startApplication() {
        screen.start();
    }

}
