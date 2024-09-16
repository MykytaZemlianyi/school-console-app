package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Component;

import ua.foxminded.zemlianyi.mykyta.school.console.app.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.GroupMapper;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;

@Component
public class GroupDbManagerImpl implements GroupDbManager {
    private DataSource dataSource;
    private static Logger logger = LogManager.getLogger(GroupDbManagerImpl.class.getName());

    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Group> groupMapper = new GroupMapper();

    public GroupDbManagerImpl(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Adds multiple groups to the database. Each group in the provided list is
     * added individually.
     * 
     * @param groupList List of groups to be added. Must not be null or empty.
     * @return A list of successfully added groups. Contains only those groups that
     *         were added successfully.
     * @throws IllegalArgumentException if the groupList is null or empty.
     */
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

    /**
     * Adds a new group to the database.
     * 
     * @param group The group to be added. Must not be null and should have a valid
     *              group name.
     * @return The group object with an updated group ID if successfully added;
     *         otherwise, returns the original group object.
     * @throws IllegalArgumentException if the group object is invalid.
     */
    @Override
    public Group addNewGroup(Group group) {
        if (group == null || !group.verifyName()) {
            logger.warn(Constants.GROUP_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.GROUP_OBJECT_INVALID_MSG);
        }

        Group updatedGroup = group;

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("group_name", updatedGroup.getGroupName());

        SimpleJdbcInsert simpleJdbcInsert = new SimpleJdbcInsert(dataSource).withSchemaName("school_schema")
                .withTableName("groups").usingGeneratedKeyColumns("group_id");

        Number id = simpleJdbcInsert.executeAndReturnKey(parameters);

        updatedGroup.setGroupId(id.intValue());
        return updatedGroup;
    }

    /**
     * Finds and returns a list of groups that have a specific number of students.
     * 
     * @param studentCount The number of students to match in groups.
     * @return A list of groups that have less or equals to specified students
     *         number enrolled.
     */
    @Override
    public List<Group> findGroupsWithStudentCount(int studentCount) {
        Map<Integer, Group> groupMap = new LinkedHashMap<>();

        List<Group> groups = jdbcTemplate.query(Constants.FIND_GROUPS_BY_STUDENT_COUNT, groupMapper, studentCount);

        for (Group group : groups) {
            Group existingGroup = groupMap.get(group.getGroupId());

            if (existingGroup == null) {
                groupMap.put(group.getGroupId(), group);
            } else {
                existingGroup.addStudentId(group.getStudentIds().iterator().next());
            }
        }
        return new ArrayList<>(groupMap.values());
    }

}
