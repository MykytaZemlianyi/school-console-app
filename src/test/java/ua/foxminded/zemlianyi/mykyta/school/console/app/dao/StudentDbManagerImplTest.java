package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class StudentDbManagerImplTest {
    StudentDbManagerImpl studentDbManager;
    @Mock
    DataSource mockDataSource;
    @Mock
    Connection mockConnection;
    @Mock
    Statement mockStatement;

    @Mock
    PreparedStatement mockPreparedStatement;

    @Mock
    ResultSet mockResultSet;

    @Mock
    Student mockStudent;

    @BeforeEach
    void setUp() throws Exception {
        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockStatement = mock(Statement.class);
        mockResultSet = mock(ResultSet.class);

        mockStudent = mock(Student.class);

        studentDbManager = new StudentDbManagerImpl(mockDataSource);

        lenient().when(mockDataSource.getConnection()).thenReturn(mockConnection);
        lenient().doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString());
        lenient().doReturn(mockStatement).when(mockConnection).createStatement();

    }

    @Test
    void fillStudentTableFromStudentList_shouldUpdadeStudentTable_whenStudentListValid() {
        Student student1 = mock(Student.class);
        Student student2 = mock(Student.class);

        List<Student> groupList = Arrays.asList(student1, student2);

        StudentDbManagerImpl dbManagerSpy = spy(studentDbManager);

        when(dbManagerSpy.addNewStudent(any(Student.class))).thenReturn(student1, student2);

        dbManagerSpy.fillStudentTableFromStudentList(groupList);

        verify(dbManagerSpy, times(1)).addNewStudent(student1);
        verify(dbManagerSpy, times(1)).addNewStudent(student2);
        verify(dbManagerSpy, times(2)).addNewStudent(any(Student.class));
    }

    @Test
    void fillStudentTableFromStudentList_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.fillStudentTableFromStudentList(emptyStudentList);
        });
    }

    @Test
    void fillStudentTableFromStudentList_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.fillStudentTableFromStudentList(null);
        });
    }

    @Test
    void addNewStudent_shouldUpdateStudent_whenStudentIsValid() throws SQLException {
        when(mockStudent.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        studentDbManager.addNewStudent(mockStudent);

        verify(mockStudent, times(1)).verify();
        verify(mockConnection, times(1)).prepareStatement(eq(
                "INSERT INTO school_schema.students (student_first_name, student_last_name, group_id) VALUES (?,?,?)"),
                eq(1));
        verify(mockPreparedStatement, times(1)).executeUpdate();
        verify(mockPreparedStatement, times(1)).getGeneratedKeys();
        verify(mockResultSet, times(1)).next();
        verify(mockResultSet, times(1)).getInt(1);
        verify(mockResultSet, times(1)).close();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();
    }

    @Test
    void addNewStudent_shouldSetNull_whenGroupIdIsNull() throws SQLException {
        when(mockStudent.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        when(mockStudent.getGroupId()).thenReturn(null);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        studentDbManager.addNewStudent(mockStudent);

        verify(mockStudent, times(1)).getGroupId();
        verify(mockPreparedStatement, times(1)).setNull(3, java.sql.Types.INTEGER);
    }

    @Test
    void addNewStudent_shouldLogException_whenUnableToCloseStatement() throws SQLException {
        when(mockStudent.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        doThrow(SQLException.class).when(mockPreparedStatement).close();
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        studentDbManager.addNewStudent(mockStudent);
        verify(mockPreparedStatement, times(1)).close();
    }

    @Test
    void addNewStudent_shouldSkipStudent_whenStudentIsInvalid() throws SQLException {
        when(mockStudent.verify()).thenReturn(false);

        studentDbManager.addNewStudent(mockStudent);

        verify(mockStudent, times(1)).verify();
        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewStudent_shouldSkipStudent_whenStudentObjectNull() throws SQLException {
        mockStudent = null;

        studentDbManager.addNewStudent(mockStudent);

        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewStudent_shouldLogException_whenSQLExceptionThrown() throws SQLException {
        when(mockStudent.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        studentDbManager.addNewStudent(mockStudent);

        verify(mockConnection, never()).prepareStatement(anyString());
    }

    @Test
    void UpdateStudentGroupRelationsInDB_shouldAssingStudents_whenStudentValid() {
        Student student1 = mock(Student.class);
        Student student2 = mock(Student.class);

        when(student1.verify()).thenReturn(true);
        when(student2.verify()).thenReturn(true);
        List<Student> studentList = Arrays.asList(student1, student2);

        StudentDbManagerImpl dbManagerSpy = spy(studentDbManager);
        doNothing().when(dbManagerSpy).assignStudentToGroup(any(Student.class));

        dbManagerSpy.updateStudentGroupRelationsInDB(studentList);

        verify(dbManagerSpy, times(1)).assignStudentToGroup(student1);
        verify(dbManagerSpy, times(1)).assignStudentToGroup(student2);
    }

    @Test
    void UpdateStudentGroupRelationsInDB_shouldNotAssingStudents_whenStudentInvalid() {
        Student student1 = mock(Student.class);
        Student student2 = mock(Student.class);

        when(student1.verify()).thenReturn(false);
        when(student2.verify()).thenReturn(false);
        List<Student> studentList = Arrays.asList(student1, student2);

        StudentDbManagerImpl dbManagerSpy = spy(studentDbManager);

        dbManagerSpy.updateStudentGroupRelationsInDB(studentList);

        verify(dbManagerSpy, never()).assignStudentToGroup(student1);
        verify(dbManagerSpy, never()).assignStudentToGroup(student2);
    }

    @Test
    void assignStudentToGroup_shouldAssignStudent_whenInputCorrectStudent() throws SQLException {

        Student student = spy(new Student());
        student.setStudentId(1);
        student.setGroupId(10);

        studentDbManager.assignStudentToGroup(student);

        verify(mockPreparedStatement).setInt(1, student.getGroupId());
        verify(mockPreparedStatement).setInt(2, student.getStudentId());
        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    void assignStudentToGroup_shouldCatchError_whenConnectionException() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        Student student = spy(new Student());
        student.setStudentId(1);
        student.setGroupId(10);

        studentDbManager.assignStudentToGroup(student);
        verify(mockConnection, never()).prepareStatement(anyString());
    }

    @Test
    void assignStudentToGroup_shouldCatchError_whenCloseConnectionError() throws SQLException {

        doThrow(SQLException.class).when(mockConnection).close();

        Student student = spy(new Student());
        student.setStudentId(1);
        student.setGroupId(10);

        studentDbManager.assignStudentToGroup(student);
        verify(mockConnection).close();
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIsNull() throws SQLException {

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToGroup(null);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIdIsNull() throws SQLException {

        Student student = new Student();
        student.setGroupId(10);

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenGroupIdIsNull() throws SQLException {

        Student student = new Student();
        student.setStudentId(1);

        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToCourses_shouldAssignStudentToCourseWhenInputCorrectStudentObject() throws SQLException {
        int studentId = 1;
        List<Integer> courseList = Arrays.asList(2, 4);
        Student student = new Student();
        student.setStudentId(studentId);
        student.setCourseIdList(courseList);

        studentDbManager.assignStudentToCourses(student);

        verify(mockPreparedStatement, times(2)).setInt(1, studentId);
        verify(mockPreparedStatement).setInt(2, courseList.get(0));
        verify(mockPreparedStatement).setInt(2, courseList.get(1));

        verify(mockPreparedStatement, times(2)).executeUpdate();
    }

    @Test
    void assignStudentToCourses_shouldCatchSQLException_whenSQLExceptionOccures() throws SQLException {
        int studentId = 1;
        List<Integer> courseList = Arrays.asList(2, 4);
        Student student = new Student();
        student.setStudentId(studentId);
        student.setCourseIdList(courseList);

        doThrow(SQLException.class).when(mockDataSource).getConnection();

        studentDbManager.assignStudentToCourses(student);

        verify(mockConnection, never()).prepareStatement(anyString());

    }

    @Test
    void updateStudentCourseRelationsInDB_shouldUpdateAllList_whenInputListIsCorrect() throws Exception {
        Student student1 = spy(new Student());
        Student student2 = spy(new Student());
        Student student3 = spy(new Student());

        studentDbManager = spy(new StudentDbManagerImpl(mockDataSource));

        doNothing().when(studentDbManager).assignStudentToCourses(any());

        List<Student> studentList = Arrays.asList(student1, student2, student3);

        studentDbManager.updateStudentCourseRelationsInDB(studentList);

        verify(studentDbManager).assignStudentToCourses(student1);
        verify(studentDbManager).assignStudentToCourses(student2);
        verify(studentDbManager).assignStudentToCourses(student3);
    }
}
