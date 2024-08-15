package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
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
    void fillGroupTableFromList_shouldUpdadeGroupTable_whenGroupListValid() {
        Group group1 = mock(Group.class);
        Group group2 = mock(Group.class);

        List<Group> groupList = Arrays.asList(group1, group2);

        DbManagerImpl dbManagerSpy = spy(dbManagerImpl);
        when(dbManagerSpy.addNewGroup(any(Group.class))).thenReturn(group1, group2);

        dbManagerSpy.fillGroupTableFromList(groupList);

        verify(dbManagerSpy, times(1)).addNewGroup(group1);
        verify(dbManagerSpy, times(1)).addNewGroup(group2);
        verify(dbManagerSpy, times(2)).addNewGroup(any(Group.class));
    }

    @Test
    void fillGroupTableFromList_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Group> emptyGroupList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillGroupTableFromList(emptyGroupList);
        });
    }

    @Test
    void fillGroupTableFromList_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillGroupTableFromList(null);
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
    void fillCourseTableFromCourseList_shouldUpdadeStudentTable_whenStudentListValid() {
        Course course1 = mock(Course.class);
        Course course2 = mock(Course.class);

        List<Course> groupList = Arrays.asList(course1, course2);

        DbManagerImpl dbManagerSpy = spy(dbManagerImpl);

        when(dbManagerSpy.addNewCourse(any(Course.class))).thenReturn(course1, course2);

        dbManagerSpy.fillCourseTableFromCourseList(groupList);

        verify(dbManagerSpy, times(1)).addNewCourse(course1);
        verify(dbManagerSpy, times(1)).addNewCourse(course2);
        verify(dbManagerSpy, times(2)).addNewCourse(any(Course.class));
    }

    @Test
    void fillCourseTableFromCourseList_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        List<Course> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillCourseTableFromCourseList(emptyStudentList);
        });
    }

    @Test
    void fillCourseTableFromCourseList_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.fillCourseTableFromCourseList(null);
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

}
