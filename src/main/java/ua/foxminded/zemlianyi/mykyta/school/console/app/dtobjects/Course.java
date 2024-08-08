package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;

public class Course {
    private int courseId;
    private String name;
    private String description;
    private List<Integer> studentIdList;

    public Course() {
        this.studentIdList = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name != null) {
            this.name = name;
        } else {
            throw new IllegalArgumentException("incorrect course name");
        }
    }

    public List<Integer> getStudentIdList() {
        return studentIdList;
    }

    public void setStudentIdList(List<Integer> students) {
        this.studentIdList = students;
    }

    public String getCourseDescription() {
        return description;
    }

    public void setCourseDescription(String courseDescription) {
        if (courseDescription != null) {
            this.description = courseDescription;
        } else {
            this.description = Constants.EMPTY_STRING;
        }
    }

    public boolean verify() {
        return (this.name != null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Course course = (Course) o;
        return Objects.equals(name, course.name) && Objects.equals(description, course.description)
                && Objects.equals(studentIdList, course.studentIdList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, studentIdList);
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        if (courseId >= 0) {
            this.courseId = courseId;
        }
    }

    public void setStudent(Integer newStudentId) {
        this.studentIdList.add(newStudentId);
    }

}
