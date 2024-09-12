package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.InputMismatchException;
import java.util.Scanner;

import org.springframework.stereotype.Component;
@Component
public class InputReader {
    private Scanner scanner;
    
    public InputReader() {
        this.scanner = new Scanner(System.in);
    }

    public String readUserInput() {
        return scanner.nextLine();
    }

    public Integer readUserInteger() {
        Integer userInteger = null;
        while (userInteger == null) {
            try {
                userInteger = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                scanner.nextLine();
            }
        }
        return userInteger;
    }
}
