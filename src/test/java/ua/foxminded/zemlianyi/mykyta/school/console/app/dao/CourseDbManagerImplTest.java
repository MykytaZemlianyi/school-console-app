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
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.CourseMapper;

class CourseDbManagerImplTest {

    CourseDbManagerImpl courseDbManager;

    @Autowired
    CourseMapper courseMapper;

    @Mock
    EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);

    @Mock
    EntityManager mockEntityManager = mock(EntityManager.class);
    @Mock
    EntityTransaction mockTransaction = mock(EntityTransaction.class);

    Course course;

    @BeforeEach
    void setUp() {

        course = new Course();
        course.setName("very good course");
        course.setCourseDescription("description of course");

        courseDbManager = new CourseDbManagerImpl(entityManagerFactory);

        doReturn(mockEntityManager).when(entityManagerFactory).createEntityManager();
        doReturn(mockTransaction).when(mockEntityManager).getTransaction();

    }

    @Test
    void addNewCourse_shouldPersistCourse_whenEntityManagerReturnsExpectedResult() {
        Course newCourse = new Course();
        newCourse.setName("Physics");
        newCourse.setCourseDescription("Physics course description");

        courseDbManager.addNewCourse(newCourse);

        verify(mockEntityManager).persist(newCourse);

        verify(mockTransaction).begin();
        verify(mockTransaction).commit();
        verify(mockEntityManager).close();
    }

    @Test
    void addNewCourse_shouldRollbackTransaction_whenExceptionOccurs() {
        Course newCourse = new Course();
        newCourse.setName("Physics");
        doReturn(true).when(mockTransaction).isActive();
        doThrow(new JDBCException("Database error", null)).when(mockEntityManager).persist(newCourse);

        assertThrows(JDBCException.class, () -> {
            courseDbManager.addNewCourse(newCourse);
        });

        verify(mockTransaction).begin();
        verify(mockTransaction).rollback();
        verify(mockEntityManager).close();
    }
}
