package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import org.mockito.junit.jupiter.MockitoExtension;
import org.postgresql.ds.PGSimpleDataSource;

@ExtendWith(MockitoExtension.class)
class DbManagerTest {

    List<String> queryList;
    DbManagerImpl dbManagerImpl;

    DataSource mockDataSource;
    Connection mockConnection;
    Statement mockStatement;
    PreparedStatement mockPreparedStatement;
    ResultSet mockResultSet;

    PGSimpleDataSource dataSource;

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
        queryList.add("DROP TABLE IF EXISTS school_schema.students CASCADE;");
        queryList.add("DROP TABLE IF EXISTS school_schema.groups CASCADE;");
        queryList.add("DROP TABLE IF EXISTS school_schema.courses CASCADE;");
        queryList.add("DROP TABLE IF EXISTS school_schema.student_courses CASCADE;");

        queryList.add("""
                CREATE TABLE school_schema.students (
                student_id SERIAL PRIMARY KEY,
                group_id INTEGER,
                student_first_name VARCHAR(25) NOT NULL,
                student_last_name VARCHAR(25) NOT NULL
                );
                  """);

        queryList.add("""
                CREATE TABLE school_schema.groups (
                group_id SERIAL PRIMARY KEY,
                group_name VARCHAR(5) NOT NULL
                );
                """);

        queryList.add("""
                 CREATE TABLE school_schema.courses (
                 course_id SERIAL PRIMARY KEY,
                 course_name VARCHAR(50) NOT NULL,
                 course_description TEXT
                 );
                """);

        queryList.add("""
                    CREATE TABLE school_schema.student_courses (
                    student_id INT,
                    course_id INT,
                    PRIMARY KEY (student_id, course_id),
                    FOREIGN KEY (student_id) REFERENCES school_schema.students(student_id)ON DELETE CASCADE,
                    FOREIGN KEY (course_id) REFERENCES school_schema.courses(course_id)ON DELETE CASCADE
                );
                """);
        queryList.add("""
                ALTER TABLE school_schema.students
                ADD CONSTRAINT fk_group
                FOREIGN KEY(group_id) REFERENCES school_schema.groups(group_id);
                """);

        dataSource = new PGSimpleDataSource();
        dataSource.setURL("jdbc:postgresql://localhost:5432/school");
        dataSource.setUser("postgres");
        dataSource.setPassword("1234");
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

        assertDoesNotThrow(() -> {
            dbManagerImpl.executeSqlBatchStatements(queryList);
        });

        verify(mockStatement, never()).addBatch(anyString());
        verify(mockStatement, never()).executeBatch();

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

        verify(mockDataSource, never()).getConnection();
        verify(mockConnection, never()).createStatement();
        verify(mockStatement, never()).addBatch(anyString());
        verify(mockStatement, never()).executeBatch();
    }

    @Test
    void executeSqlBatchStatements_shouldClearDbTables_whenExecutingStatements() {
        dbManagerImpl = new DbManagerImpl(dataSource);

        dbManagerImpl.executeSqlBatchStatements(queryList);
        int expectedTableSize = 0;
        int actualStudentsTableSize = getTableSize(dataSource, "students");
        int actualGroupsTableSize = getTableSize(dataSource, "groups");
        int actualCoursesTableSize = getTableSize(dataSource, "courses");
        int actualStudentCoursesTableSize = getTableSize(dataSource, "student_courses");

        assertEquals(expectedTableSize, actualStudentsTableSize);
        assertEquals(expectedTableSize, actualGroupsTableSize);
        assertEquals(expectedTableSize, actualCoursesTableSize);
        assertEquals(expectedTableSize, actualStudentCoursesTableSize);
    }

    public static int getTableSize(DataSource dataSource, String tableName) {
        String query = "SELECT COUNT(*) FROM school_schema." + tableName;
        int rowCount = 0;

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(query);
                ResultSet resultSet = preparedStatement.executeQuery()) {

            if (resultSet.next()) {
                rowCount = resultSet.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return rowCount;
    }

}
