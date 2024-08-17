package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;

public interface GroupDbManager {

    List<Group> fillGroupTableFromList(List<Group> groupList);

    Group addNewGroup(Group group);

    List<Group> findGroupsWithStudentCount(int studentCount);
    
    
}
