package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public interface DataGenerator {

    List<Student> generateStudentList(List<String> firstNames, List<String> lastNames, int studentListSize);

    List<Course> generateCourseList(List<String> coursesNames);

    List<Group> generateGroupList(int groupListSize);

    void assignStudentsToGroups(List<Student> studentList, List<Group> groupList);

    void assignStudentsToCourses(List<Student> studentList, List<Course> courseList);

}
