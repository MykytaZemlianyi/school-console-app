package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class ResponseService {
    private StudentDbManager studentDbManager;
    private GroupDbManager groupDbManager;
    private CourseDbManager courseDbManager;

    public ResponseService(StudentDbManager studentDbManager, GroupDbManager groupDbManager,
            CourseDbManager courseDbManager) {
        this.studentDbManager = studentDbManager;
        this.groupDbManager = groupDbManager;
        this.courseDbManager = courseDbManager;

    }

    public List<String> findGroupWithLessOrEqualStudent(Integer maxStudentsInGroup) {
        return prepareGroupList(groupDbManager.findGroupsWithStudentCount(maxStudentsInGroup));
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

    public List<String> findAllStudentsInCourse(String courseName) {
        return prepareStudentListForStudentInCourse(studentDbManager.findStudentsByCourseName(courseName));
    }

    private List<String> prepareStudentListForStudentInCourse(List<Student> studentList) {
        List<String> lines = new ArrayList<>();
        lines.add("ID | Student");
        for (Student student : studentList) {
            StringBuilder builder = new StringBuilder();
            builder.append(student.getStudentId());
            builder.append(calculateSpacesForIndexColumn(student.getStudentId()));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(student.getFirstName());
            builder.append(Constants.SPACE);
            builder.append(student.getLastName());

            lines.add(builder.toString());
        }

        return lines;
    }

    public List<String> addNewStudent(Student newStudent) {
        List<String> lines = new ArrayList<>();
        studentDbManager.addNewStudent(newStudent);

        lines.add("Student added successfully");
        return lines;
    }

    public List<String> deleteStudent(int studentId) {
        List<String> lines = new ArrayList<>();
        studentDbManager.deleteStudent(studentId);
        lines.add("Student deleted successfully");
        return lines;
    }

    public List<String> addStudentToCourse(int studentId, int courseId) {
        List<String> lines = new ArrayList<>();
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

    public List<String> getFormattedCourseList() {
        return prepareCourseListToPrint(getCourseList());
    }

    private List<Course> getCourseList() {
        return courseDbManager.getCourses();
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

    public List<String> getFormattedStudentListForStudentsNotOnCourse(int courseId) {
        return prepareStudentListForStudentInCourse(studentDbManager.findStudentsThatAreNotOnCourse(courseId));
    }

    public List<String> getFormattedCourseListForStudent(int studentId) {

        return prepareCourseListToPrint(courseDbManager.getCoursesForStudent(studentId));
    }

    public List<String> deleteStudentFromCourse(int studentId, int courseId) {
        List<String> lines = new ArrayList<>();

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
}
