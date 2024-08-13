package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

import java.util.List;

public interface DbManager {
    void executeSqlBatchStatements(List<String> queryList);

    List<Group> fillGroupTableFromList(List<Group> groupList);

    Group addNewGroup(Group group);

    List<Student> fillStudentTableFromStudentList(List<Student> studentList);

    Student addNewStudent(Student student);

    List<Course> fillCourseTableFromCourseList(List<Course> courseList);

    Course addNewCourse(Course course);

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
