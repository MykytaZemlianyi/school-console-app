package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOption;

public class Screen {
    private static Logger logger = LogManager.getLogger(Screen.class.getName());
    List<MenuOption> optionList;
    List<String> startScreen;
    List<String> resultScreen;

    public Screen(List<MenuOption> optionList) {
        this.optionList = optionList;

        this.startScreen = createStartScreen();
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
    }

    public List<MenuOption> getChoiceList() {
        return optionList;
    }

    public MenuOption getChoiceFromList(int choiceId) {
        if (choiceId >= 0 && choiceId < optionList.size()) {
            return optionList.get(choiceId);
        } else {
            return null;
        }
    }

    public void setResultScreen(List<String> resultScreen) {
        this.resultScreen = resultScreen;
    }

    public List<String> getResultScreen() {
        return resultScreen;
    }

    private List<String> createStartScreen() {
        List<String> lines = new ArrayList<>();

        for (int i = 0; i < optionList.size(); i++) {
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

    private void clearConsole() {
        System.out.print(Constants.CLEAR_CONSOLE_REGEX);
        System.out.flush();
    }
}
