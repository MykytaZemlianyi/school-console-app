package ua.foxminded.zemlianyi.mykyta.school.console.app.dto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Entity
@Table(name = "courses", schema = "school_schema")
public class Course implements Verifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int courseId;

    @Column(name = "course_name")
    private String name;

    @Column(name = "course_description")
    private String description;

    @ManyToMany(mappedBy = "courses")
    private Set<Student> students = new HashSet<>();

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

    public Set<Student> getStudents() {
        return students;
    }

    public void setStudents(Set<Student> students) {
        this.students = students;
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

    public void addStudent(Student newStudent) {
        this.students.add(newStudent);
    }

    public void removeStudent(Student student) {
        this.students.remove(student);
    }

    @Override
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
        return Objects.equals(courseId, course.courseId) && Objects.equals(name, course.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId, name);
    }

}
