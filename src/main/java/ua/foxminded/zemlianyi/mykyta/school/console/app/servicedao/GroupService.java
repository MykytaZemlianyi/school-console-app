package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;

public interface GroupService {
    
    List<Group> addMultiple(List<Group> groupList);

    Group addNew(Group group);

    List<Group> findWithStudentCount(int studentCount);

    List<Group> findAll();
}
