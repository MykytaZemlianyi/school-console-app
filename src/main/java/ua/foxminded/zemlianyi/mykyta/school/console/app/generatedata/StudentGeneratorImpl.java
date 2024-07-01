package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import java.util.List;
import java.util.Random;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

public class StudentGeneratorImpl implements StudentGenerator {
    List<String> firstNames;
    List<String> lastNames;
    Random random = new Random();

    public StudentGeneratorImpl(List<String> firstNames, List<String> lastNames) {
        if (firstNames == null || firstNames.isEmpty()) {
            throw new IllegalArgumentException("first names list is null or empty");
        }
        if (lastNames == null || lastNames.isEmpty()) {
            throw new IllegalArgumentException("last names list is null or empty");
        }

        this.firstNames = firstNames;
        this.lastNames = firstNames;
    }

    @Override
    public Student generateStudentEntity() {
        Student student = new Student();
        student.setFirstName(getRandomStringFromList(firstNames));
        student.setLastName(getRandomStringFromList(lastNames));
        return student;
    }

    private String getRandomStringFromList(List<String> inputList) {
        int randomIndex = random.nextInt(inputList.size());
        return inputList.get(randomIndex);
    }

    @Override
    public Group generateGroupEntity() {
        Group group = new Group();

        char char1 = (char) (Constants.GROUP_START_CHAR + random.nextInt(Constants.ASCII_LAST_UPPERCASE_CHAR_CODE));
        char char2 = (char) (Constants.GROUP_START_CHAR + random.nextInt(Constants.ASCII_LAST_UPPERCASE_CHAR_CODE));

        int num1 = random.nextInt(Constants.GROUP_MAX_INT);
        int num2 = random.nextInt(Constants.GROUP_MAX_INT);

        group.setName(String.format(Constants.GROUP_NAME_FORMAT, char1, char2, num1, num2));
        return group;
    }

}
