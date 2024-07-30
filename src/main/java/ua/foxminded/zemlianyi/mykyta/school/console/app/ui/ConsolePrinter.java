package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;

public class ConsolePrinter {
    private static Logger logger = LogManager.getLogger(ConsolePrinter.class.getName());

    public void clearConsole() {
        System.out.print(Constants.CLEAR_CONSOLE_REGEX);
        System.out.flush();
    }

    public void printToConsole(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            logger.error("InputList is null or empty");
            return;
        }
        for (String string : lines) {
            System.out.println(string);
        }
    }

}
