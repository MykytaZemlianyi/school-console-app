package ua.foxminded.zemlianyi.mykyta.school.console.app.dto;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Entity
@Table(name = "groups", schema = "school_schema")
public class Group {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int groupId;
    @Column(name = "group_name")
    private String groupName;
    @OneToMany(mappedBy = "students", cascade = CascadeType.ALL)
    private Set<Integer> studentIds = new HashSet<>();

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
        return studentIds.size();
    }

    public Set<Integer> getStudentIds() {
        return studentIds;
    }

    public void setStudentIds(Set<Integer> stidentIdList) {
        this.studentIds = stidentIdList;
    }

    public void addStudentId(Integer studentId) {

        this.studentIds.add(studentId);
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
