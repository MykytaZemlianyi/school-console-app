package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.StudentMapper;
import ua.foxminded.zemlianyi.mykyta.school.console.app.main.Constants;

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

        studentDbManager = new StudentDbManagerImpl(entityManagerFactory);

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);

    }

    @Test
    void addNewStudent_shouldReturnCorrectStudent_whenJdbcTemplateReturnsCorrectGeneratedKeys() {
        Student inputStudent = new Student();
        inputStudent.setFirstName("Mykyta");
        inputStudent.setLastName("Zemlianyi");

        Student expectedStudent = inputStudent;
        expectedStudent.setStudentId(1);

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        keyHolder.getKeyList().add(Map.of("student_id", 1));

        when(mockJdbcTemplate.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
                .thenAnswer(invocation -> {
                    KeyHolder providedKeyHolder = invocation.getArgument(1);
                    providedKeyHolder.getKeyList().add(Map.of("student_id", 1));
                    return 1;
                });

        Student actualStudent = studentDbManager.addNewStudent(inputStudent);

        assertEquals(expectedStudent, actualStudent);

    }

    @Test
    void addNewStudent_shouldReturnNull_whenJdbcTemplateThrowsException() {
        doReturn(0).when(mockJdbcTemplate).update(any(PreparedStatementCreator.class), any(KeyHolder.class));
        Student actualStudent = studentDbManager.addNewStudent(student);
        assertNull(actualStudent);
    }

    @Test
    void assignStudentToGroup_shouldAssignStudent_whenInputCorrectStudent() {

        studentDbManager.assignStudentToGroup(student);

        verify(mockJdbcTemplate).update("UPDATE school_schema.students set group_id =? where student_id =?",
                student.getGroup(), student.getStudentId());
    }

    @SuppressWarnings("unchecked")
    @Test
    void assignStudentToCourses_shouldAssignStudentToCourseWhenInputCorrectStudentObject() {
        int studentId = 1;
        List<Integer> courseList = Arrays.asList(2, 4);

        student.setStudentId(studentId);
        student.setCourses(courseList);

        studentDbManager.assignStudentToCourses(student);

        verify(mockJdbcTemplate).batchUpdate(anyString(), anyList(), anyInt(),
                any(ParameterizedPreparedStatementSetter.class));
    }

    @Test
    void removeStudentFromCourse_shouldExecuteUpdate_whenInputIsCorrect() throws Exception {
        int studentId = 1;
        int courseId = 2;

        studentDbManager.removeStudentFromCourse(studentId, courseId);

        verify(mockJdbcTemplate).update(Constants.DELETE_STUDENT_FROM_COURSE, studentId, courseId);
    }

    @Test
    void findStudentsByCourseName_shouldReturnCorrectStudentList_whenCourseNameIsCorrect() throws Exception {
        String courseName = "Biology";

        int studentId = 1;
        String studentFirstName = "Mykyta";
        String studentLastName = "Zemlianyi";

        Student expectedStudent = new Student();
        expectedStudent.setStudentId(studentId);
        expectedStudent.setFirstName(studentFirstName);
        expectedStudent.setLastName(studentLastName);

        when(mockJdbcTemplate.query(Constants.FIND_STUDENTS_IN_COURSE, studentMapper, courseName))
                .thenReturn(Arrays.asList(expectedStudent));

        Student actualStudent = studentDbManager.findStudentsByCourseName(courseName).get(0);

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void deleteStudent_shouldExecuteUpdate_whenStudentIdIsCorrect() {
        int studentId = 10;
        studentDbManager.deleteStudent(studentId);

        verify(mockJdbcTemplate).update(Constants.DELETE_STUDENT, studentId);
    }

    @Test
    void findStudentsThatAreNotOnCourse_shouldReturnCorrectStudents_whenInputCorrectCourseId() throws Exception {
        int courseId = 5;
        int studentId = 10;
        String studentFirstName = "Mykyta";
        String studentLastName = "Zemlianyi";

        Student expectedStudent = new Student();
        expectedStudent.setStudentId(studentId);
        expectedStudent.setFirstName(studentFirstName);
        expectedStudent.setLastName(studentLastName);

        when(mockJdbcTemplate.query(Constants.FIND_STUDENTS_THAT_ARE_NOT_ON_COURSE, studentMapper, courseId))
                .thenReturn(Arrays.asList(expectedStudent));

        Student actualStudent = studentDbManager.findStudentsThatAreNotOnCourse(courseId).get(0);

        assertEquals(expectedStudent, actualStudent);
    }

}
