package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOption;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Component
public class Screen {
    private static Logger logger = LogManager.getLogger(Screen.class.getName());
    InputReader inputReader;
    ConsoleOperator consoleOperator;
    Map<Integer, MenuOption> optionList;
    List<String> startScreen;
    List<String> resultScreen;
    List<String> menuOperations;

    public Screen(Map<Integer, MenuOption> optionList, InputReader inputReader, ConsoleOperator consoleOperator) {
        if (optionList == null || optionList.isEmpty()) {
            logger.error("option list is null or empty");
            throw new IllegalArgumentException("option list is null or empty");
        } else {
            this.optionList = optionList;
        }

        this.inputReader = inputReader;
        this.consoleOperator = consoleOperator;

        this.startScreen = createStartScreen();
        this.menuOperations = createMenuOperations();
    }

    @PostConstruct
    @Order(2)
    public void start() {
        consoleOperator.printStartScreen(startScreen);

        String menuNavigation = Constants.EMPTY_STRING;
        while (!menuNavigation.equals(Constants.QUIT)) {

            if (menuNavigation.equals(Constants.BACK)) {
                consoleOperator.printStartScreen(startScreen);
            }

            MenuOption menuOption = null;
            while (menuOption == null) {
                menuOption = getOptionFromList(inputReader.readUserInteger());
            }
            setResultScreen(menuOption.execute());
            consoleOperator.printResultScreen(resultScreen, menuOperations);

            menuNavigation = inputReader.readUserInput();
        }

    }

    public List<String> getStartScreen() {
        return startScreen;
    }

    public MenuOption getOptionFromList(int choiceId) {
        return optionList.get(choiceId);
    }

    public List<String> getResultScreen() {
        return resultScreen;
    }

    public void setResultScreen(List<String> resultScreen) {
        this.resultScreen = resultScreen;
    }

    private List<String> createStartScreen() {
        List<String> lines = new ArrayList<>();

        for (int i = 1; i <= optionList.size(); i++) {
            MenuOption currentOption = optionList.get(i);
            StringBuilder builder = new StringBuilder();
            builder.append(i);
            builder.append(calculateSpacesForIndexColumn(i));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(currentOption.getName());

            lines.add(builder.toString());
        }

        return lines;
    }

    private String calculateSpacesForIndexColumn(int i) {
        int spacesAmount = Constants.INDEX_COLUMN_WIDTH - String.valueOf(i).length();
        StringBuilder builder = new StringBuilder();
        for (int j = 0; j < spacesAmount; j++) {
            builder.append(Constants.SPACE);
        }
        return builder.toString();
    }

    private List<String> createMenuOperations() {
        List<String> menuOptions = new ArrayList<>();
        menuOptions.add("\'q\' - quit");
        menuOptions.add("\'b\' - retunt to start menu");
        return menuOptions;
    }

}
