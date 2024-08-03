package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

public class MenuOptionCreator {
    ResponseService responseService;

    public MenuOptionCreator(ResponseService responseService) {
        this.responseService = responseService;
    }

    public List<MenuOption> createStartMenu() {
        List<MenuOption> optionList = new ArrayList<>();

        MenuOption option1 = new MenuOption("Find all groups with less or equal students’ number",
                responseService::findGroupWithLessOrEqualStudent);
        optionList.add(option1);

        MenuOption option2 = new MenuOption("Find all students related to the course with the given name",
                responseService::findAllStudentsInCourse);
        optionList.add(option2);

        MenuOption option3 = new MenuOption("Add a new student", responseService::addNewStudent);
        optionList.add(option3);

        MenuOption option4 = new MenuOption("Delete a student by the STUDENT_ID", responseService::deleteStudent);
        optionList.add(option4);

        MenuOption option5 = new MenuOption("Add a student to the course", responseService::addStudentToCourse);
        optionList.add(option5);

        MenuOption option6 = new MenuOption("Remove the student from one of their courses",
                responseService::deleteStudentFromCourse);
        optionList.add(option6);

        return optionList;
    }
}
