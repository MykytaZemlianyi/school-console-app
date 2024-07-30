package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.io.Console;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConsolePrinter {
    private final Console console;
    private static Logger logger = LogManager.getLogger(ConsolePrinter.class.getName());

    public ConsolePrinter() {
        this.console = System.console();
    }

    public void clearConsole() {
        if (console != null) {
            console.flush();
        }
    }

    public void printToConsole(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            logger.error("InputList is null or empty");
            return;
        }
        for (String string : lines) {
            console.writer().print(string);
        }
    }

}
