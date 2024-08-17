package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.CourseDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.GroupDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dao.StudentDbManager;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;

class DataProviderImplTest {

    private DataGeneratorImpl dataGenerator = mock(DataGeneratorImpl.class);
    private StudentDbManager studentDbManager = mock(StudentDbManager.class);
    private GroupDbManager groupDbManager = mock(GroupDbManager.class);
    private CourseDbManager courseDbManager = mock(CourseDbManager.class);
    private DataProviderImpl dataProvider = new DataProviderImpl(dataGenerator, studentDbManager, groupDbManager,
            courseDbManager);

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

        when(groupDbManager.fillGroupTableFromList(mockGroupList)).thenReturn(mockGroupList);
        when(studentDbManager.fillStudentTableFromStudentList(mockStudentList)).thenReturn(mockStudentList);
        when(courseDbManager.fillCourseTableFromCourseList(mockCourseList)).thenReturn(mockCourseList);

        dataProvider.generateAndPushToDB(firstNamesList, lastNamesList, coursesNamesList, groupListSize,
                studentListSize);

        verify(dataGenerator).generateGroupList(groupListSize);
        verify(dataGenerator).generateStudentList(firstNamesList, lastNamesList, studentListSize);
        verify(dataGenerator).generateCourseList(coursesNamesList);

        verify(groupDbManager).fillGroupTableFromList(mockGroupList);
        verify(studentDbManager).fillStudentTableFromStudentList(mockStudentList);
        verify(courseDbManager).fillCourseTableFromCourseList(mockCourseList);

        verify(dataGenerator).assignStudentsToGroups(mockStudentList, mockGroupList);
        verify(dataGenerator).assignStudentsToCourses(mockStudentList, mockCourseList);

        verify(studentDbManager).updateStudentGroupRelationsInDB(mockStudentList);
        verify(studentDbManager).updateStudentCourseRelationsInDB(mockStudentList);
    }
}
