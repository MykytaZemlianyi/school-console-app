package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.hibernate.JDBCException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;

@ExtendWith(MockitoExtension.class)
class GroupDaoImplTest {

    @Mock
    EntityManager emMock;

    @InjectMocks
    GroupDaoImpl groupDao;

    @Mock
    EntityTransaction mockTransaction;

    Group group;

    @BeforeEach
    void setUp() {
        doReturn(mockTransaction).when(emMock).getTransaction();
    }

    @Test
    void persist_shouldReturnCorrectGroup_whenCorrectInput() {
        Group inputGroup = new Group();
        inputGroup.setName("AA-11");

        groupDao.persist(inputGroup);

        verify(emMock).persist(inputGroup);

        verify(mockTransaction).begin();
        verify(mockTransaction).commit();
        verify(emMock).close();
    }

    @Test
    void persist_shouldRollbackTransaction_whenExceptionOccurs() {
        Group invalidGroup = new Group();

        doReturn(true).when(mockTransaction).isActive();
        doThrow(new JDBCException("Database error", null)).when(emMock).persist(invalidGroup);

        assertThrows(JDBCException.class, () -> {
            groupDao.persist(invalidGroup);
        });
        verify(mockTransaction).begin();
        verify(mockTransaction).rollback();
        verify(emMock).close();
    }

}
