package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class DataPreparator {
    private static Logger logger = LogManager.getLogger(DataPreparator.class.getName());

    public List<String> prepareStudentInGroupList(List<Group> groupList) {
        logger.info("Preparing groupList to be printed");
        if (groupList == null) {
            logger.error("groupList is null or empty");
            throw new IllegalArgumentException("groupList list is null or empty");
        }

        List<String> lines = new ArrayList<>();
        lines.add("ID | Group | Students");

        groupList.stream().filter(group -> group != null && group.getGroupName() != null).forEach(group -> {
            StringBuilder builder = new StringBuilder();
            builder.append(group.getGroupId());
            builder.append(calculateSpacesForIndexColumn(group.getGroupId()));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);

            builder.append(group.getGroupName());
            builder.append(Constants.SPACE);
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);

            builder.append(group.getStudentCount());
            lines.add(builder.toString());
        });

        return lines;
    }

    public List<String> prepareStudentListForStudentInCourse(List<Student> studentList) {
        logger.info("Preparing studentList to be printed");
        if (studentList == null) {
            logger.error("studentList is null or empty");
            throw new IllegalArgumentException("studentList list is null or empty");
        }

        List<String> lines = new ArrayList<>();
        lines.add("ID | Student");
        for (Student student : studentList) {

            if (student == null || (student.getFirstName() == null && student.getLastName() == null)) {
                logger.warn("Skipping invalid student");
                continue;
            }
            StringBuilder builder = new StringBuilder();
            builder.append(student.getStudentId());
            builder.append(calculateSpacesForIndexColumn(student.getStudentId()));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(Optional.ofNullable(student.getFirstName()).orElse(Constants.EMPTY_STRING));
            builder.append(Constants.SPACE);
            builder.append(Optional.ofNullable(student.getLastName()).orElse(Constants.EMPTY_STRING));

            lines.add(builder.toString());
        }

        return lines;
    }

    public List<String> prepareCourseListToPrint(List<Course> courseList) {
        logger.info("Preparing courseList to be printed");
        if (courseList == null) {
            logger.error("courseList is null or empty");
            throw new IllegalArgumentException("courseList list is null or empty");
        }

        List<String> lines = new ArrayList<>();
        lines.add("ID | Course");

        courseList.stream().filter(course -> course != null && course.getName() != null).forEach(course -> {
            StringBuilder builder = new StringBuilder();

            builder.append(course.getCourseId());
            builder.append(calculateSpacesForIndexColumn(course.getCourseId()));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(course.getName());
            lines.add(builder.toString());
        });

        return lines;
    }

    private String calculateSpacesForIndexColumn(int i) {
        int spacesAmount = Constants.INDEX_COLUMN_WIDTH - String.valueOf(i).length();
        StringBuilder builder = new StringBuilder();
        for (int j = 0; j < spacesAmount; j++) {
            builder.append(Constants.SPACE);
        }
        return builder.toString();
    }

}
