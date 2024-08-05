package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

import java.util.List;

public interface DbManager {
    void executeSqlBatchStatements(List<String> queryList);

    void fillGroupTableWithGeneratedData(List<Group> groupList);

    void addNewGroup(Group group);

    void fillStudentTableWithGeneratedData(List<Student> studentList);

    void addNewStudent(Student student);

    void fillCourseTableWithGeneratedData(List<Course> courseList);

    void addNewCourse(Course course);

    void updateStudentGroupRelationsInDB(List<Student> studentList);

    void assignStudentToGroup(Student student);

    void updateStudentCourseRelationsInDB(List<Student> studentList);

    void assignStudentToCourses(Student student);

    void removeStudentFromCourse(Integer studentId, Integer courseId);

    List<Group> findGroupsWithStudentCount(int studentCount);

    List<Student> findStudentsByCourseName(String courseName);

    void deleteStudent(Integer studentId);

    List<Student> findStudentsThatAreNotOnCourse(Integer courseId);

    List<Course> getCourses();

    List<Course> getCoursesForStudent(Integer studentId);
}
