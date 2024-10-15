package ua.foxminded.zemlianyi.mykyta.school.console.app.dto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Entity
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int courseId;
    @Column(name = "course_name")
    private String name;
    @Column(name = "course_description")
    private String description;
    @ManyToOne(cascade = CascadeType.ALL)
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
