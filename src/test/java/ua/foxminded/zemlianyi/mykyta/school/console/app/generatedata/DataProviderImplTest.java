package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.DbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

class DataProviderImplTest {

    private DataGeneratorImpl dataGenerator;
    private DbManager dbManager;
    private DataProviderImpl dataProvider;

    @BeforeEach
    void setUp() {
        dataGenerator = mock(DataGeneratorImpl.class);
        dbManager = mock(DbManager.class);
        dataProvider = new DataProviderImpl(dataGenerator, dbManager);
    }

    @Test
    void generateAndPushToDB_shouldGenerateAndPushData() {
        List<String> firstNamesList = Arrays.asList("John", "Jane");
        List<String> lastNamesList = Arrays.asList("Doe", "Smith");
        List<String> coursesNamesList = Arrays.asList("Math", "Science");
        int groupListSize = 2;
        int studentListSize = 2;

        List<Group> mockGroupList = Arrays.asList(mock(Group.class), mock(Group.class));
        List<Student> mockStudentList = Arrays.asList(mock(Student.class), mock(Student.class));
        List<Course> mockCourseList = Arrays.asList(mock(Course.class), mock(Course.class));

        when(dataGenerator.generateGroupList(groupListSize)).thenReturn(mockGroupList);
        when(dataGenerator.generateStudentList(firstNamesList, lastNamesList, studentListSize))
                .thenReturn(mockStudentList);
        when(dataGenerator.generateCourseList(coursesNamesList)).thenReturn(mockCourseList);

        dataProvider.generateAndPushToDB(firstNamesList, lastNamesList, coursesNamesList, groupListSize,
                studentListSize);

        verify(dataGenerator).generateGroupList(groupListSize);
        verify(dataGenerator).generateStudentList(firstNamesList, lastNamesList, studentListSize);
        verify(dataGenerator).generateCourseList(coursesNamesList);

        verify(dbManager).fillGroupTableWithGeneratedData(mockGroupList);
        verify(dbManager).fillStudentTableWithGeneratedData(mockStudentList);
        verify(dbManager).fillCourseTableWithGeneratedData(mockCourseList);

        verify(dataGenerator).assignStudentsToGroups(mockStudentList, mockGroupList);
        verify(dataGenerator).assignStudentsToCourses(mockStudentList, mockCourseList);

        verify(dbManager).updateStudentGroupRelationsInDB(mockStudentList);
        verify(dbManager).updateStudentCourseRelationsInDB(mockStudentList);
    }
}
