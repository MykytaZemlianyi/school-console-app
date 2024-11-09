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
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;

@ExtendWith(MockitoExtension.class)
class CourseDaoImplTest {

    @Mock
    EntityManager emMock;

    @InjectMocks
    CourseDaoImpl courseDao;

    @Mock
    EntityTransaction mockTransaction;

    Course course;

    @BeforeEach
    void setUp() {

        course = new Course();
        course.setName("very good course");
        course.setCourseDescription("description of course");

        doReturn(mockTransaction).when(emMock).getTransaction();

    }

    @Test
    void persist_shouldPersistCourse_whenEntityManagerReturnsExpectedResult() {
        Course newCourse = new Course();
        newCourse.setName("Physics");
        newCourse.setCourseDescription("Physics course description");

        courseDao.persist(newCourse);

        verify(emMock).persist(newCourse);

        verify(mockTransaction).begin();
        verify(mockTransaction).commit();
        verify(emMock).close();
    }

    @Test
    void persist_shouldRollbackTransaction_whenExceptionOccurs() {
        Course newCourse = new Course();
        newCourse.setName("Physics");
        doReturn(true).when(mockTransaction).isActive();
        doThrow(new JDBCException("Database error", null)).when(emMock).persist(newCourse);

        assertThrows(JDBCException.class, () -> {
            courseDao.persist(newCourse);
        });

        verify(mockTransaction).begin();
        verify(mockTransaction).rollback();
        verify(emMock).close();
    }
}
