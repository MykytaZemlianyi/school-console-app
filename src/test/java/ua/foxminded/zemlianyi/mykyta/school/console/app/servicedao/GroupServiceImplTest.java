package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

        doReturn(group1).when(groupDbManager).addNewGroup(group1);
        doReturn(group2).when(groupDbManager).addNewGroup(group2);

        groupService.addMultipleGroups(groupList);

        verify(groupDbManager, times(1)).addNewGroup(group1);
        verify(groupDbManager, times(1)).addNewGroup(group2);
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
        when(groupWithIllegalName.verifyName()).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> {
            groupService.addNewGroup(groupWithIllegalName);
        });
    }

    @Test
    void addMultipleGroups_shouldReturnOneGroup_whenSecondGroupIsInvalid() {
        List<Group> groupList = new ArrayList<>();

        Group validGroup = new Group();
        validGroup.setGroupName("AA-11");
        Set<Integer> studentIds = new HashSet<>();
        studentIds.add(1);
        studentIds.add(2);
        studentIds.add(3);
        validGroup.setStudentIds(studentIds);

        Group invalidGroup = new Group();

        groupList.add(validGroup);
        groupList.add(invalidGroup);

        List<Group> expectedGroupList = new ArrayList<>();
        expectedGroupList.add(validGroup);

        doReturn(validGroup).when(groupDbManager).addNewGroup(validGroup);
        doReturn(null).when(groupDbManager).addNewGroup(invalidGroup);

        List<Group> actualGroupList = groupService.addMultipleGroups(groupList);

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
        Set<Integer> studentIds = new HashSet<>();
        studentIds.add(1);
        studentIds.add(2);
        studentIds.add(3);
        group.setStudentIds(studentIds);

        doThrow(new EmptyResultDataAccessException(1)).when(groupDbManager).addNewGroup(group);

        assertThrows(IllegalArgumentException.class, () -> {
            groupService.addNewGroup(group);
        });
    }

    @Test
    void findGroupWithStudentCount_shouldNotThrowException_whenGroupDbManagerThrowsDataAccessException() {
        int studentCount = 1;
        doThrow(new EmptyResultDataAccessException(1)).when(groupDbManager).findGroupsWithStudentCount(studentCount);

        assertDoesNotThrow(() -> {
            groupService.findGroupsWithStudentCount(studentCount);
        });
    }

    @Test
    void findGroupWithStudentCount_shouldReturnEmptyGroupList_whenGroupDbManagerThrowsDataAccessException() {
        int studentCount = 1;
        doThrow(new EmptyResultDataAccessException(1)).when(groupDbManager).findGroupsWithStudentCount(studentCount);

        assertTrue(groupService.findGroupsWithStudentCount(studentCount).isEmpty());
    }

    @Test
    void findGroupWithStudentCount_shouldReturnCorrectGroupList_whenInputCorrectStudentId() {
        int studentCount = 1;
        List<Group> expectedGroupList = new ArrayList<>();
        Group group = new Group();
        group.setGroupName("AA-11");
        Set<Integer> studentIds = new HashSet<>();
        studentIds.add(1);
        studentIds.add(2);
        studentIds.add(3);
        group.setStudentIds(studentIds);
        expectedGroupList.add(group);

        doReturn(expectedGroupList).when(groupDbManager).findGroupsWithStudentCount(studentCount);

        List<Group> actualGroupList = groupService.findGroupsWithStudentCount(studentCount);

        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }
}
