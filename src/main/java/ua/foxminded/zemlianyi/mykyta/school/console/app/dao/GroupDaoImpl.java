package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class GroupDaoImpl implements GroupDao {
    private static Logger logger = LogManager.getLogger(GroupDaoImpl.class.getName());
    @PersistenceContext
    private EntityManager em;

    @Override
    public Group addNew(Group group) {
        try {
            em.persist(group);
            return group;
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.ADD_GROUP_ERROR);
        }
    }

    @Override
    public Group findById(int groupId) {
        try {
            return em.createQuery(Constants.FIND_GROUP_BY_ID, Group.class).setParameter("groupId", groupId)
                    .getSingleResult();
        } catch (DataAccessException e) {
            throw new IllegalArgumentException(Constants.DAO_EXCEPTION, e);
        }
    }

    @Override
    public List<Group> findAll() {
        try {
            return em.createQuery(Constants.FIND_ALL_GROUPS, Group.class).getResultList();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Group> findWithStudentCount(int studentCount) {
        try {
            return em.createQuery(Constants.FIND_GROUPS_WITH_STUDENT_COUNT, Group.class)
                    .setParameter("studentCount", studentCount).getResultList();
        } catch (DataAccessException e) {
            logger.error(Constants.DAO_EXCEPTION, e.getMessage());
            return new ArrayList<>();

        }
    }

}
