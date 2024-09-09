package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;

class GroupDbManagerImplDbIntegrationTest {

    GroupDbManagerImpl groupDbManager;
    Group group;
    PGSimpleDataSource dataSource;

    @BeforeEach
    void setUp() {

        group = new Group();
        group.setGroupId(1);
        group.setGroupName("AA-11");
        Set<Integer> studentIds = new HashSet<>();
        studentIds.add(1);
        studentIds.add(2);
        studentIds.add(3);
        group.setStudentIdList(studentIds);

        dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/school");
        dataSource.setUser("postgres");
        dataSource.setPassword("1234");

        groupDbManager = new GroupDbManagerImpl(dataSource);
    }

    @Test
    void findGroupsWithStudentCount_shouldReturnCorrectGroupCount_wheninputCorrect() {
        int expectedGroupCount = getTableSize(dataSource, "groups");

        List<Group> actualGroupList = groupDbManager.findGroupsWithStudentCount(30);

        int actualGroupCount = actualGroupList.size();

        assertEquals(expectedGroupCount, actualGroupCount);
    }

    private static int getTableSize(DataSource dataSource, String tableName) {
        String query = "SELECT COUNT(*) FROM school_schema." + tableName;
        int rowCount = 0;

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            if (resultSet.next()) {
                rowCount = resultSet.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rowCount;
    }

    @Test
    void addNewGroup_shouldAddNewGroup_whenGroupIsValid() {
        group.setStudentIdList(new HashSet<>());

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

}
