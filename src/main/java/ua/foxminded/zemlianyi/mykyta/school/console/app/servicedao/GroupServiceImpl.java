package ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDao;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.logic.ListVerifyer;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Service
public class GroupServiceImpl implements GroupService {
    private static Logger logger = LogManager.getLogger(GroupServiceImpl.class.getName());
    private GroupDao groupDao;

    public GroupServiceImpl(GroupDao groupDao) {
        this.groupDao = groupDao;
    }
    @Transactional
    @Override
    public List<Group> addMultiple(List<Group> groupList) {
        ListVerifyer.verifyList(groupList, Constants.GROUP_LIST_NAME);
        List<Group> filteredList = ListVerifyer.filterObjectsInList(groupList);
        logger.info("Adding list of groups {}", filteredList);
        return groupDao.saveAll(filteredList);
    }
    @Transactional
    @Override
    public Group addNew(Group group) {
        if (group == null || !group.verify()) {
            logger.warn(Constants.GROUP_OBJECT_INVALID_MSG);
            throw new IllegalArgumentException(Constants.GROUP_OBJECT_INVALID_MSG);
        }
        logger.info("Adding new group - {}", group.getName());
        return groupDao.save(group);

    }

    @Override
    public List<Group> findWithStudentCount(int studentCount) {
        logger.info("Searching for groups with less or equal to {} students", studentCount);
        return groupDao.findWithStudentCount(studentCount);
    }

    @Override
    public List<Group> findAll() {
        return groupDao.findAll();
    }

}
