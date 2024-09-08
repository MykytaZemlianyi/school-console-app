package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class ListVerifyerTest {

    @Test
    void verifyList_shouldThrowsException_whenListIsNull() {
        List<?> nullList = null;
        String listName = "Test List";

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> ListVerifyer.verifyList(nullList, listName));

        assertEquals("Test List list is null or empty", exception.getMessage());
    }

    @Test
    void verifyList_shouldThrowsException_whenListIsEmpty() {
        List<?> emptyList = new ArrayList<>();
        String listName = "Test List";

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> ListVerifyer.verifyList(emptyList, listName));

        assertEquals("Test List list is null or empty", exception.getMessage());
    }

    @Test
    void verifyList_shouldNotThrowException_whenListIsValid() {
        List<String> validList = List.of("item1", "item2");
        String listName = "Valid List";

        assertDoesNotThrow(() -> ListVerifyer.verifyList(validList, listName));
    }

}
