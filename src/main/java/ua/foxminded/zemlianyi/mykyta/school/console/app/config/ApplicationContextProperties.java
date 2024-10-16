package ua.foxminded.zemlianyi.mykyta.school.console.app.config;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOption;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOptionCreator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.ConsoleOperator;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.Screen;

@Configuration
@EnableTransactionManagement
public class ApplicationContextProperties {

    @Bean
    Screen screen(MenuOptionCreator menuOptionCreator, InputReader inputReader, ConsoleOperator consoleOperator) {
        Map<Integer, MenuOption> optionList = menuOptionCreator.createStartMenu();
        return new Screen(optionList, inputReader, consoleOperator);
    }
}
