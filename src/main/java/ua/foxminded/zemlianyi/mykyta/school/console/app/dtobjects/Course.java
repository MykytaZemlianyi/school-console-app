package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.Objects;
import java.util.Set;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;

public class Course {
    private int courseId;
    private String name;
    private String description;
    private Set<Student> students;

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
                && Objects.equals(students, course.students);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, description, students);
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        if (courseId >= 0) {
            this.courseId = courseId;
        }
    }

    public void setStudent(Student newStudent) {
        this.students.add(newStudent);
    }

}
