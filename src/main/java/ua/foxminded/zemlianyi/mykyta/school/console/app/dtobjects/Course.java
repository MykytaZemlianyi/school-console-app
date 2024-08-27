package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class Course {
    private int courseId;
    private String name;
    private String description;
    private Set<Integer> studentIdList;

    public Course() {
        this.studentIdList = new HashSet<>();
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        if (courseId >= 0) {
            this.courseId = courseId;
        }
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

    public Set<Integer> getStudentIdList() {
        return studentIdList;
    }

    public void setStudentIdList(Set<Integer> students) {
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

    public void addStudentId(Integer newStudentId) {
        this.studentIdList.add(newStudentId);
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
                && this.studentIdList.containsAll(course.studentIdList)
                && course.studentIdList.containsAll(this.studentIdList);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, studentIdList);
    }

}
