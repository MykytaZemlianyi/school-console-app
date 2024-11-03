package ua.foxminded.zemlianyi.mykyta.school.console.app.main;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

@Profile("!test")
@Component
public class ApplicationInitializer implements ApplicationRunner {
    private static Logger logger = LogManager.getLogger(ApplicationInitializer.class.getName());
    private Screen screen;

    public ApplicationInitializer(Screen screen) {
        this.screen = screen;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        startApplication();
    }

    private void startApplication() {
        logger.info("Starting aplication");
        screen.start();
    }

}
