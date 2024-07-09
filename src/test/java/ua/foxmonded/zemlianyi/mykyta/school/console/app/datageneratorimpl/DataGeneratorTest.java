package ua.foxmonded.zemlianyi.mykyta.school.console.app.datageneratorimpl;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.anyInt;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.DataGeneratorImpl;
import ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata.RandomIntSupplier;

@ExtendWith(MockitoExtension.class)
class DataGeneratorTest {
    List<Student> expectedStudentList;
    List<String> firstNames;
    List<String> lastNames;
    List<String> courseNames;
    int studentListSize = 3;
    int groupListSize = 3;

    @Mock
    DataGeneratorImpl dataGeneratorMock;
    @Mock
    RandomIntSupplier randomMock;

    @BeforeEach
    void setUp() throws Exception {
        firstNames = Arrays.asList("James", "Michael", "Robert");
        lastNames = Arrays.asList("Smith", "Johnson", "Williams");
        courseNames = Arrays.asList("Mathematics", "Biology", "Chemistry");

        Student student1 = new Student();
        student1.setId(0);
        student1.setGroupId(0);
        student1.setFirstName("James");
        student1.setLastName("Smith");
        Student student2 = new Student();
        student2.setId(1);
        student2.setGroupId(1);
        student2.setFirstName("Michael");
        student2.setLastName("Johnson");
        Student student3 = new Student();
        student3.setId(2);
        student3.setGroupId(2);
        student3.setFirstName("Robert");
        student3.setLastName("Williams");
        expectedStudentList = new ArrayList<>();
        expectedStudentList.add(student1);
        expectedStudentList.add(student2);
        expectedStudentList.add(student3);

    }

    @Test
    void generateStudentList_shouldReturnCorrectListSize_whenInputIsCorrect() {
        when(randomMock.getRandomValue(anyInt())).thenReturn(0, 0, 0, 1, 1, 1, 2, 2, 2);
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(randomMock);
        List<Student> actualOutput = dataGenerator.generateStudentList(firstNames, lastNames, studentListSize);
        assertArrayEquals(expectedStudentList.toArray(), actualOutput.toArray());
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputNullFirstNamesList() {
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(new RandomIntSupplier());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(null, lastNames, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputEmptyFirstNamesList() {
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(new RandomIntSupplier());
        List<String> emptyFirstNameList = new ArrayList<String>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(emptyFirstNameList, lastNames, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputNullLastNamesList() {
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(new RandomIntSupplier());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, null, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputEmptyLastNamesList() {
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(new RandomIntSupplier());
        List<String> emptyLastNameList = new ArrayList<String>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, emptyLastNameList, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputincorrectListSize() {
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(new RandomIntSupplier());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, lastNames, 0);
        });
    }

    @Test
    void generateGroupList_shouldReturnCorrectGroupList() {

        Group group1 = new Group();
        group1.setId(0);
        group1.setName("AA-11");
        Group group2 = new Group();
        group2.setId(1);
        group2.setName("BB-22");
        Group group3 = new Group();
        group3.setId(2);
        group3.setName("CC-33");
        List<Group> expectedGroupList = Arrays.asList(group1, group2, group3);

        when(randomMock.getRandomValue(anyInt())).thenReturn(0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3);
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(randomMock);
        List<Group> actualGroupList = dataGenerator.generateGroupList(groupListSize);
        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }

    @Test
    void assetThrowsIllegalArgumentException_whenGroupListSizeLessThan1() {
        DataGeneratorImpl dataGenerator = new DataGeneratorImpl(new RandomIntSupplier());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateGroupList(0);
        });
    }

}
