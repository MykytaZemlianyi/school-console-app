package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.JDBCException;
import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class GroupDaoImpl implements GroupDao {
    private static Logger logger = LogManager.getLogger(GroupDaoImpl.class.getName());
    @PersistenceContext
    private EntityManager em;

    /**
     * Adds a new group to the database.
     * 
     * @param group The group to be added. Must not be null and should have a valid
     *              group name.
     * @return The group object with an updated group ID if successfully added;
     *         otherwise, returns the original group object.
     */
    @Override
    public Group persist(Group group) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.persist(group);
            transaction.commit();
        } catch (JDBCException e) {
            if (transaction.isActive()) {
                logger.info(Constants.TRANSACTION_ROLLBACK_MSG, transaction);
                transaction.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
        return group;
    }

    /**
     * Finds and returns a list of groups that have a specific number of students.
     * 
     * @param studentCount The number of students to match in groups.
     * @return A list of groups that have less or equals to specified students
     *         number enrolled.
     */
    @Override
    public List<Group> findAll() {
        try {
            return em.createQuery(Constants.GET_GROUP_TABLE, Group.class).getResultList();
        } finally {
            em.close();
        }
    }

}
