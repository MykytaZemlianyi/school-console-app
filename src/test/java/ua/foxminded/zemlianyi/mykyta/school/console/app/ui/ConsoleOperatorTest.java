package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class ConsoleOperatorTest {

    @Mock
    InputReader mockInputReader;
    ConsoleOperator consoleOperator;

    @BeforeEach
    void setUp() {
        mockInputReader = mock(InputReader.class);
        consoleOperator = new ConsoleOperator(mockInputReader);
    }

    @Test
    void askForMaxStudentsInGroup_shouldReturnCorrectInteger_whenInputIntegerInConsole() {
        when(mockInputReader.readUserInteger()).thenReturn(10);

        Integer expectedInt = 10;
        Integer actualInt = consoleOperator.askForMaxStudentsInGroup();

        assertEquals(expectedInt, actualInt);
    }

    @Test
    void askForCourseName_shouldReturnCorrectCourseName_whenInputStringIsCorrect() {
        when(mockInputReader.readUserInput()).thenReturn("Biology");

        String expectedString = "Biology";
        String actualString = consoleOperator.askForCourseName();

        assertEquals(expectedString, actualString);
    }

    @Test
    void askForNewStudentInfo_shouldReturnCorrectStudent_whenInputCorrectData() {
        Student expectedStudent = new Student();
        expectedStudent.setFirstName("Mykyta");
        expectedStudent.setLastName("Zemlianyi");
        expectedStudent.setGroupId(1);

        when(mockInputReader.readUserInput()).thenReturn("Mykyta", "Zemlianyi");
        when(mockInputReader.readUserInteger()).thenReturn(1);

        Student actualStudent = consoleOperator.askForNewStudentInfo();

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void askForNewStudentInfo_shouldReturnCorrectStudent_whenInputInvalidName() {
        Student expectedStudent = new Student();
        expectedStudent.setFirstName("Mykyta");
        expectedStudent.setLastName("Zemlianyi");
        expectedStudent.setGroupId(1);

        when(mockInputReader.readUserInput()).thenReturn("", "Mykyta", "Zemlianyi");
        when(mockInputReader.readUserInteger()).thenReturn(1);

        Student actualStudent = consoleOperator.askForNewStudentInfo();

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void askForNewStudentInfo_shouldReturnCorrectStudent_whenInputInvalidLastName() {
        Student expectedStudent = new Student();
        expectedStudent.setFirstName("Mykyta");
        expectedStudent.setLastName("Zemlianyi");
        expectedStudent.setGroupId(1);

        when(mockInputReader.readUserInput()).thenReturn("Mykyta", "", "Zemlianyi");
        when(mockInputReader.readUserInteger()).thenReturn(1);

        Student actualStudent = consoleOperator.askForNewStudentInfo();

        assertEquals(expectedStudent, actualStudent);
    }

}
