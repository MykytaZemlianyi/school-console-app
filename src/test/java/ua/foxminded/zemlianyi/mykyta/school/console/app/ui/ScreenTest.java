package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.MenuOption;

class ScreenTest {

    InputReader mockInputReader = mock(InputReader.class);
    ConsoleOperator consoleOperator = new ConsoleOperator(mockInputReader);

    Screen screen;

    Map<Integer, MenuOption> menuOptionList;

    @BeforeEach
    void setUp() {
        menuOptionList = new HashMap<>();

        MenuOption menuOption1 = new MenuOption("TestOption 1", () -> {
            return (Arrays.asList("responce 1"));
        });
        menuOptionList.put(1, menuOption1);

        MenuOption menuOption2 = new MenuOption("TestOption 2", () -> {
            return (Arrays.asList("responce 2"));
        });
        menuOptionList.put(2, menuOption2);

        MenuOption menuOption3 = new MenuOption("TestOption 3", () -> {
            return (Arrays.asList("responce 3"));
        });
        menuOptionList.put(3, menuOption3);

        screen = new Screen(menuOptionList, mockInputReader, consoleOperator);
    }

    @Test
    void ScreenCounstructor_shouldThrowIllegalArgumentException_whenOptionMapIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            screen = new Screen(null, mockInputReader, consoleOperator);
        });

    }

    @Test
    void ScreenCounstructor_shouldThrowIllegalArgumentException_whenOptionMapIsEmpty() {
        Map<Integer, MenuOption> emptyOptionList = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> {
            screen = new Screen(emptyOptionList, mockInputReader, consoleOperator);
        });

    }

    @Test
    void resultScreen_shouldContainCorrectResult_whenChosenCorrectOption() {
        when(mockInputReader.readUserInteger()).thenReturn(1);
        when(mockInputReader.readUserInput()).thenReturn("q");

        List<String> expectedResultScreen = new ArrayList<>(Arrays.asList("responce 1"));

        screen.start();

        List<String> actualResultScreen = screen.getResultScreen();

        assertEquals(expectedResultScreen, actualResultScreen);
    }

    @Test
    void resultScreen_shouldContainCorrectResult_whenIncorrectOptionsChosenBeforeCorrect() {
        when(mockInputReader.readUserInteger()).thenReturn(10, 15, 2);
        when(mockInputReader.readUserInput()).thenReturn("q");

        List<String> expectedResultScreen = new ArrayList<>(Arrays.asList("responce 2"));

        screen.start();

        List<String> actualResultScreen = screen.getResultScreen();

        assertEquals(expectedResultScreen, actualResultScreen);
    }

    @Test
    void start_shouldGoBackAndChooseAnotherOption_whenUserChooseOption1ThenGoBackThenOption2() {
        when(mockInputReader.readUserInteger()).thenReturn(1, 2);
        when(mockInputReader.readUserInput()).thenReturn("b", "q");

        List<String> expectedResultScreen = new ArrayList<>(Arrays.asList("responce 2"));

        screen.start();

        List<String> actualResultScreen = screen.getResultScreen();

        assertEquals(expectedResultScreen, actualResultScreen);
    }

    @Test
    void getStartScreen_shouldReturnCorrectStartScreen_whenInputCorrectOptionList() {
        List<String> expectedStartScreen = new ArrayList<>(
                Arrays.asList("1  | TestOption 1", "2  | TestOption 2", "3  | TestOption 3"));

        List<String> actualStartScreen = screen.getStartScreen();

        assertEquals(expectedStartScreen, actualStartScreen);
    }

}
