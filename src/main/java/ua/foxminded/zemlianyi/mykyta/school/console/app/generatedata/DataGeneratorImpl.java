package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class DataGeneratorImpl implements DataGenerator {

    private static Logger logger = LogManager.getLogger(DataGeneratorImpl.class.getName());

    RandomIntSupplier random;

    public DataGeneratorImpl(RandomIntSupplier random) {
        this.random = random;
    }

    @Override
    public List<Student> generateStudentList(List<String> firstNames, List<String> lastNames, int studentListSize) {

        if (firstNames == null || firstNames.isEmpty()) {
            logger.error("firstNames list is null or empty");
            throw new IllegalArgumentException("firstNames is null or empty");
        }
        if (lastNames == null || lastNames.isEmpty()) {
            logger.error("lastNames list is null or empty");
            throw new IllegalArgumentException("lastNames is null or empty");
        }
        if (studentListSize < 1) {
            logger.error("studentListSize less than 1");
            throw new IllegalArgumentException("studentListSize less than 1");
        }

        List<Student> studentList = new ArrayList<>();
        for (int i = 0; i < studentListSize; i++) {
            Student student = new Student();
            student.setFirstName(getRandomStringFromList(firstNames));
            student.setLastName(getRandomStringFromList(lastNames));
            studentList.add(student);

            logger.info("creating student - name: {}, last name: {},", student.getFirstName(), student.getLastName());
        }
        return studentList;
    }

    private String getRandomStringFromList(List<String> inputList) {
        int randomIndex = random.getRandomValue(inputList.size());
        return inputList.get(randomIndex);
    }

    @Override
    public List<Group> generateGroupList(int groupListSize) {
        if (groupListSize < 1) {
            logger.error("groupListSize less than 1");
            throw new IllegalArgumentException("groupListSize less than 1");
        }
        List<Group> groupList = new ArrayList<>();

        while (groupList.size() != groupListSize) {

            Group group = generateGroup();
            if (!groupList.contains(group)) {
                groupList.add(group);
            }
        }
        return groupList;
    }

    private Group generateGroup() {
        Group group = new Group();

        char char1 = (char) (random.getRandomValue(Constants.GROUP_NAME_START_ASCII_CODE,
                Constants.GROUP_NAME_END_ASCII_CODE));
        char char2 = (char) (random.getRandomValue(Constants.GROUP_NAME_START_ASCII_CODE,
                Constants.GROUP_NAME_END_ASCII_CODE));

        int num = 10 + random.getRandomValue(Constants.GROUP_NAME_MAX_INT);
        group.setGroupName(String.format(Constants.GROUP_NAME_FORMAT, char1, char2, num));

        logger.info("creating group -  name: {}", group.getGroupName());

        return group;
    }

    @Override
    public List<Course> generateCourseList(List<String> coursesNames) {

        if (coursesNames == null || coursesNames.isEmpty()) {
            logger.error("courses names list is null or empty");
            throw new IllegalArgumentException("courses names list is null or empty");
        }

        List<Course> courseList = new ArrayList<>();
        for (int i = 0; i < coursesNames.size(); i++) {
            Course course = new Course();
            course.setName(coursesNames.get(i));
            course.setCourseDescription(generateDescription(Constants.COURSE_DESCRIPTION_WORD_COUNT));
            courseList.add(course);

            logger.info("creating course - , name: {}", course.getName());
        }
        return courseList;
    }

    private String generateDescription(int wordCount) {
        StringBuilder descBuilder = new StringBuilder();
        for (int i = 0; i < wordCount; i++) {
            descBuilder.append(generateWord());
            descBuilder.append(Constants.SPACE);
        }

        return descBuilder.toString();
    }

    private String generateWord() {
        StringBuilder wordBuilder = new StringBuilder();

        int randomWordLength = random.getRandomValue(Constants.COURSE_DESCRIPTION_WORD_MIN_LENGHT,
                Constants.COURSE_DESCRIPTION_WORD_MAX_LENGHT);

        for (int i = 0; i < randomWordLength; i++) {
            wordBuilder.append((char) (random.getRandomValue(Constants.COURSE_DESCRIPTION_WORD_START_ASCII_CODE,
                    Constants.COURSE_DESCRIPTION_WORD_END_ASCII_CODE)));
        }

        return wordBuilder.toString();
    }

    public void assignStudentsToGroups(List<Student> studentList, List<Group> groupList) {
        if (studentList == null || studentList.isEmpty()) {
            logger.error("Student list is null or empty");
            throw new IllegalArgumentException("Student list is null or empty");
        }
        if (groupList == null || groupList.isEmpty()) {
            logger.error("Group list is null or empty");
            throw new IllegalArgumentException("Group list is null or empty");
        }

        for (int i = 0; i < studentList.size(); i++) {
            Student currentStudent = studentList.get(i);

            Integer randomGroupIndex = getRandomGroupId(groupList, currentStudent);

            Group currentGroup = groupList.get(randomGroupIndex);
            currentStudent.setGroupId(currentGroup.getGroupId());
            currentGroup.addStudentId(currentStudent.getStudentId());
            studentList.set(i, currentStudent);
            groupList.set(randomGroupIndex, currentGroup);
        }
    }

    private Integer getRandomGroupId(List<Group> inputList, Student student) {
        Integer chosenGroupIndex = null;

        while (chosenGroupIndex == null) {
            int randomIndex = random.getRandomValue(inputList.size());

            Group currentGroup = inputList.get(randomIndex);

            if (currentGroup.getStudentIdList().size() < Constants.MAX_STUDENTS_IN_GROUP
                    && !(currentGroup.getStudentIdList().contains(student.getStudentId()))) {
                chosenGroupIndex = randomIndex;
            } else {
                logger.warn("cannot assign student with id: {} to group with id: {}. \n studentIdList size - {}",
                        student.getStudentId(), currentGroup.getGroupId(), currentGroup.getStudentIdList().size());
            }
        }

        return chosenGroupIndex;
    }

    public void assignStudentsToCourses(List<Student> studentList, List<Course> courseList) {

        if (studentList == null || studentList.isEmpty()) {
            logger.error("Student list is null or empty");
            throw new IllegalArgumentException("Student list is null or empty");
        }
        if (courseList == null || courseList.isEmpty()) {
            logger.error("Course list is null or empty");
            throw new IllegalArgumentException("Course list is null or empty");
        }

        for (int i = 0; i < studentList.size(); i++) {
            Student currentStudent = studentList.get(i);
            int randomCourseCountForStudent = Constants.MIN_COURSES_FOR_STUDENT
                    + random.getRandomValue(Constants.MAX_COURSES_FOR_STUDENT);
            while (currentStudent.getCourseIdList().size() < randomCourseCountForStudent) {
                int randomCourseIndex = random.getRandomValue(courseList.size());
                Course chosenCourse = courseList.get(randomCourseIndex);

                if (!currentStudent.getCourseIdList().contains(chosenCourse.getCourseId())) {
                    currentStudent.addCourseId(chosenCourse.getCourseId());
                    chosenCourse.setStudent(currentStudent.getStudentId());
                    studentList.set(i, currentStudent);
                    courseList.set(randomCourseIndex, chosenCourse);
                }
            }
        }
    }

    public static void verifyList(List<?> list, String listName) {
        if (list == null || list.isEmpty()) {
            logger.error("{} is null or empty", listName);
            throw new IllegalArgumentException(listName + "list is null or empty");
        }
    }

}
