package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.util.Arrays;
import java.util.List;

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

    @Test
    void askForStudentID_shouldReturnCorrectInteger_whenInputIntegerInConsole() {
        when(mockInputReader.readUserInteger()).thenReturn(123);

        int expectedStudentId = 123;
        int actualStudentId = consoleOperator.askForStudentID();

        assertEquals(expectedStudentId, actualStudentId);
    }

    @Test
    void askToChooseCourseId_shouldReturnCorrectInteger_whenInputIntegerInConsole() {
        List<String> formattedCoursesList = Arrays.asList("Course 1", "Course 2", "Course 3");

        when(mockInputReader.readUserInteger()).thenReturn(2);

        int expectedCourseId = 2;
        int actualCourseId = consoleOperator.askToChooseCourseId(formattedCoursesList);

        assertEquals(expectedCourseId, actualCourseId);

        verify(mockInputReader).readUserInteger();
    }

    @Test
    void askToChooseStudentId_shouldReturnCorrectInteger_whenInputIntegerInConsole() {
        List<String> formattedStudentList = Arrays.asList("Student 1", "Student 2", "Student 3");

        when(mockInputReader.readUserInteger()).thenReturn(3);

        int expectedStudentId = 3;
        int actualStudentId = consoleOperator.askToChooseStudentId(formattedStudentList);

        assertEquals(expectedStudentId, actualStudentId);

    }

}
