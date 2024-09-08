package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class DataPreparator {
    private static Logger logger = LogManager.getLogger(DataPreparator.class.getName());

    public List<String> prepareStudentInGroupList(List<Group> groupList) {
        if (groupList == null) {
            logger.error("groupList is null or empty");
            throw new IllegalArgumentException("groupList list is null or empty");
        }

        List<String> lines = new ArrayList<>();
        lines.add("ID | Group | Students");
        for (Group group : groupList) {

            if (group == null || group.getGroupName() == null) {
                logger.warn("Skipping invalid group");
                continue;
            }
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
        }
        return lines;
    }

    public List<String> prepareStudentListForStudentInCourse(List<Student> studentList) {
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
        if (courseList == null) {
            logger.error("courseList is null or empty");
            throw new IllegalArgumentException("courseList list is null or empty");
        }

        List<String> lines = new ArrayList<>();
        lines.add("ID | Course");

        for (Course course : courseList) {

            if (course == null || course.getName() == null) {
                logger.warn("Skipping invalid course");
                continue;
            }

            StringBuilder builder = new StringBuilder();

            builder.append(course.getCourseId());
            builder.append(calculateSpacesForIndexColumn(course.getCourseId()));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(course.getName());
            lines.add(builder.toString());
        }

        return lines;
    }

    public String calculateSpacesForIndexColumn(int i) {
        int spacesAmount = Constants.INDEX_COLUMN_WIDTH - String.valueOf(i).length();
        StringBuilder builder = new StringBuilder();
        for (int j = 0; j < spacesAmount; j++) {
            builder.append(Constants.SPACE);
        }
        return builder.toString();
    }

}
