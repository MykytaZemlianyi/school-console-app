package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.hibernate.JDBCException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class GroupDbManagerImpl implements GroupDbManager {
    private final EntityManagerFactory entityManagerFactory;

    public GroupDbManagerImpl(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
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
        EntityManager em = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.persist(group);
            transaction.commit();
        } catch (JDBCException e) {
            if (transaction.isActive()) {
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
    @Transactional(readOnly = true)
    public List<Group> findGroupsWithStudentCount(int studentCount) {
        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            List<Group> groups = em.createQuery(Constants.FIND_GROUPS_BY_STUDENT_COUNT, Group.class)
                    .setParameter(1, studentCount).getResultList();

            Map<Integer, Group> groupMap = groups.stream()
                    .collect(Collectors.toMap(Group::getGroupId, group -> group, (existingGroup, newGroup) -> {
                        existingGroup.addStudent(newGroup.getStudents().iterator().next());
                        return existingGroup;
                    }, LinkedHashMap::new));

            return new ArrayList<>(groupMap.values());
        } finally {
            em.close();
        }
    }

}
