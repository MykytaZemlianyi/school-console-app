package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

public interface StudentService {
    public List<Student> addMultipleStudents(List<Student> studentList);

    public Student addNewStudent(Student student);

    public void updateStudentGroups(List<Student> studentList);

    public int assignStudentToGroup(Student student);

    public void updateStudentCourses(List<Student> studentList);

    public int assignStudentToCourse(Integer studentId, Integer courseId);

    public int removeStudentFromCourse(Integer studentId, Integer courseId);

    public List<Student> findStudentsByCourseName(String courseName);

    public int deleteStudent(Integer studentId);

    public List<Student> findStudentsThatAreNotOnCourse(Integer courseId);

    public Student findById(Integer studentId);
}
