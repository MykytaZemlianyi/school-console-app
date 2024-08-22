package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import java.util.ArrayList;
import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class DataPreparator {

    public List<String> prepareStudentInGroupList(List<Group> groupList) {
        List<String> lines = new ArrayList<>();
        lines.add("ID | Group | Students");
        for (Group group : groupList) {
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
        List<String> lines = new ArrayList<>();
        lines.add("ID | Student");
        for (Student student : studentList) {
            StringBuilder builder = new StringBuilder();
            builder.append(student.getStudentId());
            builder.append(calculateSpacesForIndexColumn(student.getStudentId()));
            builder.append(Constants.PIPE);
            builder.append(Constants.SPACE);
            builder.append(student.getFirstName());
            builder.append(Constants.SPACE);
            builder.append(student.getLastName());

            lines.add(builder.toString());
        }

        return lines;
    }

    public List<String> prepareCourseListToPrint(List<Course> courseList) {
        List<String> lines = new ArrayList<>();
        lines.add("ID | Course");

        for (int i = 0; i < courseList.size(); i++) {
            Course course = courseList.get(i);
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

    public Student prepareStudent(int studentId, int courseId) {
        Student student = new Student();
        student.addCourseId(courseId);
        student.setStudentId(studentId);
        return student;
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
