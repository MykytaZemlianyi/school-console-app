package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public interface StudentGenerator {

    List<Student> generateStudentList();

    List<Group> generateGroupList();

    List<Course> generateCourseList();
}
