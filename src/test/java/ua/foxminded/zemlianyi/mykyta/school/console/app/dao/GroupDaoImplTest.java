package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import org.hibernate.JDBCException;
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

    @Test
    void persist_shouldReturnCorrectGroup_whenCorrectInput() {
        Group inputGroup = new Group();
        inputGroup.setName("AA-11");

        groupDao.addNew(inputGroup);

        verify(emMock).persist(inputGroup);

        verify(emMock).close();
    }

    @Test
    void persist_shouldCloseEntityManager_whenExceptionOccurs() {
        Group invalidGroup = new Group();

        doThrow(new JDBCException("Database error", null)).when(emMock).persist(invalidGroup);

        assertThrows(JDBCException.class, () -> {
            groupDao.addNew(invalidGroup);
        });
        verify(emMock).close();
    }

}
