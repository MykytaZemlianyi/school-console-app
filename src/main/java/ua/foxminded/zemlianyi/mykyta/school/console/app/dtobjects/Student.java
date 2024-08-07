package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Student {
    private Integer studentId;
    private Integer groupId;
    private List<Integer> courseIdList;
    private String firstName;
    private String lastName;

    public Student() {
        this.courseIdList = new ArrayList<>();
    }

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

    public List<Integer> getCourseIdList() {
        return courseIdList;
    }

    public void setCourseIdList(List<Integer> courseIdList) {
        this.courseIdList = courseIdList;
    }

    public void addCourseId(Integer courseId) {
        this.courseIdList.add(courseId);
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        if (studentId >= 0) {
            this.studentId = studentId;
        }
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
        return Objects.equals(firstName, student.firstName) && Objects.equals(lastName, student.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName);
    }

}
