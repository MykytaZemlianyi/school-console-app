package ua.foxminded.zemlianyi.mykyta.school.console.app.dao;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class DbManagerTest {

    List<String> queryList;
    DbManagerImpl dbManagerImpl;

    @Mock
    JdbcTemplate mockJdbcTemplate = mock(JdbcTemplate.class);

    PGSimpleDataSource dataSource;

    @BeforeEach
    public void setUp() throws SQLException {

        dbManagerImpl = new DbManagerImpl(mockJdbcTemplate);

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
    }

    @Test
    void executeSqlStatement_shouldCreateTables_whenInputCorrectQueryList() {

        dbManagerImpl.executeSqlBatchStatements(queryList);
        for (String query : queryList) {
            verify(mockJdbcTemplate).update(query);
        }

    }

    @Test
    void executeSqlBatchStatements_shouldThrowIllegalArgumentException_whenQueryListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dbManagerImpl.executeSqlBatchStatements(null);
        });
    }

    @Test
    void executeSqlBatchStatements_shouldReturnImmidiately_whenQueryListIsEmpty() {
        List<String> emptyQueryList = new ArrayList<>();
        dbManagerImpl.executeSqlBatchStatements(emptyQueryList);

        verify(mockJdbcTemplate, never()).update(anyString());
    }

}
