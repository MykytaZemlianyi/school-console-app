package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class GroupDbManagerImpl implements GroupDbManager {
    private static Logger logger = LogManager.getLogger(GroupDbManagerImpl.class);
    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Group> groupMapper;

    public GroupDbManagerImpl(JdbcTemplate jdbcTemplate, RowMapper<Group> groupMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.groupMapper = groupMapper;
    }

    /**
     * Adds a new group to the database.
     * 
     * @param group The group to be added. Must not be null and should have a valid
     *              group name.
     * @return The group object with an updated group ID if successfully added;
     *         otherwise, returns the original group object.
     */
    @Override
    public Group addNewGroup(Group group) {
        Group updatedGroup = group;

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();

        int rowsAffected = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(Constants.INSERT_INTO_GROUPS,
                    Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, updatedGroup.getGroupName());
            return ps;
        }, keyHolder);

        if (rowsAffected != 0) {
            updatedGroup.setGroupId((Integer) keyHolder.getKey());
            logger.debug(Constants.UPDATE_SUCCESS_LOG, rowsAffected, updatedGroup.getGroupId());
            return updatedGroup;
        } else {
            logger.debug(Constants.UPDATE_ERROR_LOG, rowsAffected);
            return null;
        }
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
