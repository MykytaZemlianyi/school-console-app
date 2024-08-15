package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;

public interface DbManager {
    void executeSqlBatchStatements(List<String> queryList);

    List<Group> fillGroupTableFromList(List<Group> groupList);

    Group addNewGroup(Group group);

    List<Group> findGroupsWithStudentCount(int studentCount);

    List<Course> fillCourseTableFromCourseList(List<Course> courseList);

    Course addNewCourse(Course course);

    List<Course> getCourses();

    List<Course> getCoursesForStudent(Integer studentId);
}
