package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class DataGeneratorImpl implements DataGenerator {

    private static Logger logger = LogManager.getLogger(DataGeneratorImpl.class.getName());

    RandomIntSupplier random;
    int studentListSize;

    public DataGeneratorImpl(RandomIntSupplier random, int studentListSize) {
        this.random = random;
        this.studentListSize = studentListSize;
    }

    @Override
    public List<Student> generateStudentList(List<String> firstNames, List<String> lastNames) {
        List<Student> studentList = new ArrayList<>();
        for (int i = 0; i < studentListSize; i++) {
            Student student = new Student();
            student.setId(i);
            student.setGroupId(random.getRandomValue(Constants.GROUP_LIST_MAX_CAPACITY));
            student.setFirstName(getRandomStringFromList(firstNames));
            student.setLastName(getRandomStringFromList(lastNames));
            studentList.add(student);

            logger.info("creating student - id: {} name: {}, last name: {},", student.getId(), student.getFirstName(),
                    student.getLastName());
        }
        return studentList;
    }

    private String getRandomStringFromList(List<String> inputList) {
        int randomIndex = random.getRandomValue(inputList.size());
        return inputList.get(randomIndex);
    }

    @Override
    public List<Group> generateGroupList() {
        List<Group> groupList = new ArrayList<>();
        for (int i = 0; i < Constants.GROUP_LIST_MAX_CAPACITY; i++) {
            Group group = new Group();

            char char1 = (char) (Constants.GROUP_NAME_START_CHAR
                    + random.getRandomValue(Constants.GROUP_NAME_END_ASCII_CODE));
            char char2 = (char) (Constants.GROUP_NAME_START_CHAR
                    + random.getRandomValue(Constants.GROUP_NAME_END_ASCII_CODE));

            int num1 = random.getRandomValue(Constants.GROUP_NAME_MAX_INT);
            int num2 = random.getRandomValue(Constants.GROUP_NAME_MAX_INT);
            group.setId(i);
            group.setName(String.format(Constants.GROUP_NAME_FORMAT, char1, char2, num1, num2));
            groupList.add(group);

            logger.info("creating group - id: {}, name: {}", group.getId(), group.getName());
        }
        return groupList;
    }

    @Override
    public List<Course> generateCourseList(List<String> coursesNames) {
        List<Course> courseList = new ArrayList<>();
        for (int i = 0; i < coursesNames.size(); i++) {
            Course course = new Course();
            course.setId(i);
            course.setName(coursesNames.get(i));
            course.setCourseDescription(String.valueOf(course.hashCode()));
            courseList.add(course);

            logger.info("creating course - id: {}, name: {}", course.getCourseId(), course.getName());
        }
        return courseList;
    }

}
