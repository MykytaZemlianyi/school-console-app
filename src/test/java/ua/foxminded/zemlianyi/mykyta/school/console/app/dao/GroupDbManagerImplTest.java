package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;

class GroupDbManagerImplTest {

    GroupDbManagerImpl groupDbManager;

    DataSource mockDataSource;
    Connection mockConnection;
    Statement mockStatement;
    PreparedStatement mockPreparedStatement;
    ResultSet mockResultSet;

    Group group;

    PGSimpleDataSource dataSource;

    @BeforeEach
    void setUp() throws Exception {
        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockStatement = mock(Statement.class);
        mockResultSet = mock(ResultSet.class);

        group = new Group();
        group.setGroupId(1);
        group.setGroupName("AA-11");
        Set<Integer> studentIdList = new HashSet<>();
        studentIdList.add(1);
        studentIdList.add(2);
        studentIdList.add(3);
        group.setStudentIdList(studentIdList);

        groupDbManager = new GroupDbManagerImpl(mockDataSource);

        lenient().when(mockDataSource.getConnection()).thenReturn(mockConnection);
        lenient().doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString());
        lenient().doReturn(mockStatement).when(mockConnection).createStatement();

        dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/school");
        dataSource.setUser("postgres");
        dataSource.setPassword("1234");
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
    void addNewGroup_shouldAddNewGroup_whenAddingNewGroup() {
        group.setStudentIdList(new HashSet<>());

        groupDbManager = new GroupDbManagerImpl(dataSource);
        Group expectedGroup = groupDbManager.addNewGroup(group);

        Group actualGroup = findGroup(expectedGroup.getGroupId());

        assertEquals(expectedGroup, actualGroup);

        removeGroup(expectedGroup.getGroupId());
    }

    private Group findGroup(int groupId) {
        Group actualGroup = new Group();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("Select * From school_schema.groups WHERE group_id = ?")) {

            preparedStatement.setInt(1, groupId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    actualGroup.setGroupId(resultSet.getInt("group_id"));
                    actualGroup.setGroupName(resultSet.getString("group_name"));
                }

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return actualGroup;
    }

    private void removeGroup(int groupId) {
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("DELETE FROM school_schema.groups WHERE group_id = ?")) {

            preparedStatement.setInt(1, groupId);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Test
    void addNewGroup_shouldUpdateGroup_whenGroupNameIsCorrect() throws SQLException {

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        groupDbManager.addNewGroup(group);

        verify(mockConnection, times(1)).prepareStatement("INSERT INTO school_schema.groups (group_name) VALUES (?);",
                1);
        verify(mockPreparedStatement, times(1)).executeUpdate();
        verify(mockPreparedStatement, times(1)).getGeneratedKeys();
        verify(mockResultSet, times(1)).next();
        verify(mockResultSet, times(1)).getInt(1);
        verify(mockResultSet, times(1)).close();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();
    }

    @Test
    void addNewGroup_shouldLogException_whenUnableToCloseStatement() throws SQLException {

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        doThrow(SQLException.class).when(mockPreparedStatement).close();

        assertDoesNotThrow(() -> {
            groupDbManager.addNewGroup(group);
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

    @Test
    void addNewGroup_shouldLogException_whenSQLExceptionThrown() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        assertDoesNotThrow(() -> {
            groupDbManager.addNewGroup(group);
        });
    }

    @Test
    void findGroupsWithStudentCount_shouldReturnCorrectGroupCount_wheninputCorrect() {
        int expectedGroupCount = DbManagerTest.getTableSize(dataSource, "groups");
        groupDbManager = new GroupDbManagerImpl(dataSource);

        List<Group> actualGroupList = groupDbManager.findGroupsWithStudentCount(30);

        int actualGroupCount = actualGroupList.size();

        assertEquals(expectedGroupCount, actualGroupCount);
    }

    @Test
    void findGroupsWithStudentCount_shouldReturnCorrectGroup_wheninputCorrect() throws SQLException {
        int groupId = 0;
        String groupName = "AA-11";
        Set<Integer> studentIdList = new HashSet<>();
        studentIdList.add(1);
        studentIdList.add(2);
        studentIdList.add(3);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true).thenReturn(false);
        when(mockResultSet.getInt("group_id")).thenReturn(groupId);
        when(mockResultSet.getString("group_name")).thenReturn(groupName);
        when(mockResultSet.getInt("student_id")).thenReturn(1, 2, 3);

        Group expectedGroup = new Group();
        expectedGroup.setGroupId(groupId);
        expectedGroup.setGroupName(groupName);
        expectedGroup.setStudentIdList(studentIdList);

        Group actualGroup = groupDbManager.findGroupsWithStudentCount(3).get(0);

        assertEquals(expectedGroup, actualGroup);
    }

    @Test
    void findGroupsWithStudentCount_shouldCatchSQLException_whenSQLExceptionOccures() throws SQLException {
        doThrow(SQLException.class).when(mockDataSource).getConnection();

        assertDoesNotThrow(() -> {
            groupDbManager.findGroupsWithStudentCount(0);
        });
    }
}
