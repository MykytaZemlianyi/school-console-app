package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class DataGeneratorImpl implements DataGenerator {

    private static Logger logger = LogManager.getLogger(DataGeneratorImpl.class.getName());

    RandomIntSupplier random;

    public DataGeneratorImpl(RandomIntSupplier random) {
        this.random = random;
    }

    @Override
    public List<Student> generateStudentList(List<String> firstNames, List<String> lastNames, int studentListSize) {

        ListVerifyer.verifyList(firstNames, "fist names");
        ListVerifyer.verifyList(lastNames, "last names");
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
                logger.info("generate group - {}", group.getGroupName());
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

            logger.info("creating course \n name: {}, description: {}", course.getName(),
                    course.getCourseDescription());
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
            logger.error(Constants.STUDENT_LIST_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_LIST_INVALID_MSG);
        }
        if (groupList == null || groupList.isEmpty()) {
            logger.error(Constants.GROUP_LIST_INVALID_MSG);
            throw new IllegalArgumentException(Constants.GROUP_LIST_INVALID_MSG);
        }

        for (int i = 0; i < studentList.size(); i++) {
            Student currentStudent = studentList.get(i);
            Integer randomGroupIndex = null;

            logger.debug("Picking group for student {}", currentStudent.getStudentId());
            while (randomGroupIndex == null) {
                Integer potentialGroupIndex = random.getRandomValue(groupList.size());

                Group potentialGroup = groupList.get(potentialGroupIndex);

                if (potentialGroup.getStudentIds().size() < Constants.MAX_STUDENTS_IN_GROUP
                        && !potentialGroup.getStudentIds().contains(currentStudent.getStudentId())) {
                    randomGroupIndex = potentialGroupIndex;
                } else {
                    logger.warn("Cannot assign student with id: {} to group with id: {}. \n studentIds size - {}",
                            currentStudent.getStudentId(), potentialGroup.getGroupId(),
                            potentialGroup.getStudentIds().size());
                }
            }
            Group selectedGroup = groupList.get(randomGroupIndex);
            currentStudent.setGroupId(selectedGroup.getGroupId());
            selectedGroup.addStudentId(currentStudent.getStudentId());
            logger.debug("assign student {} to group {}", currentStudent.getGroupId(), selectedGroup.getGroupId());
            studentList.set(i, currentStudent);
            groupList.set(randomGroupIndex, selectedGroup);
        }
    }

    public void assignStudentsToCourses(List<Student> studentList, List<Course> courseList) {

        if (studentList == null || studentList.isEmpty()) {
            logger.error(Constants.STUDENT_LIST_INVALID_MSG);
            throw new IllegalArgumentException(Constants.STUDENT_LIST_INVALID_MSG);
        }
        if (courseList == null || courseList.isEmpty()) {
            logger.error(Constants.COURSE_LIST_INVALID_MSG);
            throw new IllegalArgumentException(Constants.COURSE_LIST_INVALID_MSG);
        }

        for (int i = 0; i < studentList.size(); i++) {
            Student currentStudent = studentList.get(i);

            int randomCourseCountForStudent = Constants.MIN_COURSES_FOR_STUDENT
                    + random.getRandomValue(Constants.MAX_COURSES_FOR_STUDENT);
            logger.debug("Picking {} courses for student {}", randomCourseCountForStudent,
                    currentStudent.getStudentId());
            while (currentStudent.getCourseIdList().size() < randomCourseCountForStudent) {
                int randomCourseIndex = random.getRandomValue(courseList.size());
                Course chosenCourse = courseList.get(randomCourseIndex);

                if (!currentStudent.getCourseIdList().contains(chosenCourse.getCourseId())) {
                    currentStudent.addCourseId(chosenCourse.getCourseId());
                    chosenCourse.addStudentId(currentStudent.getStudentId());
                    studentList.set(i, currentStudent);
                    courseList.set(randomCourseIndex, chosenCourse);

                    logger.debug("assign student {} to courses {}", currentStudent.getStudentId(),
                            currentStudent.getCourseIdList());
                }
            }
        }
    }

}
