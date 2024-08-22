package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class DataProviderImpl {
    private DataGeneratorImpl dataGenerator;
    private StudentDbManager studentDbManager;
    private GroupDbManager groupDbManager;
    private CourseDbManager courseDbManager;

    public DataProviderImpl(DataGeneratorImpl dataGenerator, StudentDbManager studentDbManager,
            GroupDbManager groupDbManager, CourseDbManager courseDbManager) {

        this.dataGenerator = dataGenerator;
        this.studentDbManager = studentDbManager;
        this.groupDbManager = groupDbManager;
        this.courseDbManager = courseDbManager;
    }

    public void generateAndPushToDB(List<String> firstNamesList, List<String> lastNamesList,
            List<String> coursesNamesList, int groupListSize, int studentListSize) {
        List<Group> groupList = dataGenerator.generateGroupList(groupListSize);

        List<Student> studentList = dataGenerator.generateStudentList(firstNamesList, lastNamesList, studentListSize);

        List<Course> courseList = dataGenerator.generateCourseList(coursesNamesList);

        groupList = new ArrayList<>(groupDbManager.addMultipleGroups(groupList));
        studentList = new ArrayList<>(studentDbManager.addMultipleStudents(studentList));
        courseList = new ArrayList<>(courseDbManager.addMultipleCourses(courseList));

        dataGenerator.assignStudentsToGroups(studentList, groupList);
        dataGenerator.assignStudentsToCourses(studentList, courseList);

        studentDbManager.updateStudentGroupRelationsInDB(studentList);
        studentDbManager.updateStudentCourseRelationsInDB(studentList);
    }
}
