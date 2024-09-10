package ua.foxminded.zemlianyi.mykyta.school.console.app.filecontentbreaker;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import ua.foxminded.zemlianyi.mykyta.school.console.app.fileoperators.FileContentBreakerImpl;

class FileContentBreakerImplTest {
    List<String> inputList;
    List<String> expectedQueryList = new ArrayList<>();
    FileContentBreakerImpl fileContendBreakerImpl = new FileContentBreakerImpl();

    @Test
    void breakQueryFile_shouldReturnExpectedList_whenInputOneLineQueries() {
        inputList = Arrays.asList("CREATE SCHEMA IF NOT EXISTS school_schema;", "",
                "DROP TABLE IF EXISTS school_schema.students;");

        expectedQueryList.add("CREATE SCHEMA IF NOT EXISTS school_schema;");
        expectedQueryList.add("DROP TABLE IF EXISTS school_schema.students;");

        List<String> actualQueryList = fileContendBreakerImpl.breakQueryFile(inputList);

        assertArrayEquals(expectedQueryList.toArray(), actualQueryList.toArray());
    }

    @Test
    void breakQueryFile_shouldReturnExpectedList_whenInputSeveralLinesQueries() {
        inputList = Arrays.asList("CREATE TABLE school_schema.groups (", "    group_id INTEGER PRIMARY KEY,",
                "    group_name VARCHAR(5) NOT NULL", ");");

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
