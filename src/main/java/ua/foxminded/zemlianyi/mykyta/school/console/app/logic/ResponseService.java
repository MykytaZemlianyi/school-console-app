package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;

public class ResponseService {
    InputReader inputReader;
    DbManager dbManager;

    public ResponseService(InputReader inputReader, DbManager dbManager) {
        this.inputReader = inputReader;
        this.dbManager = dbManager;
    }

    public List<String> findGroupWithLessOrEqualStudent() {
        System.out.print("Please enter the maximum number of students for the group: ");
        int userResponse = inputReader.readUserInteger();
        return prepareGroupList(dbManager.findGroupsWithStudentCount(userResponse));
    }

    private List<String> prepareGroupList(List<Group> groupList) {
        List<String> lines = new ArrayList<>();
        lines.add("Group | students");
        for (Group group : groupList) {
            StringBuilder builder = new StringBuilder();
            builder.append(group.getName());
            builder.append(Constants.SPACE);
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(group.getStudentCount());
            lines.add(builder.toString());
        }
        return lines;
    }

    public List<String> findAllStudentsInCourse() {
        System.out.print("Please enter course name you want to find: ");
        String userResponse = inputReader.readUserInput();
        return prepareStudentListForStudentInCourse(dbManager.findStudentsByCourseName(userResponse));
    }

    private List<String> prepareStudentListForStudentInCourse(List<Student> studentList) {
        List<String> lines = new ArrayList<>();

        for (int i = 0; i < studentList.size(); i++) {
            Student currentStudent = studentList.get(i);
            StringBuilder builder = new StringBuilder();
            builder.append(i);
            builder.append(calculateSpacesForIndexColumn(i));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(currentStudent.getFirstName());
            builder.append(Constants.SPACE);
            builder.append(currentStudent.getLastName());

            lines.add(builder.toString());
        }

        return lines;
    }

    public String calculateSpacesForIndexColumn(int i) {
        int spacesAmount = Constants.INDEX_COLUMN_WIDTH - String.valueOf(i).length();
        StringBuilder builder = new StringBuilder();
        for (int j = 0; j < spacesAmount; j++) {
            builder.append(Constants.SPACE);
        }
        return builder.toString();
    }
}
