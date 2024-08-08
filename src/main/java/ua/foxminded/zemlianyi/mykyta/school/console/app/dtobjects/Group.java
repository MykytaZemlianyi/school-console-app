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

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String name) {
        if (name != null && verifyName()) {

            this.groupName = name;
        } else {
            throw new IllegalArgumentException("group name is invalid");
        }
    }

    public List<Integer> getStudentIdList() {
        return studentIdList;
    }

    public void setStudentIdList(List<Integer> students) {
        this.studentIdList = students;
    }

    public void addStudenId(Integer student) {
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

    public boolean verifyName() {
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
}
