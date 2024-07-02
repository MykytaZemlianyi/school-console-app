package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class StudentGeneratorImpl implements StudentGenerator {
    List<String> firstNames;
    List<String> lastNames;
    List<String> coursesNames;
    Random random;

    public StudentGeneratorImpl(List<String> firstNames, List<String> lastNames, List<String> coursesNames,
            Random random) {
        if (firstNames == null || firstNames.isEmpty()) {
            throw new IllegalArgumentException("first names list is null or empty");
        }
        if (lastNames == null || lastNames.isEmpty()) {
            throw new IllegalArgumentException("last names list is null or empty");
        }
        if (coursesNames == null || coursesNames.isEmpty()) {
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
            student.setFirstName(getRandomStringFromList(firstNames));
            student.setLastName(getRandomStringFromList(lastNames));
            studentList.add(student);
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

            group.setName(String.format(Constants.GROUP_NAME_FORMAT, char1, char2, num1, num2));
        }
        return groupList;
    }

    @Override
    public List<Course> generateCourseList() {
        List<Course> courseList = new ArrayList<>();
        for (int i = 0; i < coursesNames.size(); i++) {
            Course course = new Course();
            course.setName(coursesNames.get(i));
            course.setCourseDescription(String.valueOf(course.hashCode()));
            courseList.add(course);
        }
        return courseList;
    }

}
