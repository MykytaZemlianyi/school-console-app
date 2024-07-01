package ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FileContentBreakerImplTest {
    List<String> expectedQueryList;

    @BeforeEach
    void setUp() throws Exception {
        expectedQueryList = new ArrayList<>();
        expectedQueryList.add("CREATE SCHEMA IF NOT EXISTS school_schema;");
        expectedQueryList.add("DROP TABLE IF EXISTS school_schema.students;");
        expectedQueryList.add("DROP TABLE IF EXISTS school_schema.groups;");
        expectedQueryList.add("DROP TABLE IF EXISTS school_schema.courses;");

        expectedQueryList.add("""
                CREATE TABLE school_schema.groups (
                    group_id INTEGER PRIMARY KEY,
                    group_name VARCHAR(5) NOT NULL
                );
                """);
    }

    @Test
    void test() {
        fail("Not yet implemented");
    }

}
