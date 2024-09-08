package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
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
import org.postgresql.ds.PGSimpleDataSource;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class StudentDbManagerImplTest {
    StudentDbManagerImpl studentDbManager;

    DataSource mockDataSource;
    Connection mockConnection;
    Statement mockStatement;
    PreparedStatement mockPreparedStatement;
    ResultSet mockResultSet;

    Student student;

    PGSimpleDataSource dataSource;

    @BeforeEach
    void setUp() throws Exception {
        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockStatement = mock(Statement.class);
        mockResultSet = mock(ResultSet.class);

        studentDbManager = new StudentDbManagerImpl(mockDataSource);

        student = new Student();
        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");
        student.setStudentId(1);
        student.setGroupId(10);
        student.setCourseIdList(Arrays.asList(1, 2, 3));

        lenient().when(mockDataSource.getConnection()).thenReturn(mockConnection);
        lenient().doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString());
        lenient().doReturn(mockStatement).when(mockConnection).createStatement();

        dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/school");
        dataSource.setUser("postgres");
        dataSource.setPassword("1234");
    }

    @Test
    void fillStudentTableFromStudentList_shouldUpdadeStudentTable_whenStudentListValid() {
        Student student1 = new Student();
        student1.setFirstName("Petr");
        student1.setLastName("Petrovich");
        Student student2 = new Student();
        student2.setFirstName("Ivan");
        student2.setLastName("Ivanov");
        List<Student> groupList = Arrays.asList(student1, student2);

        StudentDbManagerImpl studentDbManagerSpy = spy(studentDbManager);

        doReturn(student1).when(studentDbManagerSpy).addNewStudent(student1);
        doReturn(student2).when(studentDbManagerSpy).addNewStudent(student2);

        studentDbManagerSpy.addMultipleStudents(groupList);

        verify(studentDbManagerSpy, times(1)).addNewStudent(student1);
        verify(studentDbManagerSpy, times(1)).addNewStudent(student2);
        verify(studentDbManagerSpy, times(2)).addNewStudent(any(Student.class));
    }

    @Test
    void fillStudentTableFromStudentList_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.addMultipleStudents(emptyStudentList);
        });
    }

    @Test
    void fillStudentTableFromStudentList_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            studentDbManager.addMultipleStudents(null);
        });
    }

    @Test
    void addNewStudent_shouldAddNewStudent_whenAddingNewStudent() {
        student.setCourseIdList(new ArrayList<>());

        studentDbManager = new StudentDbManagerImpl(dataSource);
        Student expectedStudent = studentDbManager.addNewStudent(student);

        Student actualStudent = findStudent(expectedStudent.getStudentId());

        assertEquals(expectedStudent, actualStudent);

        studentDbManager.deleteStudent(expectedStudent.getStudentId());
    }

    private Student findStudent(int studentId) {
        Student actualStudent = new Student();

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection
                        .prepareStatement("Select * From school_schema.students Where student_id = ?")) {
            preparedStatement.setInt(1, studentId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {

                if (resultSet.next()) {
                    actualStudent.setStudentId(resultSet.getInt("student_id"));
                    actualStudent.setFirstName(resultSet.getString("student_first_name"));
                    actualStudent.setLastName(resultSet.getString("student_last_name"));
                    actualStudent.setGroupId(resultSet.getInt("group_id"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return actualStudent;
    }

    @Test
    void addNewStudent_shouldUpdateStudent_whenStudentIsValid() throws SQLException {

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        studentDbManager.addNewStudent(student);

        verify(mockConnection, times(1)).prepareStatement(
                "INSERT INTO school_schema.students (student_first_name, student_last_name, group_id) VALUES (?,?,?)",
                1);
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

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());

        student.setGroupId(null);

        studentDbManager.addNewStudent(student);

        verify(mockPreparedStatement, times(1)).setNull(3, java.sql.Types.INTEGER);
    }

    @Test
    void addNewStudent_shouldLogException_whenUnableToCloseStatement() throws SQLException {
        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        doThrow(SQLException.class).when(mockPreparedStatement).close();
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());

        assertDoesNotThrow(() -> {
            studentDbManager.addNewStudent(student);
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
    void addNewStudent_shouldLogException_whenSQLExceptionThrown() throws SQLException {

        student.setFirstName("Mykyta");
        student.setLastName("Zemlianyi");

        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        assertDoesNotThrow(() -> {
            studentDbManager.addNewStudent(student);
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
    void UpdateStudentGroupRelationsInDB_shouldNotAssingStudents_whenStudentInvalid() throws SQLException {
        Student invalidStudent1 = new Student();
        Student invalidStudent2 = new Student();

        List<Student> studentList = Arrays.asList(invalidStudent1, invalidStudent2);

        StudentDbManagerImpl dbManagerSpy = spy(studentDbManager);

        dbManagerSpy.updateStudentGroupRelationsInDB(studentList);

        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void assignStudentToGroup_shouldAssignStudent_whenInputCorrectStudent() throws SQLException {

        studentDbManager.assignStudentToGroup(student);

        verify(mockPreparedStatement).setInt(1, student.getGroupId());
        verify(mockPreparedStatement).setInt(2, student.getStudentId());
        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    void assignStudentToGroup_shouldCatchError_whenConnectionException() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        assertDoesNotThrow(() -> {
            studentDbManager.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToGroup_shouldCatchError_whenCloseConnectionError() throws SQLException {

        doThrow(SQLException.class).when(mockConnection).close();
        assertDoesNotThrow(() -> {
            studentDbManager.assignStudentToGroup(student);
        });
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

    @Test
    void assignStudentToCourses_shouldAssignStudentToCourseWhenInputCorrectStudentObject() throws SQLException {
        int studentId = 1;
        List<Integer> courseList = Arrays.asList(2, 4);

        student.setStudentId(studentId);
        student.setCourseIdList(courseList);

        studentDbManager.assignStudentToCourses(student);

        verify(mockPreparedStatement, times(2)).setInt(1, studentId);
        verify(mockPreparedStatement).setInt(2, courseList.get(0));
        verify(mockPreparedStatement).setInt(2, courseList.get(1));

        verify(mockPreparedStatement).executeBatch();
    }

    @Test
    void assignStudentToCourses_shouldCatchSQLException_whenSQLExceptionOccures() throws SQLException {
        int studentId = 1;
        List<Integer> courseList = Arrays.asList(2, 4);

        student.setStudentId(studentId);
        student.setCourseIdList(courseList);

        doThrow(SQLException.class).when(mockDataSource).getConnection();

        assertDoesNotThrow(() -> {
            studentDbManager.assignStudentToCourses(student);
        });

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

        studentDbManager = spy(new StudentDbManagerImpl(mockDataSource));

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

        verify(mockPreparedStatement).setInt(1, studentId);
        verify(mockPreparedStatement).setInt(2, courseId);

        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    void removeStudentFromCourse_shouldCatchSQLException_whenSQLExceptionOccures() throws Exception {
        int studentId = 1;
        int courseId = 2;
        doThrow(SQLException.class).when(mockDataSource).getConnection();

        assertDoesNotThrow(() -> {
            studentDbManager.removeStudentFromCourse(studentId, courseId);
        });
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

        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true).thenReturn(false);
        when(mockResultSet.getInt("student_id")).thenReturn(studentId);
        when(mockResultSet.getString("student_first_name")).thenReturn(studentFirstName);
        when(mockResultSet.getString("student_last_name")).thenReturn(studentLastName);

        Student actualStudent = studentDbManager.findStudentsByCourseName(courseName).get(0);

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void findStudentsByCourseName_shouldCatchSQLException_whenSQLExceptionOccures() throws Exception {
        String courseName = "Biology";
        doThrow(SQLException.class).when(mockDataSource).getConnection();

        assertDoesNotThrow(() -> {
            studentDbManager.findStudentsByCourseName(courseName);
        });
    }

    @Test
    void deleteStudent_shouldDeleteStudent_whenStudentIdIsCorrect() {
        studentDbManager = new StudentDbManagerImpl(dataSource);
        Student expectedStudent = studentDbManager.addNewStudent(student);
        int studentId = expectedStudent.getStudentId();

        if (expectedStudent.equals(findStudent(studentId))) {

            studentDbManager.deleteStudent(studentId);

            Student emptyStudentNotFound = new Student();
            Student actualStudent = findStudent(studentId);

            assertEquals(emptyStudentNotFound, actualStudent);
        }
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

        verify(mockPreparedStatement).setInt(1, studentId);
        verify(mockPreparedStatement).executeUpdate();
    }

    @Test
    void deleteStudent_shouldCatchSQLException_whenSQLExceptionOccures() throws SQLException {
        int studentId = 10;

        doThrow(SQLException.class).when(mockDataSource).getConnection();

        assertDoesNotThrow(() -> {
            studentDbManager.deleteStudent(studentId);
        });

        verify(mockConnection, never()).prepareStatement(anyString());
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

        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true).thenReturn(false);
        when(mockResultSet.getInt("student_id")).thenReturn(studentId);
        when(mockResultSet.getString("student_first_name")).thenReturn(studentFirstName);
        when(mockResultSet.getString("student_last_name")).thenReturn(studentLastName);

        Student actualStudent = studentDbManager.findStudentsThatAreNotOnCourse(courseId).get(0);

        assertEquals(expectedStudent, actualStudent);
    }

    @Test
    void findStudentsThatAreNotOnCourse_shouldCatchSQLException_whenSQLExceptionOccures() throws SQLException {
        int courseId = 10;

        doThrow(SQLException.class).when(mockDataSource).getConnection();

        assertDoesNotThrow(() -> {
            studentDbManager.findStudentsThatAreNotOnCourse(courseId);
        });

    }

}
