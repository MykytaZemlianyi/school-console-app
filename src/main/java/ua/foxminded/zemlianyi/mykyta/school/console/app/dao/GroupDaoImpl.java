package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Repository
public class GroupDaoImpl implements GroupDao {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Group addNew(Group group) {
        em.persist(group);
        return group;
    }

    @Override
    public Group findById(int groupId) {
        return em.createQuery(Constants.FIND_GROUP_BY_ID, Group.class).setParameter("groupId", groupId)
                .getSingleResult();
    }

    @Override
    public List<Group> findAll() {
        return em.createQuery(Constants.FIND_ALL_GROUPS, Group.class).getResultList();
    }

    @Override
    public List<Group> findWithStudentCount(int studentCount) {
        return em.createQuery(Constants.FIND_GROUPS_WITH_STUDENT_COUNT, Group.class)
                .setParameter("studentCount", studentCount).getResultList();
    }

}
