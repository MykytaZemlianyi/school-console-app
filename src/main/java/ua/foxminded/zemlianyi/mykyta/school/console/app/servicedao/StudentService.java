package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

public interface StudentService {
    public List<Student> addMultipleStudents(List<Student> studentList);

    public Student addNewStudent(Student student);

    public void updateStudentGroupRelationsInDB(List<Student> studentList);

    public void assignStudentToGroup(Student student);

    public void updateStudentCourseRelationsInDB(List<Student> studentList);

    public void assignStudentToCourses(Student student);

    public void removeStudentFromCourse(Integer studentId, Integer courseId);

    public List<Student> findStudentsByCourseName(String courseName);

    public void deleteStudent(Integer studentId);

    public List<Student> findStudentsThatAreNotOnCourse(Integer courseId);

    public List<Student> findById(Integer studentId);
}
