package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.Assert.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.eq;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.jdbc.support.GeneratedKeyHolder;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.StudentMapper;

class StudentDbManagerImplTest {
    StudentDbManagerImpl studentDbManager;

    Student student;

    @Mock
    GeneratedKeyHolder mockKeyHolder = mock(GeneratedKeyHolder.class);

    @Mock
    private JdbcTemplate mockJdbcTemplate = mock(JdbcTemplate.class);

    @BeforeEach
    void setUp() {

        studentDbManager = new StudentDbManagerImpl(mockJdbcTemplate);

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);
        student.setGroupId(10);
        student.setCourseIdList(Arrays.asList(1, 2, 3));

    }

    @Test
    void addMultipleStudents_shouldUpdateStudentTable_whenStudentListValid() {
        Student student1 = new Student();
        student1.setFirstName("Petr");
        student1.setLastName("Petrovich");
        student.setGroupId(1);
        Student student2 = new Student();
        student2.setFirstName("Ivan");
        student2.setLastName("Ivanov");
        student2.setGroupId(2);

        List<Student> studentList = Arrays.asList(student1, student2);

        StudentDbManagerImpl studentDbManagerSpy = spy(studentDbManager);

        doReturn(student1).when(studentDbManagerSpy).addNewStudent(student1);
        doReturn(student2).when(studentDbManagerSpy).addNewStudent(student2);

        List<Student> result = studentDbManagerSpy.addMultipleStudents(studentList);

        verify(studentDbManagerSpy, times(1)).addNewStudent(student1);
        verify(studentDbManagerSpy, times(1)).addNewStudent(student2);
        assertEquals(2, result.size());
        assertEquals(student1, result.get(0));
        assertEquals(student2, result.get(1));
    }

    @Test
    void addMultipleStudents_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.addMultipleStudents(emptyStudentList);
        });
    }

    @Test
    void addMultipleStudents_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.addMultipleStudents(null);
        });
    }

    @Test
    void addNewStudent_shouldThrowIllegalArgumentException_whenStudentIsInvalid() {
        Student invalidStudent = new Student();
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.addNewStudent(invalidStudent);
        });
    }

    @Test
    void addNewStudent_shouldThrowIllegalArgumentException_whenStudentObjectNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.addNewStudent(null);
        });
    }

    @Test
    void UpdateStudentGroupRelationsInDB_shouldAssingStudents_whenStudentValid() {
        Student student1 = new Student();
        student1.setStudentId(1);
        student1.setGroupId(10);
        Student student2 = new Student();
        student2.setStudentId(2);
        student2.setGroupId(9);

        List<Student> studentList = Arrays.asList(student1, student2);

        StudentDbManagerImpl dbManagerSpy = spy(studentDbManager);

        dbManagerSpy.updateStudentGroupRelationsInDB(studentList);

        verify(dbManagerSpy, times(1)).assignStudentToGroup(student1);
        verify(dbManagerSpy, times(1)).assignStudentToGroup(student2);
    }

    @Test
    void updateStudentGroupRelationsInDB_shouldNotAssingStudents_whenStudentInvalid() {
        Student invalidStudent1 = new Student();
        Student invalidStudent2 = new Student();

        List<Student> studentList = Arrays.asList(invalidStudent1, invalidStudent2);

        StudentDbManagerImpl dbManagerSpy = spy(studentDbManager);

        dbManagerSpy.updateStudentGroupRelationsInDB(studentList);
        verify(mockJdbcTemplate, never()).update(any(PreparedStatementCreator.class), any(GeneratedKeyHolder.class));

    }

    @Test
    void assignStudentToGroup_shouldAssignStudent_whenInputCorrectStudent() throws SQLException {

        studentDbManager.assignStudentToGroup(student);

        verify(mockJdbcTemplate).update("UPDATE school_schema.students set group_id =? where student_id =?",
                student.getGroupId(), student.getStudentId());
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIsNull() {

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToGroup(null);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        Student mockStudent = mock();
        when(mockStudent.getStudentId()).thenReturn(null);

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToGroup(mockStudent);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenGroupIdIsNull() {
        student.setGroupId(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToGroup(student);
        });
    }

    @SuppressWarnings("unchecked")
    @Test
    void assignStudentToCourses_shouldAssignStudentToCourseWhenInputCorrectStudentObject() throws SQLException {
        int studentId = 1;
        List<Integer> courseList = Arrays.asList(2, 4);

        student.setStudentId(studentId);
        student.setCourseIdList(courseList);

        studentDbManager.assignStudentToCourses(student);

        verify(mockJdbcTemplate).batchUpdate(anyString(), anyList(), anyInt(),
                any(ParameterizedPreparedStatementSetter.class));
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        Student mockStudent = mock();
        when(mockStudent.getStudentId()).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToCourses(mockStudent);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToCourses(null);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIdListIsNull() {
        student.setCourseIdList(null);

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToCourses(student);
        });
    }

    @Test
    void assignStudentToCourse_shouldThrowIllegalArgumentException_whenStudentIdListIsEmpty() {
        List<Integer> emptyCourseIdList = new ArrayList<>();
        student.setCourseIdList(emptyCourseIdList);

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToCourses(student);
        });
    }

    @Test
    void updateStudentCourseRelationsInDB_shouldUpdateAllList_whenInputListIsCorrect() {
        Student student1 = spy(new Student());
        Student student2 = spy(new Student());
        Student student3 = spy(new Student());

        studentDbManager = spy(studentDbManager);

        doNothing().when(studentDbManager).assignStudentToCourses(any());

        List<Student> studentList = Arrays.asList(student1, student2, student3);

        studentDbManager.updateStudentCourseRelationsInDB(studentList);

        verify(studentDbManager).assignStudentToCourses(student1);
        verify(studentDbManager).assignStudentToCourses(student2);
        verify(studentDbManager).assignStudentToCourses(student3);
    }

    @Test
    void removeStudentFromCourse_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        int courseId = 10;
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.removeStudentFromCourse(null, courseId);
        });
    }

    @Test
    void removeStudentFromCourse_shouldThrowIllegalArgumentException_whenCourseIdIsNull() {
        int studentId = 10;
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.removeStudentFromCourse(studentId, null);
        });
    }

    @Test
    void removeStudentFromCourse_shouldExecuteUpdate_whenInputIsCorrect() throws Exception {
        int studentId = 1;
        int courseId = 2;

        studentDbManager.removeStudentFromCourse(studentId, courseId);

        verify(mockJdbcTemplate).update(anyString(), anyInt(), anyInt());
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

        when(mockJdbcTemplate.query(anyString(), any(StudentMapper.class), anyString()))
                .thenReturn(Arrays.asList(expectedStudent));

        Student actualStudent = studentDbManager.findStudentsByCourseName(courseName).get(0);

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void deleteStudent_shouldThrowIllegalArgumentException_whenStudentIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.deleteStudent(null);
        });
    }

    @Test
    void deleteStudent_shouldExecuteUpdate_whenStudentIdIsCorrect() throws SQLException {
        int studentId = 10;
        studentDbManager.deleteStudent(studentId);

        verify(mockJdbcTemplate).update(anyString(), anyInt());
    }

    @Test
    void findStudentsThatAreNotOnCourse_shouldThrowIllegalArgumentException_whenCourseIdIsNull() {

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.findStudentsThatAreNotOnCourse(null);
        });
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

        when(mockJdbcTemplate.query(anyString(), any(StudentMapper.class), anyInt()))
                .thenReturn(Arrays.asList(expectedStudent));

        Student actualStudent = studentDbManager.findStudentsThatAreNotOnCourse(courseId).get(0);

        assertEquals(expectedStudent, actualStudent);
    }

}
