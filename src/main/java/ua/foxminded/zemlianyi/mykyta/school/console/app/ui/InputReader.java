package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.Scanner;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class InputReader {
    private Scanner scanner;
    private static Logger logger = LogManager.getLogger(InputReader.class.getName());

    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    public String readUserInput() {
        return scanner.nextLine();
    }

    public Integer readUserInteger() {
        String userInput = readUserInput();
        Integer convertedInput = convertInputStringToInt(userInput);

        if (convertedInput == null) {
            convertedInput = readUserInteger();
        }

        return convertedInput;
    }

    private Integer convertInputStringToInt(String userInput) {
        Integer convertToInt = null;
        try {
            convertToInt = Integer.parseInt(userInput);
        } catch (NumberFormatException e) {
            logger.error("unable to convert {} to integer: {}", userInput, e);
        }
        return convertToInt;
    }

}
