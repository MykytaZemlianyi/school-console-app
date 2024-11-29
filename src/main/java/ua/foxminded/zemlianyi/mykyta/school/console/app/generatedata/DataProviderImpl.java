package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.CourseService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.GroupService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.StudentService;

@Service
public class DataProviderImpl {
    private static Logger logger = LogManager.getLogger(DataProviderImpl.class.getName());
    private DataGenerator dataGenerator;
    private StudentService studentService;
    private GroupService groupService;
    private CourseService courseService;

    public DataProviderImpl(DataGenerator dataGenerator, StudentService studentService, GroupService groupService,
            CourseService courseServiceImpl) {

        this.dataGenerator = dataGenerator;
        this.studentService = studentService;
        this.groupService = groupService;
        this.courseService = courseServiceImpl;
    }

    public void generateAndPushToDB(List<String> firstNamesList, List<String> lastNamesList,
            List<String> coursesNamesList, int groupListSize, int studentListSize) {
        logger.debug("Generating groupList with size {}", groupListSize);
        List<Group> groupList = dataGenerator.generateGroupList(groupListSize);

        logger.debug("Generating studentList with size {}", studentListSize);
        List<Student> studentList = dataGenerator.generateStudentList(firstNamesList, lastNamesList, studentListSize);

        logger.debug("Generating courseList with size {}", coursesNamesList.size());
        List<Course> courseList = dataGenerator.generateCourseList(coursesNamesList);
        logger.debug("Adding groups in DB");
        groupList = groupService.addMultiple(groupList);
        logger.debug("Adding students in DB");
        studentList = studentService.addMultiple(studentList);
        logger.debug("Adding courses in DB");
        courseList = courseService.addMultiple(courseList);

        logger.debug("Randomly assigning students to groups");
        dataGenerator.assignStudentsToGroups(studentList, groupList);
        logger.debug("Randomly assigning students to courses");
        dataGenerator.assignStudentsToCourses(studentList, courseList);

        logger.debug("Adding students to groups");
        studentService.updateGroups(studentList);
        logger.debug("Adding students to courses");
        studentService.updateCourses(studentList);
    }

    public int getRowCount() {
        return studentService.findAll().size() + courseService.findAll().size() + groupService.findAll().size();
    }
}
