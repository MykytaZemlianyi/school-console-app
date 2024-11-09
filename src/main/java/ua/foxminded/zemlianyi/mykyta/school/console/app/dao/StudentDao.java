package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

public interface StudentDao {
    Student persist(Student student);

    int update(Student detachedStudent);

    Student findById(Integer studentId);

    int delete(Student student);

    List<Student> findByCourseName(String courseName);

    List<Student> findUnenrolled(Integer courseId);

}
