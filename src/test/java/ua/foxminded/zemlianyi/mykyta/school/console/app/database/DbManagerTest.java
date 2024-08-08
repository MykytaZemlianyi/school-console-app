package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManagerImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

@ExtendWith(MockitoExtension.class)
class DbManagerTest {

    List<String> queryList;
    DbManagerImpl dbManagerImpl;

    @Mock
    DataSource mockDataSource;
    @Mock
    Connection mockConnection;
    @Mock
    Statement mockStatement;

    @Mock
    PreparedStatement mockPreparedStatement;

    @Mock
    Group mockGroup;

    @Mock
    Student mockStudent;

    @Mock
    Course mockCourse;

    @Mock
    ResultSet mockResultSet;

    @BeforeEach
    public void setUp() throws SQLException {

        mockDataSource = mock(DataSource.class);
        mockConnection = mock(Connection.class);
        mockPreparedStatement = mock(PreparedStatement.class);
        mockStatement = mock(Statement.class);

        dbManagerImpl = new DbManagerImpl(mockDataSource);

        lenient().when(mockDataSource.getConnection()).thenReturn(mockConnection);
        lenient().doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString());
        lenient().doReturn(mockStatement).when(mockConnection).createStatement();

        queryList = new ArrayList<>();
        queryList.add("CREATE SCHEMA IF NOT EXISTS school_schema;");
        queryList.add("DROP TABLE IF EXISTS school_schema.students;");
        queryList.add("DROP TABLE IF EXISTS school_schema.groups;");
        queryList.add("DROP TABLE IF EXISTS school_schema.courses;");

        queryList.add("""
                CREATE TABLE school_schema.groups (
                    group_id INTEGER PRIMARY KEY,
                    group_name VARCHAR(5) NOT NULL
                );
                """);

        queryList.add("""
                CREATE TABLE school_schema.students (
                    student_id INTEGER PRIMARY KEY,
                    group_id INTEGER NOT NULL,
                    first_name VARCHAR(25) NOT NULL,
                    last_name VARCHAR(25) NOT NULL,
                    FOREIGN KEY (group_id) REFERENCES school_schema.groups(group_id)
                );
                """);

