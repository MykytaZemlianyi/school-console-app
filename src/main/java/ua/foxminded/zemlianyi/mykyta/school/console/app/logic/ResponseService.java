package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.CourseService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.GroupService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.StudentService;

@Service
public class ResponseService {
    private StudentService studentService;
    private GroupService groupService;
    private CourseService courseService;
    private DataPreparator dataPreparator;

    public ResponseService(StudentService studentService, GroupService groupService, CourseService courseService,
            DataPreparator dataPreparator) {
        this.studentService = studentService;
        this.groupService = groupService;
        this.courseService = courseService;
        this.dataPreparator = dataPreparator;

    }

    public List<String> findGroupWithLessOrEqualStudent(Integer maxStudentsInGroup) {
        return dataPreparator.prepareStudentInGroupList(groupService.findGroupsWithStudentCount(maxStudentsInGroup));
    }

    public List<String> findAllStudentsInCourse(String courseName) {
        return dataPreparator.prepareStudentListForStudentInCourse(studentService.findStudentsByCourseName(courseName));
    }

    public List<String> addNewStudent(Student newStudent) {
        List<String> lines = new ArrayList<>();
        try {
            studentService.addNewStudent(newStudent);
            lines.add("Student added successfully");
        } catch (IllegalArgumentException e) {
            lines.add(e.getMessage());
        }
        return lines;
    }

    public List<String> deleteStudent(int studentId) {
        List<String> lines = new ArrayList<>();
        int rowsAffected = studentService.deleteStudent(studentId);
        if (rowsAffected != 0) {
            lines.add("Student deleted successfully");
        } else {
            lines.add("Unable to delete student");
        }
        return lines;
    }

    public List<String> addStudentToCourse(int studentId, int courseId) {
        List<String> lines = new ArrayList<>();
        int rowsAffected = studentService.assignStudentToCourses(prepareStudent(studentId, courseId));
        if (rowsAffected != 0) {
            lines.add("Student added to the courses successfully");
        } else {
            lines.add("Student haven't been add on any of it's courses");
        }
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
        return courseService.getCourses();
    }

    public List<String> getFormattedStudentListForStudentsNotOnCourse(int courseId) {
        return dataPreparator
                .prepareStudentListForStudentInCourse(studentService.findStudentsThatAreNotOnCourse(courseId));
    }

    public List<String> getFormattedCourseListForStudent(int studentId) {

        return dataPreparator.prepareCourseListToPrint(courseService.getCoursesForStudent(studentId));
    }

    public List<String> deleteStudentFromCourse(int studentId, int courseId) {
        List<String> lines = new ArrayList<>();

        int rowsAffected = studentService.removeStudentFromCourse(studentId, courseId);
        if (rowsAffected != 0) {
            lines.add("Student removed from course successfully");
        } else {
            lines.add("Student haven't been removed from course");
        }
        return lines;
    }

}
