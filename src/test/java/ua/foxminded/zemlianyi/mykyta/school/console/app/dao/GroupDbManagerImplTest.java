package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.GroupMapper;

class GroupDbManagerImplTest {

    @Mock
    JdbcTemplate mockJdbcTemplate = mock(JdbcTemplate.class);
    @Autowired
    GroupMapper groupMapper;
    GroupDbManagerImpl groupDbManager = new GroupDbManagerImpl(mockJdbcTemplate, groupMapper);

    Group group;

    @BeforeEach
    void setUp() {

        group = new Group();
        group.setGroupId(1);
        group.setGroupName("AA-11");
        Set<Integer> studentIds = new HashSet<>();
        studentIds.add(1);
        studentIds.add(2);
        studentIds.add(3);
        group.setStudentIds(studentIds);

    }

    @Test
    void fillGroupTableFromList_shouldUpdadeGroupTable_whenGroupListValid() {
        Group group1 = new Group();
        group1.setGroupName("AA-11");
        Group group2 = new Group();
        group2.setGroupName("AA-22");

        List<Group> groupList = Arrays.asList(group1, group2);

        GroupDbManagerImpl groupDbManagerSpy = spy(groupDbManager);
        doReturn(group1).when(groupDbManagerSpy).addNewGroup(group1);
        doReturn(group2).when(groupDbManagerSpy).addNewGroup(group2);

        groupDbManagerSpy.addMultipleGroups(groupList);

        verify(groupDbManagerSpy, times(1)).addNewGroup(group1);
        verify(groupDbManagerSpy, times(1)).addNewGroup(group2);
        verify(groupDbManagerSpy, times(2)).addNewGroup(any(Group.class));
    }

    @Test
    void fillGroupTableFromList_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Group> emptyGroupList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            groupDbManager.addMultipleGroups(emptyGroupList);
        });
    }

    @Test
    void fillGroupTableFromList_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            groupDbManager.addMultipleGroups(null);
        });
    }

    @Test
    void addNewGroup_shouldThrowIllegalArgumentException_whenGroupNameIsIncorrect() {
        Group groupWithIllegalName = mock();
        when(groupWithIllegalName.verifyName()).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            groupDbManager.addNewGroup(groupWithIllegalName);
        });
    }

    @Test
    void addNewGroup_shouldThrowIllegalArgumentException_whenGroupObjectNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            groupDbManager.addNewGroup(null);
        });

    }

}