        queryList.add("""
                CREATE TABLE school_schema.courses (
                    course_id INTEGER PRIMARY KEY,
                    course_name VARCHAR(50) NOT NULL,
                    course_description TEXT
                );
                """);

    }

    @Test
    void executeSqlStatement_shouldCreateTables_whenInputCorrectQueryList() throws SQLException {

        dbManagerImpl.executeSqlBatchStatements(queryList);

        for (String query : queryList) {
            verify(mockStatement).addBatch(query);
        }

        verify(mockStatement).executeBatch();
        verify(mockStatement).close();
        verify(mockConnection).close();

    }

    @Test
    void executeSqlBatchStatements_shouldThrowIllegalArgumentException_whenQueryListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.executeSqlBatchStatements(null);
        });
    }

    @Test
    void executeSqlBatchStatements_shouldLogException_whenIncorrectDataSource() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        dbManagerImpl.executeSqlBatchStatements(queryList);
        verify(mockDataSource).getConnection();

    }

    @Test
    void executeSqlBatchStatements_shouldLogException_whenUnableToCloseConnection() throws SQLException {
        doThrow(SQLException.class).when(mockStatement).close();

        dbManagerImpl.executeSqlBatchStatements(queryList);
        verify(mockStatement, times(1)).close();
    }

    @Test
    void executeSqlBatchStatements_shouldReturnImmidiately_whenQueryListIsEmpty() throws SQLException {

        List<String> emptyQueryList = new ArrayList<>();
        dbManagerImpl.executeSqlBatchStatements(emptyQueryList);

        verify(mockDataSource, times(0)).getConnection();
        verify(mockConnection, times(0)).createStatement();
        verify(mockStatement, times(0)).addBatch(anyString());
        verify(mockStatement, times(0)).executeBatch();
    }

    @Test
    void fillGroupTableWithGeneratedData_shouldUpdadeGroupTable_whenGroupListValid() {
        Group group1 = mock(Group.class);
        Group group2 = mock(Group.class);

        List<Group> groupList = Arrays.asList(group1, group2);

        DbManagerImpl dbManagerSpy = spy(dbManagerImpl);
        doNothing().when(dbManagerSpy).addNewGroup(any(Group.class));

        dbManagerSpy.fillGroupTableWithGeneratedData(groupList);

        verify(dbManagerSpy, times(1)).addNewGroup(group1);
        verify(dbManagerSpy, times(1)).addNewGroup(group2);
        verify(dbManagerSpy, times(2)).addNewGroup(any(Group.class));
    }

    @Test
    void fillGroupTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Group> emptyGroupList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillGroupTableWithGeneratedData(emptyGroupList);
        });
    }

    @Test
    void fillGroupTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillGroupTableWithGeneratedData(null);
        });
    }

    @Test
    void addNewGroup_shouldUpdateGroup_whenGroupNameIsCorrect() throws SQLException {
        when(mockGroup.verifyName()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        dbManagerImpl.addNewGroup(mockGroup);

        verify(mockGroup, times(1)).verifyName();
        verify(mockConnection, times(1))
                .prepareStatement(eq("INSERT INTO school_schema.groups (group_name) VALUES (?);"), eq(1));
        verify(mockPreparedStatement, times(1)).executeUpdate();
        verify(mockPreparedStatement, times(1)).getGeneratedKeys();
        verify(mockResultSet, times(1)).next();
        verify(mockResultSet, times(1)).getInt(1);
        verify(mockResultSet, times(1)).close();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();
    }

    @Test
    void addNewGroup_shouldLogException_whenUnableToCloseStatement() throws SQLException {

        when(mockGroup.verifyName()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        doThrow(SQLException.class).when(mockPreparedStatement).close();

        dbManagerImpl.addNewGroup(mockGroup);
        verify(mockPreparedStatement, times(1)).close();
    }

    @Test
    void addNewGroup_shouldSkipGroup_whenGroupNameIsIncorrect() throws SQLException {
        when(mockGroup.verifyName()).thenReturn(false);

        dbManagerImpl.addNewGroup(mockGroup);

        verify(mockGroup, times(1)).verifyName();
        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewGroup_shouldSkipGroup_whenGroupObjectNull() throws SQLException {
        mockGroup = null;

        dbManagerImpl.addNewGroup(mockGroup);

        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewGroup_shouldLogException_whenSQLExceptionThrown() throws SQLException {
        when(mockGroup.verifyName()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        dbManagerImpl.addNewGroup(mockGroup);

        verify(mockConnection, never()).prepareStatement(anyString());
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldUpdadeStudentTable_whenStudentListValid() {
        Student student1 = mock(Student.class);
        Student student2 = mock(Student.class);

        List<Student> groupList = Arrays.asList(student1, student2);

        DbManagerImpl dbManagerSpy = spy(dbManagerImpl);
        doNothing().when(dbManagerSpy).addNewStudent(any(Student.class));

        dbManagerSpy.fillStudentTableWithGeneratedData(groupList);

        verify(dbManagerSpy, times(1)).addNewStudent(student1);
        verify(dbManagerSpy, times(1)).addNewStudent(student2);
        verify(dbManagerSpy, times(2)).addNewStudent(any(Student.class));
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillStudentTableWithGeneratedData(emptyStudentList);
        });
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillStudentTableWithGeneratedData(null);
        });
    }

    @Test
    void addNewStudent_shouldUpdateStudent_whenStudentIsValid() throws SQLException {
        when(mockStudent.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        dbManagerImpl.addNewStudent(mockStudent);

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
        dbManagerImpl.addNewStudent(mockStudent);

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
        dbManagerImpl.addNewStudent(mockStudent);
        verify(mockPreparedStatement, times(1)).close();
    }

    @Test
    void addNewStudent_shouldSkipStudent_whenStudentIsInvalid() throws SQLException {
        when(mockStudent.verify()).thenReturn(false);

        dbManagerImpl.addNewStudent(mockStudent);

        verify(mockStudent, times(1)).verify();
        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewStudent_shouldSkipStudent_whenStudentObjectNull() throws SQLException {
        mockStudent = null;

        dbManagerImpl.addNewStudent(mockStudent);

        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewStudent_shouldLogException_whenSQLExceptionThrown() throws SQLException {
        when(mockStudent.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        dbManagerImpl.addNewStudent(mockStudent);

        verify(mockConnection, never()).prepareStatement(anyString());
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldUpdadeStudentTable_whenStudentListValid() {
        Course course1 = mock(Course.class);
        Course course2 = mock(Course.class);

        List<Course> groupList = Arrays.asList(course1, course2);

        DbManagerImpl dbManagerSpy = spy(dbManagerImpl);
        doNothing().when(dbManagerSpy).addNewCourse(any(Course.class));

        dbManagerSpy.fillCourseTableWithGeneratedData(groupList);

        verify(dbManagerSpy, times(1)).addNewCourse(course1);
        verify(dbManagerSpy, times(1)).addNewCourse(course2);
        verify(dbManagerSpy, times(2)).addNewCourse(any(Course.class));
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Course> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillCourseTableWithGeneratedData(emptyStudentList);
        });
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillCourseTableWithGeneratedData(null);
        });
    }

    @Test
    void addNewCourse_shouldUpdateCourse_whenCourseIsValid() throws SQLException {
        when(mockCourse.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        dbManagerImpl.addNewCourse(mockCourse);

        verify(mockCourse, times(1)).verify();
        verify(mockConnection, times(1)).prepareStatement(
                eq("INSERT INTO school_schema.courses (course_name, course_description) VALUES (?,?)"), eq(1));
        verify(mockPreparedStatement, times(1)).executeUpdate();
        verify(mockPreparedStatement, times(1)).getGeneratedKeys();
        verify(mockResultSet, times(1)).next();
        verify(mockResultSet, times(1)).getInt(1);
        verify(mockResultSet, times(1)).close();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();
    }

    @Test
    void addNewCourse_shouldLogException_whenUnableToCloseStatement() throws SQLException {
        when(mockCourse.verify()).thenReturn(true);

        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        doThrow(SQLException.class).when(mockPreparedStatement).close();
        doReturn(mockPreparedStatement).when(mockConnection).prepareStatement(anyString(), anyInt());
        dbManagerImpl.addNewCourse(mockCourse);
        verify(mockPreparedStatement, times(1)).close();
    }

    @Test
    void addNewCourse_shouldSkipCourse_whenCourseIsInvalid() throws SQLException {

        dbManagerImpl.addNewCourse(mockCourse);

        verify(mockCourse, times(1)).verify();
        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewCourse_shouldSkipCourse_whenCourseObjectNull() throws SQLException {
        mockCourse = null;

        dbManagerImpl.addNewCourse(mockCourse);

        verify(mockDataSource, never()).getConnection();
    }

    @Test
    void addNewCourse_shouldLogException_whenSQLExceptionThrown() throws SQLException {
        when(mockCourse.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);

        dbManagerImpl.addNewCourse(mockCourse);

        verify(mockConnection, never()).prepareStatement(anyString());
    }

    @Test
    void UpdateStudentGroupRelationsInDB_shouldAssingStudents_whenStudentValid() {
        Student student1 = mock(Student.class);
        Student student2 = mock(Student.class);

        when(student1.verify()).thenReturn(true);
        when(student2.verify()).thenReturn(true);
        List<Student> studentList = Arrays.asList(student1, student2);

        DbManagerImpl dbManagerSpy = spy(dbManagerImpl);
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

        DbManagerImpl dbManagerSpy = spy(dbManagerImpl);

        dbManagerSpy.updateStudentGroupRelationsInDB(studentList);

        verify(dbManagerSpy, never()).assignStudentToGroup(student1);
        verify(dbManagerSpy, never()).assignStudentToGroup(student2);
    }

    @Test
    void assignStudentToGroup_shouldAssignStudent_whenInputCorrectStudent() throws SQLException {

        Student student = spy(new Student());
        student.setStudentId(1);
        student.setGroupId(10);

        dbManagerImpl.assignStudentToGroup(student);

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

        dbManagerImpl.assignStudentToGroup(student);
        verify(mockConnection, never()).prepareStatement(anyString());
    }

    @Test
    void assignStudentToGroup_shouldCatchError_whenCloseConnectionError() throws SQLException {

        doThrow(SQLException.class).when(mockConnection).close();

        Student student = spy(new Student());
        student.setStudentId(1);
        student.setGroupId(10);

        dbManagerImpl.assignStudentToGroup(student);
        verify(mockConnection).close();
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIsNull() throws SQLException {

        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.assignStudentToGroup(null);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenStudentIdIsNull() throws SQLException {

        Student student = new Student();
        student.setGroupId(10);

        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.assignStudentToGroup(student);
        });
    }

    @Test
    void assignStudentToGroup_shouldThrowIllegalArgumentException_whenGroupIdIsNull() throws SQLException {

        Student student = new Student();
        student.setStudentId(1);

        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.assignStudentToGroup(student);
        });
    }

}
