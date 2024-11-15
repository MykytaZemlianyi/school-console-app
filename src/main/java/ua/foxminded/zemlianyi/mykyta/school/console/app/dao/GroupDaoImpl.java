package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import java.util.Comparator;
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
        try {
            em.persist(group);
        } finally {
            em.close();
        }
        return group;
    }

    @Override
    public Group findById(int groupId) {
        try {
            return em.createQuery(Constants.FIND_GROUP_BY_ID, Group.class).setParameter("groupId", groupId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Group> findAll() {
        try {
            return em.createQuery(Constants.GET_GROUP_TABLE, Group.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Group> findWithStudentCount(int studentCount) {
        return findAll().stream().filter(group -> group.getStudentCount() < studentCount)
                .sorted(Comparator.comparingInt(Group::getGroupId)).toList();
    }

}
