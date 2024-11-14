package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDaoImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class GroupServiceImpl implements GroupService {
    private static Logger logger = LogManager.getLogger(GroupServiceImpl.class.getName());
    private GroupDaoImpl groupDao;

    public GroupServiceImpl(GroupDaoImpl self, GroupDaoImpl groupDao) {
        this.groupDao = groupDao;
    }

    @Transactional
    @Override
    public List<Group> addMultiple(List<Group> groupList) {
        ListVerifyer.verifyList(groupList, Constants.GROUP_LIST_NAME);

        return groupList.stream().map(group -> {
            try {
                return persist(group);
            } catch (IllegalArgumentException e) {
                logger.warn(Constants.GROUP_OBJECT_SKIP_MSG, e, group);
                return null;
            }

        }).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional
    @Override
    public Group addNew(Group group) {
        return persist(group);
    }

    private Group persist(Group group) {
        if (group == null || !group.verify()) {
            logger.warn(Constants.GROUP_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.GROUP_OBJECT_INVALID_MSG);
        }
        try {
            logger.info("Adding new group - {}", group.getName());
            return groupDao.addNew(group);
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.ADD_GROUP_ERROR);
        }

    }

    @Override
    public List<Group> findWithStudentCount(int studentCount) {
        logger.info("Searching for groups with less than {} student count", studentCount);
        try {
            return groupDao.findWithStudentCount(studentCount);
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

}
