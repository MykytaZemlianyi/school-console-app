package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;

@ExtendWith(MockitoExtension.class)
class StudentDaoImplTest {

    @Mock
    EntityManager emMock;

    @InjectMocks
    StudentDaoImpl studentDao;

    @Mock
    EntityTransaction mockTransaction;

    Student student;

    @BeforeEach
    void setUp() {

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);

        doReturn(mockTransaction).when(emMock).getTransaction();
    }

    @Test
    void persistStudent_shouldReturnCorrectStudent_whenJdbcTemplateReturnsCorrectGeneratedKeys() {
        Student inputStudent = new Student();
        inputStudent.setFirstName("Mykyta");
        inputStudent.setLastName("Zemlianyi");

        Student expectedStudent = inputStudent;
        expectedStudent.setStudentId(1);

        Student actualStudent = studentDao.persist(inputStudent);

        assertEquals(expectedStudent, actualStudent);

    }

    @Test
    void persistStudent_shouldHandleException_whenEntityManagerThrowsException() {
        doThrow(new PersistenceException("error")).when(emMock).persist(student);
        when(mockTransaction.isActive()).thenReturn(true);
        assertThrows(PersistenceException.class, () -> {
            studentDao.persist(student);
        });
        verify(emMock).close();
        verify(mockTransaction).rollback();
    }

    @Test
    void updateStudent_shouldUpdateStudent_whenStudentIsModifiedBesideHibernateControl() {
        Group group = new Group();
        group.setGroupId(1);
        group.setName("AA-11");

        Course course = new Course();
        course.setCourseId(10);
        course.setName("Computer Science");

        Student modStudent = new Student();
        modStudent.setStudentId(1);
        modStudent.setFirstName("Mykyta");
        modStudent.setLastName("Zemlianyi");
        modStudent.setGroup(group);
        modStudent.addCourse(course);

        studentDao.update(modStudent);

        verify(emMock).merge(modStudent);
        verify(mockTransaction).commit();
        verify(emMock).close();

    }
}
