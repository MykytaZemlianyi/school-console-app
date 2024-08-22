package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class Group {
    private int groupId;
    private String groupName;
    private int studentCount;
    private List<Integer> studentIdList = new ArrayList<>();

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String name) {
        if (verifyInputNameString(name)) {
            this.groupName = name;
        } else {
            throw new IllegalArgumentException("group name is invalid");
        }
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

    public List<Integer> getStudentIdList() {
        return studentIdList;
    }

    public void setStudentIdList(List<Integer> stidentIdList) {
        this.studentIdList = stidentIdList;
    }

    public void addStudentId(Integer studentId) {

        this.studentIdList.add(studentId);
    }

    public boolean verifyName() {
        return verifyInputNameString(this.groupName);
    }

    private boolean verifyInputNameString(String inputNameString) {
        return (inputNameString != null && !inputNameString.equals(Constants.EMPTY_STRING)
                && inputNameString.matches(Constants.GROUP_NAME_REGEX));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Group group = (Group) o;
        return Objects.equals(groupName, group.groupName) && Objects.equals(groupId, group.groupId)
                && Objects.equals(studentCount, group.studentCount);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupName, groupId, studentCount);
    }
}
