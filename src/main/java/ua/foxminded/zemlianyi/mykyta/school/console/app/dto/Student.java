package ua.foxminded.zemlianyi.mykyta.school.console.app.dto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Entity
@Table(name = "students", schema = "school_schema")
public class Student implements Verifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer studentId;

    @Column(name = "student_first_name")
    private String firstName;

    @Column(name = "student_last_name")
    private String lastName;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private Group group;

    @ManyToMany
    @JoinTable(schema = "school_schema", name = "student_courses", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))
    private Set<Course> courses = new HashSet<>();

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        if (studentId != null && studentId >= 0) {
            this.studentId = studentId;
        } else {
            throw new IllegalArgumentException("studentId is null or less than 0");
        }
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.equals(Constants.EMPTY_STRING)) {
            throw new IllegalArgumentException("first name is invalid");
        }
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.equals(Constants.EMPTY_STRING)) {
            throw new IllegalArgumentException("last name is invalid");
        }
        this.lastName = lastName;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
        if (group != null) {
            group.addStudent(this);
        }
    }

    public Set<Course> getCourses() {
        return courses;
    }

    public void setCourses(Set<Course> courseIdList) {
        this.courses = courseIdList;
    }

    public void addCourse(Course course) {
        this.courses.add(course);
        course.addStudent(this);
    }

    public void removeCourse(Course course) {
        this.courses.remove(course);
        if (course.getStudents().contains(this)) {
            course.removeStudent(this);
        }
    }

    @Override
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
        return Objects.equals(studentId, student.studentId) && Objects.equals(firstName, student.firstName)
                && Objects.equals(lastName, student.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, firstName, lastName);
    }

}
