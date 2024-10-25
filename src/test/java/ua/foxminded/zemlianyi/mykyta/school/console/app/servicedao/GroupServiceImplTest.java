package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.EmptyResultDataAccessException;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;

@SpringBootTest(classes = { GroupServiceImpl.class })
class GroupServiceImplTest {
    @MockBean
    GroupDbManagerImpl groupDbManager;

    @Autowired
    GroupServiceImpl groupService;

    @Test
    void addMultipleGroups_shouldUpdadeGroupTable_whenGroupListValid() {
        Group group1 = new Group();
        group1.setGroupName("AA-11");
        Group group2 = new Group();
        group2.setGroupName("AA-22");

        List<Group> groupList = Arrays.asList(group1, group2);

        Group updGroup1 = group1;
        updGroup1.setGroupId(100);
        Group updGroup2 = group2;
        updGroup1.setGroupId(10);
        List<Group> expectedGroupList = Arrays.asList(updGroup1, updGroup2);

        doReturn(updGroup1).when(groupDbManager).addNewGroup(group1);
        doReturn(updGroup2).when(groupDbManager).addNewGroup(group2);

        List<Group> actualGroupList = groupService.addMultipleGroups(groupList);

        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }

    @Test
    void addMultipleGroups_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Group> emptyGroupList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            groupService.addMultipleGroups(emptyGroupList);
        });
    }

    @Test
    void addMultipleGroups_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            groupService.addMultipleGroups(null);
        });
    }

    @Test
    void addNewGroup_shouldThrowIllegalArgumentException_whenGroupNameIsIncorrect() {
        Group groupWithIllegalName = mock();
        when(groupWithIllegalName.verify()).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            groupService.addNewGroup(groupWithIllegalName);
        });
    }

    @Test
    void addMultipleGroups_shouldReturnOneGroup_whenSecondGroupIsInvalid() {
        List<Group> groupList = new ArrayList<>();

        Group validGroup = new Group();
        validGroup.setGroupName("AA-11");

        Group invalidGroup = new Group();

        groupList.add(validGroup);
        groupList.add(invalidGroup);

        List<Group> expectedGroupList = new ArrayList<>();
        expectedGroupList.add(validGroup);

        when(groupDbManager.addNewGroup(validGroup)).thenReturn(validGroup);

        List<Group> actualGroupList = groupService.addMultipleGroups(groupList);

        assertEquals(1, actualGroupList.size());
        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }

    @Test
    void addNewGroup_shouldThrowIllegalArgumentException_whenGroupObjectNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            groupService.addNewGroup(null);
        });

    }

    @Test
    void addNewGroup_shouldThrowIllegalArgumentException_whenJdbcTemplateThrowsDataAccessException() {
        Group group = new Group();
        group.setGroupName("AA-11");
        doThrow(new EmptyResultDataAccessException(1)).when(groupDbManager).addNewGroup(group);

        assertThrows(IllegalArgumentException.class, () -> {
            groupService.addNewGroup(group);
        });
    }

    @Test
    void findGroupWithStudentCount_shouldNotThrowException_whenGroupDbManagerThrowsDataAccessException() {
        int studentCount = 1;
        doThrow(new EmptyResultDataAccessException(1)).when(groupDbManager).getGroupTable();

        assertDoesNotThrow(() -> {
            groupService.findGroupsWithStudentCount(studentCount);
        });
    }

    @Test
    void findGroupWithStudentCount_shouldReturnEmptyGroupList_whenGroupDbManagerThrowsDataAccessException() {
        int studentCount = 1;
        doThrow(new EmptyResultDataAccessException(1)).when(groupDbManager).getGroupTable();

        assertTrue(groupService.findGroupsWithStudentCount(studentCount).isEmpty());
    }

    @Test
    void findGroupWithStudentCount_shouldReturnCorrectGroupList_whenInputCorrectStudentId() {
        int studentCount = 1;
        List<Group> expectedGroupList = new ArrayList<>();
        Group group = new Group();
        group.setGroupName("AA-11");
        expectedGroupList.add(group);

        doReturn(expectedGroupList).when(groupDbManager).getGroupTable();

        List<Group> actualGroupList = groupService.findGroupsWithStudentCount(studentCount);

        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }
}
