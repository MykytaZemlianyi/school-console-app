package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.ConsoleOperator;

class MenuOptionCreatorTest {

    @Mock
    private ResponseService responseService;

    @Mock
    private ConsoleOperator consoleOperator;

    @InjectMocks
    private MenuOptionCreator menuOptionCreator;

    private Map<Integer, MenuOption> optionList;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        optionList = menuOptionCreator.createStartMenu();
    }

    @Test
    void testOption1FindGroupsWithLessOrEqualStudents() {
        when(consoleOperator.askForMaxStudentsInGroup()).thenReturn(10);

        optionList.get(1).execute();

        verify(consoleOperator).askForMaxStudentsInGroup();
        verify(responseService).findGroupWithLessOrEqualStudent(10);
    }

    @Test
    void testOption2FindStudentsByCourseName() {
        when(consoleOperator.askForCourseName()).thenReturn("Math");

        optionList.get(2).execute();

        verify(consoleOperator).askForCourseName();
        verify(responseService).findAllStudentsInCourse("Math");
    }

    @Test
    void testOption3AddNewStudent() {
        Student newStudent = new Student();
        when(consoleOperator.askForNewStudentInfo()).thenReturn(newStudent);

        optionList.get(3).execute();

        verify(consoleOperator).askForNewStudentInfo();
        verify(responseService).addNewStudent(newStudent);
    }

    @Test
    void testOption4DeleteStudentById() {
        when(consoleOperator.askForStudentID()).thenReturn(1);

        optionList.get(4).execute();

        verify(consoleOperator).askForStudentID();
        verify(responseService).deleteStudent(1);
    }

    @Test
    void testOption5AddStudentToCourse() {
        when(consoleOperator.askToChooseCourseId(anyList())).thenReturn(1);
        when(consoleOperator.askToChooseStudentId(anyList())).thenReturn(1);

        optionList.get(5).execute();

        verify(consoleOperator).askToChooseCourseId(anyList());
        verify(consoleOperator).askToChooseStudentId(anyList());
        verify(responseService).addStudentToCourse(1, 1);
    }

    @Test
    void testOption6RemoveStudentFromCourse() {
        when(consoleOperator.askForStudentID()).thenReturn(1);
        when(consoleOperator.askToChooseCourseId(anyList())).thenReturn(1);

        optionList.get(6).execute();

        verify(consoleOperator).askForStudentID();
        verify(responseService).getFormattedCourseListForStudent(1);
        verify(consoleOperator).askToChooseCourseId(anyList());
        verify(responseService).deleteStudentFromCourse(1, 1);
    }
}
