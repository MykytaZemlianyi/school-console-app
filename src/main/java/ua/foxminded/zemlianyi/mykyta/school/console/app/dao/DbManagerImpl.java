package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

@Component
public class DbManagerImpl implements DbManager {
    @PersistenceContext
    private EntityManager em;

    @Override
    public Integer getRowCount() {
        return em.createQuery(Constants.GET_ROW_COUNT_FROM_ALL_TABLES, Integer.class).getSingleResult();
    }
}
