package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public interface StudentDbManager {
    List<Student> addMultipleStudents(List<Student> studentList);

    List<Student> findById(Integer studentId);

    Student addNewStudent(Student student);

    void updateStudentGroupRelationsInDB(List<Student> studentList);

    void assignStudentToGroup(Student student);

    void updateStudentCourseRelationsInDB(List<Student> studentList);

    void assignStudentToCourses(Student student);

    void deleteStudent(Integer studentId);

    void removeStudentFromCourse(Integer studentId, Integer courseId);

    List<Student> findStudentsByCourseName(String courseName);

    List<Student> findStudentsThatAreNotOnCourse(Integer courseId);

}
