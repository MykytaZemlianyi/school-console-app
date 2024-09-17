package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public interface StudentDbManager {
    List<Student> addMultipleStudents(List<Student> studentList);

    Student addNewStudent(Student student);

    void updateStudentGroupRelationsInDB(List<Student> studentList);

    void assignStudentToGroup(Student student);

    void updateStudentCourseRelationsInDB(List<Student> studentList);

    void assignStudentToCourses(Student student);

    void removeStudentFromCourse(Integer studentId, Integer courseId);

    List<Student> findStudentsByCourseName(String courseName);

    void deleteStudent(Integer studentId);

    List<Student> findStudentsThatAreNotOnCourse(Integer courseId);

    List<Student> findById(Integer studentId);
}
