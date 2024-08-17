package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.ui.InputReader;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class ResponseService {
    private static Logger logger = LogManager.getLogger(ResponseService.class.getName());
    private InputReader inputReader;
    private StudentDbManager studentDbManager;
    private GroupDbManager groupDbManager;
    private CourseDbManager courseDbManager;

    public ResponseService(InputReader inputReader, StudentDbManager studentDbManager, GroupDbManager groupDbManager,
            CourseDbManager courseDbManager) {
        this.inputReader = inputReader;
        this.studentDbManager = studentDbManager;
        this.groupDbManager = groupDbManager;
        this.courseDbManager = courseDbManager;

    }

    public List<String> findGroupWithLessOrEqualStudent() {
        System.out.print("Please enter the maximum number of students for the group: ");
        int userResponse = inputReader.readUserInteger();
        return prepareGroupList(groupDbManager.findGroupsWithStudentCount(userResponse));
    }

    private List<String> prepareGroupList(List<Group> groupList) {
        List<String> lines = new ArrayList<>();
        lines.add("Group | Students");
        for (Group group : groupList) {
            StringBuilder builder = new StringBuilder();
            builder.append(group.getGroupName());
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
        return prepareStudentListForStudentInCourse(studentDbManager.findStudentsByCourseName(userResponse));
    }

    private List<String> prepareStudentListForStudentInCourse(List<Student> studentList) {
        List<String> lines = new ArrayList<>();

        for (int i = 0; i < studentList.size(); i++) {
            Student currentStudent = studentList.get(i);
            StringBuilder builder = new StringBuilder();
            builder.append(currentStudent.getStudentId());
            builder.append(calculateSpacesForIndexColumn(currentStudent.getStudentId()));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(currentStudent.getFirstName());
            builder.append(Constants.SPACE);
            builder.append(currentStudent.getLastName());

            lines.add(builder.toString());
        }

        return lines;
    }

    public List<String> addNewStudent() {
        List<String> lines = new ArrayList<>();
        System.out.print("Please enter student first name: ");
        String firstName = inputReader.readUserInput();
        System.out.print("Please enter student last name: ");
        String lastName = inputReader.readUserInput();
        System.out.print("Please enter groupId for student: ");
        Integer groupId = inputReader.readUserInteger();

        studentDbManager.addNewStudent(prepareStudentObject(firstName, lastName, groupId));

        lines.add("Student added successfully");
        return lines;
    }

    private Student prepareStudentObject(String firstName, String lastName, Integer groupId) {
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setGroupId(groupId);
        return student;
    }

    public List<String> deleteStudent() {
        List<String> lines = new ArrayList<>();
        System.out.println("Please enter student Id you want to delete: ");

        int studentId = inputReader.readUserInteger();

        studentDbManager.deleteStudent(studentId);
        lines.add("Student deleted successfully");
        return lines;
    }

    public List<String> addStudentToCourse() {
        List<String> lines = new ArrayList<>();
        List<Course> courseList = courseDbManager.getCourses();

        printToConsole(prepareCourseListToPrint(courseList));

        System.out.print("Select course: ");
        int courseId = inputReader.readUserInteger();

        List<Student> studentList = studentDbManager.findStudentsThatAreNotOnCourse(courseId);
        printToConsole(prepareStudentListForStudentInCourse(studentList));
        System.out.print("Select student: ");
        int studentId = inputReader.readUserInteger();

        studentDbManager.assignStudentToCourses(prepareStudent(studentId, courseId));
        lines.add("Student added to the course successfully");
        return lines;
    }

    private Student prepareStudent(int studentId, int courseId) {
        Student student = new Student();
        student.addCourseId(courseId);
        student.setStudentId(studentId);
        return student;
    }

    private List<String> prepareCourseListToPrint(List<Course> courseList) {
        List<String> lines = new ArrayList<>();
        lines.add("Id | Course name");

        for (int i = 0; i < courseList.size(); i++) {
            Course course = courseList.get(i);
            StringBuilder builder = new StringBuilder();

            builder.append(course.getCourseId());
            builder.append(calculateSpacesForIndexColumn(course.getCourseId()));
            builder.append(Constants.PIPE);
            builder.append(course.getName());
            lines.add(builder.toString());
        }

        return lines;
    }

    public List<String> deleteStudentFromCourse() {
        List<String> lines = new ArrayList<>();

        System.out.println("Select student: ");
        int studentId = inputReader.readUserInteger();
        List<Course> courseList = courseDbManager.getCoursesForStudent(studentId);
        printToConsole(prepareCourseListToPrint(courseList));
        System.out.println("Select course you want to remove: ");
        int courseId = inputReader.readUserInteger();

        studentDbManager.removeStudentFromCourse(studentId, courseId);

        lines.add("student removed from course successfully");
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

    private void printToConsole(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            logger.error("InputList is null or empty");
            return;
        }
        for (String string : lines) {
            System.out.println(string);
        }
    }
}
