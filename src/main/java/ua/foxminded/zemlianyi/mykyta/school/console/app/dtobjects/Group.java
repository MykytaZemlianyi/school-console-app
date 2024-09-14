package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.Constants;
@Component
@Scope("prototype")
public class Group {
    private int groupId;
    private String groupName;
    private Set<Integer> studentIdList = new HashSet<>();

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
        return studentIdList.size();
    }

    public Set<Integer> getStudentIdList() {
        return studentIdList;
    }

    public void setStudentIdList(Set<Integer> stidentIdList) {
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
        return Objects.equals(groupName, group.groupName) && Objects.equals(groupId, group.groupId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(groupName, groupId);
    }
}
