package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import org.junit.jupiter.api.Test;

class InputReaderTest {
    InputReader inputReader;

    @Test
    void readUserInput_shouldReturnCorrectString_whenInputOnlyLetters() {
        String expectedReturn = "hello";

        String inputString = "hello";

        InputStream in = new ByteArrayInputStream(inputString.getBytes());
        System.setIn(in);

        inputReader = new InputReader();

        String actualReturn = inputReader.readUserInput();

        assertEquals(expectedReturn, actualReturn);
    }

    @Test
    void readUserInput_shouldReturnCorrectString_whenInputContainsAnyChars() {
        String expectedReturn = "Abc!Hi? wasd 1234";

        String inputString = "Abc!Hi? wasd 1234";

        InputStream in = new ByteArrayInputStream(inputString.getBytes());
        System.setIn(in);

        inputReader = new InputReader();

        String actualReturn = inputReader.readUserInput();

        assertEquals(expectedReturn, actualReturn);
    }

    @Test
    void readUserInteger_shouldReturnInteger_whenInputCorrectInteger() {
        Integer expectedReturn = 1234;

        String inputString = "1234\n";

        InputStream in = new ByteArrayInputStream(inputString.getBytes());
        System.setIn(in);

        inputReader = new InputReader();

        Integer actualReturn = inputReader.readUserInteger();

        assertEquals(expectedReturn, actualReturn);
    }

    @Test
    void readUserInteger_shouldReturnSecondPassedInteger_whenInputCorrectIntegerAfterInvalidLine() {
        Integer expectedReturn = 1234;

        String inputString = "Abcd efgh\n1234\n";

        InputStream in = new ByteArrayInputStream(inputString.getBytes());
        System.setIn(in);

        inputReader = new InputReader();

        Integer actualReturn = inputReader.readUserInteger();

        assertEquals(expectedReturn, actualReturn);
    }

}
