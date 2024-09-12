package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

@Component
public class ResponseService {
    private StudentDbManager studentDbManager;
    private GroupDbManager groupDbManager;
    private CourseDbManager courseDbManager;
    private DataPreparator dataPreparator;

    public ResponseService(StudentDbManager studentDbManager, GroupDbManager groupDbManager,
            CourseDbManager courseDbManager, DataPreparator dataPreparator) {
        this.studentDbManager = studentDbManager;
        this.groupDbManager = groupDbManager;
        this.courseDbManager = courseDbManager;
        this.dataPreparator = dataPreparator;

    }

    public List<String> findGroupWithLessOrEqualStudent(Integer maxStudentsInGroup) {
        return dataPreparator.prepareStudentInGroupList(groupDbManager.findGroupsWithStudentCount(maxStudentsInGroup));
    }

    public List<String> findAllStudentsInCourse(String courseName) {
        return dataPreparator
                .prepareStudentListForStudentInCourse(studentDbManager.findStudentsByCourseName(courseName));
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
        return dataPreparator.prepareCourseListToPrint(getCourseList());
    }

    private List<Course> getCourseList() {
        return courseDbManager.getCourses();
    }

    public List<String> getFormattedStudentListForStudentsNotOnCourse(int courseId) {
        return dataPreparator
                .prepareStudentListForStudentInCourse(studentDbManager.findStudentsThatAreNotOnCourse(courseId));
    }

    public List<String> getFormattedCourseListForStudent(int studentId) {

        return dataPreparator.prepareCourseListToPrint(courseDbManager.getCoursesForStudent(studentId));
    }

    public List<String> deleteStudentFromCourse(int studentId, int courseId) {
        List<String> lines = new ArrayList<>();

        studentDbManager.removeStudentFromCourse(studentId, courseId);

        lines.add("student removed from course successfully");
        return lines;
    }

}
