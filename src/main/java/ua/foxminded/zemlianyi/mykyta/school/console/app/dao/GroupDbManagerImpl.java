package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

public class GroupDbManagerImpl implements GroupDbManager {
    private DataSource dataSource;
    private static Logger logger = LogManager.getLogger(GroupDbManagerImpl.class.getName());

    public GroupDbManagerImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Group> addMultipleGroups(List<Group> groupList) {
        ListVerifyer.verifyList(groupList, Constants.GROUP_LIST_NAME);

        return groupList.stream().map(group -> {
            try {
                return addNewGroup(group);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.GROUP_OBJECT_SKIP_MSG, e, group);
                return null;
            }

        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public Group addNewGroup(Group group) {
        if (group == null || !group.verifyName()) {
            logger.warn(Constants.GROUP_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.GROUP_OBJECT_INVALID_MSG);
        }

        Group updatedGroup = group;
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(Constants.INSERT_INTO_GROUPS,
                        Statement.RETURN_GENERATED_KEYS)) {

            preparedStatement.setString(1, updatedGroup.getGroupName());
            logger.debug(Constants.LOGGER_DB_EXECUTION_INFO_MSG, preparedStatement);
            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    updatedGroup.setGroupId(resultSet.getInt(1));
                    logger.debug("group_id: {} for group: {}", updatedGroup.getGroupId(), updatedGroup.getGroupName());
                }
            }

        } catch (SQLException e) {
            logger.error("there is an error occured - {} ,\n name: {}", e, updatedGroup.getGroupName());
        }
        return updatedGroup;
    }

    @Override
    public List<Group> findGroupsWithStudentCount(int studentCount) {
        Map<Integer, Group> groupMap = new LinkedHashMap<>();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement(Constants.FIND_GROUPS_BY_STUDENT_COUNT)) {

            preparedStatement.setInt(1, studentCount);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                while (resultSet.next()) {
                    Integer groupId = resultSet.getInt("group_id");
                    String groupName = resultSet.getString("group_name");
                    Integer studentId = resultSet.getInt("student_id");

                    Group currentGroup = groupMap.get(groupId);

                    if (currentGroup == null) {
                        currentGroup = new Group();
                        currentGroup.setGroupId(groupId);
                        currentGroup.setGroupName(groupName);
                        groupMap.put(groupId, currentGroup);
                    }

                    currentGroup.addStudentId(studentId);
                }
            }

        } catch (SQLException e) {
            logger.error("Error when searching for groups with {} students, {}", studentCount, e);
        }

        return new ArrayList<>(groupMap.values());
    }

}
