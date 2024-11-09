package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;

public interface GroupDao {

    Group addNewGroup(Group group);

    List<Group> getGroupTable();

}
