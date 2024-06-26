package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

public class Student {
    private int studentId;
    private int groupId;
    private String firstName;
    private String lastName;

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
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

}
