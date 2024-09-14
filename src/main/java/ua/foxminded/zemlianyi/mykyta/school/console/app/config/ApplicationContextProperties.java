package ua.foxminded.zemlianyi.mykyta.school.console.app.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOption;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOptionCreator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.ConsoleOperator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

@Configuration
@ComponentScan("ua.foxminded.zemlianyi.mykyta.school.console.app")
@PropertySource("classpath:application.properties")
@EnableJpaRepositories(basePackages = "ua.foxminded.zemlianyi.mykyta.school.console.app", entityManagerFactoryRef = "entityManagerFactory")
public class ApplicationContextProperties {

    @Bean
    Screen screen(MenuOptionCreator menuOptionCreator, InputReader inputReader, ConsoleOperator consoleOperator) {
        Map<Integer, MenuOption> optionList = menuOptionCreator.createStartMenu();
        return new Screen(optionList, inputReader, consoleOperator);
    }
}
