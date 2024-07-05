package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;

public class Course {
    private int id;
    private int studentId;
    private String name;
    private String description;

    public int getCourseId() {
        return id;
    }

    public void setId(int courseId) {
        this.id = courseId;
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

    public String getCourseDescription() {
        return description;
    }

    public void setCourseDescription(String courseDescription) {
        if (courseDescription != null) {
            this.description = courseDescription;
        }else {
            this.description = Constants.EMPTY_STRING;
        }
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

}
