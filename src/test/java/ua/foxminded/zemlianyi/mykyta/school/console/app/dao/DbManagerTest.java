package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    void executeSqlBatchStatements_shouldCatchSQlException_whenAddingToBatchThrowsException() throws SQLException {
        doThrow(SQLException.class).when(mockStatement).addBatch(anyString());
        dbManagerImpl.executeSqlBatchStatements(queryList);
        verify(mockDataSource, times(1)).getConnection();
        verify(mockConnection, times(1)).createStatement();
        verify(mockStatement, times(1)).addBatch(anyString());
        verify(mockStatement, times(0)).executeBatch();
    }

}
