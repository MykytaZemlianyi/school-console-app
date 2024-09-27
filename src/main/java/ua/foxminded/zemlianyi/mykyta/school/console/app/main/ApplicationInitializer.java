package ua.foxminded.zemlianyi.mykyta.school.console.app.main;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.DbService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

@Profile("!test")
@Component
public class ApplicationInitializer implements ApplicationRunner {
    private Screen screen;
    private DbService dbService;

    public ApplicationInitializer(Screen screen, DbService dbService) {
        this.screen = screen;
        this.dbService = dbService;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        populateDatabase();

        startApplication();

    }

    private void populateDatabase() {
        if (dbService.isEmpty()) {
            dbService.fillDBwithGeneratedData();
        }
    }

    private void startApplication() {
        screen.start();
    }

}
