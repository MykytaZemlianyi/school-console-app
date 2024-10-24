package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class GroupServiceImpl implements GroupService {
    GroupDbManagerImpl groupDbManager;

    public GroupServiceImpl(GroupDbManagerImpl groupDbManager) {
        this.groupDbManager = groupDbManager;
    }

    private static Logger logger = LogManager.getLogger(GroupServiceImpl.class.getName());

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

    @Override
    public Group addNewGroup(Group group) {
        if (group == null || !group.verifyName()) {
            logger.warn(Constants.GROUP_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.GROUP_OBJECT_INVALID_MSG);
        }
        try {
            logger.info("Adding new group - {}", group.getGroupName());
            return groupDbManager.addNewGroup(group);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.ADD_GROUP_ERROR);
        }
    }

    @Override
    public List<Group> findGroupsWithStudentCount(int studentCount) {
        logger.info("Searching for groups with less than {} student count", studentCount);
        try {
            List<Group> groups = groupDbManager.getGroupTable(studentCount);
            return groups.stream().filter(group -> group.getStudentCount() < studentCount)
                    .sorted(Comparator.comparingInt(Group::getGroupId)).toList();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

}
