package ua.foxminded.zemlianyi.mykyta.school.console.app.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MenuOptionTest {

    private MenuOption menuOption;
    private Supplier<List<String>> mockFunction;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        mockFunction = mock(Supplier.class);
        when(mockFunction.get()).thenReturn(Arrays.asList("ResultObject1", "ResultObject2"));
        menuOption = new MenuOption("Test Option", mockFunction);
    }

    @Test
    void constructor_shouldInitializeCorrectly() {
        MenuOption option = new MenuOption("Test Name", mockFunction);
        assertNotNull(option);
        assertEquals("Test Name", option.getName());
        assertEquals(mockFunction, option.getFunction());
    }

    @Test
    void getName_shouldReturnName() {
        assertEquals("Test Option", menuOption.getName());
    }

    @Test
    void execute_shouldCallFunctionAndReturnList() {
        List<String> result = menuOption.execute();
        assertNotNull(result);
        assertEquals(Arrays.asList("ResultObject1", "ResultObject2"), result);
        verify(mockFunction, times(1)).get();
    }
}
