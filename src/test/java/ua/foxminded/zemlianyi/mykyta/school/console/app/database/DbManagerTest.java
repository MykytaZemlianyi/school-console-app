package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.sql.DataSource;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.eq;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.Constants;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@ExtendWith(MockitoExtension.class)
class DbManagerTest {

    List<String> queryList;
    DbManager dbManager;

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
    public void setUp() {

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
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);

        dbManager = new DbManager(mockDataSource);

        dbManager.executeSqlBatchStatements(queryList);

        for (String query : queryList) {
            verify(mockStatement).addBatch(query);
        }

        verify(mockStatement).executeBatch();
        verify(mockStatement).close();
        verify(mockConnection).close();

    }

    @Test
    void executeSqlBatchStatements_shouldThrowIllegalArgumentException_whenQueryListIsNull() {
        DbManager newSqlTableCreator = new DbManager(mockDataSource);
        assertThrows(IllegalArgumentException.class, () -> {
            newSqlTableCreator.executeSqlBatchStatements(null);
        });
    }

    @Test
    void executeSqlBatchStatements_shouldLogException_whenIncorrectDataSource() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);
        dbManager = new DbManager(mockDataSource);
        dbManager.executeSqlBatchStatements(queryList);
        verify(mockDataSource).getConnection();

    }

    @Test
    void executeSqlBatchStatements_shouldLogException_whenUnableToCloseConnection() throws SQLException {
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.createStatement()).thenReturn(mockStatement);

        doThrow(SQLException.class).when(mockStatement).close();
        dbManager = new DbManager(mockDataSource);
        dbManager.executeSqlBatchStatements(queryList);
        verify(mockStatement, times(1)).close();
    }

    @Test
    void executeSqlBatchStatements_shouldReturnImmidiately_whenQueryListIsEmpty() throws SQLException {
        dbManager = new DbManager(mockDataSource);
        List<String> emptyQueryList = new ArrayList<>();
        dbManager.executeSqlBatchStatements(emptyQueryList);

        verify(mockDataSource, times(0)).getConnection();
        verify(mockConnection, times(0)).createStatement();
        verify(mockStatement, times(0)).addBatch(anyString());
        verify(mockStatement, times(0)).executeBatch();
    }

    @Test
    void addNewGroup_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        dbManager = new DbManager(mockDataSource);
        assertThrows(IllegalArgumentException.class, () -> {
            dbManager.addNewGroup(null);
        });
    }

    @Test
    void addNewGroup_shouldUpdateGroup_whenGroupNameIsCorrect() throws SQLException {
        when(mockGroup.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        doReturn(mockPreparedStatement).when(mockConnection)
                .prepareStatement(eq("INSERT INTO school_schema.groups (group_name) VALUES (?);"), eq(1));
        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);
        dbManager = new DbManager(mockDataSource);

        dbManager.addNewGroup(mockGroup);

        verify(mockGroup, times(1)).verify();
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
        when(mockGroup.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        doReturn(mockPreparedStatement).when(mockConnection)
                .prepareStatement(eq("INSERT INTO school_schema.groups (group_name) VALUES (?);"), eq(1));
        when(mockPreparedStatement.getGeneratedKeys()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true);
        when(mockResultSet.getInt(1)).thenReturn(1);

        doThrow(SQLException.class).when(mockPreparedStatement).close();
        dbManager = new DbManager(mockDataSource);
        dbManager.addNewGroup(mockGroup);
        verify(mockPreparedStatement, times(1)).close();
    }

    @Test
    void addNewGroup_shouldSkipGroup_whenGroupNameIsIncorrect() throws SQLException {
        when(mockGroup.verify()).thenReturn(false);
        dbManager = new DbManager(mockDataSource);

        dbManager.addNewGroup(mockGroup);

        verify(mockGroup, times(1)).verify();
        verify(mockDataSource, times(0)).getConnection();
    }

    @Test
    void addNewGroup_shouldLogException_whenSQLExceptionThrown() throws SQLException {
        when(mockGroup.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);
        dbManager = new DbManager(mockDataSource);
        dbManager.addNewGroup(mockGroup);

        verify(mockConnection, times(0)).prepareStatement(anyString());
    }

    @Test
    void fillGroupTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsEmpty() {
        dbManager = new DbManager(mockDataSource);
        List<Group> emptyList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManager.fillGroupTableWithGeneratedData(emptyList);
        });
    }

    @Test
    void fillGroupTableWithGeneratedData_shouldThrowIllegalArgumentException_whenGroupListIsNull() {
        dbManager = new DbManager(mockDataSource);
        assertThrows(IllegalArgumentException.class, () -> {
            dbManager.fillGroupTableWithGeneratedData(null);
        });
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldThrowIllegalArgumentException_whenStudentListIsEmpty() {
        dbManager = new DbManager(mockDataSource);
        List<Student> emptyList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManager.fillStudentTableWithGeneratedData(emptyList);
        });
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldThrowIllegalArgumentException_whenStudentListIsNull() {
        dbManager = new DbManager(mockDataSource);
        assertThrows(IllegalArgumentException.class, () -> {
            dbManager.fillStudentTableWithGeneratedData(null);
        });
    }


    @Test
    void fillStudentTableWithGeneratedData_shouldSkipStudent_whenStudentNameIsIncorrect() throws SQLException {
        when(mockStudent.verify()).thenReturn(false);
        dbManager = new DbManager(mockDataSource);

        dbManager.fillStudentTableWithGeneratedData(Arrays.asList(mockStudent));

        verify(mockStudent, times(1)).verify();
        verify(mockPreparedStatement, times(0)).executeUpdate();
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldUpdateStudent_whenStudentNameIsCorrect() throws SQLException {
        when(mockStudent.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        dbManager = new DbManager(mockDataSource);

        dbManager.fillStudentTableWithGeneratedData(Arrays.asList(mockStudent));

        verify(mockStudent, times(1)).verify();
        verify(mockConnection, times(1)).prepareStatement(anyString());
        verify(mockPreparedStatement, times(1)).executeUpdate();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldLogException_whenGetConnectionThrowsSQLException()
            throws SQLException {
        when(mockStudent.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);
        dbManager = new DbManager(mockDataSource);
        dbManager.fillStudentTableWithGeneratedData(Arrays.asList(mockStudent));

        verify(mockConnection, times(0)).prepareStatement(anyString());
    }

    @Test
    void fillStudentTableWithGeneratedData_shouldLogException_whenUnableToCloseStatement() throws SQLException {
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockStudent.verify()).thenReturn(true);

        doThrow(SQLException.class).when(mockPreparedStatement).close();
        dbManager = new DbManager(mockDataSource);
        dbManager.fillStudentTableWithGeneratedData(Arrays.asList(mockStudent));
        verify(mockPreparedStatement, times(1)).close();
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldThrowIllegalArgumentException_whenCourseListIsNull() {
        dbManager = new DbManager(mockDataSource);
        assertThrows(IllegalArgumentException.class, () -> {
            dbManager.fillCourseTableWithGeneratedData(null);
        });
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldThrowIllegalArgumentException_whenCourseListIsEmpty() {
        dbManager = new DbManager(mockDataSource);
        List<Course> emptyList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dbManager.fillCourseTableWithGeneratedData(emptyList);
        });
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldSkipCourse_whenCourseNameIsIncorrect() throws SQLException {
        when(mockCourse.verify()).thenReturn(false);
        dbManager = new DbManager(mockDataSource);

        dbManager.fillCourseTableWithGeneratedData(Arrays.asList(mockCourse));

        verify(mockCourse, times(1)).verify();
        verify(mockPreparedStatement, times(0)).executeUpdate();
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldUpdateStudent_whenCourseNameIsCorrect() throws SQLException {
        when(mockCourse.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        dbManager = new DbManager(mockDataSource);

        dbManager.fillCourseTableWithGeneratedData(Arrays.asList(mockCourse));

        verify(mockCourse, times(1)).verify();
        verify(mockConnection, times(1)).prepareStatement(anyString());
        verify(mockPreparedStatement, times(1)).executeUpdate();
        verify(mockPreparedStatement, times(1)).close();
        verify(mockConnection, times(1)).close();
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldLogException_whenGetConnectionThrowsSQLException() throws SQLException {
        when(mockCourse.verify()).thenReturn(true);
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);
        dbManager = new DbManager(mockDataSource);
        dbManager.fillCourseTableWithGeneratedData(Arrays.asList(mockCourse));

        verify(mockConnection, times(0)).prepareStatement(anyString());
    }

    @Test
    void fillCourseTableWithGeneratedData_shouldLogException_whenUnableToCloseStatement() throws SQLException {
        when(mockDataSource.getConnection()).thenReturn(mockConnection);
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockCourse.verify()).thenReturn(true);

        doThrow(SQLException.class).when(mockPreparedStatement).close();
        dbManager = new DbManager(mockDataSource);
        dbManager.fillCourseTableWithGeneratedData(Arrays.asList(mockCourse));
        verify(mockPreparedStatement, times(1)).close();
    }

}
