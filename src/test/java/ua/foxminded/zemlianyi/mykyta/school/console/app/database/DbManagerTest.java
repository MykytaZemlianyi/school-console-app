package ua.foxminded.zemlianyi.mykyta.school.console.app.database;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.anyString;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;

import java.sql.Connection;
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
    void executeSqlStatement_shouldThrowIllegalArgumentException_whenQueryListIsNull() {
        DbManager newSqlTableCreator = new DbManager(mockDataSource);
        assertThrows(IllegalArgumentException.class, () -> {
            newSqlTableCreator.executeSqlBatchStatements(null);
        });
    }

    @Test
    void executeSqlStatement_shouldLogException_whenIncorrectDataSource() throws SQLException {
        when(mockDataSource.getConnection()).thenThrow(SQLException.class);
        dbManager = new DbManager(mockDataSource);
        dbManager.executeSqlBatchStatements(queryList);
        verify(mockDataSource).getConnection();

    }

    @Test
    void createTables_shouldReturnImmidiately_whenQueryListIsEmpty() throws SQLException {
        dbManager = new DbManager(mockDataSource);
        dbManager.executeSqlBatchStatements(new ArrayList<String>());

        verify(mockDataSource, times(0)).getConnection();
        verify(mockConnection, times(0)).createStatement();
        verify(mockStatement, times(0)).addBatch(anyString());
        verify(mockStatement, times(0)).executeBatch();
    }

}
