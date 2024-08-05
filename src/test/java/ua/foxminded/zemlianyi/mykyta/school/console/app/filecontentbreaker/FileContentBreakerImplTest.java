package ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FileContentBreakerImplTest {
    List<String> inputList;
    List<String> expectedQueryList;
    FileContentBreakerImpl fileContendBreakerImpl;

    @BeforeEach
    void setUp() {
        fileContendBreakerImpl = new FileContentBreakerImpl();
        inputList = Arrays.asList("CREATE SCHEMA IF NOT EXISTS school_schema;\r\n", "\r\n",
                "DROP TABLE IF EXISTS school_schema.students;\r\n", "DROP TABLE IF EXISTS school_schema.groups;\r\n",
                "DROP TABLE IF EXISTS school_schema.courses;\r\n", "\r\n", "CREATE TABLE school_schema.groups (\r\n",
                "    group_id INTEGER PRIMARY KEY,\r\n", "    group_name VARCHAR(5) NOT NULL\r\n", ");\r\n", "");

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
    void breakQueryFile_shouldReturnExpectedList_whenInputOneLineQueries() {
        inputList = Arrays.asList("CREATE SCHEMA IF NOT EXISTS school_schema;", "",
                "DROP TABLE IF EXISTS school_schema.students;");

        expectedQueryList = new ArrayList<>();
        expectedQueryList.add("CREATE SCHEMA IF NOT EXISTS school_schema;");
        expectedQueryList.add("DROP TABLE IF EXISTS school_schema.students;");

        FileContentBreakerImpl fileContendBreakerImpl = new FileContentBreakerImpl();
        List<String> actualQueryList = fileContendBreakerImpl.breakQueryFile(inputList);

        assertArrayEquals(expectedQueryList.toArray(), actualQueryList.toArray());
    }

    @Test
    void breakQueryFile_shouldReturnExpectedList_whenInputSeveralLinesQueries() {
        inputList = Arrays.asList("CREATE TABLE school_schema.groups (", "    group_id INTEGER PRIMARY KEY,",
                "    group_name VARCHAR(5) NOT NULL", ");");

        expectedQueryList = new ArrayList<>();
        expectedQueryList.add("""
                CREATE TABLE school_schema.groups (
                    group_id INTEGER PRIMARY KEY,
                    group_name VARCHAR(5) NOT NULL
                );""");

        List<String> actualQueryList = fileContendBreakerImpl.breakQueryFile(inputList);

        assertArrayEquals(expectedQueryList.toArray(), actualQueryList.toArray());
    }

    @Test
    void breakQueryFile_shouldThrowIllegalArgumentException_whenInputListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            fileContendBreakerImpl.breakQueryFile(null);
        });
    }

    @Test
    void breakQueryFile_shouldNotAddStringToList_whenStringIsEmpty() {
        inputList = Arrays.asList("anyString ends with ;, anyString");
        expectedQueryList = Arrays.asList("anyString ends with ;, anyString");
        List<String> actualQueryList = fileContendBreakerImpl.breakQueryFile(inputList);

        assertArrayEquals(expectedQueryList.toArray(), actualQueryList.toArray());

    }

}
