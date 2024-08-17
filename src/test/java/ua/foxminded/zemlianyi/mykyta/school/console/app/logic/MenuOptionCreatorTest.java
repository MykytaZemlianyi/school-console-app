package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

class MenuOptionCreatorTest {

    @Mock
    private ResponseService responseService;

    private MenuOptionCreator menuOptionCreator;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        menuOptionCreator = new MenuOptionCreator(responseService);
    }

    @Test
    void createStartMenu_shouldCreateMenuOptionsWithExpectedNamesAndFunctions() {
        Map<Integer, MenuOption> menuOptions = menuOptionCreator.createStartMenu();

        assertNotNull(menuOptions);
        assertEquals(6, menuOptions.size());

        assertMenuOption(menuOptions.get(1), "Find all groups with less or equal students’ number",
                responseService::findGroupWithLessOrEqualStudent);
        assertMenuOption(menuOptions.get(2), "Find all students related to the course with the given name",
                responseService::findAllStudentsInCourse);
        assertMenuOption(menuOptions.get(3), "Add a new student", responseService::addNewStudent);
        assertMenuOption(menuOptions.get(4), "Delete a student by the STUDENT_ID", responseService::deleteStudent);
        assertMenuOption(menuOptions.get(5), "Add a student to the course", responseService::addStudentToCourse);
        assertMenuOption(menuOptions.get(6), "Remove the student from one of their courses",
                responseService::deleteStudentFromCourse);
    }

    private void assertMenuOption(MenuOption menuOption, String expectedName, Supplier<List<String>> expectedFunction) {
        assertEquals(expectedName, menuOption.getName());
        assertEquals(expectedFunction.get(), menuOption.execute());
    }
}
