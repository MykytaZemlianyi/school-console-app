package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;

public class Group {
    private int groupId;
    private String groupName;
    private List<Integer> studentIdList;
    private int studentCount;

    public Group() {
        this.studentIdList = new ArrayList<>();
    }

    public String getName() {
        return groupName;
    }

    public void setName(String name) {
        if (name != null)
            this.groupName = name;
    }

    public boolean verify() {
        return (this.groupName.matches(Constants.GROUP_NAME_REGEX));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Group group = (Group) o;
        return Objects.equals(groupName, group.groupName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupName);
    }

    public List<Integer> getStudents() {
        return studentIdList;
    }

    public void setStudents(List<Integer> students) {
        this.studentIdList = students;
    }

    public void addStudent(Integer student) {
        this.studentIdList.add(student);
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }
}
