package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.ConsoleOperator;

@Service
public class MenuOptionCreator {
    private static Logger logger = LogManager.getLogger(MenuOptionCreator.class.getName());
    ResponseService responseService;
    ConsoleOperator consoleOperator;

    public MenuOptionCreator(ResponseService responseService, ConsoleOperator consoleOperator) {
        this.responseService = responseService;
        this.consoleOperator = consoleOperator;
    }

    public Map<Integer, MenuOption> createStartMenu() {
        logger.info("creating start menu options");
        Map<Integer, MenuOption> optionList = new LinkedHashMap<>();

        MenuOption option1 = new MenuOption("Find all groups with less or equal students’ number", () -> {
            Integer maxStudentInGroup = consoleOperator.askForMaxStudentsInGroup();
            return responseService.findGroupWithLessOrEqualStudent(maxStudentInGroup);
        });
        optionList.put(1, option1);

        MenuOption option2 = new MenuOption("Find all students related to the course with the given name", () -> {
            String courseName = consoleOperator.askForCourseName();
            return responseService.findAllStudentsInCourse(courseName);
        });
        optionList.put(2, option2);

        MenuOption option3 = new MenuOption("Add a new student", () -> {
            Student newStudent = consoleOperator.askForNewStudentInfo();
            return responseService.addNewStudent(newStudent);
        });
        optionList.put(3, option3);

        MenuOption option4 = new MenuOption("Delete a student by the STUDENT_ID", () -> {
            int studentId = consoleOperator.askForStudentID();
            return responseService.deleteStudent(studentId);
        });
        optionList.put(4, option4);

        MenuOption option5 = new MenuOption("Add a student to the course", () -> {
            int courseId = consoleOperator.askToChooseCourseId(responseService.getFormattedCourseList());
            int studentId = consoleOperator
                    .askToChooseStudentId(responseService.getFormattedStudentListForStudentsNotOnCourse(courseId));
            return responseService.addStudentToCourse(studentId, courseId);
        });
        optionList.put(5, option5);

        MenuOption option6 = new MenuOption("Remove the student from one of their courses", () -> {
            int studentId = consoleOperator.askForStudentID();
            List<String> formattedCourseList = responseService.getFormattedCourseListForStudent(studentId);
            int courseId = consoleOperator.askToChooseCourseId(formattedCourseList);
            return responseService.deleteStudentFromCourse(studentId, courseId);
        });

        optionList.put(6, option6);

        return optionList;
    }
}
