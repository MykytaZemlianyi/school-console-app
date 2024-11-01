package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

class StudentDbManagerImplTest {
    StudentDbManagerImpl studentDbManager;

    @Mock
    EntityManagerFactory entityManagerFactory = mock(EntityManagerFactory.class);

    @Mock
    EntityManager mockEntityManager = mock(EntityManager.class);
    @Mock
    EntityTransaction mockTransaction = mock(EntityTransaction.class);

    Student student;

    @BeforeEach
    void setUp() {

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);

        studentDbManager = new StudentDbManagerImpl(entityManagerFactory);

        doReturn(mockEntityManager).when(entityManagerFactory).createEntityManager();
        doReturn(mockTransaction).when(mockEntityManager).getTransaction();
    }

    @Test
    void addNewStudent_shouldReturnCorrectStudent_whenJdbcTemplateReturnsCorrectGeneratedKeys() {
        Student inputStudent = new Student();
        inputStudent.setFirstName("Mykyta");
        inputStudent.setLastName("Zemlianyi");

        Student expectedStudent = inputStudent;
        expectedStudent.setStudentId(1);

        Student actualStudent = studentDbManager.persistStudent(inputStudent);

        assertEquals(expectedStudent, actualStudent);

    }

    @Test
    void addNewStudent_shouldHandleException_whenEntityManagerThrowsException() {
        doThrow(new PersistenceException("error")).when(mockEntityManager).persist(student);
        when(mockTransaction.isActive()).thenReturn(true);
        assertThrows(PersistenceException.class, () -> {
            studentDbManager.persistStudent(student);
        });
        verify(mockEntityManager).close();
        verify(mockTransaction).rollback();
    }

    @Test
    void updateStudent_shouldUpdateStudent_whenStudentIsModifiedBesideHibernateControl() {
        Group group = new Group();
        group.setGroupId(1);
        group.setGroupName("AA-11");

        Course course = new Course();
        course.setCourseId(10);
        course.setName("Computer Science");

        Student modStudent = new Student();
        modStudent.setStudentId(1);
        modStudent.setFirstName("Mykyta");
        modStudent.setLastName("Zemlianyi");
        modStudent.setGroup(group);
        modStudent.addCourse(course);

        studentDbManager.updateStudent(modStudent);

        verify(mockEntityManager).merge(modStudent);
        verify(mockTransaction).commit();
        verify(mockEntityManager).close();

    }
}
