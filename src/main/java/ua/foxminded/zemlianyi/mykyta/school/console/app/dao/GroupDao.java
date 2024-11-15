package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;

public interface GroupDao {

    Group addNew(Group group);

    List<Group> findAll();

    List<Group> findWithStudentCount(int studentCount);

    Group findById(int groupId);

}
