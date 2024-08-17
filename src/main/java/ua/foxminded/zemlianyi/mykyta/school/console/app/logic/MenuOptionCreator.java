package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.LinkedHashMap;
import java.util.Map;

public class MenuOptionCreator {
    ResponseService responseService;

    public MenuOptionCreator(ResponseService responseService) {
        this.responseService = responseService;
    }

    public Map<Integer, MenuOption> createStartMenu() {
        Map<Integer, MenuOption> optionList = new LinkedHashMap<>();

        MenuOption option1 = new MenuOption("Find all groups with less or equal students’ number",
                responseService::findGroupWithLessOrEqualStudent);
        optionList.put(1, option1);

        MenuOption option2 = new MenuOption("Find all students related to the course with the given name",
                responseService::findAllStudentsInCourse);
        optionList.put(2, option2);

        MenuOption option3 = new MenuOption("Add a new student", responseService::addNewStudent);
        optionList.put(3, option3);

        MenuOption option4 = new MenuOption("Delete a student by the STUDENT_ID", responseService::deleteStudent);
        optionList.put(4, option4);

        MenuOption option5 = new MenuOption("Add a student to the course", responseService::addStudentToCourse);
        optionList.put(5, option5);

        MenuOption option6 = new MenuOption("Remove the student from one of their courses",
                responseService::deleteStudentFromCourse);
        optionList.put(6, option6);

        return optionList;
    }
}
