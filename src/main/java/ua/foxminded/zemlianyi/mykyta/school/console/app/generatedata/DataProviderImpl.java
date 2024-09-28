package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.List;

import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.CourseService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.GroupService;

@Service
public class DataProviderImpl {
    private DataGenerator dataGenerator;
    private StudentDbManager studentDbManager;
    private GroupService groupService;
    private CourseService courseService;

    public DataProviderImpl(DataGenerator dataGenerator, StudentDbManager studentDbManager, GroupService groupService,
            CourseService courseServiceImpl) {

        this.dataGenerator = dataGenerator;
        this.studentDbManager = studentDbManager;
        this.groupService = groupService;
        this.courseService = courseServiceImpl;
    }

    public void generateAndPushToDB(List<String> firstNamesList, List<String> lastNamesList,
            List<String> coursesNamesList, int groupListSize, int studentListSize) {
        List<Group> groupList = dataGenerator.generateGroupList(groupListSize);

        List<Student> studentList = dataGenerator.generateStudentList(firstNamesList, lastNamesList, studentListSize);

        List<Course> courseList = dataGenerator.generateCourseList(coursesNamesList);

        groupList = groupService.addMultipleGroups(groupList);
        studentList = studentDbManager.addMultipleStudents(studentList);
        courseList = courseService.addMultipleCourses(courseList);

        dataGenerator.assignStudentsToGroups(studentList, groupList);
        dataGenerator.assignStudentsToCourses(studentList, courseList);

        studentDbManager.updateStudentGroupRelationsInDB(studentList);
        studentDbManager.updateStudentCourseRelationsInDB(studentList);
    }
}
