package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.Constants;

@Component
@Scope("prototype")
public class Course {
    private int courseId;
    private String name;
    private String description;
    private Set<Integer> studentIds;

    public Course() {
        this.studentIds = new HashSet<>();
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

    public Set<Integer> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(Set<Integer> students) {
        this.studentIds = students;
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
        this.studentIds.add(newStudentId);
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
                && Objects.equals(this.getStudentIds(), course.getStudentIds());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, studentIds);
    }

}
