package ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;

public class Group {
    private int groupId;
    private Set<Student> students;
    private String groupName;

    public Group() {
        this.students = new HashSet<>();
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

    public Set<Student> getStudents() {
        return students;
    }

    public void setStudents(Set<Student> students) {
        this.students = students;
    }

    public void addStudent(Student student) {
        if (student.verify()) {
            this.students.add(student);
        }
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }
}
