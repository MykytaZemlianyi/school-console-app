package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.Constants;

@Component
@Scope("prototype")
public class Student {
    private Integer studentId;
    private Integer groupId;
    private List<Integer> courseIdList = new ArrayList<>();
    private String firstName;
    private String lastName;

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

    public boolean verify() {
        return (this.firstName != null && this.lastName != null);
    }

    public List<Integer> getCourseIdList() {
        return courseIdList;
    }

    public void setCourseIdList(List<Integer> courseIdList) {
        this.courseIdList = courseIdList;
    }

    public void addCourseId(Integer courseId) {
        this.courseIdList.add(courseId);
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Student student = (Student) o;
        return Objects.equals(firstName, student.firstName) && Objects.equals(lastName, student.lastName)
                && Objects.equals(studentId, student.studentId) && Objects.equals(groupId, student.groupId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, studentId, groupId);
    }

}
