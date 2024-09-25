package ua.foxminded.zemlianyi.mykyta.school.console.app.ui;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Component
public class ConsoleOperator {
    private static Logger logger = LogManager.getLogger(ConsoleOperator.class.getName());
    private InputReader inputReader;

    public ConsoleOperator(InputReader inputReader) {
        this.inputReader = inputReader;
    }

    public void printStartScreen(List<String> startScreen) {
        clearConsole();
        printToConsole(startScreen);
    }

    public void printResultScreen(List<String> resultScreen, List<String> menuOperations) {
        clearConsole();
        printToConsole(resultScreen);
        printToConsole(menuOperations);
    }

    public Integer askForMaxStudentsInGroup() {
        System.out.print("Please enter the maximum number of students for the group: ");
        return inputReader.readUserInteger();
    }

    public String askForCourseName() {

        System.out.print("Please enter course name you want to find: ");
        return inputReader.readUserInput();
    }

    public Student askForNewStudentInfo() {
        Student newStudent = new Student();
        while (newStudent.getFirstName() == null) {
            try {
                System.out.print("Please enter student first name: ");
                newStudent.setFirstName(inputReader.readUserInput());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        while (newStudent.getLastName() == null) {
            try {
                System.out.print("Please enter student last name: ");
                newStudent.setLastName(inputReader.readUserInput());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }

        System.out.print("Please enter groupId for student: ");
        newStudent.setGroupId(inputReader.readUserInteger());

        return newStudent;
    }

    public int askForStudentID() {
        System.out.println("Please enter student Id you want to delete: ");
        return inputReader.readUserInteger();
    }

    public int askToChooseCourseId(List<String> formattedCoursesList) {
        printToConsole(formattedCoursesList);
        System.out.print("Select course: ");
        return inputReader.readUserInteger();
    }

    public int askToChooseStudentId(List<String> formattedStudentList) {
        printToConsole(formattedStudentList);
        System.out.print("Select student: ");
        return inputReader.readUserInteger();
    }

    private void printToConsole(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            logger.error("InputList is null or empty");
            return;
        }
        for (String string : lines) {
            System.out.println(string);
        }
    }

    private void clearConsole() {
        System.out.print(Constants.CLEAR_CONSOLE_REGEX);
        System.out.flush();
    }
}
