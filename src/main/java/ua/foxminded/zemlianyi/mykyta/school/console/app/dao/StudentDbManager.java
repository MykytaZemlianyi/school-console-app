package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

public interface StudentDbManager {
    Student persistStudent(Student student);

    int updateStudent(Student detachedStudent);

    Student findById(Integer studentId);

    int deleteStudent(Student student);

    List<Student> findStudentsByCourseName(String courseName);

    List<Student> findStudentsThatAreNotOnCourse(Integer courseId);

}
