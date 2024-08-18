package ua.foxminded.zemlianyi.mykyta.school.console.app.generatedata;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Course;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Group;
import ua.foxminded.zemlianyi.mykyta.school.console.app.dtobjects.Student;
import ua.foxmonded.zemlianyi.mykyta.school.console.app.Constants;

@ExtendWith(MockitoExtension.class)
class DataGeneratorTest {

    List<String> firstNames;
    List<String> lastNames;
    List<String> courseNames;
    int studentListSize = 3;
    int groupListSize = 3;

    @Mock
    RandomIntSupplier randomMock;

    DataGeneratorImpl dataGenerator;

    @BeforeEach
    void setUp() {
        randomMock = mock(RandomIntSupplier.class);
        dataGenerator = new DataGeneratorImpl(randomMock);

        firstNames = Arrays.asList("James", "Michael", "Robert");
        lastNames = Arrays.asList("Smith", "Johnson", "Williams");
        courseNames = Arrays.asList("Mathematics", "Biology", "Chemistry");

    }

    @Test
    void generateStudentList_shouldReturnCorrectListSize_whenInputIsCorrect() {
        Student student1 = new Student();
        student1.setFirstName("James");
        student1.setLastName("Smith");
        Student student2 = new Student();
        student2.setFirstName("Michael");
        student2.setLastName("Johnson");
        Student student3 = new Student();
        student3.setFirstName("Robert");
        student3.setLastName("Williams");
        List<Student> expectedStudentList = new ArrayList<>();
        expectedStudentList.add(student1);
        expectedStudentList.add(student2);
        expectedStudentList.add(student3);
        when(randomMock.getRandomValue(anyInt())).thenReturn(0, 0, 1, 1, 2, 2);
        List<Student> actualOutput = dataGenerator.generateStudentList(firstNames, lastNames, studentListSize);
        assertArrayEquals(expectedStudentList.toArray(), actualOutput.toArray());
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputNullFirstNamesList() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(null, lastNames, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputEmptyFirstNamesList() {

        List<String> emptyFirstNameList = new ArrayList<String>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(emptyFirstNameList, lastNames, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputNullLastNamesList() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, null, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputEmptyLastNamesList() {

        List<String> emptyLastNameList = new ArrayList<String>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, emptyLastNameList, studentListSize);
        });
    }

    @Test
    void generateStudentList_shouldThrowIllegalArgumentException_whenInputincorrectListSize() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateStudentList(firstNames, lastNames, 0);
        });
    }

    @Test
    void generateGroupList_shouldReturnCorrectGroupList() {

        Group group1 = new Group();
        group1.setGroupName("AA-11");
        Group group2 = new Group();
        group2.setGroupName("BB-12");
        Group group3 = new Group();
        group3.setGroupName("CC-13");
        List<Group> expectedGroupList = Arrays.asList(group1, group2, group3);

        when(randomMock.getRandomValue(anyInt(), anyInt())).thenReturn(65, 65).thenReturn(66, 66).thenReturn(67, 67);
        when(randomMock.getRandomValue(anyInt())).thenReturn(1).thenReturn(2).thenReturn(3);
        List<Group> actualGroupList = dataGenerator.generateGroupList(groupListSize);
        assertArrayEquals(expectedGroupList.toArray(), actualGroupList.toArray());
    }

    @Test
    void generateGroupList_shouldThrowsIllegalArgumentException_whenGroupListSizeLessThan1() {

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateGroupList(0);
        });
    }

    @Test
    void generateCourseList_shouldReturnCorrectList_whenInputCorrect() {
        List<String> courseNamesList = Arrays.asList("Mathematics", "Biology", "Chemistry");
        List<Course> expectedCourseList = new ArrayList<>();
        Course course1 = new Course();
        course1.setName("Mathematics");

        Course course2 = new Course();
        course2.setName("Biology");

        Course course3 = new Course();
        course3.setName("Chemistry");

        expectedCourseList.add(course1);
        expectedCourseList.add(course2);
        expectedCourseList.add(course3);

        List<Course> actualCourseList = dataGenerator.generateCourseList(courseNamesList);

        for (int i = 0; i < expectedCourseList.size(); i++) {
            Course expectedCourse = expectedCourseList.get(i);
            Course actualCourse = actualCourseList.get(i);
            assertEquals(expectedCourse.getName(), actualCourse.getName());
        }

    }

    @Test
    void generateCourseList_shouldThrowsIllegalArgumentException_whenInputListIsNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateCourseList(null);
        });
    }

    @Test
    void generateCourseList_shouldThrowsIllegalArgumentException_whenInputListIsEmpty() {
        List<String> emptyCourseNameList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.generateCourseList(emptyCourseNameList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldAssignStudentToGroup_whenInputCorrectLists() {
        int studentId = 123;
        int groupId = 5;

        Student student = spy(new Student());
        student.setStudentId(studentId);
        List<Student> studentList = Arrays.asList(student);

        Group group = spy(new Group());
        group.setGroupId(groupId);
        List<Group> groupList = Arrays.asList(group);

        dataGenerator.assignStudentsToGroups(studentList, groupList);

        verify(student).setGroupId(groupId);
        verify(group).addStudentId(studentId);
    }

    @Test
    void assignStudentsToGroups_shouldFindNextGroup_whenStudentsInGroupIsMax() {
        int studentId = 123;
        int group1Id = 5;
        int group2Id = 6;
        when(randomMock.getRandomValue(anyInt())).thenReturn(0, 1);

        Student student = spy(new Student());
        student.setStudentId(studentId);
        List<Student> studentList = Arrays.asList(student);

        Group group1 = spy(Group.class);
        Group group2 = spy(Group.class);

        List<Integer> group1Students = new ArrayList<>();
        for (int i = 0; i < Constants.MAX_STUDENTS_IN_GROUP; i++) {
            group1Students.add(i);
        }

        group1.setGroupId(group1Id);
        group1.setStudentIdList(group1Students);

        group2.setGroupId(group2Id);

        List<Group> groupList = Arrays.asList(group1, group2);

        dataGenerator.assignStudentsToGroups(studentList, groupList);

        verify(group1, never()).addStudentId(studentId);
        verify(student, never()).setGroupId(group1Id);

        verify(student).setGroupId(group2Id);
        verify(group2).addStudentId(studentId);
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputEmptyStudentList() {
        List<Student> emptyStudentList = new ArrayList<>();
        List<Group> groupList = Arrays.asList(new Group());

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(emptyStudentList, groupList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputStudentListIsNull() {
        List<Group> groupList = Arrays.asList(new Group());

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(null, groupList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputEmptyGroupList() {
        List<Student> studentList = Arrays.asList(new Student());
        List<Group> emptyGroupList = new ArrayList<>();

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(studentList, emptyGroupList);
        });
    }

    @Test
    void assignStudentsToGroups_shouldThrowIllegalArgumentException_whenInputGroupListIsNull() {
        List<Student> studentList = Arrays.asList(new Student());

        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToGroups(studentList, null);
        });
    }

    @Test
    void assignStudentToCourses_shouldAssignStudentIfStudentNotOnCourse() {
        Student student = spy(new Student());
        List<Student> studentList = Arrays.asList(student);

        Course course1 = spy(new Course());
        course1.setCourseId(1);
        List<Course> courseList = Arrays.asList(course1);

        dataGenerator.assignStudentsToCourses(studentList, courseList);

        verify(student).addCourseId(course1.getCourseId());
        verify(course1).setStudent(student.getStudentId());
    }

    @Test
    void assignStudentToCourses_shouldAssignStudentOnSecondCourseIfStudentAlreadyOnFirstCourseCourse() {

        List<Integer> courseIdList = new ArrayList<>();
        courseIdList.add(1);
        int studentId = 123;
        int course1Id = 1;
        int course2Id = 2;

        Student student = spy(new Student());
        student.setStudentId(studentId);
        student.setCourseIdList(courseIdList);

        List<Student> studentList = Arrays.asList(student);

        Course course1 = spy(new Course());
        course1.setCourseId(course1Id);

        Course course2 = spy(new Course());
        course2.setCourseId(course2Id);

        List<Course> courseList = Arrays.asList(course1, course2);

        when(randomMock.getRandomValue(Constants.MAX_COURSES_FOR_STUDENT)).thenReturn(1);
        when(randomMock.getRandomValue(courseList.size())).thenReturn(0, 1);
        dataGenerator.assignStudentsToCourses(studentList, courseList);

        verify(student, never()).addCourseId(course1Id);
        verify(course1, never()).setStudent(studentId);

        verify(student).addCourseId(course2Id);
        verify(course2).setStudent(studentId);

    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputStudentListIsNull() {
        List<Course> courseList = Arrays.asList(new Course());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(null, courseList);
        });
    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputStudentListIsEmpty() {
        List<Course> courseList = Arrays.asList(new Course());
        List<Student> emptyStudentList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(emptyStudentList, courseList);
        });
    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputCourseListIsNull() {
        List<Student> studentList = Arrays.asList(new Student());
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(studentList, null);
        });
    }

    @Test
    void assignStudentToCourses_shouldThrowIllegalArgumentException_whenInputCoursetListIsEmpty() {
        List<Student> studentList = Arrays.asList(new Student());
        List<Course> emptyCourseList = new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> {
            dataGenerator.assignStudentsToCourses(studentList, emptyCourseList);
        });
    }

}
