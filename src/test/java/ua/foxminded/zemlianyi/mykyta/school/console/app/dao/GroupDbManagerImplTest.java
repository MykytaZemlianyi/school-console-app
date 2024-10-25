package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.hibernate.JDBCException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;

class GroupDbManagerImplTest {

    @Mock
    EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);

    @Mock
    EntityManager mockEntityManager = mock(EntityManager.class);
    @Mock
    EntityTransaction mockTransaction = mock(EntityTransaction.class);

    GroupDbManagerImpl groupDbManager = new GroupDbManagerImpl(entityManagerFactory);

    Group group;

    @BeforeEach
    void setUp() {
        doReturn(mockEntityManager).when(entityManagerFactory).createEntityManager();
        doReturn(mockTransaction).when(mockEntityManager).getTransaction();
    }

    @Test
    void addNewGroup_shouldReturnCorrectGroup_whenCorrectInput() {
        Group inputGroup = new Group();
        inputGroup.setGroupName("AA-11");

        groupDbManager.addNewGroup(inputGroup);

        verify(mockEntityManager).persist(inputGroup);

        verify(mockTransaction).begin();
        verify(mockTransaction).commit();
        verify(mockEntityManager).close();
    }

    @Test
    void addNewGroup_shouldRollbackTransaction_whenExceptionOccurs() {
        Group invalidGroup = new Group();

        doReturn(true).when(mockTransaction).isActive();
        doThrow(new JDBCException("Database error", null)).when(mockEntityManager).persist(invalidGroup);

        assertThrows(JDBCException.class, () -> {
            groupDbManager.addNewGroup(invalidGroup);
        });
        verify(mockTransaction).begin();
        verify(mockTransaction).rollback();
        verify(mockEntityManager).close();
    }

}
