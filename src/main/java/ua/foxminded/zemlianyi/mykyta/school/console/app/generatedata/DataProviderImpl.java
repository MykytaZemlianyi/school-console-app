package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class DataProviderImpl {
    private DataGeneratorImpl dataGenerator;
    private DbManager dbManager;
    private StudentDbManager studentDbManager;
    private GroupDbManager groupDbManager;

    public DataProviderImpl(DataGeneratorImpl dataGenerator, DbManager dbManager, StudentDbManager studentDbManager,
            GroupDbManager groupDbManager) {

        this.dataGenerator = dataGenerator;
        this.dbManager = dbManager;
        this.studentDbManager = studentDbManager;
        this.groupDbManager = groupDbManager;
    }

    public void generateAndPushToDB(List<String> firstNamesList, List<String> lastNamesList,
            List<String> coursesNamesList, int groupListSize, int studentListSize) {
        List<Group> groupList = dataGenerator.generateGroupList(groupListSize);

        List<Student> studentList = dataGenerator.generateStudentList(firstNamesList, lastNamesList, studentListSize);

        List<Course> courseList = dataGenerator.generateCourseList(coursesNamesList);

        groupList = groupDbManager.fillGroupTableFromList(groupList);
        studentList = studentDbManager.fillStudentTableFromStudentList(studentList);
        courseList = dbManager.fillCourseTableFromCourseList(courseList);

        dataGenerator.assignStudentsToGroups(studentList, groupList);
        dataGenerator.assignStudentsToCourses(studentList, courseList);

        studentDbManager.updateStudentGroupRelationsInDB(studentList);
        studentDbManager.updateStudentCourseRelationsInDB(studentList);
    }
}
