package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

public interface StudentService {
    public List<Student> addMultiple(List<Student> studentList);

    public Student addNew(Student student);

    public void updateGroups(List<Student> studentList);

    public void assignToGroup(Student student);

    public void updateCourses(List<Student> studentList);

    public int assignToCourse(Integer studentId, Integer courseId);

    public int removeCourse(Integer studentId, Integer courseId);

    public List<Student> findByCourseName(String courseName);

    public int delete(Integer studentId);

    public List<Student> findUnenrolled(Integer courseId);

    public Student findById(Integer studentId);

    public List<Student> findAll();
}
