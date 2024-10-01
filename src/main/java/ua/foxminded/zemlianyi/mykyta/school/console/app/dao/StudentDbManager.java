package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

public interface StudentDbManager {

    List<Student> findById(Integer studentId);

    Student addNewStudent(Student student);

    int assignStudentToGroup(Student student);

    int[][] assignStudentToCourses(Student student);

    int deleteStudent(Integer studentId);

    int removeStudentFromCourse(Integer studentId, Integer courseId);

    List<Student> findStudentsByCourseName(String courseName);

    List<Student> findStudentsThatAreNotOnCourse(Integer courseId);

}
