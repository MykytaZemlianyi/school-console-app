package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public interface StudentGenerator {
    Student generateStudentEntity();

    Group generateGroupEntity();

    Course generateCourse();
}
