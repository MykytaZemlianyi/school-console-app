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
    public Group persist(Group group) {
        try {
            em.persist(group);
        } finally {
            em.close();
        }
        return group;
    }

    @Override
    public List<Group> findAll() {
        try {
            return em.createQuery(Constants.GET_GROUP_TABLE, Group.class).getResultList();
        } finally {
            em.close();
        }
    }

}
