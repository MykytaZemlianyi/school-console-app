package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.Objects;
import java.util.Set;

public class Student {
    private int studentId;
    private Group group;
    private Set<Course> courses;
    private String firstName;
    private String lastName;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (firstName.length() < 25 && !firstName.isBlank()) {
            this.firstName = firstName;
        }
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (lastName.length() < 25 && !lastName.isBlank()) {
            this.lastName = lastName;
        }
    }

    public boolean verify() {
        return (this.firstName != null && this.lastName != null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Student student = (Student) o;
        return Objects.equals(firstName, student.firstName) && Objects.equals(lastName, student.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName);
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public Set<Course> getCourses() {
        return courses;
    }

    public void setCourses(Set<Course> courses) {
        this.courses = courses;
    }

    public void setCourse(Course course) {
        this.courses.add(course);
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        if (studentId >= 0) {
            this.studentId = studentId;
        }
    }

}
