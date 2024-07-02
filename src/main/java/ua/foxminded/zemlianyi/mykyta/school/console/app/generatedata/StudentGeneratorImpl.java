package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class StudentGeneratorImpl implements StudentGenerator {

    private static Logger logger = LogManager.getLogger(StudentGeneratorImpl.class.getName());

    List<String> firstNames;
    List<String> lastNames;
    List<String> coursesNames;
    Random random;

    public StudentGeneratorImpl(List<String> firstNames, List<String> lastNames, List<String> coursesNames,
            Random random) {
        if (firstNames == null || firstNames.isEmpty()) {
            logger.error("first names list is incorrect: {}", firstNames);
            throw new IllegalArgumentException("first names list is null or empty");
        }
        if (lastNames == null || lastNames.isEmpty()) {
            logger.error("last names list is incorrect: {}", lastNames);
            throw new IllegalArgumentException("last names list is null or empty");
        }
        if (coursesNames == null || coursesNames.isEmpty()) {
            logger.error("courses names list is incorrect: {}", coursesNames);
            throw new IllegalArgumentException("courses names list is null or empty");
        }

        this.firstNames = firstNames;
        this.lastNames = lastNames;
        this.coursesNames = coursesNames;
        this.random = random;
    }

    @Override
    public List<Student> generateStudentList() {
        List<Student> studentList = new ArrayList<>();
        for (int i = 0; i < Constants.SUDENT_LIST_MAX_CAPACITY; i++) {
            Student student = new Student();
            student.setStudentId(i);
            student.setFirstName(getRandomStringFromList(firstNames));
            student.setLastName(getRandomStringFromList(lastNames));
            studentList.add(student);

            logger.info("creating student - id: {} name: {}, last name: {},", student.getStudentId(),
                    student.getFirstName(), student.getLastName());
        }
        return studentList;
    }

    private String getRandomStringFromList(List<String> inputList) {
        int randomIndex = random.nextInt(inputList.size());
        return inputList.get(randomIndex);
    }

    @Override
    public List<Group> generateGroupList() {
        List<Group> groupList = new ArrayList<>();
        for (int i = 0; i < Constants.GROUP_LIST_MAX_CAPACITY; i++) {
            Group group = new Group();

            char char1 = (char) (Constants.GROUP_NAME_START_CHAR + random.nextInt(Constants.GROUP_NAME_END_ASCII_CODE));
            char char2 = (char) (Constants.GROUP_NAME_START_CHAR + random.nextInt(Constants.GROUP_NAME_END_ASCII_CODE));

            int num1 = random.nextInt(Constants.GROUP_NAME_MAX_INT);
            int num2 = random.nextInt(Constants.GROUP_NAME_MAX_INT);
            group.setId(i);
            group.setName(String.format(Constants.GROUP_NAME_FORMAT, char1, char2, num1, num2));
            groupList.add(group);

            logger.info("creating group - id: {}, name: {}", group.getId(), group.getName());
        }
        return groupList;
    }

    @Override
    public List<Course> generateCourseList() {
        List<Course> courseList = new ArrayList<>();
        for (int i = 0; i < coursesNames.size(); i++) {
            Course course = new Course();
            course.setCourseId(i);
            course.setName(coursesNames.get(i));
            course.setCourseDescription(String.valueOf(course.hashCode()));
            courseList.add(course);

            logger.info("creating course - id: {}, name: {}", course.getCourseId(), course.getName());
        }
        return courseList;
    }

}
