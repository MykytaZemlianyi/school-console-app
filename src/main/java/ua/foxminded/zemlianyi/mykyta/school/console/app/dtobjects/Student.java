package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.Objects;

public class Student {
    private int studentId;
    private int groupId;
    private String firstName;
    private String lastName;

    public int getId() {
        return studentId;
    }

    public void setId(int studentId) {
        this.studentId = studentId;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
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
        return (this.studentId >= 0 && this.firstName != null && this.lastName != null);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Student student = (Student) o;
        return studentId == student.studentId && groupId == student.groupId
                && Objects.equals(firstName, student.firstName) && Objects.equals(lastName, student.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, groupId, firstName, lastName);
    }

}
