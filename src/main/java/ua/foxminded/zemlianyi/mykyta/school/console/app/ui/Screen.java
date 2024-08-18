package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOption;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class Screen {
    private static Logger logger = LogManager.getLogger(Screen.class.getName());
    InputReader inputReader;
    Map<Integer, MenuOption> optionList;
    List<String> startScreen;
    List<String> resultScreen;
    List<String> menuOperations;

    public Screen(Map<Integer, MenuOption> optionList, InputReader inputReader) {
        if (optionList == null || optionList.isEmpty()) {
            logger.error("option list is null or empty");
            throw new IllegalArgumentException("option list is null or empty");
        } else {
            this.optionList = optionList;
        }

        this.inputReader = inputReader;

        this.startScreen = createStartScreen();
        this.menuOperations = createMenuOperations();
    }

    public void start() {
        printStartScreen();

        String menuNavigation = Constants.EMPTY_STRING;
        while (!menuNavigation.equals("q")) {

            if (menuNavigation.equals("b")) {
                printStartScreen();
            }

            MenuOption menuOption = null;
            while (menuOption == null) {
                menuOption = getChoiceFromList(inputReader.readUserInteger());
            }
            setResultScreen(menuOption.execute());
            printResultScreen();

            menuNavigation = inputReader.readUserInput();
        }

    }

    public List<String> getStartScreen() {
        return startScreen;
    }

    public void printStartScreen() {
        clearConsole();
        printToConsole(startScreen);
    }

    public void printResultScreen() {
        clearConsole();
        printToConsole(resultScreen);
        printToConsole(menuOperations);
    }

    public Map<Integer, MenuOption> getChoiceList() {
        return optionList;
    }

    public MenuOption getChoiceFromList(int choiceId) {
        return optionList.get(choiceId);
    }

    public void setResultScreen(List<String> resultScreen) {
        this.resultScreen = resultScreen;
    }

    private List<String> createStartScreen() {
        List<String> lines = new ArrayList<>();

        for (int i = 1; i < optionList.size(); i++) {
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

    private void printToConsole(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            logger.error("InputList is null or empty");
            return;
        }
        for (String string : lines) {
            System.out.println(string);
        }
    }

    private List<String> createMenuOperations() {
        List<String> menuOperations = new ArrayList<>();
        menuOperations.add("\'q\' - to quit");
        menuOperations.add("\'b\' - to retunt to start menu");
        return menuOperations;
    }

    private void clearConsole() {
        System.out.print(Constants.CLEAR_CONSOLE_REGEX);
        System.out.flush();
    }

}
