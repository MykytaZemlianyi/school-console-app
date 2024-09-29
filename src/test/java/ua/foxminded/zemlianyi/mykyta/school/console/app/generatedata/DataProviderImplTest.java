package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dto.Student;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.CourseService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.GroupService;
import ua.foxminded.zemlianyi.mykyta.school.console.app.servicedao.StudentService;

class DataProviderImplTest {

    private DataGeneratorImpl dataGenerator = mock(DataGeneratorImpl.class);
    private StudentService studentService = mock(StudentService.class);
    private GroupService groupService = mock(GroupService.class);
    private CourseService courseService = mock(CourseService.class);
    private DataProviderImpl dataProvider = new DataProviderImpl(dataGenerator, studentService, groupService,
            courseService);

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

        when(groupService.addMultipleGroups(mockGroupList)).thenReturn(mockGroupList);
        when(studentService.addMultipleStudents(mockStudentList)).thenReturn(mockStudentList);
        when(courseService.addMultipleCourses(mockCourseList)).thenReturn(mockCourseList);

        dataProvider.generateAndPushToDB(firstNamesList, lastNamesList, coursesNamesList, groupListSize,
                studentListSize);

        verify(dataGenerator).generateGroupList(groupListSize);
        verify(dataGenerator).generateStudentList(firstNamesList, lastNamesList, studentListSize);
        verify(dataGenerator).generateCourseList(coursesNamesList);

        verify(groupService).addMultipleGroups(mockGroupList);
        verify(studentService).addMultipleStudents(mockStudentList);
        verify(courseService).addMultipleCourses(mockCourseList);

        verify(dataGenerator).assignStudentsToGroups(mockStudentList, mockGroupList);
        verify(dataGenerator).assignStudentsToCourses(mockStudentList, mockCourseList);

        verify(studentService).updateStudentGroupRelationsInDB(mockStudentList);
        verify(studentService).updateStudentCourseRelationsInDB(mockStudentList);
    }
}
